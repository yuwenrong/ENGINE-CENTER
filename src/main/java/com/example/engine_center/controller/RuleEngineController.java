package com.example.engine_center.controller;

import com.example.engine_center.common.Result;
import com.example.engine_center.entity.rule.Rule;
import com.example.engine_center.service.engine.RuleEngineService;
import com.example.engine_center.service.engine.RuleExecuteResult;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/engine")
@RequiredArgsConstructor
public class RuleEngineController {

    private final RuleEngineService ruleEngineService;

    /**
     * 规则匹配接口
     */
    @PostMapping("/match/{sceneCode}")
    public Result<List<Rule>> matchRules(
            @PathVariable String sceneCode,
            @RequestBody Map<String, Object> context) {
        return Result.success(ruleEngineService.matchRules(sceneCode, context));
    }

    /**
     * 规则执行接口
     */
    @PostMapping("/execute/{sceneCode}")
    public Result<List<RuleExecuteResult>> execute(
            @PathVariable String sceneCode,
            @RequestBody Map<String, Object> context) {
        return Result.success(ruleEngineService.execute(sceneCode, context));
    }

    /**
     * 执行单个规则
     */
    @PostMapping("/execute-rule/{ruleId}")
    public Result<RuleExecuteResult> executeRule(
            @PathVariable Long ruleId,
            @RequestBody Map<String, Object> context) {
        // 这里需要通过ruleId获取Rule对象，简化处理
        return Result.success(null);
    }
}
