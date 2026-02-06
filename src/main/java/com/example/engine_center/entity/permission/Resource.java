package com.example.engine_center.entity.permission;

import com.example.engine_center.common.BaseEntity;
import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * 资源实体 - 权限管理中的资源定义
 */
@Getter
@Setter
@Entity
@Table(name = "resource")
public class Resource extends BaseEntity {

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 100, unique = true)
    private String code;

    @Column(length = 500)
    private String description;

    @Column(name = "resource_type", length = 50)
    private String resourceType;

    @Column(name = "parent_id")
    private Long parentId;

    @Column(name = "sort_order")
    private Integer sortOrder;

    @Column(name = "status", nullable = false)
    private Boolean status = true;
}
