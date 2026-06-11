package com.pers.aiday01.controller;

import com.pers.aiday01.common.exception.BusinessException;
import com.pers.aiday01.common.result.Result;
import com.pers.aiday01.service.StudentService;
import com.pers.aiday01.utils.ImportResultDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

/**
 * 文件上传控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/upload")
@RequiredArgsConstructor
public class UploadController {

    private final StudentService studentService;

    @Value("${upload.path:uploads}")
    private String uploadPath;

    @PostMapping("/avatar")
    public Result<String> uploadAvatar(@RequestParam("file") MultipartFile file,
                                       @RequestParam("studentId") Long studentId) {
        if (file.isEmpty()) {
            return Result.fail(400, "请选择文件");
        }
        String ext = getExtension(file.getOriginalFilename());
        if (ext == null || !ext.matches("jpg|jpeg|png|gif|webp")) {
            return Result.fail(400, "只支持 jpg/png/gif/webp 格式的图片");
        }
        if (file.getSize() > 2 * 1024 * 1024) {
            return Result.fail(400, "图片大小不能超过 2MB");
        }

        try {
            String fileName = UUID.randomUUID().toString().replace("-", "") + "." + ext;
            Path dir = Paths.get(uploadPath, "avatars");
            Files.createDirectories(dir);
            Path target = dir.resolve(fileName);
            file.transferTo(target.toFile());

            String url = "/uploads/avatars/" + fileName;
            log.info("学生 {} 上传头像: {}", studentId, url);
            return Result.success(url);
        } catch (IOException e) {
            log.error("头像上传失败", e);
            return Result.fail();
        }
    }

    private String getExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return null;
        }
        return filename.substring(filename.lastIndexOf(".") + 1).toLowerCase();
    }

    /**
     * Excel 导入学生数据接口
     * <p>
     * Excel 格式要求：
     * 第一行表头：姓名 | 班级
     * 示例数据：
     * | 张三 | 一年一班 |
     * | 李四 | 一年一班 |
     *
     * @param file Excel 文件 (.xlsx / .xls)
     * @param templateCode 模板编码，默认 "STUDENT_IMPORT"
     * @return 导入结果（成功条数、失败条数、重复学生列表等）
     */
    @PostMapping("/students/import")
    public Result<ImportResultDTO> importStudents(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "templateCode", defaultValue = "STUDENT_IMPORT") String templateCode) {
        if (file.isEmpty()) {
            return Result.fail(400, "请选择 Excel 文件");
        }

        try {
            ImportResultDTO result = studentService.importStudentsFromExcel(file, templateCode);
            log.info("学生数据导入完成，templateCode: {}, 成功: {}, 失败: {}",
                    templateCode, result.getSuccessCount(), result.getFailureCount());
            return Result.success(result);
        } catch (BusinessException e) {
            log.warn("学生导入业务异常: {}", e.getMessage());
            return Result.fail(e.getResultCode(), e.getMessage());
        } catch (Exception e) {
            log.error("学生导入系统异常", e);
            return Result.fail(500, "导入失败: " + e.getMessage());
        }
    }
}
