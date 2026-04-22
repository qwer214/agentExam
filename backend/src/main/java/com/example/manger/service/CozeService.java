package com.example.manger.service;

import com.example.manger.config.CozeConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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

    public String chat(String query, Long examId, Long studentId) {
        String url = cozeConfig.getBaseUrl() + "/v3/chat";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        if (cozeConfig.getToken() != null && !cozeConfig.getToken().isEmpty()) {
            headers.set("Authorization", "Bearer " + cozeConfig.getToken());
        }

        Map<String, Object> additionalMessage = new HashMap<>();
        additionalMessage.put("role", "user");
        additionalMessage.put("content", query);
        additionalMessage.put("content_type", "text");

        Map<String, Object> body = new HashMap<>();
        body.put("bot_id", cozeConfig.getBotId());
        body.put("user_id", studentId.toString());
        body.put("stream", false);
        body.put("auto_save_history", true);
        body.put("additional_messages", new Object[]{additionalMessage});

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

        try {
            log.info("发送AI判题请求到: {}, body: {}", url, body);

            ResponseEntity<Map> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    request,
                    Map.class
            );

            log.info("AI响应: {}", response.getBody());

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                Map<String, Object> responseBody = response.getBody();
                Integer code = (Integer) responseBody.get("code");
                if (code != null && code == 0) {
                    Map<String, Object> data = (Map<String, Object>) responseBody.get("data");
                    if (data != null) {
                        List<Map<String, Object>> messages = (List<Map<String, Object>>) data.get("messages");
                        if (messages != null && !messages.isEmpty()) {
                            for (Map<String, Object> message : messages) {
                                if ("assistant".equals(message.get("role"))) {
                                    return message.get("content").toString();
                                }
                            }
                        }
                    }
                } else {
                    String msg = (String) responseBody.get("msg");
                    log.error("Coze API返回错误: code={}, msg={}", code, msg);
                }
            }
            return null;
        } catch (Exception e) {
            log.error("调用Coze API失败", e);
            throw new RuntimeException("调用AI判题服务失败: " + e.getMessage());
        }
    }
}
