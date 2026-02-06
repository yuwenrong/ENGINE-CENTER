package com.example.engine_center.entity.gray;

import com.example.engine_center.common.BaseEntity;
import com.example.engine_center.enums.GrayDimension;
import com.example.engine_center.enums.GrayStatus;
import com.example.engine_center.entity.rule.Rule;
import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 灰度发布实体 - 支持规则的分批次灰度执行
 */
@Getter
@Setter
@Entity
@Table(name = "gray_release")
public class GrayRelease extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rule_id", nullable = false)
    private Rule rule;

    @Column(name = "gray_code", length = 100, unique = true)
    private String grayCode;

    @Column(name = "gray_name", length = 100)
    private String grayName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private GrayStatus status = GrayStatus.PENDING;

    @OneToMany(mappedBy = "grayRelease", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<GrayReleaseCondition> conditions;

    @Column(name = "percentage", nullable = false)
    private Integer percentage = 0;

    @Column(name = "start_time")
    private LocalDateTime startTime;

    @Column(name = "end_time")
    private LocalDateTime endTime;

    @Column(name = "created_by", length = 100)
    private String createdBy;

    @Column(name = "full_released", nullable = false)
    private Boolean fullReleased = false;

    @Column(name = "full_released_at")
    private LocalDateTime fullReleasedAt;

    @Column(name = "full_released_by", length = 100)
    private String fullReleasedBy;
}
