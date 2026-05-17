package com.example.onlineexam.util;

import com.example.onlineexam.config.R2Config;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;

import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.net.URI;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Cloudflare R2 存储工具类
 * 提供图片上传、删除、获取等功能
 */
@Slf4j
@Component
public class R2StorageUtil {

    @Autowired
    private R2Config r2Config;

    private S3Client s3Client;

    // 允许的图片格式
    private static final Set<String> ALLOWED_IMAGE_TYPES = new HashSet<>(Arrays.asList(
            "image/jpeg", "image/png", "image/gif", "image/webp"
    ));

    // 允许的图片扩展名
    private static final Set<String> ALLOWED_EXTENSIONS = new HashSet<>(Arrays.asList(
            "jpg", "jpeg", "png", "gif", "webp"
    ));

    /**
     * 初始化 S3 客户端
     */
    @PostConstruct
    public void init() {
        if (!r2Config.getEnabled()) {
            log.info("R2 storage is disabled");
            return;
        }

        try {
            AwsBasicCredentials credentials = AwsBasicCredentials.create(
                    r2Config.getAccessKey(),
                    r2Config.getSecretKey()
            );

            this.s3Client = S3Client.builder()
                    .endpointOverride(URI.create(r2Config.getEndpoint()))
                    .credentialsProvider(StaticCredentialsProvider.create(credentials))
                    .region(Region.of("auto")) // R2 使用 "auto" 区域
                    .build();

            log.info("R2 storage client initialized successfully");
        } catch (Exception e) {
            log.error("Failed to initialize R2 storage client", e);
        }
    }

    /**
     * 上传图片到 R2 存储桶
     *
     * @param file 图片文件
     * @return 图片的公共访问 URL
     * @throws IOException 上传失败时抛出
     */
    public String uploadImage(MultipartFile file) throws IOException {
        if (!r2Config.getEnabled()) {
            throw new IllegalStateException("R2 storage is not enabled");
        }

        // 验证文件
        validateFile(file);

        // 生成唯一文件名
        String originalFilename = file.getOriginalFilename();
        String extension = getFileExtension(originalFilename);
        String objectKey = "questions/" + UUID.randomUUID().toString() + "." + extension;

        try {
            // 上传文件到 R2
            PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                    .bucket(r2Config.getBucketName())
                    .key(objectKey)
                    .contentType(file.getContentType())
                    .contentLength(file.getSize())
                    .build();

            s3Client.putObject(putObjectRequest, RequestBody.fromInputStream(
                    file.getInputStream(), file.getSize()));

            // 返回公共访问 URL（使用 readUrl 如果配置了的话）
            String baseUrl = r2Config.getReadUrl() != null && !r2Config.getReadUrl().isEmpty()
                    ? r2Config.getReadUrl()
                    : r2Config.getPublicUrl();
            String publicUrl = baseUrl.endsWith("/")
                    ? baseUrl + objectKey
                    : baseUrl + "/" + objectKey;

            log.info("Image uploaded successfully: {}", publicUrl);
            return publicUrl;

        } catch (Exception e) {
            log.error("Failed to upload image to R2", e);
            throw new IOException("上传图片到 R2 失败", e);
        }
    }

    /**
     * 上传图片到 R2 存储桶（指定目录）
     *
     * @param file      图片文件
     * @param directory 目标目录（如 "questions"、"avatars"）
     * @return 图片的公共访问 URL
     * @throws IOException 上传失败时抛出
     */
    public String uploadImage(MultipartFile file, String directory) throws IOException {
        if (!r2Config.getEnabled()) {
            throw new IllegalStateException("R2 storage is not enabled");
        }

        // 验证文件
        validateFile(file);

        // 生成唯一文件名
        String originalFilename = file.getOriginalFilename();
        String extension = getFileExtension(originalFilename);
        String objectKey = directory + "/" + UUID.randomUUID().toString() + "." + extension;

        try {
            // 上传文件到 R2
            PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                    .bucket(r2Config.getBucketName())
                    .key(objectKey)
                    .contentType(file.getContentType())
                    .contentLength(file.getSize())
                    .build();

            s3Client.putObject(putObjectRequest, RequestBody.fromInputStream(
                    file.getInputStream(), file.getSize()));

            // 返回公共访问 URL（使用 readUrl 如果配置了的话）
            String baseUrl = r2Config.getReadUrl() != null && !r2Config.getReadUrl().isEmpty()
                    ? r2Config.getReadUrl()
                    : r2Config.getPublicUrl();
            String publicUrl = baseUrl.endsWith("/")
                    ? baseUrl + objectKey
                    : baseUrl + "/" + objectKey;

            log.info("Image uploaded successfully to directory {}: {}", directory, publicUrl);
            return publicUrl;

        } catch (Exception e) {
            log.error("Failed to upload image to R2 directory: {}", directory, e);
            throw new IOException("上传图片到 R2 失败", e);
        }
    }

    /**
     * 上传 JPEG 二进制到 R2（人脸截图等场景），返回公网可访问 URL，供 Coze work1 等消费。
     *
     * @param jpegBytes JPEG 图片字节
     * @param directory 目录名，仅允许字母数字与 -、_（如 {@code face-verify}）
     */
    public String uploadJpegBytes(byte[] jpegBytes, String directory) throws IOException {
        if (!r2Config.getEnabled()) {
            throw new IllegalStateException("R2 storage is not enabled");
        }
        if (s3Client == null) {
            throw new IllegalStateException("R2 S3 客户端未初始化");
        }
        if (jpegBytes == null || jpegBytes.length == 0) {
            throw new IllegalArgumentException("图片数据不能为空");
        }
        long maxBytes = (long) r2Config.getMaxFileSize() * 1024 * 1024;
        if (jpegBytes.length > maxBytes) {
            throw new IllegalArgumentException("图片大小超过限制，最大允许 " + r2Config.getMaxFileSize() + " MB");
        }
        String safeDir = sanitizeDirectoryName(directory);

        String objectKey = safeDir + "/" + UUID.randomUUID() + ".jpg";
        try {
            PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                    .bucket(r2Config.getBucketName())
                    .key(objectKey)
                    .contentType("image/jpeg")
                    .contentLength((long) jpegBytes.length)
                    .build();

            s3Client.putObject(putObjectRequest, RequestBody.fromBytes(jpegBytes));

            String baseUrl = r2Config.getReadUrl() != null && !r2Config.getReadUrl().isEmpty()
                    ? r2Config.getReadUrl()
                    : r2Config.getPublicUrl();
            String publicUrl = baseUrl.endsWith("/")
                    ? baseUrl + objectKey
                    : baseUrl + "/" + objectKey;

            log.info("JPEG bytes uploaded to R2 directory {}: {}", safeDir, publicUrl);
            return publicUrl;
        } catch (Exception e) {
            log.error("Failed to upload JPEG bytes to R2", e);
            throw new IOException("上传图片到 R2 失败", e);
        }
    }

    private static String sanitizeDirectoryName(String directory) {
        if (directory == null || directory.isBlank()) {
            return "face-verify";
        }
        String d = directory.replaceAll("[^a-zA-Z0-9_-]", "");
        return d.isEmpty() ? "face-verify" : d;
    }

    /**
     * 从 URL 中删除图片
     *
     * @param imageUrl 图片的公共访问 URL
     * @return 是否删除成功
     */
    public boolean deleteImage(String imageUrl) {
        if (!r2Config.getEnabled()) {
            log.warn("R2 storage is not enabled");
            return false;
        }

        if (imageUrl == null || imageUrl.isEmpty()) {
            return false;
        }

        try {
            // 从 URL 中提取 object key
            String objectKey = extractObjectKeyFromUrl(imageUrl);
            if (objectKey == null) {
                log.warn("Cannot extract object key from URL: {}", imageUrl);
                return false;
            }

            DeleteObjectRequest deleteObjectRequest = DeleteObjectRequest.builder()
                    .bucket(r2Config.getBucketName())
                    .key(objectKey)
                    .build();

            s3Client.deleteObject(deleteObjectRequest);
            log.info("Image deleted successfully: {}", objectKey);
            return true;

        } catch (Exception e) {
            log.error("Failed to delete image from R2: {}", imageUrl, e);
            return false;
        }
    }

    /**
     * 检查文件是否存在
     *
     * @param objectKey 文件在 R2 中的 key
     * @return 是否存在
     */
    public boolean exists(String objectKey) {
        if (!r2Config.getEnabled()) {
            return false;
        }

        try {
            HeadObjectRequest headObjectRequest = HeadObjectRequest.builder()
                    .bucket(r2Config.getBucketName())
                    .key(objectKey)
                    .build();

            s3Client.headObject(headObjectRequest);
            return true;
        } catch (NoSuchKeyException e) {
            return false;
        } catch (Exception e) {
            log.error("Failed to check if object exists: {}", objectKey, e);
            return false;
        }
    }

    /**
     * 验证上传的文件
     *
     * @param file 文件
     * @throws IllegalArgumentException 验证失败时抛出
     */
    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("文件不能为空");
        }

        // 检查文件大小
        long maxSize = r2Config.getMaxFileSize() * 1024 * 1024; // 转换为字节
        if (file.getSize() > maxSize) {
            throw new IllegalArgumentException("文件大小超过限制，最大允许 " + r2Config.getMaxFileSize() + " MB");
        }

        // 检查文件类型
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_IMAGE_TYPES.contains(contentType.toLowerCase())) {
            throw new IllegalArgumentException("不支持的文件类型，只允许上传图片（JPEG、PNG、GIF、WebP）");
        }

        // 检查文件扩展名
        String filename = file.getOriginalFilename();
        if (filename != null) {
            String extension = getFileExtension(filename).toLowerCase();
            if (!ALLOWED_EXTENSIONS.contains(extension)) {
                throw new IllegalArgumentException("不支持的文件格式，只允许上传 .jpg、.jpeg、.png、.gif、.webp 格式的图片");
            }
        }
    }

    /**
     * 获取文件扩展名
     *
     * @param filename 文件名
     * @return 扩展名（不含点）
     */
    private String getFileExtension(String filename) {
        if (filename == null || filename.lastIndexOf(".") == -1) {
            return "jpg";
        }
        return filename.substring(filename.lastIndexOf(".") + 1);
    }

    /**
     * 从公共 URL 中提取 object key
     *
     * @param url 公共访问 URL
     * @return object key
     */
    private String extractObjectKeyFromUrl(String url) {
        if (url == null || url.isEmpty()) {
            return null;
        }

        String publicUrl = r2Config.getPublicUrl();
        
        // 处理带斜杠和不带斜杠的情况
        String baseUrl = publicUrl.endsWith("/") ? publicUrl.substring(0, publicUrl.length() - 1) : publicUrl;
        
        if (url.startsWith(baseUrl)) {
            String key = url.substring(baseUrl.length());
            // 去掉开头的斜杠
            if (key.startsWith("/")) {
                key = key.substring(1);
            }
            return key;
        }

        // 如果 URL 不匹配，尝试其他方式提取
        // 例如从 https://xxx.r2.dev/bucket-name/key 中提取 key
        if (url.contains(".r2.dev/")) {
            int index = url.indexOf(".r2.dev/");
            String afterDomain = url.substring(index + 8); // 跳过 ".r2.dev/"
            // 如果包含 bucket 名称，跳过它
            if (afterDomain.startsWith(r2Config.getBucketName() + "/")) {
                return afterDomain.substring(r2Config.getBucketName().length() + 1);
            }
            return afterDomain;
        }

        return null;
    }

    /**
     * 获取 R2 配置信息（用于调试）
     *
     * @return 配置信息
     */
    public R2Config getConfig() {
        return r2Config;
    }

    /**
     * 检查 R2 是否已启用
     *
     * @return 是否启用
     */
    public boolean isEnabled() {
        return r2Config.getEnabled();
    }
}
