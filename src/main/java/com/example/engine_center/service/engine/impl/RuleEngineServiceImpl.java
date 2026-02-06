package com.example.engine_center.service.engine.impl;

import com.example.engine_center.entity.rule.Rule;
import com.example.engine_center.entity.rule.RuleAction;
import com.example.engine_center.entity.rule.RuleCondition;
import com.example.engine_center.enums.OperatorType;
import com.example.engine_center.enums.RuleStatus;
import com.example.engine_center.repository.RuleRepository;
import com.example.engine_center.service.engine.RuleEngineService;
import com.example.engine_center.service.engine.RuleExecuteResult;
import com.example.engine_center.service.monitor.ExecutionLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mvel2.MVEL;
import org.springframework.stereotype.Service;

import java.io.Serializable;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class RuleEngineServiceImpl implements RuleEngineService {

    private final RuleRepository ruleRepository;
    private final ExecutionLogService executionLogService;

    @Override
    public List<Rule> matchRules(String sceneCode, Map<String, Object> context) {
        // 获取已发布的规则
        List<Rule> rules = ruleRepository.findBySceneCodeAndStatusAndDeletedFalse(sceneCode, RuleStatus.PUBLISHED);
        
        return rules.stream()
                .filter(rule -> isRuleEffective(rule))
                .filter(rule -> matchConditions(rule, context))
                .sorted(Comparator.comparing(Rule::getPriority).reversed())
                .collect(Collectors.toList());
    }

    @Override
    public RuleExecuteResult executeRule(Rule rule, Map<String, Object> context) {
        long startTime = System.currentTimeMillis();
        String requestId = UUID.randomUUID().toString();
        
        try {
            // 执行规则动作
            Map<String, Object> actionResults = new HashMap<>();
            List<RuleAction> actions = rule.getActions();
            
            if (actions != null) {
                for (RuleAction action : actions) {
                    Object result = executeAction(action, context);
                    actionResults.put(action.getActionName(), result);
                }
            }
            
            long executionTime = System.currentTimeMillis() - startTime;
            
            // 记录执行日志
            executionLogService.logExecution(requestId, rule, context, true, actionResults, executionTime);
            
            return RuleExecuteResult.builder()
                    .ruleId(rule.getId())
                    .ruleCode(rule.getCode())
                    .ruleName(rule.getName())
                    .matched(true)
                    .success(true)
                    .actionResults(actionResults)
                    .executionTimeMs(executionTime)
                    .build();
                    
        } catch (Exception e) {
            long executionTime = System.currentTimeMillis() - startTime;
            log.error("规则执行失败: ruleCode={}, error={}", rule.getCode(), e.getMessage());
            
            // 记录异常日志
            executionLogService.logException(requestId, rule, context, e);
            
            return RuleExecuteResult.builder()
                    .ruleId(rule.getId())
                    .ruleCode(rule.getCode())
                    .ruleName(rule.getName())
                    .matched(true)
                    .success(false)
                    .errorMessage(e.getMessage())
                    .executionTimeMs(executionTime)
                    .build();
        }
    }

    @Override
    public List<RuleExecuteResult> execute(String sceneCode, Map<String, Object> context) {
        try {
            List<Rule> matchedRules = matchRules(sceneCode, context);
            List<RuleExecuteResult> results = new ArrayList<>();
            
            for (Rule rule : matchedRules) {
                RuleExecuteResult result = executeRule(rule, context);
                results.add(result);
                
                // 如果规则配置了独占执行，则停止执行后续规则
                if (rule.getConfigData() != null && rule.getConfigData().contains("\"exclusive\":true")) {
                    break;
                }
            }
            
            return results;
            
        } catch (Exception e) {
            log.error("规则引擎执行异常: sceneCode={}, error={}", sceneCode, e.getMessage());
            // 降级处理
            return fallbackExecute(sceneCode, context);
        }
    }

    @Override
    public List<RuleExecuteResult> fallbackExecute(String sceneCode, Map<String, Object> context) {
        log.warn("执行降级策略: sceneCode={}", sceneCode);
        
        // 返回默认结果
        return Collections.singletonList(
            RuleExecuteResult.builder()
                .ruleCode("DEFAULT")
                .ruleName("默认规则")
                .matched(false)
                .success(true)
                .actionResults(Collections.emptyMap())
                .executionTimeMs(0L)
                .build()
        );
    }

    private boolean isRuleEffective(Rule rule) {
        java.time.LocalDateTime now = java.time.LocalDateTime.now();
        
        if (rule.getEffectiveTime() != null && now.isBefore(rule.getEffectiveTime())) {
            return false;
        }
        if (rule.getExpireTime() != null && now.isAfter(rule.getExpireTime())) {
            return false;
        }
        return true;
    }

    private boolean matchConditions(Rule rule, Map<String, Object> context) {
        List<RuleCondition> conditions = rule.getConditions();
        if (conditions == null || conditions.isEmpty()) {
            return true;
        }
        
        for (RuleCondition condition : conditions) {
            if (!evaluateCondition(condition, context)) {
                return false;
            }
        }
        return true;
    }

    private boolean evaluateCondition(RuleCondition condition, Map<String, Object> context) {
        String metadataCode = condition.getMetadata().getCode();
        Object contextValue = context.get(metadataCode);
        
        if (contextValue == null) {
            return condition.getOperator() == OperatorType.IS_NULL;
        }
        
        String conditionValue = condition.getValue();
        
        try {
            switch (condition.getOperator()) {
                case EQ:
                    return contextValue.toString().equals(conditionValue);
                case NE:
                    return !contextValue.toString().equals(conditionValue);
                case GT:
                    return compareValues(contextValue, conditionValue) > 0;
                case GTE:
                    return compareValues(contextValue, conditionValue) >= 0;
                case LT:
                    return compareValues(contextValue, conditionValue) < 0;
                case LTE:
                    return compareValues(contextValue, conditionValue) <= 0;
                case IN:
                    return Arrays.asList(conditionValue.split(",")).contains(contextValue.toString());
                case CONTAINS:
                    return contextValue.toString().contains(conditionValue);
                case STARTS_WITH:
                    return contextValue.toString().startsWith(conditionValue);
                case ENDS_WITH:
                    return contextValue.toString().endsWith(conditionValue);
                case IS_NULL:
                    return false;
                case IS_NOT_NULL:
                    return true;
                default:
                    return false;
            }
        } catch (Exception e) {
            log.warn("条件评估失败: metadataCode={}, error={}", metadataCode, e.getMessage());
            return false;
        }
    }

    private int compareValues(Object v1, Object v2) {
        try {
            double d1 = Double.parseDouble(v1.toString());
            double d2 = Double.parseDouble(v2.toString());
            return Double.compare(d1, d2);
        } catch (NumberFormatException e) {
            return v1.toString().compareTo(v2.toString());
        }
    }

    private Object executeAction(RuleAction action, Map<String, Object> context) {
        String config = action.getActionConfig();
        
        if (config == null || config.isEmpty()) {
            return null;
        }
        
        try {
            Serializable compiled = MVEL.compileExpression(config);
            return MVEL.executeExpression(compiled, context);
        } catch (Exception e) {
            log.error("动作执行失败: actionName={}, error={}", action.getActionName(), e.getMessage());
            return null;
        }
    }
}
