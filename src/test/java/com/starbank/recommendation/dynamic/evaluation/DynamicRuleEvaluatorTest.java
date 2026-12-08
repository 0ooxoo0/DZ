
package com.starbank.recommendation.dynamic.evaluation;

import com.starbank.recommendation.domain.ProductType;
import com.starbank.recommendation.domain.TransactionType;
import com.starbank.recommendation.dynamic.entity.DynamicRule;
import com.starbank.recommendation.dynamic.entity.DynamicRuleQuery;
import com.starbank.recommendation.dynamic.query.QueryType;
import com.starbank.recommendation.repository.RecommendationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Проверка выполнения запросов динамического правила.
 */
class DynamicRuleEvaluatorTest {

    private static final UUID USER_ID = UUID.fromString("cd515076-5d8a-44be-930e-8d4fcb79f42d");

    private final RecommendationRepository repository = mock(RecommendationRepository.class);

    private DynamicRuleEvaluator evaluator;

    @BeforeEach
    void setUp() {
        evaluator = new DynamicRuleEvaluator(repository);
    }

    @Test
    void userOfQueryChecksProductPresenceAndAppliesNegate() {
        when(repository.hasProductOfType(USER_ID, ProductType.CREDIT)).thenReturn(false);

        assertThat(evaluator.matches(rule(query(QueryType.USER_OF, true, "CREDIT")), USER_ID)).isTrue();
        assertThat(evaluator.matches(rule(query(QueryType.USER_OF, false, "CREDIT")), USER_ID)).isFalse();
    }

    @Test
    void activeUserQueryRequiresFiveTransactions() {
        when(repository.countTransactions(USER_ID, ProductType.DEBIT)).thenReturn(4L);
        assertThat(evaluator.matches(rule(query(QueryType.ACTIVE_USER_OF, false, "DEBIT")), USER_ID)).isFalse();

        when(repository.countTransactions(USER_ID, ProductType.DEBIT)).thenReturn(5L);
        assertThat(evaluator.matches(rule(query(QueryType.ACTIVE_USER_OF, false, "DEBIT")), USER_ID)).isTrue();
    }

    @Test
    void sumCompareUsesOperatorAndConstant() {
        when(repository.sumByProductTypeAndTransactionType(USER_ID, ProductType.DEBIT, TransactionType.DEPOSIT))
                .thenReturn(new BigDecimal("100000.00"));

        assertThat(evaluator.matches(rule(query(QueryType.TRANSACTION_SUM_COMPARE, false,
                "DEBIT", "DEPOSIT", ">", "100000")), USER_ID)).isFalse();
        assertThat(evaluator.matches(rule(query(QueryType.TRANSACTION_SUM_COMPARE, false,
                "DEBIT", "DEPOSIT", ">=", "100000")), USER_ID)).isTrue();
        assertThat(evaluator.matches(rule(query(QueryType.TRANSACTION_SUM_COMPARE, true,
                "DEBIT", "DEPOSIT", ">", "100000")), USER_ID)).isTrue();
    }

    @Test
    void depositWithdrawCompareComparesTwoSums() {
        when(repository.sumByProductTypeAndTransactionType(USER_ID, ProductType.DEBIT, TransactionType.DEPOSIT))
                .thenReturn(new BigDecimal("200000.00"));
        when(repository.sumByProductTypeAndTransactionType(USER_ID, ProductType.DEBIT, TransactionType.WITHDRAW))
                .thenReturn(new BigDecimal("150000.00"));

        assertThat(evaluator.matches(rule(query(QueryType.TRANSACTION_SUM_COMPARE_DEPOSIT_WITHDRAW,
                false, "DEBIT", ">")), USER_ID)).isTrue();
        assertThat(evaluator.matches(rule(query(QueryType.TRANSACTION_SUM_COMPARE_DEPOSIT_WITHDRAW,
                true, "DEBIT", ">")), USER_ID)).isFalse();
    }

    @Test
    void ruleFailsWhenAtLeastOneQueryFails() {
        when(repository.hasProductOfType(USER_ID, ProductType.CREDIT)).thenReturn(false);
        when(repository.countTransactions(USER_ID, ProductType.DEBIT)).thenReturn(2L);
        when(repository.sumByProductTypeAndTransactionType(USER_ID, ProductType.DEBIT, TransactionType.DEPOSIT))
                .thenReturn(new BigDecimal("200000.00"));
        when(repository.sumByProductTypeAndTransactionType(USER_ID, ProductType.DEBIT, TransactionType.WITHDRAW))
                .thenReturn(new BigDecimal("150000.00"));

        DynamicRule rule = rule(
                query(QueryType.USER_OF, true, "CREDIT"),
                query(QueryType.ACTIVE_USER_OF, false, "DEBIT"),
                query(QueryType.TRANSACTION_SUM_COMPARE_DEPOSIT_WITHDRAW, false, "DEBIT", ">"));

        assertThat(evaluator.matches(rule, USER_ID)).isFalse();
    }

    private DynamicRule rule(DynamicRuleQuery... queries) {
        DynamicRule rule = new DynamicRule();
        rule.setProductName("Тестовый продукт");
        rule.setProductId(UUID.randomUUID());
        rule.setProductText("Текст");
        rule.setQueries(List.of(queries));
        return rule;
    }

    private DynamicRuleQuery query(QueryType queryType, boolean negate, String... arguments) {
        DynamicRuleQuery query = new DynamicRuleQuery();
        query.setQueryType(queryType);
        query.setNegate(negate);
        query.setArguments(List.of(arguments));
        return query;
    }
}
