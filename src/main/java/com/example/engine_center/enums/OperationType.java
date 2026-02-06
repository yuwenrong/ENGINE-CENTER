package com.example.engine_center.enums;

/**
 * 操作类型枚举
 */
public enum OperationType {
    CREATE("创建"),
    UPDATE("更新"),
    DELETE("删除"),
    PUBLISH("发布"),
    OFFLINE("下线"),
    ROLLBACK("回滚"),
    GRAY_START("开始灰度"),
    GRAY_PAUSE("暂停灰度"),
    GRAY_RESUME("继续灰度"),
    GRAY_FULL("全量发布"),
    LOGIN("登录"),
    LOGOUT("登出");

    private final String desc;

    OperationType(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }
}
