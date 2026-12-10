
package com.starbank.recommendation.repository;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.starbank.recommendation.domain.ProductType;
import com.starbank.recommendation.domain.TransactionType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.UUID;

/**
 * Доступ к выданной банком базе. Используется только {@link JdbcTemplate}.
 * <p>
 * Все правила рекомендаций сводятся к трём запросам, которые различаются только параметрами:
 * количество операций пользователя по продуктам заданного типа, наличие хотя бы одной такой
 * операции и сумма операций заданного вида.
 * <p>
 * База знаний о пользователе не меняется, поэтому ответы кешируются в Caffeine.
 * Для каждого метода свой кеш, ключ составлен из всех аргументов запроса.
 */
@Repository
public class RecommendationRepository {

    /** Количество операций пользователя по всем продуктам одного типа. */
    private static final String COUNT_TRANSACTIONS = """
            SELECT COUNT(*)
            FROM transactions t
                     JOIN products p ON p.id = t.product_id
            WHERE t.user_id = ?
              AND p.type = ?
            """;

    /** Сумма операций пользователя одного вида по всем его продуктам одного типа. */
    private static final String SUM_BY_PRODUCT_TYPE_AND_TRANSACTION_TYPE = """
            SELECT COALESCE(SUM(t.amount), 0)
            FROM transactions t
                     JOIN products p ON p.id = t.product_id
            WHERE t.user_id = ?
              AND p.type = ?
              AND t.type = ?
            """;

    private final JdbcTemplate jdbcTemplate;

    /** Кеш проверки, что продукт нужного типа у пользователя есть. */
    private final Cache<ProductKey, Boolean> productExistenceCache = Caffeine.newBuilder()
            .maximumSize(10_000)
            .expireAfterAccess(Duration.ofMinutes(10))
            .build();

    /** Кеш подсчёта операций: ключ — пользователь и тип продукта. */
    private final Cache<ProductKey, Long> transactionCountCache = Caffeine.newBuilder()
            .maximumSize(10_000)
            .expireAfterAccess(Duration.ofMinutes(10))
            .build();

    /** Кеш суммы операций: ключ — пользователь, тип продукта и тип операции. */
    private final Cache<SumKey, BigDecimal> transactionSumCache = Caffeine.newBuilder()
            .maximumSize(10_000)
            .expireAfterAccess(Duration.ofMinutes(10))
            .build();

    public RecommendationRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Проверяет, есть ли у пользователя хотя бы одна операция по продукту типа.
     *
     * @param userId Идентификатор пользователя
     * @param productType Тип продукта
     * @return {@code true}, если операция есть
     */
    public boolean hasProductOfType(UUID userId, ProductType productType) {
        ProductKey key = new ProductKey(userId, productType);
        return productExistenceCache.get(key, k -> {
            Long count = jdbcTemplate.queryForObject(
                    COUNT_TRANSACTIONS, Long.class, k.userId(), k.productType().name());
            return count != null && count > 0;
        });
    }

    /**
     * Считает количество операций пользователя по продуктам типа.
     *
     * @param userId Идентификатор пользователя
     * @param productType Тип продукта
     * @return Количество операций
     */
    public long countTransactions(UUID userId, ProductType productType) {
        ProductKey key = new ProductKey(userId, productType);
        Long count = transactionCountCache.get(key, k -> jdbcTemplate.queryForObject(
                COUNT_TRANSACTIONS, Long.class, k.userId(), k.productType().name()));
        return count != null ? count : 0L;
    }

    /**
     * Считает сумму операций заданного вида по продуктам типа.
     *
     * @param userId Идентификатор пользователя
     * @param productType Тип продукта
     * @param transactionType Тип операции
     * @return Сумма операций
     */
    public BigDecimal sumByProductTypeAndTransactionType(UUID userId,
                                                         ProductType productType,
                                                         TransactionType transactionType) {
        SumKey key = new SumKey(userId, productType, transactionType);
        BigDecimal sum = transactionSumCache.get(key, k -> jdbcTemplate.queryForObject(
                SUM_BY_PRODUCT_TYPE_AND_TRANSACTION_TYPE, BigDecimal.class,
                k.userId(), k.productType().name(), k.transactionType().name()));
        return sum != null ? sum : BigDecimal.ZERO;
    }

    /**
     * Очищает все кеши рекомендаций: следующий запрос снова пойдёт в базу.
     */
    public void clearCaches() {
        productExistenceCache.invalidateAll();
        transactionCountCache.invalidateAll();
        transactionSumCache.invalidateAll();
    }

    /** Составной ключ кешей, зависящих от пользователя и типа продукта. */
    private record ProductKey(UUID userId, ProductType productType) {
    }

    /** Составной ключ кеша суммы операций. */
    private record SumKey(UUID userId, ProductType productType, TransactionType transactionType) {
    }
}
