package com.pers.aiday01.controller;

import com.pers.aiday01.common.result.Result;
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
public class UploadController {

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
}
