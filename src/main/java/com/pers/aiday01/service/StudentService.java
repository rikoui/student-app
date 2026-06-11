package com.pers.aiday01.service;

import com.pers.aiday01.dto.StudentAddReqDTO;
import com.pers.aiday01.dto.StudentBatchAddReqDTO;
import com.pers.aiday01.utils.ImportResultDTO;
import com.pers.aiday01.vo.StudentRankVO;
import com.pers.aiday01.vo.StudentVO;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletResponse;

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

    /**
     * 从 Excel 文件导入学生数据
     *
     * @param file Excel 文件
     * @param templateCode 模板编码
     * @return 导入结果（成功/失败条数等）
     */
    ImportResultDTO importStudentsFromExcel(MultipartFile file, String templateCode);

    /**
     * 导出学生数据为 Excel 文件
     * <p>
     * 指定 names 参数时，按逗号分隔的多个姓名精确查询导出；
     * 未指定或为空时，导出全部学生数据。
     *
     * @param names 学生姓名（逗号分隔，可选）
     */
    void exportStudentsExcel(String names, HttpServletResponse response);
}
