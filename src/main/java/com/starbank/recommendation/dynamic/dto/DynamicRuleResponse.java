
package com.starbank.recommendation.dynamic.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.starbank.recommendation.dynamic.entity.DynamicRule;
import com.starbank.recommendation.dynamic.entity.DynamicRuleQuery;

import java.util.List;
import java.util.UUID;

/**
 * Динамическое правило в ответе API.
 */
public record DynamicRuleResponse(
        UUID id,
        @JsonProperty("product_name") String productName,
        @JsonProperty("product_id") UUID productId,
        @JsonProperty("product_text") String productText,
        List<DynamicRuleQueryDto> rule) {

    /**
     * Преобразует сущность в ответ API.
     *
     * @param rule Правило из базы
     * @return Правило для ответа
     */
    public static DynamicRuleResponse from(DynamicRule rule) {
        List<DynamicRuleQueryDto> queries = rule.getQueries().stream()
                .map(DynamicRuleResponse::toQueryDto)
                .toList();
        return new DynamicRuleResponse(
                rule.getId(),
                rule.getProductName(),
                rule.getProductId(),
                rule.getProductText(),
                queries);
    }

    private static DynamicRuleQueryDto toQueryDto(DynamicRuleQuery query) {
        return new DynamicRuleQueryDto(
                query.getQueryType().name(),
                List.copyOf(query.getArguments()),
                query.isNegate());
    }
}
