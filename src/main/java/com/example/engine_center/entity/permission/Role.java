package com.example.engine_center.entity.permission;

import com.example.engine_center.common.BaseEntity;
import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 角色实体 - 权限管理中的角色定义
 */
@Getter
@Setter
@Entity
@Table(name = "role")
public class Role extends BaseEntity {

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 100, unique = true)
    private String code;

    @Column(length = 500)
    private String description;

    @Column(name = "status", nullable = false)
    private Boolean status = true;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "role_permission",
        joinColumns = @JoinColumn(name = "role_id"),
        inverseJoinColumns = @JoinColumn(name = "permission_id")
    )
    private List<Permission> permissions;
}
