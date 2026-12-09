
package com.starbank.recommendation.repository;

import com.starbank.recommendation.domain.ProductType;
import com.starbank.recommendation.domain.TransactionType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Проверяет, что повторный вызов метода репозитория не идёт в базу.
 */
class RecommendationRepositoryCacheTest {

    private static final UUID USER_ID = UUID.fromString("cd515076-5d8a-44be-930e-8d4fcb79f42d");

    private JdbcTemplate jdbcTemplate;
    private RecommendationRepository repository;

    @BeforeEach
    void setUp() {
        jdbcTemplate = mock(JdbcTemplate.class);
        repository = new RecommendationRepository(jdbcTemplate);
    }

    @Test
    void cachesProductPresence() {
        when(jdbcTemplate.queryForObject(anyString(), eq(Long.class), any(), any()))
                .thenReturn(1L);

        assertThat(repository.hasProductOfType(USER_ID, ProductType.DEBIT)).isTrue();
        assertThat(repository.hasProductOfType(USER_ID, ProductType.DEBIT)).isTrue();

        verify(jdbcTemplate, times(1))
                .queryForObject(anyString(), eq(Long.class), any(), any());
    }

    @Test
    void cachesTransactionCount() {
        when(jdbcTemplate.queryForObject(anyString(), eq(Long.class), any(), any()))
                .thenReturn(5L);

        assertThat(repository.countTransactions(USER_ID, ProductType.DEBIT)).isEqualTo(5L);
        assertThat(repository.countTransactions(USER_ID, ProductType.DEBIT)).isEqualTo(5L);

        verify(jdbcTemplate, times(1))
                .queryForObject(anyString(), eq(Long.class), any(), any());
    }

    @Test
    void cachesTransactionSum() {
        when(jdbcTemplate.queryForObject(anyString(), eq(BigDecimal.class), any(), any(), any()))
                .thenReturn(new BigDecimal("1000.00"));

        assertThat(repository.sumByProductTypeAndTransactionType(
                USER_ID, ProductType.DEBIT, TransactionType.DEPOSIT)).isEqualByComparingTo("1000.00");
        assertThat(repository.sumByProductTypeAndTransactionType(
                USER_ID, ProductType.DEBIT, TransactionType.DEPOSIT)).isEqualByComparingTo("1000.00");

        verify(jdbcTemplate, times(1))
                .queryForObject(anyString(), eq(BigDecimal.class), any(), any(), any());
    }

    @Test
    void clearCachesForcesNewQuery() {
        when(jdbcTemplate.queryForObject(anyString(), eq(Long.class), any(), any()))
                .thenReturn(1L);

        repository.countTransactions(USER_ID, ProductType.DEBIT);
        repository.clearCaches();
        repository.countTransactions(USER_ID, ProductType.DEBIT);

        verify(jdbcTemplate, times(2))
                .queryForObject(anyString(), eq(Long.class), any(), any());
    }
}
