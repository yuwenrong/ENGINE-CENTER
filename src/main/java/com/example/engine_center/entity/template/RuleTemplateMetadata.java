package com.example.engine_center.entity.template;

import com.example.engine_center.common.BaseEntity;
import com.example.engine_center.entity.metadata.Metadata;
import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * 规则模板与元数据关联实体
 */
@Getter
@Setter
@Entity
@Table(name = "rule_template_metadata")
public class RuleTemplateMetadata extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "template_id", nullable = false)
    private RuleTemplate template;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "metadata_id", nullable = false)
    private Metadata metadata;

    @Column(name = "sort_order")
    private Integer sortOrder;

    @Column(name = "required", nullable = false)
    private Boolean required = false;
}
