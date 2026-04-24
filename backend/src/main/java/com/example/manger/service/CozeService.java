package com.example.manger.service;

import com.example.manger.config.CozeConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;

import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class CozeService {

    private final CozeConfig cozeConfig;
    private final RestTemplate restTemplate;

    public String runWorkflow(Long examId, Long studentId, String jwtAuthorization) {
        String url = cozeConfig.getBaseUrl() + "/v1/workflow/run";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        if (cozeConfig.getToken() != null && !cozeConfig.getToken().isEmpty()) {
            headers.set("Authorization", "Bearer " + cozeConfig.getToken());
        }

        String tokenParam = jwtAuthorization;
        if (tokenParam == null || tokenParam.isBlank()) {
            tokenParam = "";
        } else if (!tokenParam.startsWith("Bearer ")) {
            tokenParam = "Bearer " + tokenParam;
        }
        Map<String, Object> parameters = new HashMap<>();
        parameters.put("examId", examId);
        parameters.put("studentId", studentId);
        parameters.put("token", tokenParam);
        Map<String, Object> body = new HashMap<>();
        body.put("workflow_id", cozeConfig.getWorkflowId());
        body.put("space_id", cozeConfig.getSpaceId());
        body.put("parameters", parameters);

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

        try {
            log.info("发送工作流判题请求到: {}, workflowId={}, examId={}, studentId={}",
                    url, cozeConfig.getWorkflowId(), examId, studentId);

            ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    request,
                    new ParameterizedTypeReference<Map<String, Object>>() {}
            );

            log.info("工作流响应: {}", response.getBody());

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                Map<String, Object> responseBody = response.getBody();
                return responseBody.toString();
            }
            return null;
        } catch (Exception e) {
            log.error("调用Coze工作流失败", e);
            throw new RuntimeException("调用AI判题服务失败: " + e.getMessage());
        }
    }
}
