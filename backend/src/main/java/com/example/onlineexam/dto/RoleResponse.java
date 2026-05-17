package com.example.onlineexam.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.Set;

/**
 * 角色响应 DTO，返回角色信息及关联权限。
 */
@Data
public class RoleResponse {
    
    private Long id;
    private String roleName;
    private String roleCode;
    private String description;
    private Boolean isActive;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private Set<PermissionResponse> permissions;
}
