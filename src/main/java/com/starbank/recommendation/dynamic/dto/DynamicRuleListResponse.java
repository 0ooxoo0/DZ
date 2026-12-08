
package com.starbank.recommendation.dynamic.dto;

import java.util.List;

/**
 * Ответ GET /rule: все правила лежат в поле data.
 */
public record DynamicRuleListResponse(List<DynamicRuleResponse> data) {
}
