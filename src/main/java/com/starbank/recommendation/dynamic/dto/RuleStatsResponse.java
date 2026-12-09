
package com.starbank.recommendation.dynamic.dto;

import java.util.List;

/**
 * Ответ GET /rule/stats: статистика по всем динамическим правилам.
 */
public record RuleStatsResponse(List<RuleStatisticDto> stats) {
}
