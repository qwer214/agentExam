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

    private Integer timeout = 120;

    private String token;
}
