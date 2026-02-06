package com.example.engine_center.service.rule;

import com.example.engine_center.entity.rule.Rule;
import com.example.engine_center.enums.RuleStatus;

import java.util.List;

/**
 * 规则配置服务接口
 */
public interface RuleService {

    /**
     * 创建规则
     */
    Rule createRule(Rule rule);

    /**
     * 更新规则
     */
    Rule updateRule(Long id, Rule rule);

    /**
     * 删除规则
     */
    void deleteRule(Long id);

    /**
     * 根据ID查询规则
     */
    Rule getRuleById(Long id);

    /**
     * 根据编码查询规则
     */
    Rule getRuleByCode(String code);

    /**
     * 查询所有规则
     */
    List<Rule> listAllRules();

    /**
     * 根据场景编码和状态查询规则
     */
    List<Rule> listRulesBySceneCodeAndStatus(String sceneCode, RuleStatus status);

    /**
     * 发布规则
     */
    void publishRule(Long id, String operator);

    /**
     * 下线规则
     */
    void offlineRule(Long id, String operator);
}
