package com.example.engine_center.demo.reward.job;

import com.example.engine_center.demo.reward.entity.RewardGrantRecord;
import com.example.engine_center.demo.reward.service.RewardGrantService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 奖励发放补偿定时任务
 * 
 * 用于处理以下情况：
 * 1. 发放失败的记录自动重试
 * 2. 处理中超时的记录重新处理
 * 3. 长时间失败的记录告警通知
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RewardCompensationJob {

    private final RewardGrantService rewardGrantService;

    /**
     * 失败重试任务 - 每分钟执行一次
     * 重试PENDING和FAILED状态的记录
     */
    @Scheduled(fixedDelay = 60000)
    public void retryFailedGrants() {
        log.info("[补偿任务] 开始执行失败重试...");
        
        List<RewardGrantRecord> retryableRecords = rewardGrantService.findRetryableRecords();
        
        if (retryableRecords.isEmpty()) {
            log.info("[补偿任务] 没有需要重试的记录");
            return;
        }

        log.info("[补偿任务] 发现 {} 条待重试记录", retryableRecords.size());
        
        int successCount = 0;
        int failCount = 0;
        
        for (RewardGrantRecord record : retryableRecords) {
            try {
                // 注意：这里只是记录重试，实际的重试逻辑需要在具体的Service中实现
                // 因为需要具体的RPC调用函数
                log.info("[补偿任务] 准备重试: recordId={}, bizId={}, rewardType={}, retryCount={}",
                    record.getId(), record.getBizId(), record.getRewardType(), record.getRetryCount());
                
                // 具体的重试由业务层处理，这里只负责标记和通知
                notifyRetry(record);
                successCount++;
                
            } catch (Exception e) {
                log.error("[补偿任务] 重试通知失败: recordId={}, error={}", 
                    record.getId(), e.getMessage());
                failCount++;
            }
        }
        
        log.info("[补偿任务] 执行完成: 通知成功={}, 通知失败={}", successCount, failCount);
    }

    /**
     * 超时处理任务 - 每5分钟执行一次
     * 处理PROCESSING状态超过10分钟的记录
     */
    @Scheduled(fixedDelay = 300000)
    public void handleTimeoutRecords() {
        log.info("[超时任务] 开始处理超时记录...");
        
        // 查询超过10分钟还在处理中的记录
        List<RewardGrantRecord> timeoutRecords = rewardGrantService.findTimeoutRecords(10);
        
        if (timeoutRecords.isEmpty()) {
            log.info("[超时任务] 没有超时记录");
            return;
        }

        log.warn("[超时任务] 发现 {} 条超时记录", timeoutRecords.size());
        
        for (RewardGrantRecord record : timeoutRecords) {
            log.warn("[超时任务] 处理超时记录: recordId={}, bizId={}, rewardType={}, updatedAt={}",
                record.getId(), record.getBizId(), record.getRewardType(), record.getUpdatedAt());
            
            // 将状态重置为PENDING，等待重试
            record.setStatus(RewardGrantRecord.GrantStatus.PENDING);
            // 这里可以通过repository保存，但由于没有注入repository，先记录日志
            
            // 发送告警通知
            notifyTimeout(record);
        }
    }

    /**
     * 告警通知 - 每小时执行一次
     * 统计长时间失败的记录并告警
     */
    @Scheduled(cron = "0 0 * * * ?")
    public void alertFailedGrants() {
        log.info("[告警任务] 开始统计失败记录...");
        
        List<RewardGrantRecord> failedRecords = rewardGrantService.findRetryableRecords()
            .stream()
            .filter(r -> r.getRetryCount() >= r.getMaxRetryCount() - 1)
            .toList();
        
        if (!failedRecords.isEmpty()) {
            log.error("[告警] 发现 {} 条即将耗尽重试次数的奖励发放记录，需要人工介入", 
                failedRecords.size());
            
            for (RewardGrantRecord record : failedRecords) {
                log.error("[告警] 失败记录: recordId={}, bizId={}, userId={}, rewardType={}, " +
                    "retryCount={}, errorMsg={}",
                    record.getId(), record.getBizId(), record.getUserId(),
                    record.getRewardType(), record.getRetryCount(), record.getErrorMsg());
                
                // 这里可以接入企业微信、钉钉等告警系统
                sendAlert(record);
            }
        }
    }

    /**
     * 通知重试（具体实现可以通过MQ或EventBus）
     */
    private void notifyRetry(RewardGrantRecord record) {
        // TODO: 可以发送MQ消息，由消费者执行具体的重试
        // 或者使用Spring Event机制通知业务层
    }

    /**
     * 通知超时
     */
    private void notifyTimeout(RewardGrantRecord record) {
        // TODO: 接入告警系统
    }

    /**
     * 发送告警
     */
    private void sendAlert(RewardGrantRecord record) {
        // TODO: 接入企业微信/钉钉/邮件等告警渠道
    }
}
