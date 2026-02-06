package com.example.engine_center.service.rule.impl;

import com.example.engine_center.entity.rule.Rule;
import com.example.engine_center.enums.RuleStatus;
import com.example.engine_center.exception.BusinessException;
import com.example.engine_center.repository.RuleRepository;
import com.example.engine_center.service.rule.RuleService;
import com.example.engine_center.service.version.RuleVersionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RuleServiceImpl implements RuleService {

    private final RuleRepository ruleRepository;
    private final RuleVersionService versionService;

    @Override
    @Transactional
    public Rule createRule(Rule rule) {
        if (ruleRepository.existsByCodeAndDeletedFalse(rule.getCode())) {
            throw new BusinessException("规则编码已存在");
        }
        rule.setStatus(RuleStatus.DRAFT);
        rule.setVersion(1);
        Rule saved = ruleRepository.save(rule);
        
        // 创建初始版本
        versionService.createVersion(saved, "创建规则");
        
        return saved;
    }

    @Override
    @Transactional
    public Rule updateRule(Long id, Rule rule) {
        Rule existing = ruleRepository.findById(id)
                .orElseThrow(() -> new BusinessException("规则不存在"));
        
        if (existing.getStatus() == RuleStatus.PUBLISHED) {
            throw new BusinessException("已发布的规则不能直接修改，请先下线");
        }
        
        existing.setName(rule.getName());
        existing.setDescription(rule.getDescription());
        existing.setSceneCode(rule.getSceneCode());
        existing.setPriority(rule.getPriority());
        existing.setEffectiveTime(rule.getEffectiveTime());
        existing.setExpireTime(rule.getExpireTime());
        existing.setConfigData(rule.getConfigData());
        
        return ruleRepository.save(existing);
    }

    @Override
    @Transactional
    public void deleteRule(Long id) {
        Rule rule = ruleRepository.findById(id)
                .orElseThrow(() -> new BusinessException("规则不存在"));
        
        if (rule.getStatus() == RuleStatus.PUBLISHED) {
            throw new BusinessException("已发布的规则不能删除，请先下线");
        }
        
        rule.setDeleted(true);
        ruleRepository.save(rule);
    }

    @Override
    public Rule getRuleById(Long id) {
        return ruleRepository.findById(id)
                .filter(r -> !r.getDeleted())
                .orElseThrow(() -> new BusinessException("规则不存在"));
    }

    @Override
    public Rule getRuleByCode(String code) {
        return ruleRepository.findByCodeAndDeletedFalse(code)
                .orElseThrow(() -> new BusinessException("规则不存在"));
    }

    @Override
    public List<Rule> listAllRules() {
        return ruleRepository.findByDeletedFalse();
    }

    @Override
    public List<Rule> listRulesBySceneCodeAndStatus(String sceneCode, RuleStatus status) {
        return ruleRepository.findBySceneCodeAndStatusAndDeletedFalse(sceneCode, status);
    }

    @Override
    @Transactional
    public void publishRule(Long id, String operator) {
        Rule rule = getRuleById(id);
        
        rule.setStatus(RuleStatus.PUBLISHED);
        rule.setPublishedBy(operator);
        rule.setPublishedAt(LocalDateTime.now());
        
        ruleRepository.save(rule);
        versionService.publishVersion(rule.getId(), rule.getVersion(), operator);
    }

    @Override
    @Transactional
    public void offlineRule(Long id, String operator) {
        Rule rule = getRuleById(id);
        rule.setStatus(RuleStatus.OFFLINE);
        ruleRepository.save(rule);
    }
}
