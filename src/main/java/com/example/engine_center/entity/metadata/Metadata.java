package com.example.engine_center.entity.metadata;

import com.example.engine_center.common.BaseEntity;
import com.example.engine_center.enums.DataType;
import com.example.engine_center.enums.MetadataCategory;
import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 元数据实体 - 定义规则的基础维度、数据类型、枚举值
 */
@Getter
@Setter
@Entity
@Table(name = "metadata")
public class Metadata extends BaseEntity {

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 100, unique = true)
    private String code;

    @Column(length = 500)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private MetadataCategory category;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private DataType dataType;

    @Column(name = "scene_code", length = 100)
    private String sceneCode;

    @OneToMany(mappedBy = "metadata", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<MetadataEnumValue> enumValues;

    @Column(name = "default_value")
    private String defaultValue;

    @Column(name = "validation_rule", length = 500)
    private String validationRule;

    @Column(name = "required", nullable = false)
    private Boolean required = false;
}
