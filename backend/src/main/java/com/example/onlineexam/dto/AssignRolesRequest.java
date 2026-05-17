package com.example.onlineexam.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.Set;

/**
 * 分配角色请求 DTO，指定用户需要绑定的角色集合。
 */
@Data
public class AssignRolesRequest {
    
    @NotEmpty(message = "角色ID列表不能为空")
    private Set<Long> roleIds;
}
