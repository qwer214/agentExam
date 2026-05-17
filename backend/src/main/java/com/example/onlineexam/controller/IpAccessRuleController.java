package com.example.onlineexam.controller;

import com.example.onlineexam.common.ApiResponse;
import com.example.onlineexam.entity.IpAccessRule;
import com.example.onlineexam.service.IpAccessRuleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 超级管理员：考试 IP 白名单/黑名单
 */
@RestController
@RequestMapping("/api/admin/ip-access-rules")
@CrossOrigin
@Tag(name = "IP访问控制", description = "考试相关 IP 白名单/黑名单管理")
public class IpAccessRuleController {

    @Autowired
    private IpAccessRuleService ipAccessRuleService;

    @GetMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @Operation(summary = "规则列表")
    public ApiResponse<List<IpAccessRule>> list() {
        return ApiResponse.success("ok", ipAccessRuleService.listAll());
    }

    @PostMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @Operation(summary = "新增规则")
    public ApiResponse<IpAccessRule> create(@RequestBody IpAccessRule body) {
        if (body.getCidrOrIp() == null || body.getCidrOrIp().isBlank()) {
            return ApiResponse.error("请填写 IP 或网段");
        }
        if (body.getRuleType() == null) {
            return ApiResponse.error("请选择规则类型");
        }
        body.setCidrOrIp(body.getCidrOrIp().trim());
        if (body.getEnabled() == null) {
            body.setEnabled(true);
        }
        if (body.getSortOrder() == null) {
            body.setSortOrder(0);
        }
        return ApiResponse.success("创建成功", ipAccessRuleService.create(body));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @Operation(summary = "更新规则")
    public ApiResponse<IpAccessRule> update(@PathVariable Long id, @RequestBody IpAccessRule body) {
        return ApiResponse.success("更新成功", ipAccessRuleService.update(id, body));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @Operation(summary = "删除规则")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        ipAccessRuleService.delete(id);
        return ApiResponse.success("删除成功", null);
    }
}
