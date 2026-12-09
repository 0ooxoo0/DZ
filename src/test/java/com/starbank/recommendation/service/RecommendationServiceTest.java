
package com.starbank.recommendation.service;

import com.starbank.recommendation.dto.RecommendationDto;
import com.starbank.recommendation.dynamic.entity.DynamicRule;
import com.starbank.recommendation.dynamic.evaluation.DynamicRuleEvaluator;
import com.starbank.recommendation.dynamic.repository.DynamicRuleRepository;
import com.starbank.recommendation.dynamic.service.RuleStatisticService;
import com.starbank.recommendation.rule.RecommendationRuleSet;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class RecommendationServiceTest {

    private static final UUID USER_ID = UUID.fromString("cd515076-5d8a-44be-930e-8d4fcb79f42d");
    private static final UUID PRODUCT_ID = UUID.fromString("ab138afb-f3ba-4a93-b74f-0fcee86d447f");

    private final RecommendationRuleSet firstRuleSet = mock(RecommendationRuleSet.class);
    private final RecommendationRuleSet secondRuleSet = mock(RecommendationRuleSet.class);
    private final DynamicRuleRepository dynamicRuleRepository = mock(DynamicRuleRepository.class);
    private final DynamicRuleEvaluator dynamicRuleEvaluator = mock(DynamicRuleEvaluator.class);
    private final RuleStatisticService ruleStatisticService = mock(RuleStatisticService.class);

    @Test
    void returnsOnlyMatchedRecommendations() {
        RecommendationDto expected = new RecommendationDto("Invest 500", UUID.randomUUID(), "text");

        when(firstRuleSet.check(USER_ID)).thenReturn(Optional.empty());
        when(secondRuleSet.check(USER_ID)).thenReturn(Optional.of(expected));
        when(dynamicRuleRepository.findAll()).thenReturn(List.of());

        List<RecommendationDto> recommendations = service().getRecommendations(USER_ID);

        assertThat(recommendations).containsExactly(expected);
    }

    @Test
    void returnsEmptyListWhenNothingMatched() {
        when(firstRuleSet.check(USER_ID)).thenReturn(Optional.empty());
        when(secondRuleSet.check(USER_ID)).thenReturn(Optional.empty());
        when(dynamicRuleRepository.findAll()).thenReturn(List.of());

        List<RecommendationDto> recommendations = service().getRecommendations(USER_ID);

        assertThat(recommendations).isEmpty();
    }

    @Test
    void addsProductsOfMatchedDynamicRules() {
        DynamicRule matchedRule = dynamicRule(PRODUCT_ID, "Простой кредит");
        DynamicRule skippedRule = dynamicRule(UUID.randomUUID(), "Top Saving");

        when(firstRuleSet.check(USER_ID)).thenReturn(Optional.empty());
        when(secondRuleSet.check(USER_ID)).thenReturn(Optional.empty());
        when(dynamicRuleRepository.findAll()).thenReturn(List.of(matchedRule, skippedRule));
        when(dynamicRuleEvaluator.matches(matchedRule, USER_ID)).thenReturn(true);
        when(dynamicRuleEvaluator.matches(skippedRule, USER_ID)).thenReturn(false);

        List<RecommendationDto> recommendations = service().getRecommendations(USER_ID);

        assertThat(recommendations)
                .extracting(RecommendationDto::name)
                .containsExactly("Простой кредит");
    }

    @Test
    void doesNotReturnSameProductTwice() {
        RecommendationDto fixed = new RecommendationDto("Простой кредит", PRODUCT_ID, "text");
        DynamicRule dynamicRule = dynamicRule(PRODUCT_ID, "Простой кредит");

        when(firstRuleSet.check(USER_ID)).thenReturn(Optional.of(fixed));
        when(secondRuleSet.check(USER_ID)).thenReturn(Optional.empty());
        when(dynamicRuleRepository.findAll()).thenReturn(List.of(dynamicRule));
        when(dynamicRuleEvaluator.matches(dynamicRule, USER_ID)).thenReturn(true);

        List<RecommendationDto> recommendations = service().getRecommendations(USER_ID);

        assertThat(recommendations).containsExactly(fixed);
    }

    private RecommendationService service() {
        return new RecommendationService(
                List.of(firstRuleSet, secondRuleSet), dynamicRuleRepository,
                dynamicRuleEvaluator, ruleStatisticService);
    }

    private DynamicRule dynamicRule(UUID productId, String productName) {
        DynamicRule rule = new DynamicRule();
        rule.setProductId(productId);
        rule.setProductName(productName);
        rule.setProductText("text");
        return rule;
    }
}
