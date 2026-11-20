# 知遇相亲交友平台（zhiyu-match）

以实名认证为信任底座、双向心动为匹配机制、申请制聊天为安全屏障的相亲交友平台。本仓库包含 Spring Boot 后端工程、数据库脚本、产品/需求/规划文档与交互原型。

> **当前状态（2026-11-20）**：后端处于"工程骨架 + 业务 Service"阶段——数据库脚本、实体/Mapper、JWT/AES/BCrypt 基础设施已就绪，但**尚未实现任何 Controller，80 个 HTTP 接口均不可调用**；前端目前只有静态 HTML 原型，无实际前端工程。实施排期与现状基线见 `docs/03-开发规划路线文档.md` 第 2 章。

---

## 1. 技术栈

| 层 | 技术 | 版本/说明 |
|---|---|---|
| 基础框架 | Spring Boot | 3.2.5 |
| 语言 | Java | 17 |
| ORM | MyBatis-Plus | 3.5.5（逻辑删除字段 `deleted`） |
| 数据库 | MySQL | 8.x |
| 安全 | JWT（jjwt 0.11.5）+ BCrypt（`spring-security-crypto`）+ AES | 不引入 Spring Security starter，避免默认过滤器链拦截接口 |
| 实时通信 | Spring WebSocket | 配置骨架已有，Handler 尚未实现 |
| 构建 | Maven + spring-boot-maven-plugin | 可执行 jar |
| 测试 | spring-boot-starter-test | 已引入，测试代码待补 |

---

## 2. 功能模块

| 模块 | 范围 |
|---|---|
| FR-01 账号与认证 | 注册登录、实名审核、密码找回/修改、账号注销 |
| FR-02 资料与择偶条件 | 资料卡、完整度、相册、隐私、图片上传 |
| FR-03 推荐与匹配 | 推荐、搜索、心动、匹配、心动记录 |
| FR-04 沟通 | 聊天申请、会话、WebSocket 私信、拉黑举报、站内通知 |
| FR-05 动态社区 | 动态发布/审核、动态流、点赞评论、我的动态 |
| FR-06 会员增值 | 套餐、沙箱支付、权益生效、订单、谁看过我 |
| FR-07 线下活动 | 活动浏览、报名与候补 |
| FR-08 后台管理 | 管理员、用户治理、认证/内容审核、举报处置、运营配置、统计看板、操作日志 |

合计 44 个功能点、80 个 API，详见 `docs/01-需求澄清文档.md` 与 `docs/02-接口文档.md`。

---

## 3. 目录结构

```
zhiyu-match/
├── db/
│   ├── schema.sql                 # 25 张表建表脚本（含 CREATE DATABASE）
│   └── data.sql                   # 管理员、套餐、演示用户、活动初始化数据
├── docs/
│   ├── 01-需求澄清文档.md          # 44 功能点规则与验收
│   ├── 02-接口文档.md              # 80 个 API 契约
│   ├── 03-开发规划路线文档.md      # 现状基线与 11 周排期
│   ├── 04-PRD产品需求文档.md       # 产品定位、用户故事、旅程
│   └── 05-前端手动开发步骤文档.md  # 前端落地操作清单
├── prototype/
│   ├── index.html                 # 原型导航页
│   ├── user.html                  # 用户端 H5，19 屏
│   └── admin.html                 # 管理端 Web，10 屏
├── src/main/java/com/zhiyu/match/
│   ├── common/                    # Result、PageResult、BusinessException、全局异常处理
│   ├── config/                    # MyBatis-Plus、Web MVC、WebSocket 配置
│   ├── dto/ entity/ mapper/       # 数据传输对象、实体、Mapper
│   ├── security/                  # JwtUtil、拦截器、UserContext、AesCipher
│   ├── service/ service/impl/     # AuthService、ProfileService、MatchService、SmsCodeService
│   └── support/                   # UserCardAssembler
├── src/main/resources/
│   ├── application.yml            # 数据源、JWT、上传、配额等配置
│   ├── cities.json                # 省市字典（未被代码加载）
│   └── sensitive.txt              # 敏感词库（未被代码加载）
├── pom.xml
└── README.md
```

---

## 4. 环境要求

- JDK 17
- Maven 3.8+
- MySQL 8.x（字符集建议 `utf8mb4`）

---

## 5. 快速开始

### 5.1 初始化数据库

```bash
mysql -u root -p < db/schema.sql
mysql -u root -p < db/data.sql
```

`schema.sql` 内含 `CREATE DATABASE zhiyu_match`，`data.sql` 需在 `schema.sql` 之后执行。

### 5.2 修改本地配置

编辑 `src/main/resources/application.yml`，按本机环境修改数据源：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/zhiyu_match?...
    username: root
    password: root
```

其余关键配置见第 6 章。

### 5.3 启动后端

IDE 中直接运行 `com.zhiyu.match.ZhiyuApplication`，或命令行：

```bash
mvn spring-boot:run
# 或
mvn clean package
java -jar target/zhiyu-match-1.0.0.jar
```

默认端口：`http://localhost:8080`。

> 由于当前没有 Controller，启动后没有可调用的 HTTP 接口（全局异常处理除外）。接口实现进度按 `docs/03-开发规划路线文档.md` 的 8 个阶段推进。

---

## 6. 默认账号

`db/data.sql` 预置以下账号，密码均为 **123456**（BCrypt 密文入库）：

| 账号 | 角色 | 说明 |
|---|---|---|
| `admin` | SUPER | 超级管理员，可查看操作日志、维护套餐与活动 |
| `oper` | OPER | 运营，可审核内容、处置工单、查看统计 |

演示用户（密码同为 `123456`）：

| 手机号 | 昵称 | 状态 |
|---|---|---|
| `13800000001` | 林小满 | 已认证 + 会员（会员到期时间由初始化脚本动态生成） |
| `13800000002` | 陈亦然 | 已认证 |
| `13800000003` | 周韵 | 已认证，关闭了允许搜索 |
| `13800000004` | 许青山 | 审核中 |

---

## 7. 关键配置说明

| 配置项 | 默认值 | 说明 |
|---|---|---|
| `zhiyu.dev-mode` | `true` | 开发模式：验证码直接返回。**答辩演示前改为 `false`** |
| `zhiyu.audit.auto-pass` | `true` | 审核自动通过。**答辩演示前改为 `false`**，验证真实人工审核链路 |
| `zhiyu.jwt.secret` | 文件内明文占位值 | 正式环境务必外置为环境变量或配置中心密钥 |
| `zhiyu.jwt.expire-seconds` | `604800` | JWT 有效期 7 天 |
| `zhiyu.pay.secret` | 文件内 mock 值 | HMAC-SHA256 回调验签密钥，demo 用 |
| `zhiyu.upload.path` | `./upload` | 上传文件根目录，相对启动目录；URL 前缀 `/upload/` |
| `zhiyu.upload.max-size` | `5242880` | 单文件上限 5MB |
| `zhiyu.quota.*` | 20 / 10 / 50 / 10 | 心动、申请（免费/会员）、动态每日配额 |

注意：`application.yml` 当前含明文密钥与开发开关，仅适合本地开发与毕设演示。

---

## 8. 文档与原型

| 资源 | 用途 |
|---|---|
| `docs/01-需求澄清文档.md` | 功能点、全局规则 G-01~G-16、实现约定 C-01~C-12、E2E 验收 |
| `docs/02-接口文档.md` | 80 个 API 的 URL、权限、报文与状态码 |
| `docs/03-开发规划路线文档.md` | 现状基线、11 周 8 阶段排期、风险与降级路径 |
| `docs/04-PRD产品需求文档.md` | 产品定位、用户画像、用户故事、核心旅程 |
| `docs/05-前端手动开发步骤文档.md` | 前端工程从零搭建的操作清单 |
| `prototype/index.html` | 原型导航入口，浏览器直接打开即可 |

原型是静态交互稿，按钮不提交数据，仅作视觉与流程参考。

---

## 9. 开发路线摘要

| 阶段 | 周次 | 内容 |
|---|---|---|
| P0 | W1 | 工程基线：鉴权、脱敏、配额、缓存、敏感词等公共组件 |
| P1 | W2~W3 | 账号认证 + 资料 + 上传（20 API） |
| P2 | W4 | 推荐与匹配（5 API） |
| P3 | W5~W6 | 沟通与 WebSocket（14 API） |
| P4 | W7 | 动态社区（8 API） |
| P5 | W8 | 会员、活动、访客权益（11 API） |
| P6 | W9 | 后台治理（22 API），关闭 dev 开关 |
| P7 | W10~W11 | 联调、压测、安全验证、论文与答辩 |

---

## 10. 常见问题

| 问题 | 处理 |
|---|---|
| 启动时报数据库连接失败 | 检查 MySQL 是否运行、账号密码是否与 `application.yml` 一致、数据库是否已建 |
| 上传图片后访问 404 | 确认 `zhiyu.upload.path` 目录存在且可写，URL 前缀 `/upload/` 与静态资源映射一致 |
| 验证码直接显示在响应中 | `dev-mode=true` 所致，演示前改为 `false` |
| 审核总是自动通过 | `audit.auto-pass=true` 所致，演示前改为 `false` |
| 日志 SQL 太多 | 开发期 `StdOutImpl` 打印 SQL，上线改为 `NoLoggingImpl` |
| 删除数据后仍可查到 | MyBatis-Plus 逻辑删除字段 `deleted`，物理记录保留 |
| 前端页面在哪里 | 本仓库只有 `prototype/` 静态原型；实际前端工程按 `docs/05` 手动搭建 |

---

## 11. 合规提示

- 手机号对外脱敏显示为 `138****1234`，身份证 AES 加密落库、仅审核详情页解密；
- 注销后匿名化并改写手机号释放唯一索引；
- 支付为沙箱模拟，不涉及真实资金；
- 敏感词与内容审核均为人工流程，不接入第三方内容安全服务。
