package com.example.engine_center.service.version.impl;

import com.example.engine_center.entity.rule.Rule;
import com.example.engine_center.entity.version.RuleVersion;
import com.example.engine_center.enums.RuleStatus;
import com.example.engine_center.exception.BusinessException;
import com.example.engine_center.repository.RuleVersionRepository;
import com.example.engine_center.service.version.RuleVersionService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class RuleVersionServiceImpl implements RuleVersionService {

    private final RuleVersionRepository versionRepository;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public RuleVersion createVersion(Rule rule, String changeLog) {
        Integer latestVersion = getLatestVersionNumber(rule.getId());
        
        RuleVersion version = new RuleVersion();
        version.setRule(rule);
        version.setVersionNumber(latestVersion + 1);
        version.setStatus(RuleStatus.DRAFT);
        version.setChangeLog(changeLog);
        
        try {
            version.setRuleData(objectMapper.writeValueAsString(rule));
        } catch (JsonProcessingException e) {
            throw new BusinessException("序列化规则数据失败");
        }
        
        return versionRepository.save(version);
    }

    @Override
    public List<RuleVersion> listVersionsByRuleId(Long ruleId) {
        return versionRepository.findByRuleIdOrderByVersionNumberDesc(ruleId);
    }

    @Override
    public RuleVersion getVersion(Long ruleId, Integer versionNumber) {
        return versionRepository.findByRuleIdAndVersionNumber(ruleId, versionNumber)
                .orElseThrow(() -> new BusinessException("版本不存在"));
    }

    @Override
    @Transactional
    public void publishVersion(Long ruleId, Integer versionNumber, String operator) {
        RuleVersion version = getVersion(ruleId, versionNumber);
        version.setStatus(RuleStatus.PUBLISHED);
        version.setPublishedBy(operator);
        version.setPublishedAt(LocalDateTime.now());
        versionRepository.save(version);
    }

    @Override
    @Transactional
    public void rollbackVersion(Long ruleId, Integer versionNumber, String operator, String reason) {
        RuleVersion version = getVersion(ruleId, versionNumber);
        
        if (version.getStatus() != RuleStatus.PUBLISHED) {
            throw new BusinessException("只能回滚已发布的版本");
        }
        
        version.setRolledBack(true);
        version.setRolledBackAt(LocalDateTime.now());
        version.setRolledBackBy(operator);
        version.setRollbackReason(reason);
        version.setStatus(RuleStatus.ROLLED_BACK);
        
        versionRepository.save(version);
    }

    @Override
    public String compareVersions(Long ruleId, Integer version1, Integer version2) {
        RuleVersion v1 = getVersion(ruleId, version1);
        RuleVersion v2 = getVersion(ruleId, version2);
        
        // 简单对比，返回差异说明
        StringBuilder diff = new StringBuilder();
        diff.append("版本").append(version1).append("与版本").append(version2).append("对比:\n");
        
        if (!v1.getStatus().equals(v2.getStatus())) {
            diff.append("- 状态不同: ").append(v1.getStatus().getDesc())
                .append(" vs ").append(v2.getStatus().getDesc()).append("\n");
        }
        
        if (v1.getChangeLog() != null && !v1.getChangeLog().equals(v2.getChangeLog())) {
            diff.append("- 变更说明不同\n");
        }
        
        return diff.toString();
    }

    @Override
    public Integer getLatestVersionNumber(Long ruleId) {
        return versionRepository.findTopByRuleIdOrderByVersionNumberDesc(ruleId)
                .map(RuleVersion::getVersionNumber)
                .orElse(0);
    }
}
