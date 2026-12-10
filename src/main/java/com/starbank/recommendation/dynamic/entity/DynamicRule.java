
package com.starbank.recommendation.dynamic.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Динамическое правило рекомендации: продукт и набор запросов, которые должны выполниться.
 */
@Entity
@Table(name = "dynamic_rule")
public class DynamicRule {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "product_name", nullable = false)
    private String productName;

    @Column(name = "product_id", nullable = false)
    private UUID productId;

    @Column(name = "product_text", nullable = false)
    private String productText;

    @OneToMany(mappedBy = "rule", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("queryOrder ASC")
    private List<DynamicRuleQuery> queries = new ArrayList<>();

    /** @return значение поля */
    public UUID getId() {
        return id;
    }

    /** @param value новое значение поля */
    public void setId(UUID id) {
        this.id = id;
    }

    /** @return значение поля */
    public String getProductName() {
        return productName;
    }

    /** @param value новое значение поля */
    public void setProductName(String productName) {
        this.productName = productName;
    }

    /** @return значение поля */
    public UUID getProductId() {
        return productId;
    }

    /** @param value новое значение поля */
    public void setProductId(UUID productId) {
        this.productId = productId;
    }

    /** @return значение поля */
    public String getProductText() {
        return productText;
    }

    /** @param value новое значение поля */
    public void setProductText(String productText) {
        this.productText = productText;
    }

    /** @return значение поля */
    public List<DynamicRuleQuery> getQueries() {
        return queries;
    }

    /** @param value новое значение поля */
    public void setQueries(List<DynamicRuleQuery> queries) {
        this.queries = queries;
    }
}
