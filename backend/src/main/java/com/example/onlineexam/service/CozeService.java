package com.example.onlineexam.service;

import com.example.onlineexam.config.CozeConfig;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 统一调用本地 Coze：POST {baseUrl}/v1/workflow/run
 * 仅 workflow_id、parameters 随业务变化（AI 判题 / 人脸认证等）
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class CozeService {

    private final CozeConfig cozeConfig;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    /**
     * 通用工作流执行（与 AI 判题、人脸验证 HTTP 形态一致）
     *
     * @param workflowId 工作流 ID
     * @param parameters  写入 body.parameters，由具体工作流约定字段
     * @return Coze 响应 body 的字符串形式（便于日志与兼容旧逻辑）
     */
    public String runWorkflowRun(String workflowId, Map<String, Object> parameters) {
        String url = cozeConfig.getBaseUrl() + "/v1/workflow/run";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        if (cozeConfig.getToken() != null && !cozeConfig.getToken().isEmpty()) {
            headers.set("Authorization", "Bearer " + cozeConfig.getToken());
        }

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("workflow_id", workflowId);
        body.put("space_id", cozeConfig.getSpaceId());
        body.put("parameters", parameters != null ? parameters : Collections.emptyMap());

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

        try {
            log.info("发送 Coze 工作流请求: url={}, workflowId={}, spaceId={}, parameterKeys={}",
                    url, workflowId, cozeConfig.getSpaceId(),
                    parameters != null ? parameters.keySet() : Collections.emptySet());

            ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    request,
                    new ParameterizedTypeReference<Map<String, Object>>() {}
            );

            log.info("Coze 工作流响应: status={}, body={}", response.getStatusCode(), response.getBody());

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                try {
                    return objectMapper.writeValueAsString(response.getBody());
                } catch (JsonProcessingException e) {
                    log.warn("Coze 工作流响应 Map 序列化为 JSON 失败，回退 toString()", e);
                    return response.getBody().toString();
                }
            }
            return null;
        } catch (Exception e) {
            log.error("调用 Coze 工作流失败 workflowId={}", workflowId, e);
            throw new RuntimeException("调用 Coze 工作流失败: " + e.getMessage());
        }
    }

    /**
     * AI 判题（work2）：与历史行为一致，在 parameters 中携带考试上下文与题目列表
     */
    public String runGradingWorkflow(Long examId,
                                     Long studentId,
                                     String jwtAuthorization,
                                     List<Map<String, Object>> fillBlankQuestions,
                                     List<Map<String, Object>> subjectiveQuestions) {
        String tokenParam = normalizeBearerToken(jwtAuthorization);

        Map<String, Object> parameters = new LinkedHashMap<>();
        parameters.put("examId", examId);
        parameters.put("studentId", studentId);
        parameters.put("token", tokenParam);
        parameters.put("fillBlankQuestions", fillBlankQuestions != null ? fillBlankQuestions : List.of());
        parameters.put("subjectiveQuestions", subjectiveQuestions != null ? subjectiveQuestions : List.of());

        return runWorkflowRun(cozeConfig.getWorkflowId(), parameters);
    }

    private static String normalizeBearerToken(String jwtAuthorization) {
        if (jwtAuthorization == null || jwtAuthorization.isBlank()) {
            return "";
        }
        if (!jwtAuthorization.startsWith("Bearer ")) {
            return "Bearer " + jwtAuthorization;
        }
        return jwtAuthorization;
    }
}
