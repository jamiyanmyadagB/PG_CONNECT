package com.pgconnect.api.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** OpenAPI description served at /v3/api-docs and /swagger-ui.html in dev. */
@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI pgconnectOpenApi(@Value("${app.public-base-url:http://localhost:8080}") String publicBaseUrl) {
        return new OpenAPI()
                .info(new Info()
                        .title("PGConnect API")
                        .version("v1")
                        .description("Paying-guest accommodation management API. Base path /api/v1."))
                .servers(List.of(new Server().url(publicBaseUrl).description("Configured public base URL")));
    }
}
