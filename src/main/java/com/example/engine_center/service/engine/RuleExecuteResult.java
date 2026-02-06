package com.example.engine_center.service.engine;

import lombok.Builder;
import lombok.Data;

import java.util.Map;

/**
 * 规则执行结果
 */
@Data
@Builder
public class RuleExecuteResult {

    /**
     * 规则ID
     */
    private Long ruleId;

    /**
     * 规则编码
     */
    private String ruleCode;

    /**
     * 规则名称
     */
    private String ruleName;

    /**
     * 是否匹配成功
     */
    private boolean matched;

    /**
     * 是否执行成功
     */
    private boolean success;

    /**
     * 动作结果
     */
    private Map<String, Object> actionResults;

    /**
     * 错误信息
     */
    private String errorMessage;

    /**
     * 执行耗时(毫秒)
     */
    private Long executionTimeMs;
}
