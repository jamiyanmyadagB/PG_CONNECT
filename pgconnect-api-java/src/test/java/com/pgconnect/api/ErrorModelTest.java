package com.pgconnect.api;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

/** Every error uses the shared envelope and carries a trace id (AGENTS.md section 5). */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestPropertySource(
        properties = {
            "spring.datasource.url=jdbc:postgresql://127.0.0.1:65534/pgconnect",
            "spring.jpa.hibernate.ddl-auto=none"
        })
class ErrorModelTest {

    @Value("${local.server.port}")
    private int port;

    @Test
    void unknownPathReturnsEnvelopeWithTraceId() throws Exception {
        var response = HttpProbeTestSupport.get(port, "/api/v1/does-not-exist");

        assertThat(response.status()).isEqualTo(404);
        assertThat(response.traceHeader()).isNotEmpty();
        assertThat(response.body()).contains("\"code\":\"NOT_FOUND\"");
        assertThat(response.body()).contains("\"traceId\"");
    }

    @Test
    void openApiDocumentIsServed() throws Exception {
        var response = HttpProbeTestSupport.get(port, "/v3/api-docs");

        assertThat(response.status()).isEqualTo(200);
        assertThat(response.body()).contains("PGConnect API");
    }
}