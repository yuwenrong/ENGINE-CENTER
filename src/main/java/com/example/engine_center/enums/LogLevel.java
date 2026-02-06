package com.example.engine_center.enums;

/**
 * 日志级别枚举
 */
public enum LogLevel {
    INFO("信息"),
    WARN("警告"),
    ERROR("错误");

    private final String desc;

    LogLevel(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }
}
