package com.example.manger.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Coze 智能体配置
 */
@Data
@Component
@ConfigurationProperties(prefix = "coze")
public class CozeConfig {

    private String baseUrl = "http://localhost:8888";

    private String botId = "7625995093744287744";
// 这个工作流id仅仅是AI判题的工作流id，其他工作流id需要根据实际情况修改
    private String workflowId = "7627769179222835200";

    private String spaceId = "7625994960126345216";

    private Integer timeout = 120;

    private String token;
}
