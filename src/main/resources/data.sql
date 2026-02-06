-- 初始化数据

-- 元数据
INSERT INTO metadata (name, code, description, category, data_type, scene_code, required, deleted, created_at, updated_at) VALUES
('用户等级', 'userLevel', '用户等级', 'USER', 'STRING', 'order', true, false, NOW(), NOW()),
('订单金额', 'orderAmount', '订单金额', 'ORDER', 'DECIMAL', 'order', true, false, NOW(), NOW()),
('商品类型', 'productType', '商品类型', 'PRODUCT', 'STRING', 'order', true, false, NOW(), NOW()),
('用户积分', 'userPoints', '用户积分', 'USER', 'INTEGER', 'order', false, false, NOW(), NOW()),
('设备类型', 'deviceType', '设备类型', 'DEVICE', 'STRING', 'order', false, false, NOW(), NOW());

-- 资源
INSERT INTO resource (name, code, description, resource_type, status, deleted, created_at, updated_at) VALUES
('规则模板', 'rule_template', '规则模板管理', 'TEMPLATE', true, false, NOW(), NOW()),
('规则配置', 'rule_config', '规则配置管理', 'RULE', true, false, NOW(), NOW()),
('版本管理', 'version', '版本管理', 'VERSION', true, false, NOW(), NOW()),
('灰度发布', 'gray', '灰度发布管理', 'GRAY', true, false, NOW(), NOW()),
('监控日志', 'monitor', '监控日志查看', 'MONITOR', true, false, NOW(), NOW());

-- 权限
INSERT INTO permission (name, code, description, resource_id, action, deleted, created_at, updated_at) VALUES
('规则模板查看', 'rule_template:view', '查看规则模板', 1, 'view', false, NOW(), NOW()),
('规则模板编辑', 'rule_template:edit', '编辑规则模板', 1, 'edit', false, NOW(), NOW()),
('规则配置查看', 'rule_config:view', '查看规则配置', 2, 'view', false, NOW(), NOW()),
('规则配置编辑', 'rule_config:edit', '编辑规则配置', 2, 'edit', false, NOW(), NOW()),
('规则发布', 'rule_config:publish', '发布规则', 2, 'publish', false, NOW(), NOW()),
('版本查看', 'version:view', '查看版本', 3, 'view', false, NOW(), NOW()),
('版本回滚', 'version:rollback', '版本回滚', 3, 'rollback', false, NOW(), NOW()),
('灰度查看', 'gray:view', '查看灰度', 4, 'view', false, NOW(), NOW()),
('灰度配置', 'gray:config', '配置灰度', 4, 'config', false, NOW(), NOW()),
('监控查看', 'monitor:view', '查看监控', 5, 'view', false, NOW(), NOW());

-- 角色
INSERT INTO role (name, code, description, status, deleted, created_at, updated_at) VALUES
('超级管理员', 'super_admin', '超级管理员，拥有所有权限', true, false, NOW(), NOW()),
('规则管理员', 'rule_admin', '规则管理员，负责规则配置', true, false, NOW(), NOW()),
('业务运营', 'operator', '业务运营人员，只能查看和配置规则', true, false, NOW(), NOW()),
('查看人员', 'viewer', '只能查看，不能修改', true, false, NOW(), NOW());

-- 规则模板
INSERT INTO rule_template (name, code, description, template_type, scene_code, version, status, deleted, created_at, updated_at) VALUES
('满减规则模板', 'full_reduction_template', '满X减Y的规则模板', 'BASIC', 'order', 1, true, false, NOW(), NOW()),
('折扣规则模板', 'discount_template', '打X折的规则模板', 'BASIC', 'order', 1, true, false, NOW(), NOW()),
('新人福利模板', 'new_user_template', '新人专享福利规则', 'BASIC', 'order', 1, true, false, NOW(), NOW());
