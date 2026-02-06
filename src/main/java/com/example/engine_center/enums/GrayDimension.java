package com.example.engine_center.enums;

/**
 * 灰度维度枚举
 */
public enum GrayDimension {
    USER_ID("用户ID"),
    USER_LEVEL("用户等级"),
    USER_REGION("用户地域"),
    USER_TAG("用户标签"),
    TRAFFIC_PERCENTAGE("流量百分比"),
    DEVICE_TYPE("设备类型");

    private final String desc;

    GrayDimension(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }
}
