package com.example.engine_center.demo.reward.entity;

import com.example.engine_center.common.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;

/**
 * 奖励发放记录表
 * 
 * 用于解决分布式一致性问题的核心表：
 * 1. 记录每次发放的详细信息
 * 2. 支持幂等性控制（bizType + bizId + rewardType 唯一）
 * 3. 支持失败重试和补偿
 */
@Getter
@Setter
@Entity
@Table(name = "reward_grant_record", 
    indexes = {
        @Index(name = "idx_biz_user", columnList = "bizType,bizId,userId"),
        @Index(name = "idx_status_retry", columnList = "status,retryCount")
    },
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_biz_reward", columnNames = {"bizType", "bizId", "rewardType"})
    }
)
public class RewardGrantRecord extends BaseEntity {

    /**
     * 业务类型，如：NEW_USER_REWARD
     */
    @Column(nullable = false, length = 32)
    private String bizType;

    /**
     * 业务单号，如：userId_timestamp
     */
    @Column(nullable = false, length = 64)
    private String bizId;

    /**
     * 用户ID
     */
    @Column(nullable = false, length = 64)
    private String userId;

    /**
     * 奖励类型：POINTS-积分, COUPON-优惠券, LEVEL-等级
     */
    @Column(nullable = false, length = 32)
    @Enumerated(EnumType.STRING)
    private RewardType rewardType;

    /**
     * 奖励配置JSON
     * 例如：{"points":100} 或 {"couponId":"CP001","couponName":"新人券"}
     */
    @Column(nullable = false, columnDefinition = "TEXT")
    private String rewardConfig;

    /**
     * 发放状态
     */
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private GrantStatus status = GrantStatus.PENDING;

    /**
     * 重试次数
     */
    @Column(nullable = false)
    private Integer retryCount = 0;

    /**
     * 最大重试次数
     */
    @Column(nullable = false)
    private Integer maxRetryCount = 3;

    /**
     * 错误信息
     */
    @Column(length = 512)
    private String errorMsg;

    /**
     * 外部系统返回的流水号（用于幂等和查询）
     */
    @Column(length = 128)
    private String externalSerialNo;

    /**
     * 奖励类型枚举
     */
    public enum RewardType {
        POINTS,     // 积分
        COUPON,     // 优惠券
        LEVEL       // 等级
    }

    /**
     * 发放状态枚举
     */
    public enum GrantStatus {
        PENDING,    // 待发放
        PROCESSING, // 处理中
        SUCCESS,    // 成功
        FAILED      // 失败（超过重试次数）
    }

    /**
     * 标记为成功
     */
    public void markSuccess(String externalSerialNo) {
        this.status = GrantStatus.SUCCESS;
        this.externalSerialNo = externalSerialNo;
        this.errorMsg = null;
    }

    /**
     * 标记为失败
     */
    public void markFailed(String errorMsg) {
        this.retryCount++;
        this.errorMsg = errorMsg;
        if (this.retryCount >= this.maxRetryCount) {
            this.status = GrantStatus.FAILED;
        } else {
            this.status = GrantStatus.PENDING;
        }
    }

    /**
     * 是否可以重试
     */
    public boolean canRetry() {
        return this.retryCount < this.maxRetryCount && 
               (this.status == GrantStatus.PENDING || this.status == GrantStatus.FAILED);
    }

    /**
     * 标记为处理中
     */
    public void markProcessing() {
        this.status = GrantStatus.PROCESSING;
    }
}
