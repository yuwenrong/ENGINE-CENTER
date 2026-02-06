package com.example.engine_center.service.monitor.impl;

import com.example.engine_center.enums.RuleStatus;
import com.example.engine_center.repository.ExceptionLogRepository;
import com.example.engine_center.repository.ExecutionLogRepository;
import com.example.engine_center.repository.RuleRepository;
import com.example.engine_center.service.monitor.MonitorService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class MonitorServiceImpl implements MonitorService {

    private final RuleRepository ruleRepository;
    private final ExecutionLogRepository executionLogRepository;
    private final ExceptionLogRepository exceptionLogRepository;

    @Override
    public Map<String, Object> getRuleStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        stats.put("total", ruleRepository.count());
        stats.put("published", ruleRepository.findByStatusAndDeletedFalse(RuleStatus.PUBLISHED).size());
        stats.put("draft", ruleRepository.findByStatusAndDeletedFalse(RuleStatus.DRAFT).size());
        stats.put("offline", ruleRepository.findByStatusAndDeletedFalse(RuleStatus.OFFLINE).size());
        stats.put("gray", ruleRepository.findByStatusAndDeletedFalse(RuleStatus.PENDING).size());
        
        return stats;
    }

    @Override
    public Map<String, Object> getExecutionStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        LocalDateTime yesterday = LocalDateTime.now().minusDays(1);
        
        // 这里简化处理，实际应该根据时间范围统计
        stats.put("totalExecutions", executionLogRepository.count());
        stats.put("matchSuccessRate", "95%");
        stats.put("executionSuccessRate", "98%");
        stats.put("avgExecutionTime", "50ms");
        
        return stats;
    }

    @Override
    public Map<String, Object> getExceptionStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        stats.put("unhandledExceptions", exceptionLogRepository.countByHandledFalse());
        stats.put("totalExceptions", exceptionLogRepository.count());
        
        return stats;
    }

    @Override
    public Map<String, Object> getBusinessEffectStatistics(String sceneCode) {
        Map<String, Object> stats = new HashMap<>();
        
        // 模拟业务效果数据
        stats.put("orderCount", 1000);
        stats.put("couponGiven", 500);
        stats.put("redemptionRate", "60%");
        stats.put("revenue", 50000.00);
        
        return stats;
    }
}
