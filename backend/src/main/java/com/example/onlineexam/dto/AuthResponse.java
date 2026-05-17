package com.example.onlineexam.dto;

import lombok.Data;

/**
 * 认证响应 DTO，返回登录成功后的令牌与用户信息。
 */
@Data
public class AuthResponse {
    private String token;
    /** 是否勾选了「记住我」（前端据此持久化 remember_token） */
    private Boolean rememberMe;
    private UserInfo userInfo;
    
    @Data
    public static class UserInfo {
        private Long id;
        private String name;
        private String username;
        private String email;
        private String createTime;
        private String lastLoginTime;
        private String role; // 用户角色
        private String roleName; // 角色名称
    }
}
