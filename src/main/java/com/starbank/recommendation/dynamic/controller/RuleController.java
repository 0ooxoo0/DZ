
package com.starbank.recommendation.dynamic.controller;

import com.starbank.recommendation.dynamic.dto.DynamicRuleListResponse;
import com.starbank.recommendation.dynamic.dto.DynamicRuleRequest;
import com.starbank.recommendation.dynamic.dto.DynamicRuleResponse;
import com.starbank.recommendation.dynamic.service.DynamicRuleService;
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

    public RuleController(DynamicRuleService ruleService) {
        this.ruleService = ruleService;
    }

    @PostMapping
    public ResponseEntity<DynamicRuleResponse> create(@RequestBody DynamicRuleRequest request) {
        return ResponseEntity.ok(ruleService.create(request));
    }

    @GetMapping
    public DynamicRuleListResponse findAll() {
        return new DynamicRuleListResponse(ruleService.findAll());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        ruleService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
