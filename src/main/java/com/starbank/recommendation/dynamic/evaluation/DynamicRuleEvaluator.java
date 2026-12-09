
package com.starbank.recommendation.dynamic.evaluation;

import com.starbank.recommendation.domain.ProductType;
import com.starbank.recommendation.domain.TransactionType;
import com.starbank.recommendation.dynamic.entity.DynamicRule;
import com.starbank.recommendation.dynamic.entity.DynamicRuleQuery;
import com.starbank.recommendation.dynamic.query.ComparisonOperator;
import com.starbank.recommendation.repository.RecommendationRepository;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Проверяет выполнение динамического правила для конкретного пользователя.
 * <p>
 * Правило выполнено, когда все его запросы вернули true. Перед возвратом результата
 * к каждому запросу применяется модификатор negate.
 */
@Component
public class DynamicRuleEvaluator {

    private static final int ACTIVE_USER_TRANSACTIONS = 5;

    private final RecommendationRepository repository;

    /**
     * Создаёт вычислитель правил.
     *
     * @param repository Репозиторий запросов к базе знаний
     */
    public DynamicRuleEvaluator(RecommendationRepository repository) {
        this.repository = repository;
    }

    /**
     * Проверяет, выполнено ли правило для пользователя.
     *
     * @param rule Правило
     * @param userId Идентификатор пользователя
     * @return {@code true}, если все запросы правила истинны
     */
    public boolean matches(DynamicRule rule, UUID userId) {
        for (DynamicRuleQuery query : rule.getQueries()) {
            boolean result = evaluate(query, userId);
            if (query.isNegate()) {
                result = !result;
            }
            if (!result) {
                return false;
            }
        }
        return true;
    }

    private boolean evaluate(DynamicRuleQuery query, UUID userId) {
        return switch (query.getQueryType()) {
            case USER_OF -> repository.hasProductOfType(
                    userId, ProductType.valueOf(query.getArguments().get(0)));
            case ACTIVE_USER_OF -> repository.countTransactions(
                    userId, ProductType.valueOf(query.getArguments().get(0))) >= ACTIVE_USER_TRANSACTIONS;
            case TRANSACTION_SUM_COMPARE -> evaluateSumCompare(query, userId);
            case TRANSACTION_SUM_COMPARE_DEPOSIT_WITHDRAW -> evaluateDepositWithdrawCompare(query, userId);
        };
    }

    private boolean evaluateSumCompare(DynamicRuleQuery query, UUID userId) {
        ProductType productType = ProductType.valueOf(query.getArguments().get(0));
        TransactionType transactionType = TransactionType.valueOf(query.getArguments().get(1));
        ComparisonOperator operator = ComparisonOperator.fromSymbol(query.getArguments().get(2));
        BigDecimal constant = new BigDecimal(query.getArguments().get(3));

        BigDecimal sum = repository.sumByProductTypeAndTransactionType(
                userId, productType, transactionType);
        return operator.test(sum, constant);
    }

    private boolean evaluateDepositWithdrawCompare(DynamicRuleQuery query, UUID userId) {
        ProductType productType = ProductType.valueOf(query.getArguments().get(0));
        ComparisonOperator operator = ComparisonOperator.fromSymbol(query.getArguments().get(1));

        BigDecimal deposits = repository.sumByProductTypeAndTransactionType(
                userId, productType, TransactionType.DEPOSIT);
        BigDecimal withdrawals = repository.sumByProductTypeAndTransactionType(
                userId, productType, TransactionType.WITHDRAW);
        return operator.test(deposits, withdrawals);
    }
}
