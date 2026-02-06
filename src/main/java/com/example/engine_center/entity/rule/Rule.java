package com.example.engine_center.entity.rule;

import com.example.engine_center.common.BaseEntity;
import com.example.engine_center.enums.RuleStatus;
import com.example.engine_center.entity.template.RuleTemplate;
import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 规则实体 - 业务人员基于元数据+规则模板配置的具体业务规则
 */
@Getter
@Setter
@Entity
@Table(name = "rule")
public class Rule extends BaseEntity {

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 100, unique = true)
    private String code;

    @Column(length = 500)
    private String description;

    @Column(name = "scene_code", length = 100)
    private String sceneCode;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "template_id")
    private RuleTemplate template;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private RuleStatus status = RuleStatus.DRAFT;

    @Column(name = "priority", nullable = false)
    private Integer priority = 0;

    @Column(name = "effective_time")
    private LocalDateTime effectiveTime;

    @Column(name = "expire_time")
    private LocalDateTime expireTime;

    @OneToMany(mappedBy = "rule", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<RuleCondition> conditions;

    @OneToMany(mappedBy = "rule", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<RuleAction> actions;

    @Column(name = "config_data", columnDefinition = "TEXT")
    private String configData;

    @Column(name = "created_by", length = 100)
    private String createdBy;

    @Column(name = "published_by", length = 100)
    private String publishedBy;

    @Column(name = "published_at")
    private LocalDateTime publishedAt;

    @Column(name = "version", nullable = false)
    private Integer version = 1;
}
