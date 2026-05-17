package com.example.onlineexam.config;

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
// AI 判题（work2）工作流 ID
    private String workflowId = "7627769179222835200";

    /** 考前人脸认证 work1 工作流 ID（与 work2 判题共用 POST /v1/workflow/run，仅 workflow_id 与 parameters 不同） */
    private String faceVerifyWorkflowId = "7626315075346759680";

    private String spaceId = "7625994960126345216";

    private Integer timeout = 120;

    private String token;
}
