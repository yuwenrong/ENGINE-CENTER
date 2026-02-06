package com.example.engine_center.service.template.impl;

import com.example.engine_center.entity.template.RuleTemplate;
import com.example.engine_center.exception.BusinessException;
import com.example.engine_center.repository.RuleTemplateRepository;
import com.example.engine_center.service.template.RuleTemplateService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RuleTemplateServiceImpl implements RuleTemplateService {

    private final RuleTemplateRepository templateRepository;

    @Override
    @Transactional
    public RuleTemplate createTemplate(RuleTemplate template) {
        if (templateRepository.findByCodeAndDeletedFalse(template.getCode()).isPresent()) {
            throw new BusinessException("模板编码已存在");
        }
        return templateRepository.save(template);
    }

    @Override
    @Transactional
    public RuleTemplate updateTemplate(Long id, RuleTemplate template) {
        RuleTemplate existing = templateRepository.findById(id)
                .orElseThrow(() -> new BusinessException("规则模板不存在"));
        
        existing.setName(template.getName());
        existing.setDescription(template.getDescription());
        existing.setSceneCode(template.getSceneCode());
        existing.setConfigSchema(template.getConfigSchema());
        existing.setActionSchema(template.getActionSchema());
        existing.setVersion(existing.getVersion() + 1);
        
        return templateRepository.save(existing);
    }

    @Override
    @Transactional
    public void deleteTemplate(Long id) {
        RuleTemplate template = templateRepository.findById(id)
                .orElseThrow(() -> new BusinessException("规则模板不存在"));
        template.setDeleted(true);
        templateRepository.save(template);
    }

    @Override
    public RuleTemplate getTemplateById(Long id) {
        return templateRepository.findById(id)
                .filter(t -> !t.getDeleted())
                .orElseThrow(() -> new BusinessException("规则模板不存在"));
    }

    @Override
    public RuleTemplate getTemplateByCode(String code) {
        return templateRepository.findByCodeAndDeletedFalse(code)
                .orElseThrow(() -> new BusinessException("规则模板不存在"));
    }

    @Override
    public List<RuleTemplate> listAllTemplates() {
        return templateRepository.findByDeletedFalse();
    }

    @Override
    public List<RuleTemplate> listTemplatesBySceneCode(String sceneCode) {
        return templateRepository.findBySceneCodeAndDeletedFalse(sceneCode);
    }

    @Override
    @Transactional
    public void offlineTemplate(Long id) {
        RuleTemplate template = getTemplateById(id);
        template.setStatus(false);
        templateRepository.save(template);
    }
}
