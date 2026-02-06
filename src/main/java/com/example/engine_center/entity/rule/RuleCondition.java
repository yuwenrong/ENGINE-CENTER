package com.example.engine_center.entity.rule;

import com.example.engine_center.common.BaseEntity;
import com.example.engine_center.enums.LogicOperator;
import com.example.engine_center.enums.OperatorType;
import com.example.engine_center.entity.metadata.Metadata;
import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * 规则条件实体
 */
@Getter
@Setter
@Entity
@Table(name = "rule_condition")
public class RuleCondition extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rule_id", nullable = false)
    private Rule rule;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "metadata_id", nullable = false)
    private Metadata metadata;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private OperatorType operator;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private LogicOperator logicOperator = LogicOperator.AND;

    @Column(name = "value", columnDefinition = "TEXT")
    private String value;

    @Column(name = "value2", columnDefinition = "TEXT")
    private String value2;

    @Column(name = "sort_order")
    private Integer sortOrder;

    @Column(name = "parent_id")
    private Long parentId;
}
