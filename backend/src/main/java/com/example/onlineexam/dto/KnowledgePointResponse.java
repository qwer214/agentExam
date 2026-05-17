package com.example.onlineexam.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 知识点响应 DTO，返回知识点树形结构信息。
 */
@Data
public class KnowledgePointResponse {
    
    private Long id;
    private String name;
    private String description;
    private Long parentId;
    private String parentName;
    private Integer level;
    private Integer sortOrder;
    private Boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // 子知识点
    private List<KnowledgePointResponse> children;
}
