
package com.starbank.recommendation.management;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Проверка служебных методов /management.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ManagementControllerIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void clearCachesReturnsOk() {
        ResponseEntity<Void> response = restTemplate.exchange(
                "/management/clear-caches", HttpMethod.POST, HttpEntity.EMPTY, Void.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    void infoReturnsNameAndVersionFromPom() {
        ResponseEntity<String> response = restTemplate.getForEntity("/management/info", String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody())
                .contains("\"name\"")
                .contains("recommendation-service")
                .contains("\"version\"")
                .contains("0.1.0-SNAPSHOT");
    }
}
