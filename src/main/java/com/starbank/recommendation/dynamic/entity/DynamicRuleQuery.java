
package com.starbank.recommendation.dynamic.entity;

import com.starbank.recommendation.dynamic.query.QueryType;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Один запрос внутри динамического правила.
 */
@Entity
@Table(name = "dynamic_rule_query")
public class DynamicRuleQuery {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "rule_id", nullable = false)
    private DynamicRule rule;

    @Enumerated(EnumType.STRING)
    @Column(name = "query_type", nullable = false)
    private QueryType queryType;

    @Column(name = "negate", nullable = false)
    private boolean negate;

    @Column(name = "query_order", nullable = false)
    private int queryOrder;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "dynamic_rule_query_argument", joinColumns = @JoinColumn(name = "query_id"))
    @OrderColumn(name = "argument_order")
    @Column(name = "argument_value")
    private List<String> arguments = new ArrayList<>();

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
    public QueryType getQueryType() {
        return queryType;
    }

    /** @param value новое значение поля */
    public void setQueryType(QueryType queryType) {
        this.queryType = queryType;
    }

    /** @param value новое значение поля */
    public boolean isNegate() {
        return negate;
    }

    /** @param value новое значение поля */
    public void setNegate(boolean negate) {
        this.negate = negate;
    }

    /** @return значение поля */
    public int getQueryOrder() {
        return queryOrder;
    }

    /** @param value новое значение поля */
    public void setQueryOrder(int queryOrder) {
        this.queryOrder = queryOrder;
    }

    /** @return значение поля */
    public List<String> getArguments() {
        return arguments;
    }

    /** @param value новое значение поля */
    public void setArguments(List<String> arguments) {
        this.arguments = arguments;
    }
}
