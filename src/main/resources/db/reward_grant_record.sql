-- 奖励发放记录表
-- 用于解决分布式一致性问题的核心表
-- 1. 记录每次发放的详细信息
-- 2. 支持幂等性控制（biz_type + biz_id + reward_type 唯一）
-- 3. 支持失败重试和补偿

CREATE TABLE IF NOT EXISTS reward_grant_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    biz_type VARCHAR(32) NOT NULL COMMENT '业务类型，如：NEW_USER_REWARD',
    biz_id VARCHAR(64) NOT NULL COMMENT '业务单号，如：userId_timestamp',
    user_id VARCHAR(64) NOT NULL COMMENT '用户ID',
    reward_type VARCHAR(32) NOT NULL COMMENT '奖励类型：POINTS-积分, COUPON-优惠券, LEVEL-等级',
    reward_config TEXT NOT NULL COMMENT '奖励配置JSON',
    status VARCHAR(32) NOT NULL DEFAULT 'PENDING' COMMENT '发放状态：PENDING-待发放, PROCESSING-处理中, SUCCESS-成功, FAILED-失败',
    retry_count INT NOT NULL DEFAULT 0 COMMENT '重试次数',
    max_retry_count INT NOT NULL DEFAULT 3 COMMENT '最大重试次数',
    error_msg VARCHAR(512) DEFAULT NULL COMMENT '错误信息',
    external_serial_no VARCHAR(128) DEFAULT NULL COMMENT '外部系统返回的流水号',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted BOOLEAN NOT NULL DEFAULT FALSE COMMENT '是否删除',
    
    -- 唯一约束：保证幂等性
    UNIQUE KEY uk_biz_reward (biz_type, biz_id, reward_type),
    
    -- 索引：用于查询业务单号的所有记录
    KEY idx_biz_user (biz_type, biz_id, user_id),
    
    -- 索引：用于补偿任务查询待重试记录
    KEY idx_status_retry (status, retry_count),
    
    -- 索引：用于查询时间范围
    KEY idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='奖励发放记录表';
