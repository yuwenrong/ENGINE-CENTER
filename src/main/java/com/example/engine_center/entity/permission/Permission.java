package com.example.engine_center.entity.permission;

import com.example.engine_center.common.BaseEntity;
import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * 权限实体 - 角色-权限-资源三级模型中的权限定义
 */
@Getter
@Setter
@Entity
@Table(name = "permission")
public class Permission extends BaseEntity {

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 100, unique = true)
    private String code;

    @Column(length = 500)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "resource_id", nullable = false)
    private Resource resource;

    @Column(name = "action", length = 50)
    private String action;
}
