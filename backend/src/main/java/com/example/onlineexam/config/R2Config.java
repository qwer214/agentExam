package com.example.onlineexam.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Cloudflare R2 存储配置类
 * 配置项从 application.yml 或环境变量中读取
 * 为避免敏感信息泄露到GitHub，建议使用环境变量设置敏感配置
 */
@Data
@Component
@ConfigurationProperties(prefix = "r2")
public class R2Config {
    
    /**
     * R2 Access Key ID
     * 建议通过环境变量 R2_ACCESS_KEY 设置
     */
    private String accessKey;
    
    /**
     * R2 Secret Access Key
     * 建议通过环境变量 R2_SECRET_KEY 设置
     */
    private String secretKey;
    
    /**
     * R2 服务端点
     * 格式: https://<account-id>.r2.cloudflarestorage.com
     */
    private String endpoint;
    
    /**
     * R2 存储桶名称
     */
    private String bucketName;
    
    /**
     * R2 公共访问URL前缀
     * 若使用自定义域: https://images.your-domain.com
     * 若使用默认URL: https://<account-id>.r2.dev/<bucket-name>
     */
    private String publicUrl;

    /**
     * R2 读取专用URL前缀（用于生成数据库中的访问链接）
     * 如果不配置此项，则使用 publicUrl
     */
    private String readUrl;

    /**
     * 是否启用R2存储
     * 默认为false，需显式开启
     */
    private Boolean enabled = false;
    
    /**
     * 文件上传大小限制（MB）
     */
    private Integer maxFileSize = 10;
    
    /**
     * 允许的文件类型
     */
    private String allowedFileTypes = "image/jpeg,image/png,image/gif,image/webp";
}
