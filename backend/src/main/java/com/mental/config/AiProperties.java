package com.mental.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "ai")
public class AiProperties {
    private DeepSeek deepseek = new DeepSeek();
    private MiMo mimo = new MiMo();

    @Data
    public static class DeepSeek {
        private String apiKey;
        private String apiUrl;
        private String model;
    }

    @Data
    public static class MiMo {
        private String apiKey;
        private String apiUrl;
        private String model;
    }
}
