package com.example.engine_center.enums;

/**
 * 操作符类型枚举
 */
public enum OperatorType {
    EQ("等于", "=="),
    NE("不等于", "!="),
    GT("大于", ">"),
    GTE("大于等于", ">="),
    LT("小于", "<"),
    LTE("小于等于", "<="),
    IN("包含于", "in"),
    NOT_IN("不包含于", "not in"),
    CONTAINS("包含", "contains"),
    STARTS_WITH("开头是", "startsWith"),
    ENDS_WITH("结尾是", "endsWith"),
    BETWEEN("在区间内", "between"),
    IS_NULL("为空", "is null"),
    IS_NOT_NULL("不为空", "is not null");

    private final String desc;
    private final String symbol;

    OperatorType(String desc, String symbol) {
        this.desc = desc;
        this.symbol = symbol;
    }

    public String getDesc() {
        return desc;
    }

    public String getSymbol() {
        return symbol;
    }
}
