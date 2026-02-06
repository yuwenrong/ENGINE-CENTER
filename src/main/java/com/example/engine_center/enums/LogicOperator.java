package com.example.engine_center.enums;

/**
 * 逻辑运算符
 */
public enum LogicOperator {
    AND("并且"),
    OR("或者"),
    NOT("非");

    private final String desc;

    LogicOperator(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }
}
