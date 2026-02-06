package com.example.engine_center.repository;

import com.example.engine_center.entity.monitor.ExceptionLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ExceptionLogRepository extends JpaRepository<ExceptionLog, Long>, JpaSpecificationExecutor<ExceptionLog> {

    List<ExceptionLog> findByHandledFalse();

    List<ExceptionLog> findByOccurredAtBetween(LocalDateTime start, LocalDateTime end);

    long countByHandledFalse();
}
