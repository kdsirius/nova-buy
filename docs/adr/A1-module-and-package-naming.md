# 阶段 A.1：NovaBuy 服务名统一与三级包名规范化

## 1. 背景与目标
- 原双业务服务启动类均位于二级包 `com.sirius`，覆盖了 Starter 包 `com.sirius.wrench`，导致默认 `@ComponentScan` 实际误扫 `@AutoConfiguration` 类，且 `s-pay-mall-service` 仍带有课程 Demo 痕迹。
- 确立平台品牌名 **NovaBuy（星驰拼购）**，统一三模块命名、升级平级互斥三级包、修正标准 `spring.application.name` 并统一 Starter 配置前缀，在不破坏数据库、MQ 拓扑、业务 Redis Key 与 HTTP 契约的前提下完成工程化收口。

## 2. 关键决策与取舍
- **模块与包根映射（严格平级隔离）**：
  - 根聚合 POM：`com.sirius:nova-buy:1.0-SNAPSHOT`（外层本地磁盘目录本次不动，防工作区路径失效）；
  - `common-wrench-starter` → `nova-buy-common`（薄 JAR，包根 `com.sirius.common`，配置前缀 `nova.dcc` / `nova.rate-limiter`，频道前缀 `NOVA_DCC_TOPIC_`）；
  - `group-buy-service` → `nova-group-buy-service`（`8091`，包根 `com.sirius.groupbuy`，启动类 `GroupBuyApplication`）；
  - `s-pay-mall-service` → `nova-mall-service`（`8080`，包根 `com.sirius.mall`，启动类 `MallApplication`）。
- **测试包镜像规范**：移除原 `com.sirius.test.*` 冗余中间层，测试包与主源码三级包完全镜像；经用户确认，同步更新商城 2 个既有单测中的模块回退目录字符串（零断言改动）。
- **不变边界**：数据库名/表结构、MQ Exchange/Queue/RoutingKey、业务 Redis Key、HTTP API 路径、`dcc.system: group-buy-market`、`nofify_task_mapper.xml` 文件名与 `docs/dev-ops/nginx/s-pay-mall/` 静态前端目录（留待阶段 A.4）均维持不变；3 份 `.gitignore` 本地私有配置无损平移至新模块目录且不入库。

## 3. 验证记录
- **全仓构建与纯内存单测（JDK 8）**：`mvn -o -B clean test package` 全量成功，**76/76** 通过（`nova-buy-common` 4 + `nova-group-buy-service` 50 + `nova-mall-service` 22，较重构前 +6 项自动装配与包隔离守卫）。
- **破坏性实验（2/2 拦截生效）**：
  1. 将 `AutoConfiguration.imports` 中 `DccAutoConfiguration` 改回旧包名 `com.sirius.wrench.*` → `CommonAutoConfigurationUnitTest` 红灯拦截；
  2. 移除 `RateLimiterAutoConfiguration#rateLimiterPointcutAdvisor` 上的 `@Role(BeanDefinition.ROLE_INFRASTRUCTURE)` → `CommonAutoConfigurationUnitTest` 红灯拦截；随后均还原复测全绿。
- **真实双服务与浏览器全链路端到端自测**：
  - 拉起 `nova-group-buy-service.jar`（8091）、`nova-mall-service.jar`（8080，Mock 支付模式）与静态前端，`ego-browser` 真实操作商品页与订单页完成两类闭环：① 未支付开团单 `274099498721`（`xfg03`）点击退单 → `pay_order=CLOSE`、`group_buy_order_list=2`、`lock_count=0`、`notify_task=1`（`trade_unpaid2refund`）且消费 MQ 恢复 Redis `_recovery`；② 已支付未成团单 `644458531184`（`xfg04`）完成结算后点击退单 → `WAIT_REFUND` → 独立队列消费 `paid_unformed` → `[MOCK支付] 本地模拟退款成功` → `CLOSE`，拼团消费 MQ 恢复 `_recovery`；
  - Natapp 隧道 `http://d2d47f36.natappfree.cc` 穿透查询返回 `code=0000`；`nova-buy-common` DCC 热更新经 `NOVA_DCC_TOPIC_group-buy-market` 实时触发降级 `E0003` 并还原，且动态限流 Advisor 触发 `0006` 保护；测后已清理测试流水并释放全部端口。
