package com.example.engine_center.entity.template;

import com.example.engine_center.common.BaseEntity;
import com.example.engine_center.enums.TemplateType;
import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 规则模板实体 - 封装通用规则场景的模板
 */
@Getter
@Setter
@Entity
@Table(name = "rule_template")
public class RuleTemplate extends BaseEntity {

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 100, unique = true)
    private String code;

    @Column(length = 500)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private TemplateType templateType;

    @Column(name = "scene_code", length = 100)
    private String sceneCode;

    @Column(name = "version", nullable = false)
    private Integer version = 1;

    @Column(name = "status", nullable = false)
    private Boolean status = true;

    @OneToMany(mappedBy = "template", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @OrderBy("sortOrder ASC")
    private List<RuleTemplateMetadata> templateMetadatas;

    @Column(name = "config_schema", columnDefinition = "TEXT")
    private String configSchema;

    @Column(name = "action_schema", columnDefinition = "TEXT")
    private String actionSchema;
}
