package com.youmiao.controller.admin;


import com.youmiao.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

/**
 * 通用接口
 * 图片上传保存到本地 uploads 目录，
 * 通过 /uploads/** 静态资源映射对外访问。
 */
@RestController
@RequestMapping("/admin/common")
@Slf4j
@Tag(name = "通用接口")
public class CommonController {

    @Value("${youmiao.upload.dir:./uploads}")
    private String uploadDir;

    /**
     * 图片上传
     */
    @PostMapping("/upload")
    @Operation(summary = "图片上传")
    public Result<String> upload(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return Result.error("上传文件不能为空");
        }
        String originalFilename = file.getOriginalFilename();
        String extension = ".png";
        if (originalFilename != null && originalFilename.lastIndexOf(".") >= 0) {
            extension = originalFilename.substring(originalFilename.lastIndexOf(".")).toLowerCase();
        }
        if (!extension.matches("\\.(png|jpg|jpeg|gif|webp)$")) {
            return Result.error("仅支持 png / jpg / jpeg / gif / webp 图片");
        }
        try {
            Path dir = Paths.get(uploadDir).toAbsolutePath().normalize();
            Files.createDirectories(dir);
            String newFilename = UUID.randomUUID() + extension;
            file.transferTo(dir.resolve(newFilename).toFile());
            log.info("图片上传成功：{}", newFilename);
            return Result.success("/uploads/" + newFilename);
        } catch (IOException e) {
            log.error("图片上传失败: {}", e.getMessage());
            return Result.error("图片上传失败");
        }
    }
}
