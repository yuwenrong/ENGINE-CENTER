package com.example.engine_center.demo.reward;

import com.example.engine_center.demo.reward.NewUserRewardResponse.CouponInfo;
import com.example.engine_center.demo.reward.NewUserRewardResponse.LevelChangeInfo;
import com.example.engine_center.demo.reward.NewUserRewardResponse.MatchedRuleInfo;
import com.example.engine_center.demo.reward.entity.RewardGrantRecord;
import com.example.engine_center.demo.reward.service.RewardGrantService;
import com.example.engine_center.enums.ActionType;
import com.example.engine_center.service.engine.RuleEngineService;
import com.example.engine_center.service.engine.RuleExecuteResult;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 新用户奖励发放服务
 * 
 * 使用规则引擎实现新用户奖励的灵活配置和发放
 * 
 * 一致性保障机制：
 * 1. 幂等性控制 - 通过 bizType + bizId + rewardType 唯一约束
 * 2. 本地事务 - 先持久化发放记录，再执行RPC调用
 * 3. 失败重试 - 支持自动重试和定时补偿
 * 4. 部分成功处理 - 记录每个奖励的发放状态，失败可单独重试
 * 
 * 使用示例:
 * <pre>
 * NewUserRewardRequest request = NewUserRewardRequest.builder()
 *     .userId("12345")
 *     .isNewUser(true)
 *     .channel("APP")
 *     .registerTime(System.currentTimeMillis())
 *     .inviterId("67890")
 *     .build();
 * 
 * NewUserRewardResponse response = newUserRewardService.grantReward(request);
 * </pre>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class NewUserRewardService {

    /**
     * 场景编码 - 新用户奖励
     */
    private static final String SCENE_CODE = "NEW_USER_REWARD";
    
    /**
     * 业务类型
     */
    private static final String BIZ_TYPE = "NEW_USER_REWARD";

    private final RuleEngineService ruleEngineService;
    private final ObjectMapper objectMapper;
    private final RewardGrantService rewardGrantService;

    /**
     * 发放新用户奖励（优化后版本）
     * 
     * 解决分布式一致性问题：
     * 1. 每个奖励类型独立记录发放状态
     * 2. 幂等性控制防止重复发放
     * 3. 部分失败可单独重试
     * 
     * @param request 奖励发放请求
     * @return 奖励发放响应
     */
    @Transactional
    public NewUserRewardResponse grantReward(NewUserRewardRequest request) {
        long startTime = System.currentTimeMillis();
        String bizId = generateBizId(request.getUserId());
        
        log.info("[开始] 新用户奖励发放: userId={}, channel={}, bizId={}", 
            request.getUserId(), request.getChannel(), bizId);

        try {
            // 1. 构建规则上下文
            Map<String, Object> context = buildContext(request);
            
            // 2. 执行规则引擎
            List<RuleExecuteResult> results = ruleEngineService.execute(SCENE_CODE, context);
            
            // 3. 解析执行结果
            NewUserRewardResponse response = parseExecuteResults(request.getUserId(), results);
            response.setBizId(bizId); // 设置业务单号，用于后续查询和补偿
            
            // 4. 实际发放奖励（带一致性保障）
            GrantResult grantResult = doGrantRewardsWithConsistency(request, response, bizId);
            response.setGrantDetails(grantResult);
            
            // 5. 设置最终状态
            response.setSuccess(grantResult.isAllSuccess() || grantResult.isPartialSuccess());
            response.setExecutionTimeMs(System.currentTimeMillis() - startTime);
            
            // 6. 记录日志
            logResult(request, response, grantResult);
            
            return response;
            
        } catch (Exception e) {
            log.error("[异常] 新用户奖励发放异常: userId={}, bizId={}, error={}", 
                request.getUserId(), bizId, e.getMessage(), e);
            
            return NewUserRewardResponse.builder()
                .success(false)
                .userId(request.getUserId())
                .bizId(bizId)
                .errorMessage("奖励发放失败: " + e.getMessage())
                .executionTimeMs(System.currentTimeMillis() - startTime)
                .build();
        }
    }

    /**
     * 查询发放结果（用于异步查询和补偿）
     * 
     * @param bizId 业务单号
     * @return 发放统计
     */
    public RewardGrantService.GrantStatistics queryGrantStatus(String bizId) {
        return rewardGrantService.getGrantStatistics(BIZ_TYPE, bizId);
    }

    /**
     * 重试失败的奖励发放
     * 
     * @param bizId 业务单号
     * @return 重试结果
     */
    public GrantResult retryFailedGrants(String bizId, String userId) {
        log.info("[重试] 开始重试失败的发放: bizId={}, userId={}", bizId, userId);
        
        List<RewardGrantRecord> failedRecords = rewardGrantService.findRetryableRecords()
            .stream()
            .filter(r -> r.getBizId().equals(bizId))
            .toList();
        
        GrantResult result = new GrantResult();
        
        for (RewardGrantRecord record : failedRecords) {
            try {
                retryGrant(record, userId, result);
            } catch (Exception e) {
                log.error("[重试] 失败: recordId={}, error={}", record.getId(), e.getMessage());
            }
        }
        
        return result;
    }

    /**
     * 仅匹配规则，不执行发放（用于预览奖励）
     * 
     * @param request 奖励发放请求
     * @return 可能获得的奖励预览
     */
    public NewUserRewardResponse previewReward(NewUserRewardRequest request) {
        try {
            // 1. 构建规则上下文
            Map<String, Object> context = buildContext(request);
            
            // 2. 仅匹配规则
            var rules = ruleEngineService.matchRules(SCENE_CODE, context);
            
            // 3. 返回匹配结果
            List<MatchedRuleInfo> matchedRules = rules.stream()
                .map(rule -> MatchedRuleInfo.builder()
                    .ruleId(rule.getId())
                    .ruleCode(rule.getCode())
                    .ruleName(rule.getName())
                    .priority(rule.getPriority())
                    .build())
                .collect(Collectors.toList());
            
            return NewUserRewardResponse.builder()
                .success(true)
                .userId(request.getUserId())
                .matchedRules(matchedRules)
                .build();
            
        } catch (Exception e) {
            log.error("奖励预览异常: userId={}, error={}", request.getUserId(), e.getMessage());
            return NewUserRewardResponse.builder()
                .success(false)
                .userId(request.getUserId())
                .errorMessage("预览失败: " + e.getMessage())
                .build();
        }
    }

    // ==================== 私有方法 ====================

    /**
     * 构建规则上下文
     * 
     * @param request 请求对象
     * @return 上下文Map
     */
    private Map<String, Object> buildContext(NewUserRewardRequest request) {
        Map<String, Object> context = new HashMap<>();
        
        // 基础字段
        context.put("userId", request.getUserId());
        context.put("isNewUser", request.getIsNewUser() != null ? request.getIsNewUser().toString() : "false");
        context.put("registerTime", request.getRegisterTime() != null ? request.getRegisterTime().toString() : "");
        context.put("userLevel", request.getUserLevel() != null ? request.getUserLevel() : "V0");
        context.put("channel", request.getChannel() != null ? request.getChannel() : "OTHER");
        context.put("inviterId", request.getInviterId());
        context.put("deviceType", request.getDeviceType());
        
        // 扩展字段
        if (request.getExtraParams() != null) {
            context.putAll(request.getExtraParams());
        }
        
        return context;
    }

    /**
     * 解析规则执行结果
     * 
     * @param userId 用户ID
     * @param results 执行结果列表
     * @return 奖励响应
     */
    private NewUserRewardResponse parseExecuteResults(String userId, List<RuleExecuteResult> results) {
        NewUserRewardResponse response = new NewUserRewardResponse();
        response.setUserId(userId);
        response.setExecuteResults(results);
        
        int totalPoints = 0;
        List<CouponInfo> coupons = new ArrayList<>();
        LevelChangeInfo levelChange = null;
        List<MatchedRuleInfo> matchedRules = new ArrayList<>();
        
        for (RuleExecuteResult result : results) {
            // 只处理匹配且执行成功的规则
            if (!result.isMatched() || !result.isSuccess()) {
                continue;
            }
            
            // 记录匹配的规则
            matchedRules.add(MatchedRuleInfo.builder()
                .ruleId(result.getRuleId())
                .ruleCode(result.getRuleCode())
                .ruleName(result.getRuleName())
                .actionResults(result.getActionResults())
                .build());
            
            // 解析动作结果
            Map<String, Object> actionResults = result.getActionResults();
            if (actionResults == null) {
                continue;
            }
            
            for (Map.Entry<String, Object> entry : actionResults.entrySet()) {
                String actionName = entry.getKey();
                Object actionResult = entry.getValue();
                
                try {
                    if (actionResult instanceof Map) {
                        @SuppressWarnings("unchecked")
                        Map<String, Object> resultMap = (Map<String, Object>) actionResult;
                        
                        // 解析积分奖励
                        if (resultMap.containsKey("points")) {
                            Integer points = Integer.valueOf(resultMap.get("points").toString());
                            totalPoints += points;
                        }
                        
                        // 解析优惠券奖励
                        if (resultMap.containsKey("couponId")) {
                            CouponInfo coupon = CouponInfo.builder()
                                .couponId((String) resultMap.get("couponId"))
                                .couponName((String) resultMap.get("couponName"))
                                .discount(resultMap.containsKey("discount") ? 
                                    Integer.valueOf(resultMap.get("discount").toString()) : null)
                                .reason((String) resultMap.get("reason"))
                                .build();
                            coupons.add(coupon);
                        }
                        
                        // 解析等级变更
                        if (resultMap.containsKey("targetLevel")) {
                            levelChange = LevelChangeInfo.builder()
                                .oldLevel("V0")
                                .newLevel((String) resultMap.get("targetLevel"))
                                .reason((String) resultMap.get("reason"))
                                .build();
                        }
                    }
                } catch (Exception e) {
                    log.warn("解析动作结果异常: actionName={}, error={}", actionName, e.getMessage());
                }
            }
        }
        
        response.setPointsGranted(totalPoints);
        response.setCouponsGranted(coupons);
        response.setLevelChange(levelChange);
        response.setMatchedRules(matchedRules);
        
        return response;
    }

    /**
     * 实际发放奖励（带一致性保障）
     * 
     * 核心逻辑：
     * 1. 每个奖励类型独立记录和发放
     * 2. 使用数据库唯一约束保证幂等性
     * 3. 失败不影响其他奖励的发放
     * 
     * @param request 请求
     * @param response 响应（包含需要发放的奖励）
     * @param bizId 业务单号
     * @return 发放结果统计
     */
    private GrantResult doGrantRewardsWithConsistency(NewUserRewardRequest request, 
                                                       NewUserRewardResponse response,
                                                       String bizId) {
        GrantResult result = new GrantResult();
        String userId = request.getUserId();
        
        // 1. 发放积分
        if (response.getPointsGranted() != null && response.getPointsGranted() > 0) {
            try {
                RewardGrantRecord record = rewardGrantService.grantPoints(
                    BIZ_TYPE, bizId, userId, response.getPointsGranted(),
                    (uid, points) -> {
                        // 调用积分服务，传入幂等键bizId
                        return grantPoints(uid, points, bizId);
                    }
                );
                result.addPointsResult(record.getStatus() == RewardGrantRecord.GrantStatus.SUCCESS);
            } catch (Exception e) {
                log.error("[发放] 积分发放失败: userId={}, points={}, error={}", 
                    userId, response.getPointsGranted(), e.getMessage());
                result.addPointsResult(false);
            }
        }
        
        // 2. 发放优惠券（每个优惠券独立发放）
        if (response.getCouponsGranted() != null && !response.getCouponsGranted().isEmpty()) {
            for (CouponInfo coupon : response.getCouponsGranted()) {
                try {
                    RewardGrantRecord record = rewardGrantService.grantCoupon(
                        BIZ_TYPE, bizId, userId, 
                        coupon.getCouponId(), coupon.getCouponName(), coupon.getDiscount(),
                        (uid, couponId) -> {
                            // 调用优惠券服务，传入幂等键bizId
                            return grantCoupon(uid, coupon, bizId);
                        }
                    );
                    result.addCouponResult(coupon.getCouponId(), 
                        record.getStatus() == RewardGrantRecord.GrantStatus.SUCCESS);
                } catch (Exception e) {
                    log.error("[发放] 优惠券发放失败: userId={}, couponId={}, error={}", 
                        userId, coupon.getCouponId(), e.getMessage());
                    result.addCouponResult(coupon.getCouponId(), false);
                }
            }
        }
        
        // 3. 升级等级
        if (response.getLevelChange() != null) {
            try {
                RewardGrantRecord record = rewardGrantService.upgradeLevel(
                    BIZ_TYPE, bizId, userId, response.getLevelChange().getNewLevel(),
                    (uid, targetLevel) -> {
                        // 调用等级服务，传入幂等键bizId
                        return upgradeLevel(uid, targetLevel, bizId);
                    }
                );
                result.addLevelResult(record.getStatus() == RewardGrantRecord.GrantStatus.SUCCESS);
            } catch (Exception e) {
                log.error("[发放] 等级升级失败: userId={}, targetLevel={}, error={}", 
                    userId, response.getLevelChange().getNewLevel(), e.getMessage());
                result.addLevelResult(false);
            }
        }
        
        return result;
    }

    /**
     * 重试单个发放
     */
    private void retryGrant(RewardGrantRecord record, String userId, GrantResult result) {
        switch (record.getRewardType()) {
            case POINTS -> {
                try {
                    int points = parsePointsFromConfig(record.getRewardConfig());
                    RewardGrantService.GrantStatistics stats = queryGrantStatus(record.getBizId());
                    rewardGrantService.grantPoints(
                        BIZ_TYPE, record.getBizId(), userId, points,
                        (uid, p) -> grantPoints(uid, p, record.getBizId())
                    );
                    result.addPointsResult(true);
                } catch (Exception e) {
                    result.addPointsResult(false);
                    throw e;
                }
            }
            case COUPON -> {
                // 类似实现...
            }
            case LEVEL -> {
                // 类似实现...
            }
        }
    }

    /**
     * 解析积分配置
     */
    @SuppressWarnings("unchecked")
    private int parsePointsFromConfig(String config) {
        try {
            Map<String, Object> map = objectMapper.readValue(config, Map.class);
            return (Integer) map.get("points");
        } catch (Exception e) {
            return 0;
        }
    }

    // ==================== RPC调用方法（模拟）====================

    /**
     * 发放积分（模拟实现，实际应调用积分服务）
     * 
     * @param userId 用户ID
     * @param points 积分数量
     * @param bizId 业务单号（幂等键）
     * @return 外部系统流水号
     */
    private String grantPoints(String userId, Integer points, String bizId) {
        log.info("[RPC] 发放积分: userId={}, points={}, bizId={}", userId, points, bizId);
        // TODO: 调用积分服务
        // return pointsService.addPoints(userId, points, "NEW_USER_REWARD", "新用户奖励", bizId);
        
        // 模拟成功
        return "POINTS_" + System.currentTimeMillis();
    }

    /**
     * 发放优惠券（模拟实现，实际应调用优惠券服务）
     * 
     * @param userId 用户ID
     * @param coupon 优惠券信息
     * @param bizId 业务单号（幂等键）
     * @return 外部系统流水号
     */
    private String grantCoupon(String userId, CouponInfo coupon, String bizId) {
        log.info("[RPC] 发放优惠券: userId={}, couponId={}, couponName={}, bizId={}", 
            userId, coupon.getCouponId(), coupon.getCouponName(), bizId);
        // TODO: 调用优惠券服务
        // return couponService.grantCoupon(userId, coupon.getCouponId(), bizId);
        
        // 模拟成功
        return "COUPON_" + System.currentTimeMillis();
    }

    /**
     * 升级等级（模拟实现，实际应调用用户服务）
     * 
     * @param userId 用户ID
     * @param targetLevel 目标等级
     * @param bizId 业务单号（幂等键）
     * @return 外部系统流水号
     */
    private String upgradeLevel(String userId, String targetLevel, String bizId) {
        log.info("[RPC] 升级等级: userId={}, targetLevel={}, bizId={}", userId, targetLevel, bizId);
        // TODO: 调用用户服务
        // return userService.upgradeLevel(userId, targetLevel, bizId);
        
        // 模拟成功
        return "LEVEL_" + System.currentTimeMillis();
    }

    // ==================== 工具方法 ====================

    /**
     * 生成业务单号
     */
    private String generateBizId(String userId) {
        return userId + "_" + System.currentTimeMillis();
    }

    /**
     * 记录结果日志
     */
    private void logResult(NewUserRewardRequest request, NewUserRewardResponse response, GrantResult grantResult) {
        if (grantResult.isAllSuccess()) {
            log.info("[完成] 新用户奖励发放完成(全部成功): userId={}, bizId={}, points={}, coupons={}, time={}ms",
                request.getUserId(), response.getBizId(), response.getPointsGranted(),
                response.getCouponsGranted() != null ? response.getCouponsGranted().size() : 0,
                response.getExecutionTimeMs());
        } else if (grantResult.isPartialSuccess()) {
            log.warn("[完成] 新用户奖励发放完成(部分成功): userId={}, bizId={}, success={}, failed={}",
                request.getUserId(), response.getBizId(), 
                grantResult.getSuccessCount(), grantResult.getFailCount());
        } else {
            log.error("[完成] 新用户奖励发放完成(全部失败): userId={}, bizId={}",
                request.getUserId(), response.getBizId());
        }
    }

    // ==================== 内部类 ====================

    /**
     * 发放结果统计
     */
    public static class GrantResult {
        private int pointsSuccess = 0;
        private int pointsFailed = 0;
        private final Map<String, Boolean> couponResults = new HashMap<>();
        private int levelSuccess = 0;
        private int levelFailed = 0;

        public void addPointsResult(boolean success) {
            if (success) pointsSuccess++; else pointsFailed++;
        }

        public void addCouponResult(String couponId, boolean success) {
            couponResults.put(couponId, success);
        }

        public void addLevelResult(boolean success) {
            if (success) levelSuccess++; else levelFailed++;
        }

        public boolean isAllSuccess() {
            return pointsFailed == 0 && levelFailed == 0 && 
                   couponResults.values().stream().allMatch(Boolean::booleanValue);
        }

        public boolean isPartialSuccess() {
            return (pointsSuccess > 0 || levelSuccess > 0 || 
                    couponResults.values().stream().anyMatch(Boolean::booleanValue)) &&
                   !isAllSuccess();
        }

        public int getSuccessCount() {
            return pointsSuccess + levelSuccess + 
                   (int) couponResults.values().stream().filter(Boolean::booleanValue).count();
        }

        public int getFailCount() {
            return pointsFailed + levelFailed + 
                   (int) couponResults.values().stream().filter(b -> !b).count();
        }

        public Map<String, Boolean> getCouponResults() {
            return couponResults;
        }
    }
}
