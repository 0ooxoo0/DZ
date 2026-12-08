
package com.starbank.recommendation.controller;

import com.starbank.recommendation.dynamic.repository.DynamicRuleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Проверка API динамических правил и их участия в выдаче рекомендаций.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class DynamicRuleControllerIntegrationTest {

    private static final String PRODUCT_ID = "ab138afb-f3ba-4a93-b74f-0fcee86d447f";
    private static final String USER_WITH_DEBIT = "cd515076-5d8a-44be-930e-8d4fcb79f42d";

    private static final String RULE_BODY = """
            {
              "product_name": "Простой кредит",
              "product_id": "ab138afb-f3ba-4a93-b74f-0fcee86d447f",
              "product_text": "Текст рекомендации",
              "rule": [
                {
                  "query": "USER_OF",
                  "arguments": ["CREDIT"],
                  "negate": true
                },
                {
                  "query": "TRANSACTION_SUM_COMPARE_DEPOSIT_WITHDRAW",
                  "arguments": ["DEBIT", ">"],
                  "negate": false
                },
                {
                  "query": "TRANSACTION_SUM_COMPARE",
                  "arguments": ["DEBIT", "DEPOSIT", ">", "100000"],
                  "negate": false
                }
              ]
            }
            """;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private DynamicRuleRepository dynamicRuleRepository;

    @BeforeEach
    void clearRules() {
        dynamicRuleRepository.deleteAll();
    }

    @Test
    void createsRuleAndReturnsItWithGeneratedId() {
        ResponseEntity<String> response = postRule(RULE_BODY);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody())
                .contains("\"product_name\":\"Простой кредит\"")
                .contains("\"product_id\":\"" + PRODUCT_ID + "\"")
                .contains("\"query\":\"TRANSACTION_SUM_COMPARE_DEPOSIT_WITHDRAW\"");
        assertThat(response.getBody()).containsPattern("\"id\":\"[0-9a-f-]{36}\"");
    }

    @Test
    void listsAllRulesInDataField() {
        postRule(RULE_BODY);

        ResponseEntity<String> response = restTemplate.getForEntity("/rule", String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody())
                .contains("\"data\"")
                .contains("\"product_name\":\"Простой кредит\"");
    }

    @Test
    void deletesRuleAndReturnsNoContent() {
        ResponseEntity<String> created = postRule(RULE_BODY);
        String ruleId = extractId(created.getBody());

        ResponseEntity<Void> deleted = restTemplate.exchange(
                "/rule/{id}", HttpMethod.DELETE, null, Void.class, ruleId);

        assertThat(deleted.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        assertThat(dynamicRuleRepository.count()).isZero();
    }

    @Test
    void deletesRuleByProductId() {
        postRule(RULE_BODY);

        ResponseEntity<Void> deleted = restTemplate.exchange(
                "/rule/{productId}", HttpMethod.DELETE, null, Void.class, PRODUCT_ID);

        assertThat(deleted.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        assertThat(dynamicRuleRepository.count()).isZero();
    }

    @Test
    void recommendsProductWhenDynamicRuleMatches() {
        String body = """
                {
                  "product_name": "Новый продукт",
                  "product_id": "5f6c8b1e-1111-4a2b-9c3d-7e8f9a0b1c2d",
                  "product_text": "Описание нового продукта",
                  "rule": [
                    {
                      "query": "USER_OF",
                      "arguments": ["DEBIT"],
                      "negate": false
                    }
                  ]
                }
                """;
        postRule(body);

        ResponseEntity<String> response = restTemplate.getForEntity(
                "/recommendation/{user_id}", String.class, USER_WITH_DEBIT);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).contains("Новый продукт");
    }

    @Test
    void rejectsRuleWithUnknownQuery() {
        String body = """
                {
                  "product_name": "Ошибка",
                  "product_id": "5f6c8b1e-1111-4a2b-9c3d-7e8f9a0b1c2d",
                  "product_text": "Описание",
                  "rule": [
                    {
                      "query": "UNKNOWN",
                      "arguments": [],
                      "negate": false
                    }
                  ]
                }
                """;

        ResponseEntity<String> response = postRule(body);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    private ResponseEntity<String> postRule(String body) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        return restTemplate.postForEntity("/rule", new HttpEntity<>(body, headers), String.class);
    }

    private String extractId(String json) {
        int start = json.indexOf("\"id\":\"") + 6;
        int end = json.indexOf('"', start);
        return UUID.fromString(json.substring(start, end)).toString();
    }
}
