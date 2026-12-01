package com.pgconnect.api.config;

import com.mongodb.MongoClientSettings;
import java.util.concurrent.TimeUnit;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.mongodb.autoconfigure.MongoClientSettingsBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Bounds driver timeouts so the readiness probe answers in seconds instead of the driver default of
 * 30 s. Without this a down dependency makes orchestration health checks time out rather than report
 * DOWN, and every request would hang for 30 s.
 */
@Configuration
public class MongoClientConfig {

    @Bean
    MongoClientSettingsBuilderCustomizer mongoTimeoutCustomizer(
            @Value("${app.mongodb.timeout-ms:2000}") long timeoutMs) {
        return (MongoClientSettings.Builder builder) -> builder
                .applyToClusterSettings(b -> b.serverSelectionTimeout(timeoutMs, TimeUnit.MILLISECONDS))
                .applyToSocketSettings(b -> b
                        .connectTimeout((int) timeoutMs, TimeUnit.MILLISECONDS)
                        .readTimeout((int) timeoutMs, TimeUnit.MILLISECONDS));
    }
}
