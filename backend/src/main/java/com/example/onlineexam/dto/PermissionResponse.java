package com.example.onlineexam.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 权限响应 DTO，返回权限的详细信息。
 */
@Data
public class PermissionResponse {
    
    private Long id;
    private String permissionName;
    private String permissionCode;
    private String resourceType;
    private String action;
    private String description;
    private Boolean isActive;
    private LocalDateTime createTime;
}
