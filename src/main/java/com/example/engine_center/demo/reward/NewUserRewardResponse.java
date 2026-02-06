package com.example.engine_center.demo.reward;

import com.example.engine_center.service.engine.RuleExecuteResult;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * 新用户奖励发放响应
 * 封装奖励发放结果
 */
@Data
@Builder
public class NewUserRewardResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 是否发放成功
     */
    private boolean success;

    /**
     * 用户ID
     */
    private String userId;

    /**
     * 发放的总积分
     */
    private Integer pointsGranted;

    /**
     * 发放的优惠券列表
     */
    private List<CouponInfo> couponsGranted;

    /**
     * 等级变更信息
     */
    private LevelChangeInfo levelChange;

    /**
     * 匹配到的规则列表
     */
    private List<MatchedRuleInfo> matchedRules;

    /**
     * 原始规则执行结果
     */
    private List<RuleExecuteResult> executeResults;

    /**
     * 错误信息
     */
    private String errorMessage;

    /**
     * 业务单号（用于幂等性控制和查询）
     */
    private String bizId;

    /**
     * 发放详情（各类型奖励的发放状态）
     */
    private Map<String, Object> grantDetails;

    /**
     * 执行耗时(毫秒)
     */
    private Long executionTimeMs;

    /**
     * 优惠券信息
     */
    @Data
    @Builder
    public static class CouponInfo implements Serializable {
        private static final long serialVersionUID = 1L;
        
        private String couponId;
        private String couponName;
        private Integer discount;
        private String reason;
    }

    /**
     * 等级变更信息
     */
    @Data
    @Builder
    public static class LevelChangeInfo implements Serializable {
        private static final long serialVersionUID = 1L;
        
        private String oldLevel;
        private String newLevel;
        private String reason;
    }

    /**
     * 匹配规则信息
     */
    @Data
    @Builder
    public static class MatchedRuleInfo implements Serializable {
        private static final long serialVersionUID = 1L;
        
        private Long ruleId;
        private String ruleCode;
        private String ruleName;
        private Integer priority;
        private Map<String, Object> actionResults;
    }
}
