package com.example.engine_center.entity.gray;

import com.example.engine_center.common.BaseEntity;
import com.example.engine_center.enums.GrayDimension;
import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * 灰度发布条件实体
 */
@Getter
@Setter
@Entity
@Table(name = "gray_release_condition")
public class GrayReleaseCondition extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "gray_release_id", nullable = false)
    private GrayRelease grayRelease;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private GrayDimension dimension;

    @Column(name = "dimension_value", columnDefinition = "TEXT")
    private String dimensionValue;

    @Column(name = "operator", length = 50)
    private String operator;
}
