# 项目说明

这是一个基于 Spring Boot 的后端项目，使用阿里云 DashScope API 集成 Qwen 大模型。
请在所有代码生成和修改时严格遵守本文件中的规范。

---

## 技术栈

| 层次 | 技术 |
|------|------|
| 框架 | Spring Boot 3.x |
| 语言 | Java 17 |
| ORM | MyBatis-Plus |
| 数据库 | MySQL 8.0 |
| 缓存 | Redis |
| AI 接入 | 阿里云 DashScope（Qwen 系列） |
| 构建工具 | Maven |
| 测试 | JUnit 5 + Mockito |

---

## 项目结构

```
src/main/java/com/example/
├── controller/       # REST 接口层，只做参数校验和转发
├── service/          # 业务逻辑层（必须有接口 + 实现类）
│   └── impl/
├── mapper/           # MyBatis-Plus Mapper 层
├── entity/           # 数据库实体类（与表一一对应）
├── dto/              # 数据传输对象（请求/响应 DTO）
├── vo/               # 视图对象（前端展示用）
├── common/
│   ├── result/       # 统一返回值 Result<T>
│   ├── exception/    # 全局异常处理
│   ├── enums/        # 业务枚举
│   └── constant/     # 常量类
└── config/           # 配置类（Spring Bean 配置）
```

---

## 代码规范

### 必须遵守
- 遵循**阿里巴巴 Java 开发手册**（泰山版）
- 所有 Service 层必须**先定义接口，再写实现类**
- 统一使用 `Result<T>` 包装所有 Controller 返回值
- **禁止使用魔法值**，字符串常量放 `constant` 包，业务状态用枚举
- 类、方法、字段必须写 JavaDoc 注释
- 方法参数超过 3 个时，封装为 DTO 对象

### 命名规范
- 类名：大驼峰 `UserService`
- 方法名/变量名：小驼峰 `getUserById`
- 常量：全大写下划线 `MAX_RETRY_COUNT`
- 数据库表字段：下划线 `user_name` → 实体类映射驼峰 `userName`
- DTO 后缀：`XxxReqDTO`（请求）、`XxxRespDTO`（响应）

### 禁止事项
- 禁止在 Controller 层写业务逻辑
- 禁止直接返回 Entity 到前端（用 VO 或 DTO 转换）
- 禁止使用 `System.out.println`，统一使用 `@Slf4j` + `log.info/error`
- 禁止捕获异常后静默处理（不打日志、不抛出）
- 禁止在循环中执行数据库查询（N+1 问题）

---

## AI / DashScope 集成规范

- API Key 通过环境变量注入，**不得硬编码在代码中**
- 使用 `application-local.yml` 存放本地密钥（已加入 .gitignore）
- 模型名称通过配置文件指定，方便切换：
  ```yaml
  dashscope:
    api-key: ${DASHSCOPE_API_KEY}
    model: qwen-max
    base-url: https://dashscope.aliyuncs.com/compatible-mode/v1
  ```
- 所有 AI 调用必须设置超时时间（建议 30s）
- AI 响应必须做异常处理，避免因模型超时影响主流程

---

## 异常处理规范

```java
// 使用全局异常处理器，不在业务代码中写 try-catch（除非需要特殊处理）
@RestControllerAdvice
public class GlobalExceptionHandler {
    // 业务异常 → 返回业务错误码
    // 系统异常 → 返回 500，打印完整堆栈
}
```

- 自定义业务异常：`BusinessException(ErrorCode errorCode)`
- 错误码统一在 `ErrorCodeEnum` 中定义

---

## 数据库规范

- 所有表必须有 `id`（bigint 主键）、`create_time`、`update_time`、`is_deleted`（逻辑删除）
- 使用 MyBatis-Plus 的逻辑删除注解：`@TableLogic`
- 复杂查询写 XML（放 `resources/mapper/`），简单 CRUD 用 MyBatis-Plus 内置方法
- 禁止在生产环境执行 `DELETE`（只做逻辑删除）

---

## Git 规范

- 分支命名：`feature/功能名`、`fix/问题描述`、`hotfix/紧急修复`
- Commit 格式：`feat: 新增xxx功能` / `fix: 修复xxx问题` / `refactor: 重构xxx`
- **不得将以下内容提交到仓库**：密钥、密码、本地配置文件（.env、application-local.yml）

---

## 测试规范

- Service 层必须有单元测试，覆盖率 > 60%
- 使用 `@SpringBootTest` 做集成测试
- Mock 外部依赖（数据库、Redis、AI 接口）
- 测试数据使用固定值，禁止依赖随机数

---

## 当前主要模块（给 AI 的上下文提示）

- **催收报告模块**：处理第三方催收系统上报数据，解析、校验、入库
- **AI 集成模块**：通过 DashScope 调用 Qwen 模型，处理智能分析类需求

---

## 给 AI 助手的工作指引

1. 修改代码前，先阅读相关文件了解现有实现
2. 生成代码时，优先复用项目中已有的工具类和公共组件
3. 遇到不确定的业务逻辑，**先询问再实现**，不要自行假设
4. 每次生成较大改动时，列出影响到的文件清单
5. 涉及数据库 Schema 变更时，同步生成对应的 Flyway 迁移脚本
