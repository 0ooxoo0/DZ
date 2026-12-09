
package com.starbank.recommendation.dynamic;

import com.starbank.recommendation.dynamic.repository.DynamicRuleRepository;
import com.starbank.recommendation.dynamic.repository.RuleStatisticRepository;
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
 * Проверка статистики срабатываний динамических правил.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class RuleStatisticsIntegrationTest {

    private static final String USER_WITH_DEBIT = "cd515076-5d8a-44be-930e-8d4fcb79f42d";

    private static final String RULE_BODY = """
            {
              "product_name": "Продукт со статистикой",
              "product_id": "7f6c8b1e-2222-4a2b-9c3d-7e8f9a0b1c2d",
              "product_text": "Описание",
              "rule": [
                {
                  "query": "USER_OF",
                  "arguments": ["DEBIT"],
                  "negate": false
                }
              ]
            }
            """;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private DynamicRuleRepository dynamicRuleRepository;

    @Autowired
    private RuleStatisticRepository statisticRepository;

    @BeforeEach
    void cleanUp() {
        statisticRepository.deleteAll();
        dynamicRuleRepository.deleteAll();
    }

    @Test
    void newRuleAppearsInStatisticsWithZeroCount() {
        String ruleId = createRule();

        ResponseEntity<String> response = restTemplate.getForEntity("/rule/stats", String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody())
                .contains("\"stats\"")
                .contains("\"rule_id\":\"" + ruleId + "\"")
                .contains("\"count\":\"0\"");
    }

    @Test
    void counterGrowsWhenRuleMatches() {
        String ruleId = createRule();

        restTemplate.getForEntity("/recommendation/{user_id}", String.class, USER_WITH_DEBIT);
        ResponseEntity<String> response = restTemplate.getForEntity("/rule/stats", String.class);

        assertThat(response.getBody())
                .contains("\"rule_id\":\"" + ruleId + "\"")
                .contains("\"count\":\"1\"");
    }

    @Test
    void statisticsIsDeletedWithRule() {
        String ruleId = createRule();

        restTemplate.exchange("/rule/{id}", HttpMethod.DELETE, null, Void.class, ruleId);
        ResponseEntity<String> response = restTemplate.getForEntity("/rule/stats", String.class);

        assertThat(response.getBody()).doesNotContain(ruleId);
        assertThat(statisticRepository.count()).isZero();
    }

    private String createRule() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        ResponseEntity<String> created = restTemplate.postForEntity(
                "/rule", new HttpEntity<>(RULE_BODY, headers), String.class);
        String body = created.getBody();
        int start = body.indexOf("\"id\":\"") + 6;
        int end = body.indexOf('"', start);
        return UUID.fromString(body.substring(start, end)).toString();
    }
}
