package com.example.engine_center.controller;

import com.example.engine_center.common.Result;
import com.example.engine_center.entity.version.RuleVersion;
import com.example.engine_center.service.version.RuleVersionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/version")
@RequiredArgsConstructor
public class RuleVersionController {

    private final RuleVersionService versionService;

    @GetMapping("/rule/{ruleId}")
    public Result<List<RuleVersion>> listByRuleId(@PathVariable Long ruleId) {
        return Result.success(versionService.listVersionsByRuleId(ruleId));
    }

    @GetMapping("/rule/{ruleId}/{versionNumber}")
    public Result<RuleVersion> getVersion(
            @PathVariable Long ruleId,
            @PathVariable Integer versionNumber) {
        return Result.success(versionService.getVersion(ruleId, versionNumber));
    }

    @PostMapping("/rule/{ruleId}/rollback")
    public Result<Void> rollback(
            @PathVariable Long ruleId,
            @RequestBody Map<String, Object> params) {
        Integer versionNumber = (Integer) params.get("versionNumber");
        String operator = (String) params.get("operator");
        String reason = (String) params.get("reason");
        versionService.rollbackVersion(ruleId, versionNumber, operator, reason);
        return Result.success();
    }

    @GetMapping("/rule/{ruleId}/compare")
    public Result<String> compareVersions(
            @PathVariable Long ruleId,
            @RequestParam Integer v1,
            @RequestParam Integer v2) {
        return Result.success(versionService.compareVersions(ruleId, v1, v2));
    }

    @GetMapping("/rule/{ruleId}/latest")
    public Result<Integer> getLatestVersionNumber(@PathVariable Long ruleId) {
        return Result.success(versionService.getLatestVersionNumber(ruleId));
    }
}
