
package com.starbank.recommendation.dynamic.repository;

import com.starbank.recommendation.dynamic.entity.RuleStatistic;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Репозиторий статистики срабатываний динамических правил.
 * <p>
 * Счётчик увеличивается одним SQL-запросом, поэтому параллельные вызовы не теряют
 * инкременты: сложение выполняет сама база внутри одной транзакции.
 */
public interface RuleStatisticRepository extends JpaRepository<RuleStatistic, UUID> {

    @Transactional
    @Modifying(clearAutomatically = true)
    @Query("update RuleStatistic s set s.count = s.count + 1 where s.rule.id = :ruleId")
    int incrementByRuleId(@Param("ruleId") UUID ruleId);

    @Transactional
    void deleteByRuleId(UUID ruleId);

    List<RuleStatistic> findAllByOrderByRuleIdAsc();
}
