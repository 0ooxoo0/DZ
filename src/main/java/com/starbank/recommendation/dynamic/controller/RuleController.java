
package com.starbank.recommendation.dynamic.controller;

import com.starbank.recommendation.dynamic.dto.DynamicRuleListResponse;
import com.starbank.recommendation.dynamic.dto.DynamicRuleRequest;
import com.starbank.recommendation.dynamic.dto.DynamicRuleResponse;
import com.starbank.recommendation.dynamic.dto.RuleStatsResponse;
import com.starbank.recommendation.dynamic.service.DynamicRuleService;
import com.starbank.recommendation.dynamic.service.RuleStatisticService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * REST API для управления динамическими правилами.
 */
@RestController
@RequestMapping("/rule")
public class RuleController {

    private final DynamicRuleService ruleService;
    private final RuleStatisticService statisticService;

    public RuleController(DynamicRuleService ruleService, RuleStatisticService statisticService) {
        this.ruleService = ruleService;
        this.statisticService = statisticService;
    }

    @PostMapping
    public ResponseEntity<DynamicRuleResponse> create(@RequestBody DynamicRuleRequest request) {
        return ResponseEntity.ok(ruleService.create(request));
    }

    @GetMapping
    public DynamicRuleListResponse findAll() {
        return new DynamicRuleListResponse(ruleService.findAll());
    }

    /**
     * Статистика срабатываний по всем правилам. Правила без срабатываний
     * возвращаются со значением 0.
     */
    @GetMapping("/stats")
    public RuleStatsResponse getStatistics() {
        return statisticService.getStatistics();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        ruleService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
