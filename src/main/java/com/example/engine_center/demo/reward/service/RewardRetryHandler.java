package com.example.engine_center.demo.reward.service;

import com.example.engine_center.demo.reward.entity.RewardGrantRecord;
import com.example.engine_center.demo.reward.exception.RewardGrantException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.function.BiFunction;

/**
 * 奖励发放重试处理器
 * 
 * 封装具体的重试逻辑，支持不同类型的奖励发放重试
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RewardRetryHandler {

    private final RewardGrantService rewardGrantService;
    private final ObjectMapper objectMapper;

    /**
     * 重试发放记录
     * 
     * @param record 待重试的记录
     * @param pointsGrantFunc 积分发放函数
     * @param couponGrantFunc 优惠券发放函数
     * @param levelGrantFunc 等级升级函数
     * @return 是否重试成功
     */
    public boolean retry(RewardGrantRecord record,
                         BiFunction<String, Integer, String> pointsGrantFunc,
                         BiFunction<String, String, String> couponGrantFunc,
                         BiFunction<String, String, String> levelGrantFunc) {
        
        log.info("[重试] 开始处理: recordId={}, bizId={}, rewardType={}, retryCount={}",
            record.getId(), record.getBizId(), record.getRewardType(), record.getRetryCount());

        try {
            switch (record.getRewardType()) {
                case POINTS -> retryPoints(record, pointsGrantFunc);
                case COUPON -> retryCoupon(record, couponGrantFunc);
                case LEVEL -> retryLevel(record, levelGrantFunc);
                default -> {
                    log.error("[重试] 未知的奖励类型: {}", record.getRewardType());
                    return false;
                }
            }
            return true;
        } catch (Exception e) {
            log.error("[重试] 处理失败: recordId={}, error={}", record.getId(), e.getMessage());
            return false;
        }
    }

    /**
     * 重试积分发放
     */
    private void retryPoints(RewardGrantRecord record, 
                             BiFunction<String, Integer, String> pointsGrantFunc) {
        Map<String, Object> config = parseConfig(record.getRewardConfig());
        Integer points = (Integer) config.get("points");
        
        rewardGrantService.executeGrant(record, (rec, bizId) -> {
            return pointsGrantFunc.apply(record.getUserId(), points);
        });
    }

    /**
     * 重试优惠券发放
     */
    private void retryCoupon(RewardGrantRecord record,
                             BiFunction<String, String, String> couponGrantFunc) {
        Map<String, Object> config = parseConfig(record.getRewardConfig());
        String couponId = (String) config.get("couponId");
        
        rewardGrantService.executeGrant(record, (rec, bizId) -> {
            return couponGrantFunc.apply(record.getUserId(), couponId);
        });
    }

    /**
     * 重试等级升级
     */
    private void retryLevel(RewardGrantRecord record,
                            BiFunction<String, String, String> levelGrantFunc) {
        Map<String, Object> config = parseConfig(record.getRewardConfig());
        String targetLevel = (String) config.get("targetLevel");
        
        rewardGrantService.executeGrant(record, (rec, bizId) -> {
            return levelGrantFunc.apply(record.getUserId(), targetLevel);
        });
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> parseConfig(String configJson) {
        try {
            return objectMapper.readValue(configJson, Map.class);
        } catch (Exception e) {
            log.error("[重试] 解析配置失败: {}", configJson, e);
            throw new RewardGrantException("配置解析失败", "", "");
        }
    }
}
