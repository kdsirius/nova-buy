# 项目进度与演进路线

> 本文件为章节进度与演进顺序的唯一记录。原课程章节 ↔ 参考分支对照见 [`branch-map.md`](branch-map.md)；现态架构与红线见 [`arch/system-overview.md`](arch/system-overview.md) 与 [`arch/invariants.md`](arch/invariants.md)；单节决策与验证卡自 `40 / 2-26` 起见 `docs/adr/`。

## 当前节奏与顺序约定

- **演进路径**：`47 / 3-8`（逆向退单与商城退款对接全闭环，已通过）→ **阶段 A：平台工程化升级**（服务名与三级包名 → JDK 21 → 商城成熟化升级 → 前端工程化，一会话一项，先讨论再落盘）→ **阶段 B：课程收官与生产闭环**（SpotBugs → `37 / 2-23 ELK` & `38 / 2-24 监控` & 轻压测 → `48 / 4-3` 云环境集中部署）。
- **开发模式**：Vibe Engineering 2.0（小步增量 + 主仓库 `*UnitTest` 护栏 + GitHub Actions CI + 现态文档）。
- **状态枚举**：`未开始` / `待验收` / `已通过` / `后移` / `跳过`。

## 章节总览

| 序号 | 小节 | 主题 | 状态 | 备注 / 关键提交 |
| --- | --- | --- | --- | --- |
| 1–15 | 1-1 ~ 2-12 | 系统设计、试算、折扣策略、人群标签、锁单、责任链与结算 | 已通过 | 已重构为单模块 MVC |
| 16–20 | 2-13 ~ 3-2 | 结算规则、回调通知任务、拼团 UI 与接口对接 | 已通过 | — |
| 21–24 | 0-1 ~ 4-1 | 环境安装与第 1 阶段部署 | 跳过/后移 | 功能收官后集中处理 |
| 25–27 | 3-3 ~ 3-5 | 小商城对接锁单、结算与 UI | 已通过 | — |
| 28 | 4-2 | 第 2 阶段云部署 | 后移 | 功能收官后集中处理 |
| 29 | 3-6 | 浏览器指纹关联微信扫码登录 | 已通过 | 仅场景绑定，非生产认证 |
| 30–32 | 2-16 ~ 2-18 | RabbitMQ 引入、成团发 MQ 与商城双队列消费 | 已通过 | `e7d2428` / `a6fe976`（随后合并为单仓库 Monorepo） |
| 33 | 2-19 | Redisson 独占锁与 Lua 原子库存预占 | 已通过 | `1facc9c`（含双实例 8 并发抢位实测） |
| 34 | 2-20 | 函数式旁路缓存（`RedisCacheHelper`）与主/被动降级 | 已通过 | `caa801d` |
| 35 | 2-21 | 自研通用 Starter（`common-wrench-starter`）与 DCC | 已通过 | `a8ce9fe` |
| 36 | 2-22 | 原生 Spring AOP Advisor 动态限流与黑名单 | 已通过 | `24079fa` / `8f0a55b` |
| 37–38 | 2-23 ~ 2-24 | ELK AI MCP 检索 & 系统监控 AI MCP 分析 | 后移 | `b5d6b79`（收官与压测集中处理） |
| 39 | 2-25 | 逆向流程场景分析与工程缺口蓝图 | 已通过 | `9a41aac`（纯分析无代码） |
| 40 | 2-26 | 未支付退单流程（枚举策略路由 + 正向守卫 + SQL CAS） | 已通过 | 用户 IDEA 实测与 `TradeRefundFlowUnitTest`（10/10）全绿；同步升级 Vibe Engineering 2.0 与 GitHub Actions CI |
| 41 | 2-27 | 已支付未成团退单 & 抽离公共通知服务 | 已通过 | 用户 IDEA 实测验收通过，纯内存单测 21/21 全绿（新增 `TradeTaskServiceUnitTest` 5 项 + `PaidUnformedRefundUnitTest` 6 项） |
| 42 | 2-28 | 已支付已成团退单 & `notify_task` 升级 `uuid` | 已通过 | 用户 IDEA 实测验收通过，纯内存单测 28/28 全绿（新增 `PaidTeamRefundAndNotifyUuidUnitTest` 8 项，破坏性实验 2/2 拦截生效） |
| 43 | 2-29 | 消费退单 MQ 幂等恢复 Redis 锁单量 | 已通过 | 用户 IDEA 实测三步联调验收通过，纯内存单测 36/36 全绿（新增 `RefundReverseStockUnitTest` 8 项，破坏性实验 2/2 拦截生效） |
| 44 | 2-30 | 退单策略模板方法基类重构（刻意不引入退单责任链） | 已通过 | 用户验收通过，纯内存单测 42/42 全绿（新增 `RefundStrategyTemplateUnitTest` 6 项，破坏性实验 2/2 拦截生效） |
| 45 | 2-31 | 退单 HTTP 接口 & 超时未支付扫描 Job | 已通过 | 用户真实环境验收通过，纯内存单测 49/49 全绿（新增 `RefundApiAndTimeoutJobUnitTest` 7 项，破坏性实验 2/2 拦截生效） |
| 46 | 3-7 | 商城用户订单列表游标分页 & 退单 UI | 已通过 | 用户真实联调与 UI 验收通过；商城倒序游标分页、本地退单 CAS 守卫与 `order-list` 前端页，全仓纯内存单测 58/58 全绿（含商城首批 9 项，破坏性实验 2/2 拦截生效） |
| 47 | 3-8 | 双服务退单退款 MQ 闭环对接 | 已通过 | 真实双服务 + RabbitMQ + 支付宝沙箱支付与原路退款 `fundChange=Y` 端到端验收通过；商城 2×2 退单分流、`WAIT_REFUND` CAS 守卫、独立退单队列消费幂等退款、Alipay/Mock 双模式、Retrofit2 宽容反序列化与 `order-list` 前端对齐，全仓纯内存单测 70/70 全绿（商城 21 项，破坏性实验 2/2 拦截生效） |
| 48 | 4-3 | 第 3 阶段云环境集中部署 | 后移 | 最终收官阶段 |

## 后续演进待办清单（一会话一项，先讨论再落盘）

### 阶段 A：平台工程化升级（优先）

1. **服务名统一与三级包名规范化**（`已通过`）：确立项目名 **NovaBuy（星驰拼购）**，统一根 POM `nova-buy` 与三模块 `nova-buy-common` / `nova-group-buy-service` / `nova-mall-service`，升级为平级互斥三级包 `com.sirius.common` / `com.sirius.groupbuy` / `com.sirius.mall`（`GroupBuyApplication` / `MallApplication`）并统一配置前缀 `nova.dcc` / `nova.rate-limiter` 与标准 `spring.application.name`；全仓纯内存单测 76/76 全绿（新增 6 项自动装配与包隔离守卫，破坏性实验 2/2 拦截生效），真实双服务 JAR、Natapp 隧道、DCC 热更新与 `ego-browser` 未支付/已支付退单退款 MQ 闭环自测全部通过（详见 [`adr/A1-module-and-package-naming.md`](adr/A1-module-and-package-naming.md)）。
2. **JDK 升级至 21**（`待讨论`）：评估并规划 JDK 21 升级（含是否同步升级 Spring Boot 3.x、CI 与容器基础镜像更新）。
3. **商城服务成熟化升级**（`待讨论`）：讨论演进升级 `nova-mall-service` 的方案边界与拼团契约对接方式。
4. **前端工程化重构**（`待讨论`）：告别静态 HTML，选型并落地生产级前端工程与 Nginx 打包交付。

### 阶段 B：课程收官与生产闭环

5. **CI 静态代码质量门禁**（`待讨论`）：单独开 `chore/` 分支在 Maven 与 GitHub Actions CI 接入 `SpotBugs`（按需评估轻量 Checkstyle），集中清理历史潜在缺陷。
6. **可观测性与轻压测**（`后移`）：`37/2-23`（ELK）、`38/2-24`（监控）与 JMeter/k6 压测数据留存。
7. **最终云环境集中部署**（`后移`）：`48/4-3`（合并覆盖 `24/4-1`、`28/4-2`），对最终完整成品一次部署上线。
