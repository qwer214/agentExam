package com.example.onlineexam.dto;

import lombok.Data;

import java.util.List;

/**
 * 仪表盘统计响应 DTO，封装用户、角色、权限等概览数据。
 */
@Data
public class DashboardStatsResponse {
    
    private Long totalUsers;
    private Long totalRoles;
    private Long totalPermissions;
    private Long activeUsers;
    private List<UserResponse> recentUsers;
}
