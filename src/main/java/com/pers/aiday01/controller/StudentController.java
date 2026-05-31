package com.pers.aiday01.controller;

import com.pers.aiday01.common.result.Result;
import com.pers.aiday01.dto.StudentAddReqDTO;
import com.pers.aiday01.dto.StudentBatchAddReqDTO;
import com.pers.aiday01.service.AchievementService;
import com.pers.aiday01.service.StudentService;
import com.pers.aiday01.vo.AchievementVO;
import com.pers.aiday01.vo.StudentRankVO;
import com.pers.aiday01.vo.StudentVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 学生管理控制器
 */
@RestController
@RequestMapping("/api/student")
@RequiredArgsConstructor
public class StudentController {

    private final StudentService studentService;
    private final AchievementService achievementService;

    @PostMapping("/add")
    public Result<Void> addStudent(@RequestBody StudentAddReqDTO dto) {
        studentService.addStudent(dto);
        return Result.success();
    }

    @PostMapping("/batch-add")
    public Result<Long> batchAddStudents(@RequestBody StudentBatchAddReqDTO dto) {
        long count = studentService.batchAddStudents(dto);
        return Result.success(count);
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteStudent(@PathVariable Long id) {
        studentService.deleteStudent(id);
        return Result.success();
    }

    @GetMapping("/{id}")
    public Result<StudentVO> getStudent(@PathVariable Long id) {
        return Result.success(studentService.getStudentDetail(id));
    }

    @GetMapping("/search")
    public Result<List<StudentVO>> searchStudents(@RequestParam(required = false) String name) {
        return Result.success(studentService.searchStudents(name));
    }

    @GetMapping("/ranking")
    public Result<List<StudentRankVO>> getRanking(@RequestParam(required = false) String className) {
        return Result.success(studentService.getRanking(className));
    }

    @GetMapping("/classes")
    public Result<List<String>> getClassNames() {
        return Result.success(studentService.getClassNames());
    }

    @PutMapping("/avatar")
    public Result<Void> updateAvatar(@RequestBody Map<String, Object> params) {
        Long studentId = Long.valueOf(params.get("studentId").toString());
        String avatar = (String) params.get("avatar");
        studentService.updateAvatar(studentId, avatar);
        return Result.success();
    }

    @GetMapping("/{id}/achievement")
    public Result<AchievementVO> getAchievement(@PathVariable Long id) {
        return Result.success(achievementService.calculateAchievement(id));
    }
}
