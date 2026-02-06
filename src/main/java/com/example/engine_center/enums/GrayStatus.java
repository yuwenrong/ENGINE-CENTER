package com.example.engine_center.enums;

/**
 * 灰度状态枚举
 */
public enum GrayStatus {
    PENDING("待灰度"),
    RUNNING("灰度中"),
    PAUSED("已暂停"),
    FULL_RELEASE("全量发布"),
    TERMINATED("已终止");

    private final String desc;

    GrayStatus(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }
}
