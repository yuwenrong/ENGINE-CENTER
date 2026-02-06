package com.example.engine_center.demo.reward;

import com.example.engine_center.entity.rule.Rule;
import com.example.engine_center.entity.rule.RuleAction;
import com.example.engine_center.entity.rule.RuleCondition;
import com.example.engine_center.enums.ActionType;
import com.example.engine_center.enums.LogicOperator;
import com.example.engine_center.enums.OperatorType;
import com.example.engine_center.enums.RuleStatus;
import com.example.engine_center.service.engine.RuleEngineService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 新用户奖励发放服务测试
 * 
 * 测试场景:
 * 1. 基础新用户 - 应获得基础奖励
 * 2. APP渠道新用户 - 应获得基础+APP额外奖励
 * 3. 邀请注册新用户 - 应获得基础+邀请双倍奖励
 * 4. APP渠道邀请注册 - 应获得所有奖励
 * 5. 非新用户 - 不应获得任何奖励
 */
@SpringBootTest
@Transactional
class NewUserRewardServiceTest {

    @Autowired
    private NewUserRewardService newUserRewardService;

    @Autowired
    private EntityManager entityManager;

    private static final String SCENE_CODE = "NEW_USER_REWARD";

    @BeforeEach
    void setUp() {
        // 初始化测试数据
        initTestData();
    }

    /**
     * 初始化测试规则数据
     */
    private void initTestData() {
        // 创建基础新用户奖励规则
        Rule basicRule = createRule(
            "TEST_BASIC_RULE", 
            "基础新用户奖励", 
            100,
            createCondition("isNewUser", OperatorType.EQ, "true"),
            createAction(ActionType.GIVE_POINTS, "赠送积分", "{\"points\": 100, \"reason\": \"基础奖励\"}"),
            createAction(ActionType.GIVE_COUPON, "赠送优惠券", "{\"couponId\": \"TEST_001\", \"couponName\": \"测试券\", \"discount\": 10}")
        );
        
        entityManager.persist(basicRule);
        entityManager.flush();
    }

    @Test
    @DisplayName("测试基础新用户奖励发放")
    void testBasicNewUserReward() {
        // 准备请求
        NewUserRewardRequest request = NewUserRewardRequest.builder()
            .userId("TEST_USER_001")
            .isNewUser(true)
            .registerTime(System.currentTimeMillis())
            .channel("WEB")
            .build();

        // 执行发放
        NewUserRewardResponse response = newUserRewardService.grantReward(request);

        // 验证结果
        assertTrue(response.isSuccess(), "奖励发放应成功");
        assertEquals("TEST_USER_001", response.getUserId());
        
        // 打印结果供查看
        System.out.println("=== 基础新用户奖励测试结果 ===");
        System.out.println("发放积分: " + response.getPointsGranted());
        System.out.println("优惠券数量: " + (response.getCouponsGranted() != null ? response.getCouponsGranted().size() : 0));
        System.out.println("匹配规则数: " + (response.getMatchedRules() != null ? response.getMatchedRules().size() : 0));
        System.out.println("执行耗时: " + response.getExecutionTimeMs() + "ms");
    }

    @Test
    @DisplayName("测试APP渠道新用户奖励发放")
    void testAppChannelNewUserReward() {
        NewUserRewardRequest request = NewUserRewardRequest.builder()
            .userId("TEST_USER_002")
            .isNewUser(true)
            .registerTime(System.currentTimeMillis())
            .channel("APP")
            .build();

        NewUserRewardResponse response = newUserRewardService.grantReward(request);

        assertTrue(response.isSuccess());
        
        System.out.println("=== APP渠道新用户奖励测试结果 ===");
        System.out.println("发放积分: " + response.getPointsGranted());
        System.out.println("优惠券数量: " + (response.getCouponsGranted() != null ? response.getCouponsGranted().size() : 0));
    }

    @Test
    @DisplayName("测试邀请注册新用户奖励发放")
    void testInviteNewUserReward() {
        NewUserRewardRequest request = NewUserRewardRequest.builder()
            .userId("TEST_USER_003")
            .isNewUser(true)
            .registerTime(System.currentTimeMillis())
            .channel("WEB")
            .inviterId("INVITER_001")
            .build();

        NewUserRewardResponse response = newUserRewardService.grantReward(request);

        assertTrue(response.isSuccess());
        
        System.out.println("=== 邀请注册新用户奖励测试结果 ===");
        System.out.println("发放积分: " + response.getPointsGranted());
        System.out.println("优惠券数量: " + (response.getCouponsGranted() != null ? response.getCouponsGranted().size() : 0));
    }

    @Test
    @DisplayName("测试非新用户不发放奖励")
    void testNotNewUserNoReward() {
        NewUserRewardRequest request = NewUserRewardRequest.builder()
            .userId("TEST_USER_004")
            .isNewUser(false)  // 非新用户
            .registerTime(System.currentTimeMillis())
            .channel("APP")
            .inviterId("INVITER_001")
            .build();

        NewUserRewardResponse response = newUserRewardService.grantReward(request);

        assertTrue(response.isSuccess());
        assertEquals(0, response.getPointsGranted() != null ? response.getPointsGranted() : 0);
        assertTrue(response.getCouponsGranted() == null || response.getCouponsGranted().isEmpty());
        
        System.out.println("=== 非新用户奖励测试结果 ===");
        System.out.println("发放积分: " + response.getPointsGranted());
        System.out.println("匹配规则数: " + (response.getMatchedRules() != null ? response.getMatchedRules().size() : 0));
    }

    @Test
    @DisplayName("测试奖励预览功能")
    void testPreviewReward() {
        NewUserRewardRequest request = NewUserRewardRequest.builder()
            .userId("TEST_USER_005")
            .isNewUser(true)
            .channel("APP")
            .build();

        NewUserRewardResponse response = newUserRewardService.previewReward(request);

        assertTrue(response.isSuccess());
        assertNotNull(response.getMatchedRules());
        
        System.out.println("=== 奖励预览测试结果 ===");
        System.out.println("可匹配规则数: " + response.getMatchedRules().size());
        response.getMatchedRules().forEach(rule -> {
            System.out.println("  - " + rule.getRuleName() + " (优先级: " + rule.getPriority() + ")");
        });
    }

    // ============== 辅助方法 ==============

    private Rule createRule(String code, String name, int priority, 
                           RuleCondition condition, RuleAction... actions) {
        Rule rule = new Rule();
        rule.setCode(code);
        rule.setName(name);
        rule.setSceneCode(SCENE_CODE);
        rule.setStatus(RuleStatus.PUBLISHED);
        rule.setPriority(priority);
        rule.setEffectiveTime(LocalDateTime.now().minusDays(1));
        rule.setExpireTime(LocalDateTime.now().plusYears(1));
        rule.setVersion(1);
        rule.setDeleted(false);
        
        if (condition != null) {
            condition.setRule(rule);
            rule.setConditions(Collections.singletonList(condition));
        }
        
        if (actions != null && actions.length > 0) {
            for (int i = 0; i < actions.length; i++) {
                actions[i].setRule(rule);
                actions[i].setSortOrder(i + 1);
            }
            rule.setActions(List.of(actions));
        }
        
        return rule;
    }

    private RuleCondition createCondition(String metadataCode, OperatorType operator, String value) {
        RuleCondition condition = new RuleCondition();
        condition.setOperator(operator);
        condition.setValue(value);
        condition.setLogicOperator(LogicOperator.AND);
        condition.setSortOrder(1);
        
        // 创建关联的元数据
        com.example.engine_center.entity.metadata.Metadata metadata = 
            new com.example.engine_center.entity.metadata.Metadata();
        metadata.setCode(metadataCode);
        metadata.setName(metadataCode);
        metadata.setCategory(com.example.engine_center.enums.MetadataCategory.USER);
        metadata.setDataType(com.example.engine_center.enums.DataType.STRING);
        metadata.setRequired(true);
        
        entityManager.persist(metadata);
        condition.setMetadata(metadata);
        
        return condition;
    }

    private RuleAction createAction(ActionType type, String name, String config) {
        RuleAction action = new RuleAction();
        action.setActionType(type);
        action.setActionName(name);
        action.setActionConfig(config);
        return action;
    }
}
