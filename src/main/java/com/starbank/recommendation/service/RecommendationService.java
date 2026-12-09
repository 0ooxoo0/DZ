
package com.starbank.recommendation.service;

import com.starbank.recommendation.dto.RecommendationDto;
import com.starbank.recommendation.dynamic.entity.DynamicRule;
import com.starbank.recommendation.dynamic.evaluation.DynamicRuleEvaluator;
import com.starbank.recommendation.dynamic.repository.DynamicRuleRepository;
import com.starbank.recommendation.dynamic.service.RuleStatisticService;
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
 * Сервис рекомендаций: проверяет фиксированные наборы правил и динамические правила из базы,
 * затем собирает продукты, которые подошли пользователю.
 * <p>
 * Когда динамическое правило сработало, его счётчик в статистике увеличивается на единицу:
 * срабатывание правила означает, что рекомендация из этого правила выдана пользователю.
 * <p>
 * Новый продукт с фиксированными правилами добавляется регистрацией ещё одного бина
 * {@link RecommendationRuleSet}, код сервиса не меняется.
 */
@Service
public class RecommendationService {

    private final List<RecommendationRuleSet> ruleSets;
    private final DynamicRuleRepository dynamicRuleRepository;
    private final DynamicRuleEvaluator dynamicRuleEvaluator;
    private final RuleStatisticService ruleStatisticService;

    /**
     * Создаёт сервис рекомендаций.
     *
     * @param ruleSets Статические правила
     * @param dynamicRuleRepository Репозиторий динамических правил
     * @param dynamicRuleEvaluator Вычислитель динамических правил
     * @param ruleStatisticService Сервис статистики срабатываний
     */
    public RecommendationService(List<RecommendationRuleSet> ruleSets,
                                 DynamicRuleRepository dynamicRuleRepository,
                                 DynamicRuleEvaluator dynamicRuleEvaluator,
                                 RuleStatisticService ruleStatisticService) {
        this.ruleSets = ruleSets;
        this.dynamicRuleRepository = dynamicRuleRepository;
        this.dynamicRuleEvaluator = dynamicRuleEvaluator;
        this.ruleStatisticService = ruleStatisticService;
    }

    /**
     * Правила читаются во второй базе: основная база только читается, а сущности правил
     * подгружают список запросов.
     */
    @Transactional
    public List<RecommendationDto> getRecommendations(UUID userId) {
        Map<UUID, RecommendationDto> recommendations = new LinkedHashMap<>();

        ruleSets.stream()
                .map(ruleSet -> ruleSet.check(userId))
                .flatMap(Optional::stream)
                .forEach(dto -> recommendations.putIfAbsent(dto.id(), dto));

        List<DynamicRule> dynamicRules = new ArrayList<>(dynamicRuleRepository.findAll());
        List<DynamicRule> matchedRules = new ArrayList<>();
        for (DynamicRule rule : dynamicRules) {
            if (dynamicRuleEvaluator.matches(rule, userId)) {
                matchedRules.add(rule);
                recommendations.putIfAbsent(rule.getProductId(), new RecommendationDto(
                        rule.getProductName(),
                        rule.getProductId(),
                        rule.getProductText()));
            }
        }

        // счётчики обновляем после обхода правил: атомарный SQL-апдейт не должен
        // разрывать загрузку коллекций запросов у оставшихся правил.
        matchedRules.forEach(rule -> ruleStatisticService.increment(rule.getId()));

        return List.copyOf(recommendations.values());
    }
}
