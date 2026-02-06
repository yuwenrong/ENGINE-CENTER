package com.example.engine_center.service.version;

import com.example.engine_center.entity.rule.Rule;
import com.example.engine_center.entity.version.RuleVersion;

import java.util.List;

/**
 * 规则版本管理服务接口
 */
public interface RuleVersionService {

    /**
     * 创建新版本
     */
    RuleVersion createVersion(Rule rule, String changeLog);

    /**
     * 获取规则的所有版本
     */
    List<RuleVersion> listVersionsByRuleId(Long ruleId);

    /**
     * 获取指定版本
     */
    RuleVersion getVersion(Long ruleId, Integer versionNumber);

    /**
     * 发布版本
     */
    void publishVersion(Long ruleId, Integer versionNumber, String operator);

    /**
     * 回滚到指定版本
     */
    void rollbackVersion(Long ruleId, Integer versionNumber, String operator, String reason);

    /**
     * 对比两个版本
     */
    String compareVersions(Long ruleId, Integer version1, Integer version2);

    /**
     * 获取最新版本号
     */
    Integer getLatestVersionNumber(Long ruleId);
}
