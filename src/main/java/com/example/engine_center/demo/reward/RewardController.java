package com.example.engine_center.demo.reward;

import com.example.engine_center.common.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.Map;

/**
 * 奖励发放控制器
 * 
 * 提供新用户奖励发放的 REST API 接口
 * 
 * 接口列表:
 * - POST /api/reward/new-user/grant   - 发放新用户奖励
 * - POST /api/reward/new-user/preview - 预览新用户奖励
 * - POST /api/reward/new-user/test    - 测试各种场景
 */
@Slf4j
@RestController
@RequestMapping("/api/reward")
@RequiredArgsConstructor
@Validated
public class RewardController {

    private final NewUserRewardService newUserRewardService;

    /**
     * 发放新用户奖励
     * 
     * 请求示例:
     * <pre>
     * POST /api/reward/new-user/grant
     * Content-Type: application/json
     * 
     * {
     *     "userId": "12345",
     *     "isNewUser": true,
     *     "registerTime": 1704067200000,
     *     "channel": "APP",
     *     "inviterId": "67890"
     * }
     * </pre>
     * 
     * 响应示例:
     * <pre>
     * {
     *     "code": 200,
     *     "message": "success",
     *     "data": {
     *         "success": true,
     *         "userId": "12345",
     *         "pointsGranted": 350,
     *         "couponsGranted": [
     *             {"couponId": "NEWBIE_001", "couponName": "新手大礼包", "discount": 20},
     *             {"couponId": "INVITE_001", "couponName": "邀请专属券", "discount": 50}
     *         ],
     *         "levelChange": {
     *             "oldLevel": "V0",
     *             "newLevel": "V1"
     *         },
     *         "matchedRules": [...],
     *         "executionTimeMs": 45
     *     }
     * }
     * </pre>
     * 
     * @param request 奖励发放请求
     * @return 奖励发放结果
     */
    @PostMapping("/new-user/grant")
    public Result<NewUserRewardResponse> grantNewUserReward(@Valid @RequestBody NewUserRewardRequest request) {
        log.info("收到新用户奖励发放请求: userId={}, channel={}", request.getUserId(), request.getChannel());
        
        NewUserRewardResponse response = newUserRewardService.grantReward(request);
        
        if (response.isSuccess()) {
            return Result.success(response);
        } else {
            return Result.error(500, response.getErrorMessage());
        }
    }

    /**
     * 预览新用户奖励（不实际发放）
     * 
     * 请求示例:
     * <pre>
     * POST /api/reward/new-user/preview
     * Content-Type: application/json
     * 
     * {
     *     "userId": "12345",
     *     "isNewUser": true,
     *     "channel": "APP",
     *     "inviterId": "67890"
     * }
     * </pre>
     * 
     * @param request 奖励预览请求
     * @return 可能匹配到的规则列表
     */
    @PostMapping("/new-user/preview")
    public Result<NewUserRewardResponse> previewNewUserReward(@Valid @RequestBody NewUserRewardRequest request) {
        log.info("收到新用户奖励预览请求: userId={}, channel={}", request.getUserId(), request.getChannel());
        
        NewUserRewardResponse response = newUserRewardService.previewReward(request);
        
        if (response.isSuccess()) {
            return Result.success(response);
        } else {
            return Result.error(500, response.getErrorMessage());
        }
    }

    /**
     * 测试不同场景的新用户奖励
     * 
     * 场景类型:
     * - basic: 基础新用户 (仅匹配基础奖励)
     * - app: APP渠道新用户 (匹配基础+APP额外奖励)
     * - invite: 邀请注册新用户 (匹配基础+邀请双倍奖励)
     * - app_invite: APP渠道邀请注册 (匹配所有奖励)
     * - not_new: 非新用户 (不匹配任何规则)
     * 
     * 请求示例:
     * <pre>
     * POST /api/reward/new-user/test?scene=app_invite
     * </pre>
     * 
     * @param scene 场景类型
     * @return 测试结果
     */
    @PostMapping("/new-user/test")
    public Result<Map<String, Object>> testNewUserReward(@RequestParam(defaultValue = "basic") String scene) {
        log.info("收到新用户奖励测试请求: scene={}", scene);
        
        NewUserRewardRequest request = buildTestRequest(scene);
        NewUserRewardResponse response = newUserRewardService.grantReward(request);
        
        Map<String, Object> result = new HashMap<>();
        result.put("scene", scene);
        result.put("request", request);
        result.put("response", response);
        result.put("summary", buildSummary(response));
        
        return Result.success(result);
    }

    /**
     * 快速测试接口 - 基础新用户场景
     * 
     * 请求: POST /api/reward/new-user/quick-test
     * 
     * @return 测试结果
     */
    @PostMapping("/new-user/quick-test")
    public Result<NewUserRewardResponse> quickTest() {
        NewUserRewardRequest request = NewUserRewardRequest.builder()
            .userId("TEST_" + System.currentTimeMillis())
            .isNewUser(true)
            .registerTime(System.currentTimeMillis())
            .channel("APP")
            .userLevel("V0")
            .build();
        
        NewUserRewardResponse response = newUserRewardService.grantReward(request);
        return Result.success(response);
    }

    /**
     * 构建测试请求
     */
    private NewUserRewardRequest buildTestRequest(String scene) {
        NewUserRewardRequest.NewUserRewardRequestBuilder builder = NewUserRewardRequest.builder()
            .userId("TEST_" + scene + "_" + System.currentTimeMillis())
            .registerTime(System.currentTimeMillis())
            .userLevel("V0");
        
        switch (scene) {
            case "basic":
                // 基础新用户 - 仅匹配基础奖励
                builder.isNewUser(true)
                       .channel("WEB")
                       .inviterId(null);
                break;
                
            case "app":
                // APP渠道新用户 - 匹配基础+APP额外奖励
                builder.isNewUser(true)
                       .channel("APP")
                       .inviterId(null);
                break;
                
            case "invite":
                // 邀请注册新用户 - 匹配基础+邀请双倍奖励
                builder.isNewUser(true)
                       .channel("WEB")
                       .inviterId("INVITER_001");
                break;
                
            case "app_invite":
                // APP渠道邀请注册 - 匹配所有奖励
                builder.isNewUser(true)
                       .channel("APP")
                       .inviterId("INVITER_001");
                break;
                
            case "not_new":
                // 非新用户 - 不匹配任何规则
                builder.isNewUser(false)
                       .channel("APP")
                       .inviterId("INVITER_001");
                break;
                
            default:
                builder.isNewUser(true)
                       .channel("WEB");
        }
        
        return builder.build();
    }

    /**
     * 构建测试摘要
     */
    private Map<String, Object> buildSummary(NewUserRewardResponse response) {
        Map<String, Object> summary = new HashMap<>();
        
        if (!response.isSuccess()) {
            summary.put("status", "FAILED");
            summary.put("error", response.getErrorMessage());
            return summary;
        }
        
        summary.put("status", "SUCCESS");
        summary.put("totalPoints", response.getPointsGranted());
        summary.put("totalCoupons", response.getCouponsGranted() != null ? 
            response.getCouponsGranted().size() : 0);
        summary.put("matchedRules", response.getMatchedRules() != null ? 
            response.getMatchedRules().size() : 0);
        summary.put("executionTimeMs", response.getExecutionTimeMs());
        
        // 奖励明细
        if (response.getCouponsGranted() != null && !response.getCouponsGranted().isEmpty()) {
            summary.put("couponNames", response.getCouponsGranted().stream()
                .map(NewUserRewardResponse.CouponInfo::getCouponName)
                .toList());
        }
        
        if (response.getLevelChange() != null) {
            summary.put("levelUpgraded", true);
            summary.put("newLevel", response.getLevelChange().getNewLevel());
        }
        
        return summary;
    }
}
