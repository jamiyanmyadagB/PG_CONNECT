package com.pgconnect.api.ai;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AiConfig {

    @Bean
    public AiClient aiClient(
            @Value("${app.ai.gemini-api-key:${GEMINI_API_KEY:}}") String geminiKey,
            @Value("${app.ai.openrouter-api-key:${OPENROUTER_API_KEY:}}") String openrouterKey,
            @Value("${app.ai.provider:auto}") String provider,
            @Value("${app.ai.model:}") String model,
            @Value("${app.ai.connect-timeout-seconds:5}") int connectTimeout,
            @Value("${app.ai.read-timeout-seconds:8}") int readTimeout) {
        // LlmAiClient internally falls back to RuleBasedAiClient on missing key / failure.
        return new LlmAiClient(geminiKey, openrouterKey, provider, model, connectTimeout, readTimeout, new RuleBasedAiClient());
    }
}
