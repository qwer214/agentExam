package com.example.onlineexam.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * 考试相关 IP 访问规则（超级管理员配置）
 * 白名单：存在任意启用规则时，仅允许匹配网段/单 IP 的学生操作考试
 * 黑名单：匹配则拒绝（在白名单通过之后检查）
 */
@Entity
@Table(name = "ip_access_rules")
@Data
public class IpAccessRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * WHITELIST / BLACKLIST
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "rule_type", nullable = false, length = 20)
    private RuleType ruleType;

    /**
     * 单 IPv4 或 CIDR，如 10.0.0.50 或 10.0.0.0/24
     */
    @Column(name = "cidr_or_ip", nullable = false, length = 64)
    private String cidrOrIp;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "enabled")
    private Boolean enabled = true;

    @Column(name = "sort_order")
    private Integer sortOrder = 0;

    @CreationTimestamp
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public enum RuleType {
        WHITELIST,
        BLACKLIST
    }
}
