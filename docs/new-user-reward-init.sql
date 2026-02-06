-- ============================================================
-- 新用户奖励发放功能数据初始化脚本
-- 执行顺序: metadata -> rule_template(可选) -> rule -> rule_condition -> rule_action
-- ============================================================

-- ------------------------------------------------------------
-- 1. 初始化元数据 (Metadata)
-- ------------------------------------------------------------

-- 用户是否新用户
INSERT INTO metadata (id, name, code, description, category, data_type, required, created_at, updated_at) 
VALUES (101, '是否新用户', 'isNewUser', '标识用户是否为新用户', 'USER', 'STRING', true, NOW(), NOW());

-- 用户注册时间
INSERT INTO metadata (id, name, code, description, category, data_type, required, created_at, updated_at) 
VALUES (102, '注册时间', 'registerTime', '用户注册时间戳(毫秒)', 'USER', 'STRING', true, NOW(), NOW());

-- 用户ID
INSERT INTO metadata (id, name, code, description, category, data_type, required, created_at, updated_at) 
VALUES (103, '用户ID', 'userId', '用户唯一标识', 'USER', 'STRING', true, NOW(), NOW());

-- 用户等级
INSERT INTO metadata (id, name, code, description, category, data_type, required, created_at, updated_at) 
VALUES (104, '用户等级', 'userLevel', '用户当前等级', 'USER', 'STRING', false, NOW(), NOW());

-- 注册渠道
INSERT INTO metadata (id, name, code, description, category, data_type, required, created_at, updated_at) 
VALUES (105, '注册渠道', 'channel', '用户注册渠道(APP/WEB/小程序)', 'USER', 'STRING', false, NOW(), NOW());

-- 邀请人ID
INSERT INTO metadata (id, name, code, description, category, data_type, required, created_at, updated_at) 
VALUES (106, '邀请人ID', 'inviterId', '邀请人的用户ID', 'USER', 'STRING', false, NOW(), NOW());

-- ------------------------------------------------------------
-- 2. 初始化规则 (Rule) - 场景编码: NEW_USER_REWARD
-- ------------------------------------------------------------

-- 规则1: 新用户注册基础奖励 (默认规则)
INSERT INTO rule (id, name, code, description, scene_code, status, priority, 
                  effective_time, expire_time, version, created_at, updated_at)
VALUES (1001, '新用户注册基础奖励', 'NEW_USER_REWARD_BASIC', '新用户注册送100积分+新手优惠券', 
        'NEW_USER_REWARD', 'PUBLISHED', 100, 
        '2024-01-01 00:00:00', '2025-12-31 23:59:59', 1, NOW(), NOW());

-- 规则2: APP渠道新用户额外奖励 (高优先级)
INSERT INTO rule (id, name, code, description, scene_code, status, priority, 
                  effective_time, expire_time, version, config_data, created_at, updated_at)
VALUES (1002, 'APP渠道新用户额外奖励', 'NEW_USER_REWARD_APP', 'APP渠道新用户额外送50积分', 
        'NEW_USER_REWARD', 'PUBLISHED', 200, 
        '2024-01-01 00:00:00', '2025-12-31 23:59:59', 1, '{"exclusive":false}', NOW(), NOW());

-- 规则3: 邀请注册双倍奖励 (最高优先级)
INSERT INTO rule (id, name, code, description, scene_code, status, priority, 
                  effective_time, expire_time, version, config_data, created_at, updated_at)
VALUES (1003, '邀请注册双倍奖励', 'NEW_USER_REWARD_INVITE', '被邀请注册的新用户双倍积分奖励', 
        'NEW_USER_REWARD', 'PUBLISHED', 300, 
        '2024-01-01 00:00:00', '2025-12-31 23:59:59', 1, '{"exclusive":false}', NOW(), NOW());

-- ------------------------------------------------------------
-- 3. 初始化规则条件 (RuleCondition)
-- ------------------------------------------------------------

-- 规则1条件: isNewUser == true
INSERT INTO rule_condition (id, rule_id, metadata_id, operator, logic_operator, value, sort_order, created_at, updated_at)
VALUES (1001, 1001, 101, 'EQ', 'AND', 'true', 1, NOW(), NOW());

-- 规则2条件: isNewUser == true AND channel == 'APP'
INSERT INTO rule_condition (id, rule_id, metadata_id, operator, logic_operator, value, sort_order, created_at, updated_at)
VALUES (1002, 1002, 101, 'EQ', 'AND', 'true', 1, NOW(), NOW());

INSERT INTO rule_condition (id, rule_id, metadata_id, operator, logic_operator, value, sort_order, created_at, updated_at)
VALUES (1003, 1002, 105, 'EQ', 'AND', 'APP', 2, NOW(), NOW());

-- 规则3条件: isNewUser == true AND inviterId IS NOT NULL
INSERT INTO rule_condition (id, rule_id, metadata_id, operator, logic_operator, value, sort_order, created_at, updated_at)
VALUES (1004, 1003, 101, 'EQ', 'AND', 'true', 1, NOW(), NOW());

INSERT INTO rule_condition (id, rule_id, metadata_id, operator, logic_operator, value, sort_order, created_at, updated_at)
VALUES (1005, 1003, 106, 'IS_NOT_NULL', 'AND', null, 2, NOW(), NOW());

-- ------------------------------------------------------------
-- 4. 初始化规则动作 (RuleAction)
-- ------------------------------------------------------------

-- 规则1动作1: 赠送100积分
INSERT INTO rule_action (id, rule_id, action_type, action_name, action_config, sort_order, created_at, updated_at)
VALUES (1001, 1001, 'GIVE_POINTS', '赠送注册积分', '{"points": 100, "reason": "新用户注册奖励"}', 1, NOW(), NOW());

-- 规则1动作2: 赠送新手优惠券
INSERT INTO rule_action (id, rule_id, action_type, action_name, action_config, sort_order, created_at, updated_at)
VALUES (1002, 1001, 'GIVE_COUPON', '赠送新手优惠券', '{"couponId": "NEWBIE_001", "couponName": "新手大礼包", "discount": 20}', 2, NOW(), NOW());

-- 规则1动作3: 升级等级到V1
INSERT INTO rule_action (id, rule_id, action_type, action_name, action_config, sort_order, created_at, updated_at)
VALUES (1003, 1001, 'UPGRADE_LEVEL', '升级用户等级', '{"targetLevel": "V1"}', 3, NOW(), NOW());

-- 规则2动作: 额外赠送50积分
INSERT INTO rule_action (id, rule_id, action_type, action_name, action_config, sort_order, created_at, updated_at)
VALUES (1004, 1002, 'GIVE_POINTS', 'APP渠道额外积分', '{"points": 50, "reason": "APP渠道新用户额外奖励"}', 1, NOW(), NOW());

-- 规则3动作1: 双倍积分 (200)
INSERT INTO rule_action (id, rule_id, action_type, action_name, action_config, sort_order, created_at, updated_at)
VALUES (1005, 1003, 'GIVE_POINTS', '邀请注册双倍积分', '{"points": 200, "reason": "邀请注册双倍积分奖励"}', 1, NOW(), NOW());

-- 规则3动作2: 赠送邀请专属优惠券
INSERT INTO rule_action (id, rule_id, action_type, action_name, action_config, sort_order, created_at, updated_at)
VALUES (1006, 1003, 'GIVE_COUPON', '赠送邀请专属券', '{"couponId": "INVITE_001", "couponName": "邀请专属券", "discount": 50}', 2, NOW(), NOW());

-- ------------------------------------------------------------
-- 5. 灰度发布配置 (可选)
-- ------------------------------------------------------------
-- 可按用户ID、渠道等维度进行灰度
-- INSERT INTO gray_release (...) VALUES (...);
