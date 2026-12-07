package com.pgconnect.api;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

/**
 * The process must start and answer liveness even when the database is unreachable, while readiness
 * reports failure so traffic is withdrawn (AGENTS.md section 5).
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestPropertySource(
        properties = {
            "spring.datasource.url=jdbc:postgresql://127.0.0.1:65534/pgconnect",
            "spring.jpa.hibernate.ddl-auto=none"
        })
class LivenessWithoutDbTest {

    @Value("${local.server.port}")
    private int port;

    @Test
    void livenessIsUpWhenDbIsDown() throws Exception {
        var response = HttpProbeTestSupport.get(port, "/actuator/health/liveness");

        assertThat(response.status()).isEqualTo(200);
        assertThat(response.body()).contains("\"status\":\"UP\"");
    }

    @Test
    void readinessIsDownWhenDbIsDown() throws Exception {
        var response = HttpProbeTestSupport.get(port, "/actuator/health/readiness");

        assertThat(response.status()).isEqualTo(503);
        assertThat(response.body()).contains("\"status\":\"DOWN\"");
    }
}