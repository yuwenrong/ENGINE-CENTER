package com.example.engine_center.service.monitor;

import com.example.engine_center.entity.monitor.ExceptionLog;
import com.example.engine_center.entity.monitor.ExecutionLog;
import com.example.engine_center.entity.monitor.OperationLog;
import com.example.engine_center.entity.rule.Rule;

import java.util.List;
import java.util.Map;

/**
 * 监控日志服务接口
 */
public interface ExecutionLogService {

    // ===== 操作日志 =====
    void logOperation(String userId, String username, String module, String operationType, 
                      String description, String targetId, String targetType, 
                      Object oldValue, Object newValue);

    List<OperationLog> listOperationLogs(String userId, String module, int page, int size);

    // ===== 执行日志 =====
    void logExecution(String requestId, Rule rule, Map<String, Object> context, 
                      boolean matched, Map<String, Object> actionResult, long executionTime);

    List<ExecutionLog> listExecutionLogs(String sceneCode, String userId, int page, int size);

    // ===== 异常日志 =====
    void logException(String requestId, Rule rule, Map<String, Object> context, Exception e);

    void handleException(Long exceptionId, String handledBy, String note);

    List<ExceptionLog> listUnhandledExceptions();

    long countUnhandledExceptions();
}
