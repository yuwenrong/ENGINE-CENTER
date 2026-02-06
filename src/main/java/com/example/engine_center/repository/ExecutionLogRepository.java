package com.example.engine_center.repository;

import com.example.engine_center.entity.monitor.ExecutionLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ExecutionLogRepository extends JpaRepository<ExecutionLog, Long>, JpaSpecificationExecutor<ExecutionLog> {

    Optional<ExecutionLog> findByRequestId(String requestId);

    List<ExecutionLog> findByUserIdAndExecutedAtBetween(String userId, LocalDateTime start, LocalDateTime end);

    List<ExecutionLog> findBySceneCodeAndExecutedAtBetween(String sceneCode, LocalDateTime start, LocalDateTime end);
}
