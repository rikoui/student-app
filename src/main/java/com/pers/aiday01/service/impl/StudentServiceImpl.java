package com.pers.aiday01.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pers.aiday01.common.exception.BusinessException;
import com.pers.aiday01.common.result.ResultCode;
import com.pers.aiday01.dto.StudentAddReqDTO;
import com.pers.aiday01.dto.StudentBatchAddReqDTO;
import com.pers.aiday01.entity.Student;
import com.pers.aiday01.mapper.StudentMapper;
import com.pers.aiday01.service.StudentService;
import com.pers.aiday01.utils.ExcelParser;
import com.pers.aiday01.utils.ImportResultDTO;
import com.pers.aiday01.vo.StudentRankVO;
import com.pers.aiday01.vo.StudentVO;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 学生服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class StudentServiceImpl extends ServiceImpl<StudentMapper, Student> implements StudentService {

    private final ExcelParser excelParser;

    @Override
    public void addStudent(StudentAddReqDTO dto) {
        if (!StringUtils.hasText(dto.getName())) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "学生姓名不能为空");
        }
        long count = this.count(new LambdaQueryWrapper<Student>()
                .eq(Student::getName, dto.getName())
                .eq(StringUtils.hasText(dto.getClassName()), Student::getClassName, dto.getClassName()));
        if (count > 0) {
            throw new BusinessException(ResultCode.DUPLICATE_STUDENT);
        }
        Student student = new Student();
        student.setName(dto.getName());
        student.setClassName(dto.getClassName());
        student.setTotalScore(0);
        this.save(student);
        log.info("添加学生: {}, 班级: {}", dto.getName(), dto.getClassName());
    }

    @Override
    public long batchAddStudents(StudentBatchAddReqDTO dto) {
        if (dto.getNames() == null || dto.getNames().isEmpty()) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "学生姓名列表不能为空");
        }
        if (dto.getClassName() == null || dto.getClassName().isEmpty()) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "班级名称不能为空");
        }
        List<Student> students = new ArrayList<>();
        for (String name : dto.getNames()) {
            if (!StringUtils.hasText(name)) {
                continue;
            }
            name = name.trim();
            Student student = new Student();
            student.setName(name);
            student.setClassName(dto.getClassName());
            student.setTotalScore(0);
            students.add(student);
        }
        if (students.isEmpty()) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "没有有效的学生姓名");
        }
        this.saveBatch(students);
        log.info("批量添加学生 {} 人, 班级: {}", students.size(), dto.getClassName());
        return students.size();
    }

    @Override
    public void deleteStudent(Long id) {
        Student student = this.getById(id);
        if (student == null) {
            throw new BusinessException(ResultCode.STUDENT_NOT_FOUND);
        }
        this.removeById(id);
        log.info("删除学生: id={}", id);
    }

    @Override
    public StudentVO getStudentDetail(Long id) {
        Student student = this.getById(id);
        if (student == null) {
            throw new BusinessException(ResultCode.STUDENT_NOT_FOUND);
        }
        return toVO(student);
    }

    @Override
    public List<StudentVO> searchStudents(String name) {
        LambdaQueryWrapper<Student> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(name)) {
            wrapper.like(Student::getName, name);
        }
        wrapper.orderByDesc(Student::getTotalScore);
        return this.list(wrapper).stream().map(this::toVO).collect(Collectors.toList());
    }

    @Override
    public List<StudentRankVO> getRanking(String className) {
        return baseMapper.selectRanking(className);
    }

    @Override
    public List<String> getClassNames() {
        LambdaQueryWrapper<Student> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(Student::getClassName).isNotNull(Student::getClassName).ne(Student::getClassName, "")
                .groupBy(Student::getClassName);
        return this.list(wrapper).stream()
                .map(Student::getClassName)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    private StudentVO toVO(Student student) {
        StudentVO vo = new StudentVO();
        BeanUtils.copyProperties(student, vo);
        return vo;
    }

    @Override
    public void updateAvatar(Long id, String avatar) {
        Student student = this.getById(id);
        if (student == null) {
            throw new BusinessException(ResultCode.STUDENT_NOT_FOUND);
        }
        student.setAvatar(avatar);
        this.updateById(student);
        log.info("学生 {} 更新头像: {}", student.getName(), avatar);
    }

    @Override
    public ImportResultDTO importStudentsFromExcel(MultipartFile file, String templateCode) {
        // 1. 解析 Excel
        ImportResultDTO parseResult = excelParser.parseExcel(file);
        if (parseResult.getSuccessCount() == null || parseResult.getSuccessCount() == 0) {
            throw new BusinessException(ResultCode.EXCEL_IMPORT_FAILED,
                    "没有成功解析到有效数据，成功: " + parseResult.getSuccessCount() +
                            "，失败: " + parseResult.getFailureCount());
        }

        // 2. 解析 "姓名|班级" 格式数据
        Map<String, Object> data = parseResult.getResponse();
        List<Student> toSave = new ArrayList<>();
        List<Map<String, Object>> duplicates = new ArrayList<>();

        for (Map.Entry<String, Object> entry : data.entrySet()) {
            String[] parts = entry.getValue().toString().split("\\|", 2);
            if (parts.length != 2) {
                continue;
            }
            String name = parts[0].trim();
            String className = parts[1].trim();

            // 查重：同班级 + 同姓名，返回表中已有的完整学生记录
            List<Student> existingList = this.list(new LambdaQueryWrapper<Student>()
                    .eq(Student::getName, name)
                    .eq(Student::getClassName, className));
            if (!existingList.isEmpty()) {
                // 取第一条重复记录（通常只有一个）
                Student existing = existingList.get(0);
                Map<String, Object> duplicateInfo = new HashMap<>();
                duplicateInfo.put("name", name);
                duplicateInfo.put("id", existing.getId());
                duplicateInfo.put("className", existing.getClassName());
                duplicateInfo.put("totalScore", existing.getTotalScore());
                duplicates.add(duplicateInfo);
                continue;
            }

            Student student = new Student();
            student.setName(name);
            student.setClassName(className);
            student.setTotalScore(0);
            toSave.add(student);
        }

        // 3. 批量保存
        if (!toSave.isEmpty()) {
            this.saveBatch(toSave);
        }

        // 4. 更新导入结果，覆盖 response 为失败信息
        parseResult.getResponse().clear();
        if (!duplicates.isEmpty()) {
            parseResult.getResponse().put("duplicateStudents", duplicates);
            log.warn("导入时存在重复学生: {}", duplicates);
        }
        parseResult.getResponse().put("importedCount", toSave.size());
        parseResult.getResponse().put("duplicateCount", duplicates.size());

        log.info("Excel 导入完成，导入: {}, 重复: {}, 总行: {}",
                toSave.size(), duplicates.size(), data.size());

        return parseResult;
    }

    @Override
    public void exportStudentsExcel(String names, HttpServletResponse response) {
        // 1. 根据 names 参数查询学生列表
        LambdaQueryWrapper<Student> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(names)) {
            // 逗号分隔多个姓名，精确匹配
            List<String> nameList = Arrays.stream(names.split(","))
                    .map(String::trim)
                    .filter(StringUtils::hasText)
                    .collect(Collectors.toList());
            if (nameList.isEmpty()) {
                throw new BusinessException(ResultCode.BAD_REQUEST, "姓名参数不能为空");
            }
            wrapper.in(Student::getName, nameList);
        }
        // 未指定 names 时，导出全部学生
        wrapper.orderByAsc(Student::getClassName).orderByDesc(Student::getTotalScore);
        List<Student> students = this.list(wrapper);

        if (students.isEmpty()) {
            throw new BusinessException(ResultCode.NOT_FOUND, "未找到符合条件的学生数据");
        }

        // 2. 生成 Excel
        String fileName = URLEncoder.encode("学生数据", StandardCharsets.UTF_8).replaceAll("\\+", "%20") + ".xlsx";
        try {
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding(StandardCharsets.UTF_8.name());
            response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName);

            try (XSSFWorkbook workbook = new XSSFWorkbook()) {
                Sheet sheet = workbook.createSheet("学生列表");

                // 创建表头
                Row headerRow = sheet.createRow(0);
                String[] headers = {"姓名", "班级", "积分"};
                for (int c = 0; c < headers.length; c++) {
                    headerRow.createCell(c).setCellValue(headers[c]);
                }

                // 填充数据
                for (int i = 0; i < students.size(); i++) {
                    Student student = students.get(i);
                    Row row = sheet.createRow(i + 1);
                    row.createCell(0).setCellValue(student.getName());
                    row.createCell(1).setCellValue(student.getClassName() != null ? student.getClassName() : "");
                    row.createCell(2).setCellValue(student.getTotalScore() != null ? student.getTotalScore() : 0);
                }

                // 自动调整列宽
                sheet.autoSizeColumn(0);
                sheet.autoSizeColumn(1);
                sheet.autoSizeColumn(2);

                workbook.write(response.getOutputStream());
            }
        } catch (IOException e) {
            log.error("导出 Excel 失败", e);
            throw new BusinessException(ResultCode.EXCEL_IMPORT_FAILED, "导出 Excel 失败: " + e.getMessage());
        }
    }

    @Override
    public void updateAvatar(Long id, String avatar) {
        Student student = this.getById(id);
        if (student == null) {
            throw new BusinessException(ResultCode.STUDENT_NOT_FOUND);
        }
        student.setAvatar(avatar);
        this.updateById(student);
        log.info("学生 {} 更新头像: {}", student.getName(), avatar);
    }
}
