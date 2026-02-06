package com.example.engine_center.entity.permission;

import com.example.engine_center.common.BaseEntity;
import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * 用户角色关联实体
 */
@Getter
@Setter
@Entity
@Table(name = "user_role")
public class UserRole extends BaseEntity {

    @Column(name = "user_id", nullable = false, length = 100)
    private String userId;

    @Column(name = "username", length = 100)
    private String username;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "role_id", nullable = false)
    private Role role;
}
