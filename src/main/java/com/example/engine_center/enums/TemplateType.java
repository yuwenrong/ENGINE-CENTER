package com.example.engine_center.enums;

/**
 * 规则模板类型
 */
public enum TemplateType {
    BASIC("基础模板"),
    CUSTOM("自定义模板");

    private final String desc;

    TemplateType(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }
}
