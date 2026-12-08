
package com.starbank.recommendation.dynamic.repository;

import com.starbank.recommendation.dynamic.entity.DynamicRule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

/**
 * Репозиторий динамических правил. Работает со второй (read/write) базой данных.
 */
public interface DynamicRuleRepository extends JpaRepository<DynamicRule, UUID> {

    List<DynamicRule> findByProductId(UUID productId);
}
