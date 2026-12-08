
package com.starbank.recommendation.service;

import com.starbank.recommendation.dto.RecommendationDto;
import com.starbank.recommendation.dynamic.entity.DynamicRule;
import com.starbank.recommendation.dynamic.evaluation.DynamicRuleEvaluator;
import com.starbank.recommendation.dynamic.repository.DynamicRuleRepository;
import com.starbank.recommendation.rule.RecommendationRuleSet;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Сервис рекомендаций: проверяет фиксированные наборы правил и динамические правила из БД,
 * затем собирает продукты, которые подошли пользователю.
 * <p>
 * Новый продукт с фиксированными правилами добавляется регистрацией ещё одного бина
 * {@link RecommendationRuleSet}, код сервиса не меняется.
 */
@Service
public class RecommendationService {

    private final List<RecommendationRuleSet> ruleSets;
    private final DynamicRuleRepository dynamicRuleRepository;
    private final DynamicRuleEvaluator dynamicRuleEvaluator;

    public RecommendationService(List<RecommendationRuleSet> ruleSets,
                                 DynamicRuleRepository dynamicRuleRepository,
                                 DynamicRuleEvaluator dynamicRuleEvaluator) {
        this.ruleSets = ruleSets;
        this.dynamicRuleRepository = dynamicRuleRepository;
        this.dynamicRuleEvaluator = dynamicRuleEvaluator;
    }

    /**
     * Правила читаются в отдельной транзакции второй базы: основная база только читается,
     * а сущности правил подгружают список запросов.
     */
    @Transactional(readOnly = true)
    public List<RecommendationDto> getRecommendations(UUID userId) {
        Map<UUID, RecommendationDto> recommendations = new LinkedHashMap<>();

        ruleSets.stream()
                .map(ruleSet -> ruleSet.check(userId))
                .flatMap(Optional::stream)
                .forEach(dto -> recommendations.putIfAbsent(dto.id(), dto));

        List<DynamicRule> dynamicRules = new ArrayList<>(dynamicRuleRepository.findAll());
        for (DynamicRule rule : dynamicRules) {
            if (dynamicRuleEvaluator.matches(rule, userId)) {
                recommendations.putIfAbsent(rule.getProductId(), new RecommendationDto(
                        rule.getProductName(),
                        rule.getProductId(),
                        rule.getProductText()));
            }
        }
        return List.copyOf(recommendations.values());
    }
}
