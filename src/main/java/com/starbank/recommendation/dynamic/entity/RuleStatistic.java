
package com.starbank.recommendation.dynamic.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.util.UUID;

/**
 * Счётчик срабатываний динамического правила.
 * <p>
 * Поле rule_id ссылается на правило и уникально, поэтому у каждого правила
 * ровно одна запись статистики. При удалении правила запись удаляется каскадом
 * на уровне базы и явно в сервисе.
 */
@Entity
@Table(name = "rule_statistic")
public class RuleStatistic {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "rule_id", nullable = false, unique = true)
    private DynamicRule rule;

    @Column(name = "trigger_count", nullable = false)
    private long count;

    /** @return значение поля */
    public UUID getId() {
        return id;
    }

    /** @param value новое значение поля */
    public void setId(UUID id) {
        this.id = id;
    }

    /** @return значение поля */
    public DynamicRule getRule() {
        return rule;
    }

    /** @param value новое значение поля */
    public void setRule(DynamicRule rule) {
        this.rule = rule;
    }

    /** @return значение поля */
    public long getCount() {
        return count;
    }

    /** @param value новое значение поля */
    public void setCount(long count) {
        this.count = count;
    }
}
