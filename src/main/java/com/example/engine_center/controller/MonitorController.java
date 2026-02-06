package com.example.engine_center.controller;

import com.example.engine_center.common.Result;
import com.example.engine_center.entity.monitor.ExceptionLog;
import com.example.engine_center.entity.monitor.ExecutionLog;
import com.example.engine_center.entity.monitor.OperationLog;
import com.example.engine_center.service.monitor.ExecutionLogService;
import com.example.engine_center.service.monitor.MonitorService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/monitor")
@RequiredArgsConstructor
public class MonitorController {

    private final MonitorService monitorService;
    private final ExecutionLogService executionLogService;

    // ===== 统计接口 =====
    @GetMapping("/statistics/rule")
    public Result<Map<String, Object>> getRuleStatistics() {
        return Result.success(monitorService.getRuleStatistics());
    }

    @GetMapping("/statistics/execution")
    public Result<Map<String, Object>> getExecutionStatistics() {
        return Result.success(monitorService.getExecutionStatistics());
    }

    @GetMapping("/statistics/exception")
    public Result<Map<String, Object>> getExceptionStatistics() {
        return Result.success(monitorService.getExceptionStatistics());
    }

    @GetMapping("/statistics/business-effect")
    public Result<Map<String, Object>> getBusinessEffectStatistics(
            @RequestParam(required = false) String sceneCode) {
        return Result.success(monitorService.getBusinessEffectStatistics(sceneCode));
    }

    // ===== 操作日志接口 =====
    @GetMapping("/logs/operation")
    public Result<List<OperationLog>> listOperationLogs(
            @RequestParam(required = false) String userId,
            @RequestParam(required = false) String module,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return Result.success(executionLogService.listOperationLogs(userId, module, page, size));
    }

    // ===== 执行日志接口 =====
    @GetMapping("/logs/execution")
    public Result<List<ExecutionLog>> listExecutionLogs(
            @RequestParam(required = false) String sceneCode,
            @RequestParam(required = false) String userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return Result.success(executionLogService.listExecutionLogs(sceneCode, userId, page, size));
    }

    // ===== 异常日志接口 =====
    @GetMapping("/logs/exception/unhandled")
    public Result<List<ExceptionLog>> listUnhandledExceptions() {
        return Result.success(executionLogService.listUnhandledExceptions());
    }

    @GetMapping("/logs/exception/count")
    public Result<Long> countUnhandledExceptions() {
        return Result.success(executionLogService.countUnhandledExceptions());
    }

    @PostMapping("/logs/exception/{id}/handle")
    public Result<Void> handleException(
            @PathVariable Long id,
            @RequestBody Map<String, String> params) {
        executionLogService.handleException(id, params.get("handledBy"), params.get("note"));
        return Result.success();
    }
}
