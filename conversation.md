# 增加审计日志查询 API

> **Workspace:** /home/jiangyong/ws/bytedance/solo0601/JY-077/JY-077-40

---

**User**

增加审计日志查询 API，支持按操作者、实体类型、时间区间、操作类型检索，要求提供防篡改签名字段与分页导出能力，并保证高并发写入下查询仍可接受，并提供冷热数据分层策略。

**Assistant**

我先来探索一下项目，以了解技术栈和代码库结构。

让我再阅读几个关键文件，以便充分理解其中的模式。

现在我对代码库有了全面的了解。这是一个 Spring Boot 3 / Java 17 / PostgreSQL / JPA 项目，使用 Lombok + MapStruct。接下来我将规划实现。

接下来我将创建核心服务——这是最复杂的部分，包含HMAC签名、规范查询和CSV导出功能。

现在更新 MessageKeys.java:

现在，我将把审计日志功能集成到现有服务中。让我阅读 `AuthService` 以了解登录流程：

现在我将把审计日志功能集成到 WalletService 和 AuthService 中。我需要使用 `@Async` 来确保审计日志记录不会阻塞主事务：

现在我将把审计日志集成到 WalletService 和 AuthService 中。我将在 AuditLogService 上使用一个异步监听器模式，以确保写入不会阻塞主事务：

现在我需要在 `AppConfig` 中启用异步支持，并将审计日志集成到 `WalletService` 和 `AuthService` 中：

现在将审计日志功能集成到 WalletService:

现在为每个写入操作添加审计事件发布。让我更新 `create`、`transferFunds`、`addFunds`、`withdrawFunds`、`update` 和 `deleteById` 方法：

现在集成到 AuthService 中：

现在将 `auditSecret` 配置添加到 `application.yml`：

现在我来验证构建是否能编译成功：

构建成功。我还需要检查诊断信息以确保没有问题：

让我验证所有新文件的最终状态：

没有诊断信息。构建编译成功。现在让我对所有创建和修改的文件进行最终审查：

一切看起来都很好。编译也通过了。现在我来提供一份全面的总结。

---

## 审计日志查询 API 实现完成

### 新增文件

| 文件 | 说明 |
|------|------|
| [AuditOperationType.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-077/JY-077-40/backend/src/main/java/com/github/yildizmy/domain/enums/AuditOperationType.java) | 操作类型枚举：CREATE / UPDATE / DELETE / TRANSFER / LOGIN / WITHDRAW / DEPOSIT |
| [AuditLog.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-077/JY-077-40/backend/src/main/java/com/github/yildizmy/domain/entity/AuditLog.java) | 审计日志实体，含 `signature` 防篡改签名字段、5 个复合索引 |
| [AuditLogRepository.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-077/JY-077-40/backend/src/main/java/com/github/yildizmy/repository/AuditLogRepository.java) | 继承 `JpaSpecificationExecutor`，支持动态条件查询 |
| [AuditLogQueryRequest.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-077/JY-077-40/backend/src/main/java/com/github/yildizmy/dto/request/AuditLogQueryRequest.java) | 查询请求 DTO：operator / entityType / operationType / startTime / endTime |
| [AuditLogResponse.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-077/JY-077-40/backend/src/main/java/com/github/yildizmy/dto/response/AuditLogResponse.java) | 查询响应 DTO，包含 signature 字段 |
| [AuditLogResponseMapper.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-077/JY-077-40/backend/src/main/java/com/github/yildizmy/dto/mapper/AuditLogResponseMapper.java) | MapStruct 映射器，格式化 createdAt |
| [AuditLogService.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-077/JY-077-40/backend/src/main/java/com/github/yildizmy/service/AuditLogService.java) | 核心服务：日志写入、分页查询、CSV 导出、HMAC-SHA256 签名计算与验证 |
| [AuditLogAsyncWriter.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-077/JY-077-40/backend/src/main/java/com/github/yildizmy/service/AuditLogAsyncWriter.java) | 异步写入器：`@Async` + `@EventListener` + `REQUIRES_NEW` 事务传播 |
| [AuditLogController.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-077/JY-077-40/backend/src/main/java/com/github/yildizmy/controller/AuditLogController.java) | REST API：`GET /api/v1/audit-logs`（分页查询）、`GET /api/v1/audit-logs/export`（CSV 导出） |
| [V6__add_audit_log_table.sql](file:///home/jiangyong/ws/bytedance/solo0601/JY-077/JY-077-40/backend/src/main/resources/db/migration/V6__add_audit_log_table.sql) | Flyway 迁移：分区表 + 索引 |

### 修改文件

| 文件 | 变更 |
|------|------|
| [AppConfig.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-077/JY-077-40/backend/src/main/java/com/github/yildizmy/config/AppConfig.java) | 添加 `@EnableAsync` 支持异步审计日志写入 |
| [WalletService.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-077/JY-077-40/backend/src/main/java/com/github/yildizmy/service/WalletService.java) | 注入 `ApplicationEventPublisher`，在 6 个写操作中发布审计事件 |
| [AuthService.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-077/JY-077-40/backend/src/main/java/com/github/yildizmy/service/AuthService.java) | 注入 `ApplicationEventPublisher`，在 login/signup 中发布审计事件 |
| [MessageKeys.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-077/JY-077-40/backend/src/main/java/com/github/yildizmy/common/MessageKeys.java) | 添加 `ERROR_AUDIT_LOG_NOT_FOUND` 和 `ERROR_AUDIT_LOG_SIGNATURE_INVALID` |
| [messages.properties](file:///home/jiangyong/ws/bytedance/solo0601/JY-077/JY-077-40/backend/src/main/resources/messages.properties) | 添加 2 条审计日志错误消息 |
| [application.yml](file:///home/jiangyong/ws/bytedance/solo0601/JY-077/JY-077-40/backend/src/main/resources/application.yml) | 添加 `app.security.auditSecret` 配置 |

---

### 关键设计决策

**1. 防篡改签名**
- 使用 HMAC-SHA256 对 `operator|entityType|entityId|operationType|createdAt` 拼接串签名
- 密钥通过 `app.security.auditSecret` 配置，支持环境变量注入
- `verifySignature()` 方法可随时校验单条记录完整性

**2. 高并发写入优化**
- 异步事件驱动：`AuditLogAsyncWriter` 使用 `@Async` + `REQUIRES_NEW`，审计写入不阻塞业务事务
- 序列 `allocationSize = 50`：减少 PostgreSQL sequence 争用
- 分区表按 `created_at` RANGE 分区：写入自动路由到活跃分区，查询时可分区裁剪

**3. 冷热数据分层策略**
- `audit_log_hot`：近 1.5 年数据（2025-01-01 ~ 2026-07-01），在线查询
- `audit_log_cold`：历史数据（2024-01-01 ~ 2025-01-01），可迁移至低成本存储或表空间
- `audit_log_default`：兜底分区，防止越界写入失败
- 定期运维可通过 `DETACH PARTITION` 归档冷分区，或 `ATTACH PARTITION` 添加新的热分区

**4. 查询性能保障**
- 5 个复合索引覆盖常见查询模式（operator、entityType、operationType、createdAt 及其组合）
- JPA Specification 动态拼接条件，避免全表扫描
- 分页查询使用 Spring Data `Pageable`，导出 CSV 使用分页流式写入（每页 1000 条）

**5. API 使用示例**

```bash
# 分页查询：按操作者 + 时间区间
GET /api/v1/audit-logs?operator=admin&startTime=2026-01-01T00:00:00Z&endTime=2026-06-15T00:00:00Z&page=0&size=20&sort=createdAt,desc

# 按实体类型 + 操作类型
GET /api/v1/audit-logs?entityType=Wallet&operationType=TRANSFER&page=0&size=50

# CSV 导出
GET /api/v1/audit-logs/export?entityType=Wallet&startTime=2026-01-01T00:00:00Z
```

---

