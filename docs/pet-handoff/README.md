# PET 宠物寄养服务系统｜项目交接

截至 2026-12-21，**Day 01 已复盘，下一步 Day 02 面向对象**。优先读取[学习进度](../../learning/00-学习计划/学习进度.md)和[最近复盘](../../daily/Day01.md)。本目录保留前四轮沟通原文，历史示例不能当作实测结果。

## 从这里继续

本科毕设、Java 后端实战和 2027 年春招实习准备共用一个项目。先读 [最新学习大纲](04-learning.md)，再按需查阅下列原文。

1. [系统开发顺序、业务流程与 Mermaid 图](01-workflow.md)
2. [毕业设计架构、初版排期及论文目录](02-graduation.md)
3. [认证方案修订与 AI 协作约定](03-auth.md)
4. [30 天学习大纲、算法练习及春招复盘](04-learning.md)

## 决策与变更

- 引入项目级 OpenSpec 管理功能变更。根目录运行 `npm ci` 恢复工具，使用 `npx openspec list` 查看变更。提案、规格、设计与任务放在 `openspec/changes/`，验证后归档，现行规格放在 `openspec/specs/`。每日学习进度和复盘仍分别维护在 `learning/00-学习计划/学习进度.md` 和 `daily/DayXX.md`。

- 2026-12-18 更新：API 接口文档统一选用 Swagger，取代历史方案中的 Knife4j。具体依赖及版本在搭建 Spring Boot 工程时核对。
- 已确定 Java 单体 Web 后端、Vue 3 前端，前后端通过 HTTP 和 JSON 对接。使用 Redis 缓存，自定义 JWT 认证流程，不引入 Spring Security。部署方式暂不限定。
- 建议组合为 Java 17、Spring Boot 3.x、Spring MVC、MyBatis-Plus、MySQL 8、Maven，以及 Vite、JavaScript、Pinia、Vue Router、Axios、Element Plus 和 ECharts。具体版本搭建时核对。
- 用成熟 JWT 库签发与验签，Redis 维护可撤销会话，拦截器校验身份和角色，业务层检查数据归属。房间防重以数据库事务和约束为准。
- 2026-12-21 已确认[第一版业务范围](../requirements.md)。多商家入驻，每个商家管理一家门店。角色为宠物主人、寄养商家、平台管理员。支持猫和狗，模拟支付和退款。优先验证同房同期并发预约、取消后释放、越权访问和重复支付。
- 第 3 轮替代早期认证及缓存建议。第 4 轮替代第 2 轮的开发日期安排，原论文目录、交付清单和测试用例继续参考。若时间不足，先简化公告、图表和页面装饰。

## 学习进度

计划 2026-12-18 至 2027-01-16，每天 5～6 小时。完成后再勾选。

- [x] Day 01　Java 基础、需求分析与首份 OpenSpec 设计阅读
- [ ] Day 02–04　面向对象、集合、异常与业务建模
- [ ] Day 05–08　MySQL、ER 图、SQL、索引和事务
- [ ] Day 09–12　Spring Boot、接口、数据访问和公共模块
- [ ] Day 13–16　Redis、JWT、角色权限和业务缓存
- [ ] Day 17–21　房间、预约、订单、照护和统计
- [ ] Day 22–26　前端基础、Vue 3 页面与接口联调
- [ ] Day 27–30　测试、论文与演示材料、简历和模拟面试

## 新会话起步提示

从 Day 02 的 Pet 构造方法和封装开始，再分析六个业务对象的关系。Agent 写代码并验证，学生阅读理解，避免反复出同类题。流程图用 Mermaid。Day 01 已确认[第一版范围](../requirements.md)，共读[OpenSpec 设计](../../openspec/changes/add-boarding-platform/design.md)，业务任务尚未实施。Pet 和两数之和已用 JDK 17 验证。提交与推送前先核查 Git 状态。
