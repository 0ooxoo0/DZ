
package com.starbank.recommendation.dynamic.dto;

import java.util.List;

/**
 * Запрос динамического правила в JSON-формате из технического задания.
 */
public record DynamicRuleQueryDto(
        String query,
        List<String> arguments,
        Boolean negate) {
}
