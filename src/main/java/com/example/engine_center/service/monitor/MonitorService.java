package com.example.engine_center.service.monitor;

import java.util.Map;

/**
 * 监控服务接口
 */
public interface MonitorService {

    /**
     * 获取规则统计
     */
    Map<String, Object> getRuleStatistics();

    /**
     * 获取执行统计
     */
    Map<String, Object> getExecutionStatistics();

    /**
     * 获取异常统计
     */
    Map<String, Object> getExceptionStatistics();

    /**
     * 获取业务效果统计
     */
    Map<String, Object> getBusinessEffectStatistics(String sceneCode);
}
