package com.example.engine_center.entity.version;

import com.example.engine_center.common.BaseEntity;
import com.example.engine_center.enums.RuleStatus;
import com.example.engine_center.entity.rule.Rule;
import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 规则版本实体 - 记录规则的所有变更记录
 */
@Getter
@Setter
@Entity
@Table(name = "rule_version")
public class RuleVersion extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rule_id", nullable = false)
    private Rule rule;

    @Column(name = "version_number", nullable = false)
    private Integer versionNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private RuleStatus status;

    @Column(name = "rule_data", columnDefinition = "LONGTEXT")
    private String ruleData;

    @Column(name = "change_log", length = 1000)
    private String changeLog;

    @Column(name = "created_by", length = 100)
    private String createdBy;

    @Column(name = "published_by", length = 100)
    private String publishedBy;

    @Column(name = "published_at")
    private LocalDateTime publishedAt;

    @Column(name = "rolled_back", nullable = false)
    private Boolean rolledBack = false;

    @Column(name = "rolled_back_at")
    private LocalDateTime rolledBackAt;

    @Column(name = "rolled_back_by", length = 100)
    private String rolledBackBy;

    @Column(name = "rollback_reason", length = 500)
    private String rollbackReason;
}
