package com.example.engine_center.entity.monitor;

import com.example.engine_center.common.BaseEntity;
import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 异常日志实体 - 规则执行过程中的所有异常
 */
@Getter
@Setter
@Entity
@Table(name = "exception_log")
public class ExceptionLog extends BaseEntity {

    @Column(name = "request_id", length = 100)
    private String requestId;

    @Column(name = "exception_type", length = 200)
    private String exceptionType;

    @Column(name = "exception_message", length = 2000)
    private String exceptionMessage;

    @Column(name = "stack_trace", columnDefinition = "TEXT")
    private String stackTrace;

    @Column(name = "request_data", columnDefinition = "TEXT")
    private String requestData;

    @Column(name = "scene_code", length = 100)
    private String sceneCode;

    @Column(name = "rule_id")
    private Long ruleId;

    @Column(name = "occurred_at")
    private LocalDateTime occurredAt;

    @Column(name = "handled", nullable = false)
    private Boolean handled = false;

    @Column(name = "handled_by", length = 100)
    private String handledBy;

    @Column(name = "handled_at")
    private LocalDateTime handledAt;

    @Column(name = "handle_note", length = 500)
    private String handleNote;
}
