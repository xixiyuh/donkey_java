package com.example.donkey.Controller;

import com.example.donkey.service.AssetService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/assets")
@RequiredArgsConstructor
public class AssetController {

    private final AssetService assetService;

    /**
     * 同步文件上传接口：
     * 前端用 formData.append("file", file) 调用
     */
    @PostMapping("/upload")
    public ResponseEntity<String> upload(@RequestParam("file") MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return ResponseEntity.badRequest().body("文件为空");
        }

        try {
            String url = assetService.upload(file);
            // 直接返回 URL（纯文本），前端拿到后塞到 screenshotUrl 用
            return ResponseEntity.ok(url);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError()
                    .body("上传失败：" + e.getMessage());
        }
    }
}
