package com.example.engine_center.entity.monitor;

import com.example.engine_center.common.BaseEntity;
import com.example.engine_center.enums.OperationType;
import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * 操作日志实体 - 管理端所有操作记录
 */
@Getter
@Setter
@Entity
@Table(name = "operation_log")
public class OperationLog extends BaseEntity {

    @Column(name = "user_id", length = 100)
    private String userId;

    @Column(name = "username", length = 100)
    private String username;

    @Enumerated(EnumType.STRING)
    @Column(name = "operation_type", length = 50)
    private OperationType operationType;

    @Column(name = "module", length = 100)
    private String module;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "target_id", length = 100)
    private String targetId;

    @Column(name = "target_type", length = 50)
    private String targetType;

    @Column(name = "old_value", columnDefinition = "TEXT")
    private String oldValue;

    @Column(name = "new_value", columnDefinition = "TEXT")
    private String newValue;

    @Column(name = "ip_address", length = 100)
    private String ipAddress;

    @Column(name = "user_agent", length = 500)
    private String userAgent;
}
