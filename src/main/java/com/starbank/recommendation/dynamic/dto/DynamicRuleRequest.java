
package com.starbank.recommendation.dynamic.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.UUID;

/**
 * Тело запроса POST /rule.
 */
public record DynamicRuleRequest(
        @JsonProperty("product_name") String productName,
        @JsonProperty("product_id") UUID productId,
        @JsonProperty("product_text") String productText,
        List<DynamicRuleQueryDto> rule) {
}
