
package com.starbank.recommendation.dynamic.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Статистика срабатываний одного динамического правила.
 */
public record RuleStatisticDto(
        @JsonProperty("rule_id") String ruleId,
        String count) {
}
