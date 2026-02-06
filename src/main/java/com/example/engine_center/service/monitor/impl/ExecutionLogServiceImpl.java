package com.example.engine_center.service.monitor.impl;

import com.example.engine_center.entity.monitor.ExceptionLog;
import com.example.engine_center.entity.monitor.ExecutionLog;
import com.example.engine_center.entity.monitor.OperationLog;
import com.example.engine_center.entity.rule.Rule;
import com.example.engine_center.enums.LogLevel;
import com.example.engine_center.enums.OperationType;
import com.example.engine_center.exception.BusinessException;
import com.example.engine_center.repository.ExceptionLogRepository;
import com.example.engine_center.repository.ExecutionLogRepository;
import com.example.engine_center.repository.OperationLogRepository;
import com.example.engine_center.service.monitor.ExecutionLogService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExecutionLogServiceImpl implements ExecutionLogService {

    private final OperationLogRepository operationLogRepository;
    private final ExecutionLogRepository executionLogRepository;
    private final ExceptionLogRepository exceptionLogRepository;
    private final ObjectMapper objectMapper;

    // ===== 操作日志 =====
    @Override
    @Transactional
    public void logOperation(String userId, String username, String module, String operationType,
                            String description, String targetId, String targetType,
                            Object oldValue, Object newValue) {
        OperationLog operationLog = new OperationLog();
        operationLog.setUserId(userId);
        operationLog.setUsername(username);
        operationLog.setModule(module);
        try {
            operationLog.setOperationType(OperationType.valueOf(operationType));
        } catch (IllegalArgumentException e) {
            // 忽略无效的操作类型
        }
        operationLog.setDescription(description);
        operationLog.setTargetId(targetId);
        operationLog.setTargetType(targetType);
        
        try {
            if (oldValue != null) {
                operationLog.setOldValue(objectMapper.writeValueAsString(oldValue));
            }
            if (newValue != null) {
                operationLog.setNewValue(objectMapper.writeValueAsString(newValue));
            }
        } catch (JsonProcessingException e) {
            log.warn("序列化操作日志值失败", e);
        }
        
        operationLogRepository.save(operationLog);
    }

    @Override
    public List<OperationLog> listOperationLogs(String userId, String module, int page, int size) {
        PageRequest pageRequest = PageRequest.of(page, size);
        // 这里简化处理，实际应该使用Specification进行复杂查询
        return operationLogRepository.findAll(pageRequest).getContent();
    }

    // ===== 执行日志 =====
    @Override
    @Transactional
    public void logExecution(String requestId, Rule rule, Map<String, Object> context,
                            boolean matched, Map<String, Object> actionResult, long executionTime) {
        ExecutionLog executionLog = new ExecutionLog();
        executionLog.setRequestId(requestId);
        executionLog.setUserId((String) context.get("userId"));
        executionLog.setSceneCode((String) context.get("sceneCode"));
        executionLog.setRuleId(rule.getId());
        executionLog.setRuleCode(rule.getCode());
        executionLog.setRuleName(rule.getName());
        
        try {
            executionLog.setRequestData(objectMapper.writeValueAsString(context));
            executionLog.setActionResult(objectMapper.writeValueAsString(actionResult));
        } catch (JsonProcessingException e) {
            log.warn("序列化执行日志数据失败", e);
        }
        
        executionLog.setMatched(matched);
        executionLog.setLogLevel(executionTime > 1000 ? LogLevel.WARN : LogLevel.INFO);
        executionLog.setExecutionTimeMs(executionTime);
        executionLog.setExecutedAt(LocalDateTime.now());
        
        executionLogRepository.save(executionLog);
    }

    @Override
    public List<ExecutionLog> listExecutionLogs(String sceneCode, String userId, int page, int size) {
        PageRequest pageRequest = PageRequest.of(page, size);
        return executionLogRepository.findAll(pageRequest).getContent();
    }

    // ===== 异常日志 =====
    @Override
    @Transactional
    public void logException(String requestId, Rule rule, Map<String, Object> context, Exception e) {
        ExceptionLog exceptionLog = new ExceptionLog();
        exceptionLog.setRequestId(requestId);
        exceptionLog.setExceptionType(e.getClass().getName());
        exceptionLog.setExceptionMessage(e.getMessage());
        exceptionLog.setSceneCode((String) context.get("sceneCode"));
        exceptionLog.setRuleId(rule != null ? rule.getId() : null);
        exceptionLog.setOccurredAt(LocalDateTime.now());
        
        // 记录堆栈信息
        StringWriter sw = new StringWriter();
        e.printStackTrace(new PrintWriter(sw));
        exceptionLog.setStackTrace(sw.toString());
        
        try {
            exceptionLog.setRequestData(objectMapper.writeValueAsString(context));
        } catch (JsonProcessingException ex) {
            log.warn("序列化异常日志请求数据失败", ex);
        }
        
        exceptionLogRepository.save(exceptionLog);
    }

    @Override
    @Transactional
    public void handleException(Long exceptionId, String handledBy, String note) {
        ExceptionLog exceptionLog = exceptionLogRepository.findById(exceptionId)
                .orElseThrow(() -> new BusinessException("异常日志不存在"));
        
        exceptionLog.setHandled(true);
        exceptionLog.setHandledBy(handledBy);
        exceptionLog.setHandledAt(LocalDateTime.now());
        exceptionLog.setHandleNote(note);
        
        exceptionLogRepository.save(exceptionLog);
    }

    @Override
    public List<ExceptionLog> listUnhandledExceptions() {
        return exceptionLogRepository.findByHandledFalse();
    }

    @Override
    public long countUnhandledExceptions() {
        return exceptionLogRepository.countByHandledFalse();
    }
}
