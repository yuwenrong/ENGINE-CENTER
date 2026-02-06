package com.example.engine_center.service.template;

import com.example.engine_center.entity.template.RuleTemplate;

import java.util.List;

/**
 * 规则模板服务接口
 */
public interface RuleTemplateService {

    /**
     * 创建规则模板
     */
    RuleTemplate createTemplate(RuleTemplate template);

    /**
     * 更新规则模板
     */
    RuleTemplate updateTemplate(Long id, RuleTemplate template);

    /**
     * 删除规则模板
     */
    void deleteTemplate(Long id);

    /**
     * 根据ID查询规则模板
     */
    RuleTemplate getTemplateById(Long id);

    /**
     * 根据编码查询规则模板
     */
    RuleTemplate getTemplateByCode(String code);

    /**
     * 查询所有规则模板
     */
    List<RuleTemplate> listAllTemplates();

    /**
     * 根据场景编码查询规则模板
     */
    List<RuleTemplate> listTemplatesBySceneCode(String sceneCode);

    /**
     * 下线规则模板
     */
    void offlineTemplate(Long id);
}
