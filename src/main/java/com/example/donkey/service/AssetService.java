package com.example.donkey.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Service
@RequiredArgsConstructor
public class AssetService {

    /**
     * 本地保存目录，例如：D:/donkey_uploads
     * 在 application.yml 中配置： donkey.upload-root: D:/donkey_uploads
     */
    @Value("${donkey.upload-root}")
    private String uploadRoot;

    /**
     * 前端访问图片的基础 URL，例如：http://localhost:8081/assets
     * 在 application.yml 中配置： donkey.public-base-url: http://localhost:8081/assets
     */
    @Value("${donkey.public-base-url}")
    private String publicBaseUrl;

    /**
     * 同步上传：把图片保存到本地并返回可访问 URL
     */
    public String upload(MultipartFile file) throws IOException {
        // 原始文件名干一下清洗，避免奇怪字符
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null) {
            originalFilename = "unknown";
        }
        String cleanName = StringUtils.cleanPath(originalFilename);

        // 生成一个不重复的文件名：时间戳 + 原名
        String filename = System.currentTimeMillis() + "-" + cleanName;

        // 确保目录存在
        Path dir = Paths.get(uploadRoot);
        Files.createDirectories(dir);

        // 目标路径
        Path dest = dir.resolve(filename);

        // 把上传内容写到本地文件
        file.transferTo(dest.toFile());

        // 拼一个前端可以直接 <img src="..."> 的 URL
        return publicBaseUrl + "/" + filename;
    }
}
