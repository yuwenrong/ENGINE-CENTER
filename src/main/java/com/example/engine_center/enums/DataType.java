package com.example.engine_center.enums;

/**
 * 数据类型枚举
 */
public enum DataType {
    STRING("字符串"),
    INTEGER("整数"),
    DECIMAL("小数"),
    BOOLEAN("布尔"),
    ENUM("枚举"),
    DATETIME("日期时间"),
    JSON("JSON");

    private final String desc;

    DataType(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }
}
