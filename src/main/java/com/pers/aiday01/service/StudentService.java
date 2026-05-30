package com.pers.aiday01.service;

import com.pers.aiday01.dto.StudentAddReqDTO;
import com.pers.aiday01.dto.StudentBatchAddReqDTO;
import com.pers.aiday01.vo.StudentRankVO;
import com.pers.aiday01.vo.StudentVO;

import java.util.List;

/**
 * 学生服务接口
 */
public interface StudentService {

    void addStudent(StudentAddReqDTO dto);

    long batchAddStudents(StudentBatchAddReqDTO dto);

    void deleteStudent(Long id);

    StudentVO getStudentDetail(Long id);

    List<StudentVO> searchStudents(String name);

    List<StudentRankVO> getRanking(String className);

    List<String> getClassNames();

    void updateAvatar(Long id, String avatar);
}
