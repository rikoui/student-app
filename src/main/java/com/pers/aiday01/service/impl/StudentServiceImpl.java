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
import com.pers.aiday01.vo.StudentRankVO;
import com.pers.aiday01.vo.StudentVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 学生服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class StudentServiceImpl extends ServiceImpl<StudentMapper, Student> implements StudentService {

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
}
