package com.example.engine_center.service.engine;

import com.example.engine_center.entity.rule.Rule;

import java.util.List;
import java.util.Map;

/**
 * 规则引擎服务接口
 */
public interface RuleEngineService {

    /**
     * 执行规则匹配
     * @param sceneCode 场景编码
     * @param context 上下文数据
     * @return 匹配的规则列表
     */
    List<Rule> matchRules(String sceneCode, Map<String, Object> context);

    /**
     * 执行单个规则
     * @param rule 规则
     * @param context 上下文数据
     * @return 执行结果
     */
    RuleExecuteResult executeRule(Rule rule, Map<String, Object> context);

    /**
     * 执行规则流程
     * @param sceneCode 场景编码
     * @param context 上下文数据
     * @return 执行结果列表
     */
    List<RuleExecuteResult> execute(String sceneCode, Map<String, Object> context);

    /**
     * 降级执行
     * @param sceneCode 场景编码
     * @param context 上下文数据
     * @return 默认执行结果
     */
    List<RuleExecuteResult> fallbackExecute(String sceneCode, Map<String, Object> context);
}
