package com.pers.aiday01.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pers.aiday01.common.exception.BusinessException;
import com.pers.aiday01.common.result.ResultCode;
import com.pers.aiday01.dto.ScoreChangeReqDTO;
import com.pers.aiday01.entity.ScoreRecord;
import com.pers.aiday01.entity.Student;
import com.pers.aiday01.mapper.ScoreRecordMapper;
import com.pers.aiday01.mapper.StudentMapper;
import com.pers.aiday01.service.ScoreRecordService;
import com.pers.aiday01.vo.ScoreRecordVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

/**
 * 积分记录服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ScoreRecordServiceImpl extends ServiceImpl<ScoreRecordMapper, ScoreRecord>
        implements ScoreRecordService {

    private final StudentMapper studentMapper;

    @Override
    @Transactional
    public void changeScore(ScoreChangeReqDTO dto) {
        if (dto.getScoreChange() == null || dto.getScoreChange() == 0) {
            throw new BusinessException(ResultCode.INVALID_SCORE_CHANGE);
        }
        Student student = studentMapper.selectById(dto.getStudentId());
        if (student == null) {
            throw new BusinessException(ResultCode.STUDENT_NOT_FOUND);
        }

        ScoreRecord record = new ScoreRecord();
        record.setStudentId(dto.getStudentId());
        record.setScoreChange(dto.getScoreChange());
        record.setReason(dto.getReason());
        record.setOperator(dto.getOperator());
        this.save(record);

        student.setTotalScore(student.getTotalScore() + dto.getScoreChange());
        studentMapper.updateById(student);

        log.info("学生 {} 积分变更: {} -> {}, 原因: {}", student.getName(),
                student.getTotalScore() - dto.getScoreChange(), student.getTotalScore(), dto.getReason());
    }

    @Override
    public Page<ScoreRecordVO> getScoreHistory(Long studentId, Integer pageNum, Integer pageSize) {
        Page<ScoreRecord> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<ScoreRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ScoreRecord::getStudentId, studentId)
                .orderByDesc(ScoreRecord::getCreateTime);
        Page<ScoreRecord> resultPage = this.page(page, wrapper);

        Page<ScoreRecordVO> voPage = new Page<>(resultPage.getCurrent(), resultPage.getSize(), resultPage.getTotal());
        Student student = studentMapper.selectById(studentId);
        String studentName = student != null ? student.getName() : "";

        List<ScoreRecordVO> voList = resultPage.getRecords().stream().map(record -> {
            ScoreRecordVO vo = new ScoreRecordVO();
            vo.setId(record.getId());
            vo.setStudentId(record.getStudentId());
            vo.setStudentName(studentName);
            vo.setScoreChange(record.getScoreChange());
            vo.setReason(record.getReason());
            vo.setOperator(record.getOperator());
            vo.setCreateTime(record.getCreateTime());
            return vo;
        }).toList();
        voPage.setRecords(voList);
        return voPage;
    }

    @Override
    public List<Map<String, Object>> getTrend(Long studentId, Integer days) {
        LocalDate today = LocalDate.now();
        LocalDate startDate = today.minusDays(days);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        LambdaQueryWrapper<ScoreRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ScoreRecord::getStudentId, studentId)
                .ge(ScoreRecord::getCreateTime, startDate.atStartOfDay())
                .le(ScoreRecord::getCreateTime, today.plusDays(1).atStartOfDay())
                .orderByAsc(ScoreRecord::getCreateTime);
        List<ScoreRecord> records = this.list(wrapper);

        Map<String, Integer> dailyChange = new LinkedHashMap<>();
        for (LocalDate d = startDate; !d.isAfter(today); d = d.plusDays(1)) {
            dailyChange.put(d.format(fmt), 0);
        }
        for (ScoreRecord r : records) {
            String dateStr = r.getCreateTime().toLocalDate().format(fmt);
            dailyChange.merge(dateStr, r.getScoreChange(), Integer::sum);
        }

        List<Map<String, Object>> result = new ArrayList<>();
        int cumulative = 0;
        for (Map.Entry<String, Integer> entry : dailyChange.entrySet()) {
            cumulative += entry.getValue();
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("date", entry.getKey());
            item.put("change", entry.getValue());
            item.put("cumulative", cumulative);
            result.add(item);
        }
        return result;
    }

    @Override
    public ScoreRecordVO randomPick(String className) {
        LambdaQueryWrapper<Student> wrapper = new LambdaQueryWrapper<>();
        if (className != null && !className.isEmpty()) {
            wrapper.eq(Student::getClassName, className);
        }
        List<Student> students = studentMapper.selectList(wrapper);
        if (students.isEmpty()) {
            throw new BusinessException(ResultCode.NOT_FOUND, "没有可点名的学生");
        }
        Student picked = students.get(ThreadLocalRandom.current().nextInt(students.size()));
        ScoreRecordVO vo = new ScoreRecordVO();
        vo.setStudentId(picked.getId());
        vo.setStudentName(picked.getName());
        return vo;
    }
}
