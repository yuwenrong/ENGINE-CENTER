package com.example.engine_center.entity.monitor;

import com.example.engine_center.common.BaseEntity;
import com.example.engine_center.enums.LogLevel;
import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 规则执行日志实体 - C端每一次规则执行的详细记录
 */
@Getter
@Setter
@Entity
@Table(name = "execution_log")
public class ExecutionLog extends BaseEntity {

    @Column(name = "request_id", length = 100, unique = true)
    private String requestId;

    @Column(name = "user_id", length = 100)
    private String userId;

    @Column(name = "scene_code", length = 100)
    private String sceneCode;

    @Column(name = "rule_id")
    private Long ruleId;

    @Column(name = "rule_code", length = 100)
    private String ruleCode;

    @Column(name = "rule_name", length = 100)
    private String ruleName;

    @Column(name = "request_data", columnDefinition = "TEXT")
    private String requestData;

    @Column(name = "matched", nullable = false)
    private Boolean matched = false;

    @Column(name = "action_result", columnDefinition = "TEXT")
    private String actionResult;

    @Enumerated(EnumType.STRING)
    @Column(name = "log_level", length = 20)
    private LogLevel logLevel = LogLevel.INFO;

    @Column(name = "error_message", length = 1000)
    private String errorMessage;

    @Column(name = "execution_time_ms")
    private Long executionTimeMs;

    @Column(name = "executed_at")
    private LocalDateTime executedAt;
}
