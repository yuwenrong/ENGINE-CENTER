package com.example.engine_center.controller;

import com.example.engine_center.common.Result;
import com.example.engine_center.entity.rule.Rule;
import com.example.engine_center.enums.RuleStatus;
import com.example.engine_center.service.rule.RuleService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/rule")
@RequiredArgsConstructor
public class RuleController {

    private final RuleService ruleService;

    @PostMapping
    public Result<Rule> create(@RequestBody Rule rule) {
        return Result.success(ruleService.createRule(rule));
    }

    @PutMapping("/{id}")
    public Result<Rule> update(@PathVariable Long id, @RequestBody Rule rule) {
        return Result.success(ruleService.updateRule(id, rule));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        ruleService.deleteRule(id);
        return Result.success();
    }

    @GetMapping("/{id}")
    public Result<Rule> getById(@PathVariable Long id) {
        return Result.success(ruleService.getRuleById(id));
    }

    @GetMapping
    public Result<List<Rule>> listAll() {
        return Result.success(ruleService.listAllRules());
    }

    @GetMapping("/scene/{sceneCode}")
    public Result<List<Rule>> listBySceneCodeAndStatus(
            @PathVariable String sceneCode,
            @RequestParam RuleStatus status) {
        return Result.success(ruleService.listRulesBySceneCodeAndStatus(sceneCode, status));
    }

    @PostMapping("/{id}/publish")
    public Result<Void> publish(@PathVariable Long id, @RequestBody Map<String, String> params) {
        ruleService.publishRule(id, params.get("operator"));
        return Result.success();
    }

    @PostMapping("/{id}/offline")
    public Result<Void> offline(@PathVariable Long id, @RequestBody Map<String, String> params) {
        ruleService.offlineRule(id, params.get("operator"));
        return Result.success();
    }
}
