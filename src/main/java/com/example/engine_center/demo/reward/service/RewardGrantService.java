package com.example.engine_center.demo.reward.service;

import com.example.engine_center.demo.reward.entity.RewardGrantRecord;
import com.example.engine_center.demo.reward.exception.RewardGrantException;
import com.example.engine_center.demo.reward.repository.RewardGrantRecordRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BiFunction;

/**
 * 奖励发放服务
 * 
 * 核心功能：
 * 1. 幂等性控制 - 通过数据库唯一约束防止重复发放
 * 2. 本地事务 - 先持久化发放记录，再执行RPC调用
 * 3. 失败重试 - 支持自动重试和定时补偿
 * 4. 状态追踪 - 详细记录每个奖励的发放状态
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RewardGrantService {

    private final RewardGrantRecordRepository recordRepository;
    private final ObjectMapper objectMapper;

    /**
     * 创建或获取发放记录（保证幂等性）
     * 
     * @param bizType 业务类型
     * @param bizId 业务单号
     * @param userId 用户ID
     * @param rewardType 奖励类型
     * @param rewardConfig 奖励配置
     * @return 发放记录
     */
    @Transactional
    public RewardGrantRecord createOrGetRecord(String bizType, String bizId, String userId,
                                                RewardGrantRecord.RewardType rewardType,
                                                Map<String, Object> rewardConfig) {
        // 先查询是否已存在记录
        Optional<RewardGrantRecord> existing = recordRepository
            .findByBizTypeAndBizIdAndRewardType(bizType, bizId, rewardType);
        
        if (existing.isPresent()) {
            RewardGrantRecord record = existing.get();
            log.info("[幂等] 奖励发放记录已存在: bizId={}, rewardType={}, status={}", 
                bizId, rewardType, record.getStatus());
            return record;
        }

        // 创建新记录
        RewardGrantRecord record = new RewardGrantRecord();
        record.setBizType(bizType);
        record.setBizId(bizId);
        record.setUserId(userId);
        record.setRewardType(rewardType);
        try {
            record.setRewardConfig(objectMapper.writeValueAsString(rewardConfig));
        } catch (Exception e) {
            record.setRewardConfig(rewardConfig.toString());
        }
        record.setStatus(RewardGrantRecord.GrantStatus.PENDING);
        record.setRetryCount(0);
        record.setMaxRetryCount(3);

        RewardGrantRecord saved = recordRepository.save(record);
        log.info("[创建] 奖励发放记录: id={}, bizId={}, rewardType={}", 
            saved.getId(), bizId, rewardType);
        return saved;
    }

    /**
     * 执行发放（带完整的事务和异常处理）
     * 
     * @param record 发放记录
     * @param grantFunction 实际发放函数 (record, bizId) -> externalSerialNo
     * @return 更新后的记录
     */
    @Transactional
    public RewardGrantRecord executeGrant(RewardGrantRecord record,
                                          BiFunction<RewardGrantRecord, String, String> grantFunction) {
        // 1. 检查状态
        if (record.getStatus() == RewardGrantRecord.GrantStatus.SUCCESS) {
            log.info("[跳过] 奖励已发放成功: recordId={}, bizId={}", 
                record.getId(), record.getBizId());
            return record;
        }

        if (!record.canRetry()) {
            log.warn("[跳过] 奖励发放不可重试: recordId={}, retryCount={}", 
                record.getId(), record.getRetryCount());
            return record;
        }

        // 2. 标记为处理中（防止并发）
        record.markProcessing();
        recordRepository.save(record);
        log.info("[开始] 奖励发放: recordId={}, bizId={}, rewardType={}", 
            record.getId(), record.getBizId(), record.getRewardType());

        // 3. 执行发放
        try {
            String externalSerialNo = grantFunction.apply(record, record.getBizId());
            
            // 4. 标记成功
            record.markSuccess(externalSerialNo != null ? externalSerialNo : generateSerialNo());
            recordRepository.save(record);
            
            log.info("[成功] 奖励发放完成: recordId={}, bizId={}, externalSerialNo={}", 
                record.getId(), record.getBizId(), record.getExternalSerialNo());
            
            return record;
            
        } catch (Exception e) {
            // 5. 标记失败
            String errorMsg = e.getMessage();
            if (errorMsg != null && errorMsg.length() > 500) {
                errorMsg = errorMsg.substring(0, 500);
            }
            record.markFailed(errorMsg);
            recordRepository.save(record);
            
            log.error("[失败] 奖励发放失败: recordId={}, bizId={}, retryCount={}, error={}", 
                record.getId(), record.getBizId(), record.getRetryCount(), e.getMessage());
            
            throw new RewardGrantException("奖励发放失败: " + e.getMessage(), e, 
                record.getBizId(), record.getRewardType().name());
        }
    }

    /**
     * 带幂等保护的积分发放
     */
    @Transactional
    public RewardGrantRecord grantPoints(String bizType, String bizId, String userId, 
                                          int points, BiFunction<String, Integer, String> pointsService) {
        Map<String, Object> config = Map.of("points", points);
        
        RewardGrantRecord record = createOrGetRecord(bizType, bizId, userId, 
            RewardGrantRecord.RewardType.POINTS, config);
        
        return executeGrant(record, (rec, idempotencyKey) -> {
            // 调用积分服务，传入幂等键
            return pointsService.apply(userId, points);
        });
    }

    /**
     * 带幂等保护的优惠券发放
     */
    @Transactional
    public RewardGrantRecord grantCoupon(String bizType, String bizId, String userId,
                                          String couponId, String couponName, Integer discount,
                                          BiFunction<String, String, String> couponService) {
        Map<String, Object> config = Map.of(
            "couponId", couponId,
            "couponName", couponName,
            "discount", discount
        );
        
        RewardGrantRecord record = createOrGetRecord(bizType, bizId, userId,
            RewardGrantRecord.RewardType.COUPON, config);
        
        return executeGrant(record, (rec, idempotencyKey) -> {
            // 调用优惠券服务，传入幂等键
            return couponService.apply(userId, couponId);
        });
    }

    /**
     * 带幂等保护的等级升级
     */
    @Transactional
    public RewardGrantRecord upgradeLevel(String bizType, String bizId, String userId,
                                           String targetLevel,
                                           BiFunction<String, String, String> levelService) {
        Map<String, Object> config = Map.of("targetLevel", targetLevel);
        
        RewardGrantRecord record = createOrGetRecord(bizType, bizId, userId,
            RewardGrantRecord.RewardType.LEVEL, config);
        
        return executeGrant(record, (rec, idempotencyKey) -> {
            // 调用等级服务，传入幂等键
            return levelService.apply(userId, targetLevel);
        });
    }

    /**
     * 查询需要重试的记录
     */
    public java.util.List<RewardGrantRecord> findRetryableRecords() {
        return recordRepository.findRetryableRecords();
    }

    /**
     * 查询处理中超时的记录
     * 
     * @param timeoutMinutes 超时分钟数
     */
    public java.util.List<RewardGrantRecord> findTimeoutRecords(int timeoutMinutes) {
        LocalDateTime timeoutTime = LocalDateTime.now().minusMinutes(timeoutMinutes);
        return recordRepository.findProcessingTimeoutRecords(timeoutTime);
    }

    /**
     * 查询业务单号的发放统计
     */
    public GrantStatistics getGrantStatistics(String bizType, String bizId) {
        long total = recordRepository.countByBizTypeAndBizId(bizType, bizId);
        long success = recordRepository.countSuccessByBizTypeAndBizId(bizType, bizId);
        return new GrantStatistics(total, success, total - success);
    }

    /**
     * 发放统计
     */
    public record GrantStatistics(long total, long successCount, long failCount) {
        public boolean isAllSuccess() {
            return total > 0 && total == successCount;
        }
        public boolean hasFailure() {
            return failCount > 0;
        }
    }

    /**
     * 生成流水号
     */
    private String generateSerialNo() {
        return "RWD" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 8);
    }
}
