package com.example.engine_center.enums;

/**
 * 规则动作类型枚举
 */
public enum ActionType {
    DISCOUNT("折扣"),
    REDUCE_AMOUNT("减额"),
    GIVE_COUPON("赠送优惠券"),
    GIVE_POINTS("赠送积分"),
    UPGRADE_LEVEL("升级等级"),
    SEND_MESSAGE("发送消息"),
    CUSTOM("自定义动作");

    private final String desc;

    ActionType(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }
}
