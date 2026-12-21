# Design

## Context

首版目标是让三种角色从同一笔订单核对房间、照护、评价和收入。仓库目前只有 Java 练习与文档，以下接口均为拟定设计。

## Goals / Non-Goals

统一使用北京时间和人民币。先做本地演示，单体服务即可完成事务，不引入微服务或真实支付。

## Decisions

### 开发概要设计

1. 主人在 Vue 3 选择宠物和可订房间。Axios 提交日期，Spring MVC 接收参数，业务层核对归属和价格，MyBatis-Plus 写入 MySQL，返回订单号与金额。
2. 商家审核后主人模拟付款。商家登记入住、照护和离店，主人在时间轴查看动态。
3. 主人评价后，门店展示公开评分。管理员查订单、处理违规评价，ECharts 展示按权限查询的统计结果。

```mermaid
flowchart LR
 A[待审核] -->|通过| B[待支付]
 A -->|拒绝| R[已拒绝]
 A -->|取消或超时| X[已取消]
 B -->|取消或超时| X
 B -->|支付| C[待入住]
 C -->|取消或拒绝入住| F[已退款]
 C --> D[寄养中] --> E[已完成]
```

### 关键取舍

- 身份与权限。密码加盐哈希；成熟 JWT 库验签，Redis 保存会话，退出或禁用时撤销。单靠令牌过期无法立即下线。拦截器查角色，业务层从会话获取主人或门店，拒绝跨账号读写。图片同样检查归属。
- 预约。只查空房再写入会发生并发冲突。在同一事务内锁定房间、复核可用性、保存订单单价和金额、按晚写占用表。房间编号与日期联合唯一，离店日不写入。冲突整单回滚。拒绝、取消、退款只删除本单占用。
- 订单。更新时要求当前状态匹配，审核与支付分别检查提交后 24 小时和审核通过后 30 分钟的期限。定时任务清理超时单，接口同时检查期限。支付记录按订单和操作类型唯一，重复请求不重复记账。金额用 BigDecimal 和 DECIMAL。
- 数据。用户关联宠物，商家关联一家门店及多个房间。订单关联多条照护、异常、支付记录及最多一条评价。评价表的订单号唯一。隐藏保留原因、操作者和时间。初期直接查询公开评分平均值，避免另存均分导致不同步。Redis 只缓存商家基础资料，更新提交后删缓存。
- 看板。订单按创建日计数，收入按完成日汇总已完成订单实付额。默认展示近七天趋势，平台可补充猫狗占比与热门商家排行。商家看今日预约、在住数、空房数及本月收入。无数据时显示零或空图。

### 核心 API 清单

统一前缀 `/api`。路径中的 id 均为必填整数。除查询参数外，其余参数在 JSON 请求体，默认必填，问号表示选填。无有效会话返回 401，越权返回 403，字段不合法返回 400。成功默认 200。后续 Swagger 与下表保持一致。

| 用途 | 方法与路径 | 角色 | 关键参数 | 成功结果 | 典型错误 |
|---|---|---|---|---|---|
| 注册、登录 | POST /auth/register、/auth/login | 访客 | account、password 字符串 | 账号编号或令牌 | 409 重名、401 凭据错误 |
| 退出 | POST /auth/logout | 登录用户 | 无 | 会话撤销 | 401 已过期 |
| 建档 | POST /pets | 主人 | name、species 字符串，vaccinated 布尔，age? 整数 | 201 宠物编号 | 400 类型不支持 |
| 申请入驻 | POST /merchants | 商家 | name、manager、phone、address、hours、license 字符串，photos 字符串数组 | 201 待审核 | 409 重复门店 |
| 入驻审核 | POST /admin/merchants/{id}/audit | 管理员 | approved 布尔，reason? 字符串，驳回必填 | 审核状态 | 409 已处理 |
| 设置房间 | POST /rooms | 商家 | species 字符串，price 十进制 | 201 房间编号 | 403 未获批 |
| 查空房 | GET /rooms | 主人 | 查询 merchantId 整数，start、end 日期 | 房间列表 | 400 日期错误 |
| 预约 | POST /orders | 主人 | petId、roomId 整数，start、end 日期 | 201 订单摘要 | 409 占用冲突 |
| 审核预约 | POST /orders/{id}/audit | 商家 | approved 布尔 | 订单状态 | 409 超时 |
| 付款、取消 | POST /orders/{id}/pay、/orders/{id}/cancel | 主人 | 无 | 状态及支付或退款金额 | 409 状态冲突 |
| 入住、离店 | POST /orders/{id}/check-in、/orders/{id}/check-out | 商家 | health 字符串，notes? 字符串 | 状态及时间 | 409 非法流转 |
| 拒绝入住 | POST /orders/{id}/reject-entry | 商家 | reason 字符串 | 已退款 | 409 已入住 |
| 照护、上报 | POST /orders/{id}/care、/orders/{id}/incidents | 商家 | details 对象，photos? 字符串数组 | 201 记录编号 | 409 未入住 |
| 跟进异常 | PATCH /incidents/{id} | 商家 | status、details 字符串 | 当前进度 | 400 无效进度 |
| 查看动态 | GET /orders/{id}/timeline | 主人、本店 | 无 | 照护与异常列表 | 403 越权 |
| 评价 | POST /orders/{id}/review | 主人 | rating 整数，text? 字符串 | 201 评价编号 | 409 未完成或重复 |
| 评价管理 | PATCH /admin/reviews/{id} | 管理员 | visible 布尔，reason? 字符串，隐藏必填 | 可见状态 | 400 缺少原因 |
| 账号管理 | PATCH /admin/users/{id} | 管理员 | enabled 布尔 | 启用状态 | 404 用户不存在 |
| 监管订单 | GET /admin/orders | 管理员 | 查询 merchantId? 整数、date? 日期、status? 字符串 | 订单与收退款明细 | 400 日期无效 |
| 发布、下线公告 | POST /admin/notices、PATCH /admin/notices/{id} | 管理员 | 发布传 text 字符串，下线传 visible 布尔 | 公告状态 | 404 公告不存在 |
| 看板 | GET /dashboard | 商家、管理员 | 查询 start?、end? 日期 | 指标与趋势 | 400 日期无效 |

**预约示例**　POST /api/orders

```json
{"petId":1,"roomId":8,"start":"2027-01-01","end":"2027-01-05"}
```

每晚 80 元，返回 4 晚合计金额。

```json
{"id":42,"status":"PENDING_REVIEW","amount":320.00}
```

**离店后评价**　POST /api/orders/42/review

```json
{"rating":5,"text":"每天都能看到旺财的照片"}
```

```json
{"id":7,"rating":5}
```

## Risks / Trade-offs

- 超时与付款同时发生 → 在同一事务内校验状态和期限，只接受一次合法转换。
- 本地图片可能被直接读取 → 放在非公开目录，经鉴权接口返回。
- 商家查询混入其他门店 → 服务端固定门店条件，使用两家店的数据交叉验证。
