package com.example.engine_center.entity.metadata;

import com.example.engine_center.common.BaseEntity;
import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * 元数据枚举值实体
 */
@Getter
@Setter
@Entity
@Table(name = "metadata_enum_value")
public class MetadataEnumValue extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "metadata_id", nullable = false)
    private Metadata metadata;

    @Column(nullable = false, length = 100)
    private String label;

    @Column(nullable = false, length = 100)
    private String value;

    @Column(name = "sort_order")
    private Integer sortOrder;
}
