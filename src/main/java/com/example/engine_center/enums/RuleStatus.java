package com.example.engine_center.enums;

/**
 * 规则状态枚举
 */
public enum RuleStatus {
    DRAFT("草稿"),
    PENDING("待发布"),
    PUBLISHED("已发布"),
    OFFLINE("已下线"),
    ROLLED_BACK("已回滚");

    private final String desc;

    RuleStatus(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }
}
