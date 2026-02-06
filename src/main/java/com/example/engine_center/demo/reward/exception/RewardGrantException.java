package com.example.engine_center.demo.reward.exception;

/**
 * 奖励发放异常
 */
public class RewardGrantException extends RuntimeException {

    private final String bizId;
    private final String rewardType;

    public RewardGrantException(String message, String bizId, String rewardType) {
        super(message);
        this.bizId = bizId;
        this.rewardType = rewardType;
    }

    public RewardGrantException(String message, Throwable cause, String bizId, String rewardType) {
        super(message, cause);
        this.bizId = bizId;
        this.rewardType = rewardType;
    }

    public String getBizId() {
        return bizId;
    }

    public String getRewardType() {
        return rewardType;
    }
}
