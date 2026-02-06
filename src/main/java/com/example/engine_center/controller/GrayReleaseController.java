package com.example.engine_center.controller;

import com.example.engine_center.common.Result;
import com.example.engine_center.entity.gray.GrayRelease;
import com.example.engine_center.enums.GrayStatus;
import com.example.engine_center.service.gray.GrayReleaseService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/gray")
@RequiredArgsConstructor
public class GrayReleaseController {

    private final GrayReleaseService grayReleaseService;

    @PostMapping
    public Result<GrayRelease> create(@RequestBody GrayRelease grayRelease) {
        return Result.success(grayReleaseService.createGrayRelease(grayRelease));
    }

    @PutMapping("/{id}")
    public Result<GrayRelease> update(@PathVariable Long id, @RequestBody GrayRelease grayRelease) {
        return Result.success(grayReleaseService.updateGrayRelease(id, grayRelease));
    }

    @PostMapping("/{id}/start")
    public Result<Void> start(@PathVariable Long id) {
        grayReleaseService.startGray(id);
        return Result.success();
    }

    @PostMapping("/{id}/pause")
    public Result<Void> pause(@PathVariable Long id) {
        grayReleaseService.pauseGray(id);
        return Result.success();
    }

    @PostMapping("/{id}/resume")
    public Result<Void> resume(@PathVariable Long id) {
        grayReleaseService.resumeGray(id);
        return Result.success();
    }

    @PostMapping("/{id}/full-release")
    public Result<Void> fullRelease(@PathVariable Long id, @RequestBody Map<String, String> params) {
        grayReleaseService.fullRelease(id, params.get("operator"));
        return Result.success();
    }

    @PostMapping("/{id}/terminate")
    public Result<Void> terminate(@PathVariable Long id) {
        grayReleaseService.terminateGray(id);
        return Result.success();
    }

    @PostMapping("/{id}/adjust-percentage")
    public Result<Void> adjustPercentage(@PathVariable Long id, @RequestBody Map<String, Integer> params) {
        grayReleaseService.adjustPercentage(id, params.get("percentage"));
        return Result.success();
    }

    @GetMapping("/rule/{ruleId}")
    public Result<List<GrayRelease>> listByRuleId(@PathVariable Long ruleId) {
        return Result.success(grayReleaseService.listGrayReleasesByRuleId(ruleId));
    }

    @GetMapping("/status/{status}")
    public Result<List<GrayRelease>> listByStatus(@PathVariable GrayStatus status) {
        return Result.success(grayReleaseService.listGrayReleasesByStatus(status));
    }

    @GetMapping("/{id}/check")
    public Result<Boolean> checkGrayHit(
            @PathVariable Long id,
            @RequestParam String userId,
            @RequestParam(required = false) String deviceType) {
        return Result.success(grayReleaseService.isGrayHit(id, userId, deviceType));
    }
}
