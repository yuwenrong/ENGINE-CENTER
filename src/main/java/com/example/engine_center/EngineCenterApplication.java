package com.example.engine_center;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 规则中心系统 - Engine Center Application
 * 
 * 覆盖「规则配置-解析-匹配-执行-监控」全生命周期
 * 
 * 八大核心模块：
 * 1. 元数据管理模块 - 定义规则的基础维度、数据类型、枚举值
 * 2. 规则模板管理模块 - 封装通用规则场景的模板
 * 3. 规则配置模块 - 业务人员配置具体业务规则
 * 4. 版本管理模块 - 记录规则变更，支持版本回滚和对比
 * 5. 灰度发布模块 - 支持规则的分批次灰度执行
 * 6. 规则引擎模块 - 规则解析、匹配、执行的核心
 * 7. 权限管理模块 - 管控管理端的操作权限
 * 8. 监控日志模块 - 覆盖规则全生命周期的监控和日志
 */
@SpringBootApplication
public class EngineCenterApplication {

    public static void main(String[] args) {
        SpringApplication.run(EngineCenterApplication.class, args);
    }
}
