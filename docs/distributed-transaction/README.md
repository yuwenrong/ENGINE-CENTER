# 奖励发放分布式事务解决方案

## 文档清单

| 文档 | 说明 |
|-----|------|
| [reward-distributed-transaction-solution.md](./reward-distributed-transaction-solution.md) | 完整技术方案文档 |
| [quick-start.md](./quick-start.md) | 快速接入指南 |

## 代码文件清单

### 新增文件

```
src/main/java/com/example/engine_center/demo/reward/
├── entity/
│   └── RewardGrantRecord.java          # 发放记录实体
├── repository/
│   └── RewardGrantRecordRepository.java # 数据访问层
├── exception/
│   └── RewardGrantException.java        # 异常定义
├── service/
│   ├── RewardGrantService.java          # 核心发放服务
│   └── RewardRetryHandler.java          # 重试处理器
├── job/
│   └── RewardCompensationJob.java       # 定时补偿任务
├── NewUserRewardService.java            # 已优化（原有文件修改）
└── NewUserRewardResponse.java           # 已优化（原有文件修改）

src/main/resources/db/
└── reward_grant_record.sql              # 建表SQL
```

## 快速导航

- **想了解架构设计？** → 阅读 [reward-distributed-transaction-solution.md](./reward-distributed-transaction-solution.md)
- **想快速接入？** → 阅读 [quick-start.md](./quick-start.md)
