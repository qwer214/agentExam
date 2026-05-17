package com.example.onlineexam.controller;

import com.example.onlineexam.common.ApiResponse;
import com.example.onlineexam.util.R2StorageUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * R2 存储控制器
 * 提供图片上传、删除等功能
 */
@Slf4j
@RestController
@RequestMapping("/api/storage")
@RequiredArgsConstructor
@Tag(name = "文件存储", description = "R2 存储相关接口（图片上传、删除等）")
public class R2StorageController {

    private final R2StorageUtil r2StorageUtil;

    /**
     * 上传图片到 R2 存储桶
     *
     * @param file 图片文件
     * @return 图片的公共访问 URL
     */
    @PostMapping("/upload")
    @Operation(summary = "上传图片", description = "上传图片到 R2 存储桶，返回图片的公共访问 URL")
    public ApiResponse<Map<String, String>> uploadImage(
            @Parameter(description = "图片文件", required = true)
            @RequestParam("file") MultipartFile file) {
        
        if (!r2StorageUtil.isEnabled()) {
            return ApiResponse.error(500, "R2 存储未启用，请联系管理员配置");
        }

        try {
            String imageUrl = r2StorageUtil.uploadImage(file, "questions");
            
            Map<String, String> result = new HashMap<>();
            result.put("url", imageUrl);
            result.put("filename", file.getOriginalFilename());
            
            return ApiResponse.success("图片上传成功", result);
            
        } catch (IllegalArgumentException e) {
            log.warn("上传图片参数错误: {}", e.getMessage());
            return ApiResponse.error(400, e.getMessage());
        } catch (IOException e) {
            log.error("上传图片失败", e);
            return ApiResponse.error(500, "上传图片失败: " + e.getMessage());
        } catch (Exception e) {
            log.error("上传图片时发生未知错误", e);
            return ApiResponse.error(500, "上传图片失败，请稍后重试");
        }
    }

    /**
     * 上传图片到 R2 存储桶（指定目录）
     *
     * @param file      图片文件
     * @param directory 目标目录（如 "questions"、"avatars"、"exams"）
     * @return 图片的公共访问 URL
     */
    @PostMapping("/upload/{directory}")
    @Operation(summary = "上传图片到指定目录", description = "上传图片到 R2 存储桶的指定目录，返回图片的公共访问 URL")
    public ApiResponse<Map<String, String>> uploadImageToDirectory(
            @Parameter(description = "图片文件", required = true)
            @RequestParam("file") MultipartFile file,
            @Parameter(description = "目标目录", required = true)
            @PathVariable String directory) {
        
        if (!r2StorageUtil.isEnabled()) {
            return ApiResponse.error(500, "R2 存储未启用，请联系管理员配置");
        }

        // 验证目录名称
        if (!isValidDirectory(directory)) {
            return ApiResponse.error(400, "无效的目录名称");
        }

        try {
            String imageUrl = r2StorageUtil.uploadImage(file, directory);
            
            Map<String, String> result = new HashMap<>();
            result.put("url", imageUrl);
            result.put("filename", file.getOriginalFilename());
            result.put("directory", directory);
            
            return ApiResponse.success("图片上传成功", result);
            
        } catch (IllegalArgumentException e) {
            log.warn("上传图片参数错误: {}", e.getMessage());
            return ApiResponse.error(400, e.getMessage());
        } catch (IOException e) {
            log.error("上传图片到目录 {} 失败", directory, e);
            return ApiResponse.error(500, "上传图片失败: " + e.getMessage());
        } catch (Exception e) {
            log.error("上传图片时发生未知错误", e);
            return ApiResponse.error(500, "上传图片失败，请稍后重试");
        }
    }

    /**
     * 删除 R2 存储桶中的图片
     *
     * @param imageUrl 图片的公共访问 URL
     * @return 是否删除成功
     */
    @DeleteMapping("/delete")
    @Operation(summary = "删除图片", description = "根据图片 URL 删除 R2 存储桶中的图片")
    public ApiResponse<Void> deleteImage(
            @Parameter(description = "图片 URL", required = true)
            @RequestParam("url") String imageUrl) {
        
        if (!r2StorageUtil.isEnabled()) {
            return ApiResponse.error(500, "R2 存储未启用，请联系管理员配置");
        }

        try {
            boolean success = r2StorageUtil.deleteImage(imageUrl);
            if (success) {
                return ApiResponse.success("图片删除成功", null);
            } else {
                return ApiResponse.error(500, "图片删除失败，可能图片不存在或已被删除");
            }
        } catch (Exception e) {
            log.error("删除图片失败: {}", imageUrl, e);
            return ApiResponse.error(500, "删除图片失败: " + e.getMessage());
        }
    }

    /**
     * 检查 R2 存储是否已启用
     *
     * @return 配置状态
     */
    @GetMapping("/status")
    @Operation(summary = "获取存储状态", description = "检查 R2 存储是否已启用")
    public ApiResponse<Map<String, Object>> getStatus() {
        Map<String, Object> status = new HashMap<>();
        status.put("enabled", r2StorageUtil.isEnabled());
        
        if (r2StorageUtil.isEnabled()) {
            status.put("config", r2StorageUtil.getConfig());
        }
        
        return ApiResponse.success("获取存储状态成功", status);
    }

    /**
     * 验证目录名称是否合法
     *
     * @param directory 目录名称
     * @return 是否合法
     */
    private boolean isValidDirectory(String directory) {
        if (directory == null || directory.isEmpty()) {
            return false;
        }
        // 只允许字母、数字、连字符、下划线
        return directory.matches("^[a-zA-Z0-9_-]+$");
    }
}
