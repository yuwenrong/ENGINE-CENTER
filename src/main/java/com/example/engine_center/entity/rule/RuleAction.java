package com.example.engine_center.entity.rule;

import com.example.engine_center.common.BaseEntity;
import com.example.engine_center.enums.ActionType;
import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * 规则动作实体
 */
@Getter
@Setter
@Entity
@Table(name = "rule_action")
public class RuleAction extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rule_id", nullable = false)
    private Rule rule;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private ActionType actionType;

    @Column(name = "action_name", length = 100)
    private String actionName;

    @Column(name = "action_config", columnDefinition = "TEXT")
    private String actionConfig;

    @Column(name = "sort_order")
    private Integer sortOrder;
}
