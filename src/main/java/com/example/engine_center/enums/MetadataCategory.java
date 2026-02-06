package com.example.engine_center.enums;

/**
 * 元数据分类枚举
 */
public enum MetadataCategory {
    USER("用户维度"),
    PRODUCT("商品维度"),
    ORDER("订单维度"),
    DEVICE("设备维度"),
    ACTIVITY("活动维度"),
    OTHER("其他维度");

    private final String desc;

    MetadataCategory(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }
}
