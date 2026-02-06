package com.example.engine_center.demo.reward.repository;

import com.example.engine_center.demo.reward.entity.RewardGrantRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 奖励发放记录数据访问层
 */
@Repository
public interface RewardGrantRecordRepository extends JpaRepository<RewardGrantRecord, Long> {

    /**
     * 根据业务类型、业务单号、奖励类型查询记录（用于幂等性检查）
     */
    Optional<RewardGrantRecord> findByBizTypeAndBizIdAndRewardType(
            String bizType, String bizId, RewardGrantRecord.RewardType rewardType);

    /**
     * 根据业务类型和业务单号查询所有记录
     */
    List<RewardGrantRecord> findByBizTypeAndBizId(String bizType, String bizId);

    /**
     * 查询待重试的记录
     * 状态为PENDING或FAILED且重试次数小于最大重试次数
     */
    @Query("SELECT r FROM RewardGrantRecord r WHERE r.status IN ('PENDING', 'FAILED') " +
           "AND r.retryCount < r.maxRetryCount ORDER BY r.createdAt ASC")
    List<RewardGrantRecord> findRetryableRecords();

    /**
     * 查询处理中超时的记录（用于兜底）
     * 状态为PROCESSING且创建时间超过N分钟
     */
    @Query("SELECT r FROM RewardGrantRecord r WHERE r.status = 'PROCESSING' " +
           "AND r.updatedAt < :timeoutTime ORDER BY r.updatedAt ASC")
    List<RewardGrantRecord> findProcessingTimeoutRecords(@Param("timeoutTime") LocalDateTime timeoutTime);

    /**
     * 统计某业务单号的成功记录数
     */
    @Query("SELECT COUNT(r) FROM RewardGrantRecord r WHERE r.bizType = :bizType " +
           "AND r.bizId = :bizId AND r.status = 'SUCCESS'")
    long countSuccessByBizTypeAndBizId(@Param("bizType") String bizType, @Param("bizId") String bizId);

    /**
     * 统计某业务单号的总记录数
     */
    long countByBizTypeAndBizId(String bizType, String bizId);
}
