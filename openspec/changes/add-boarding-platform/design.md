# Design

## Context

首版目标是让三种角色从同一笔订单核对房间、照护、评价和收入。仓库目前只有 Java 练习与文档，以下接口均为拟定设计。

宠物档案采用[数据字典](../../../docs/data-dictionary.md)中的 pet 和 pet_photo。建档或修改年龄时，生日不能在未来，估算月龄必须是非负整数，二者同时提供返回 400。用当前年月减去估算月龄得到估算出生月份，查询时动态计算年龄。未修改年龄时保留原值。相册按宠物编号逐张存储，证明与头像独立。删除与创建预约时锁定同一宠物行并复核状态，防止删除与预约同时成功。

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
- 房名先去首尾空白。MySQL 5.7 用生成列 `active_room_name VARCHAR(16) GENERATED ALWAYS AS (IF(deleted = 0, room_name, NULL)) STORED` 和唯一索引 `(merchant_id, active_room_name)`。下架保留名称，删除后生成列为 NULL，允许多条历史记录。改名排除自身，同店未删除房名冲突含并发冲突返回 409。
- 房间默认 OFFLINE、deleted=0。仅 ONLINE 且 deleted=0 可接新预约。预约和删除事务先锁同一房间行并复核状态。存在待审核、待支付、待入住或寄养中订单则拒绝删除，否则原子写入 OFFLINE、deleted=1。已删除房间不可重新上架，重建使用新编号，不更改历史订单。
- 房间维护。查空房与下单使用相同的可用条件。维修、缩容和下单事务锁定同一房间行。维修只暂停目标隔间的新分配。缩容时复核所有目标的未完成订单（含未来预约），冲突时全部回滚，否则同时更新容量并将目标标为 DISABLED，保留历史关联。房间照片和设施分别按 [数据字典](../../../docs/data-dictionary.md) 的 room_photo 和 room_facility 保存。
- 预约。房间关联 room_unit，隔间编号在房内唯一，unit_id 全局唯一。独立房生成 1 位，共享房生成 2～6 个物理分隔位。猫狗分房。事务内锁定房间，按编号选首个状态为 AVAILABLE 且在入住日至离店日前全程空闲的隔间，记录订单隔间、每宠每晚单价和金额。提交预约时每晚写一条占用，关联订单、宠物和隔间，离店日不写入。占用表分别设置 (unit_id, occupy_date) 和 (pet_id, occupy_date) 两个唯一约束，后者跨店生效。任一冲突返回 409。无连续空位返回 409，禁止拼接不同隔间。冲突整单回滚。主单拒绝、取消、整单退款只删除本单占用。
- 订单。更新时要求当前状态匹配，审核与首次支付分别检查提交后 24 小时和审核通过后 30 分钟的期限。追加批次不触发主订单超时取消。定时任务清理超时单，接口同时检查期限。金额用 BigDecimal 和 DECIMAL。
- 服务。按订单归属、商家、适用宠物、上架状态和正整数数量校验。服务端按成交单价乘次数或天数计算小计，免费项为零。order_service 保存快照。首批 INITIAL 即使无服务也可付款，寄养中每次追加使用独立批次号，同一请求重试沿用原号。
- 结算。支付记录按 (order_id, batch_no, operation_type, target_id) 唯一，批次号和目标编号非空。批次支付与首笔全退的目标编号为 0，追加退款用服务明细主键。退款与执行锁定同一明细并复核状态，按已付未执行明细退一次，保留占用。离店与追加付款锁同一订单，离店仅取消未付未执行项。支付前锁订单并复核批次归属、状态及金额。首笔合并寄养和预选费用，入住前全额退款含预选服务费。追加支付不改主流程状态，不释放隔间。按订单先汇总成功支付减退款再统计收入，避免关联多条明细重复计数。已完成订单禁止新追加和补付。
- 照护。按订单逐日检查，含入住日、不含离店日。每天至少一条照护记录且其中至少一条带照片。单条无图允许发布，当天尚无带图记录时标记当日未达标。离店日记录与照片选填，离店登记仍需记录健康状况。
- 更正。已发布记录禁止修改或删除。通过原照护接口追加新记录，correct_record_id 指向同一订单的原记录，普通记录该字段为空。时间轴保留原文并标明更正关系。
- 数据。用户关联宠物，商家关联一家门店及多个房间。订单关联多条照护、异常、支付记录及最多一条评价。评价表的订单号唯一。隐藏保留原因、操作者和时间。初期直接查询公开评分平均值，避免另存均分导致不同步。Redis 只缓存商家基础资料，更新提交后删缓存。
- 看板。订单按创建日计数，收入按完成日汇总已完成订单实付额。默认展示近七天趋势，平台可补充猫狗占比与热门商家排行。商家看今日预约、在住数、完全空闲房间数、可用隔间数及本月收入。无数据时显示零或空图。

### 核心 API 清单

统一前缀 `/api`。路径中的 id 均为必填整数。除查询参数外，其余参数在 JSON 请求体，默认必填，问号表示选填。无有效会话返回 401，越权返回 403，字段不合法返回 400。成功默认 200。后续 Swagger 与下表保持一致。

| 用途 | 方法与路径 | 角色 | 关键参数 | 成功结果 | 典型错误 |
|---|---|---|---|---|---|
| 注册 | POST /auth/register | 访客 | account、phone、nickname、password，email 可选 | 201 用户编号 | 409 标识冲突 |
| 登录 | POST /auth/login | 访客 | loginType 指定账号、手机号或邮箱，identifier 为对应值，password 为密码 | 200 单角色令牌 | 401 凭据错误或账号不可用 |
| 注销本人账号 | DELETE /auth/account | 已登录用户 | 从会话取用户编号 | 204 撤销会话并逻辑注销 | 401 会话无效 |
| 退出 | POST /auth/logout | 登录用户 | 无 | 会话撤销 | 401 已过期 |
| 建档 | POST /pets | 主人 | name、species、weight、vaccinated，选填 birthday 或 estimatedAgeMonths，以及 vaccineProof、avatar、personality、careNotes | 201 宠物编号 | 400 种类、年龄或体重不合法 |
| 添加相册照片 | POST /pets/{id}/photos | 主人 | imageRef 图片引用 | 201 照片编号 | 403 非本人档案 |
| 删除宠物档案 | DELETE /pets/{id} | 主人 | 宠物编号 | 204 逻辑删除 | 403 非本人档案，409 有未完成订单 |
| 申请入驻 | POST /merchants | 商家 | name、manager、phone、province、city、district、address、longitude、latitude、hours、license、photos，logo 和 description 可选 | 201 待审核 | 400 坐标越界，409 同一账号重复开店 |
| 切换营业 | PATCH /merchants/{id}/business-status | 本店商家 | businessStatus 为 OPEN 或 CLOSED | 204，获批默认 CLOSED，创建预约时复核营业状态 | 403 跨店，409 未获批申请营业 |
| 门店地图与列表 | GET /merchants | 主人 | 按距离排序时传 sort=distance 和参考经纬度 | 200 门店编号、店名、地址、坐标、头像、营业状态和公开均分，距离相同按编号升序 | 400 参考坐标缺失或越界 |
| 入驻审核 | POST /admin/merchants/{id}/audit | 管理员 | approved 布尔，reason? 字符串，驳回必填 | 审核状态 | 409 已处理 |
| 设置房间 | POST /rooms | 商家 | roomName 1～16 字，species 猫或狗，roomType 独立或共享，capacity 整数，price 统一正单价至多两位小数，选填 coverImage、photos 数组、facilityCodes 数组、facilityNotes | 201 房间编号 | 400 非法设施编码，403 未获批，409 同店房名重复 |
| 隔间维修与恢复 | PATCH /rooms/{id}/units/{unitId}/status | 本店商家 | MAINTENANCE 或 AVAILABLE，仅对未缩容停用的隔间生效 | 204 | 403 跨店，409 状态冲突 |
| 房间缩容 | PATCH /rooms/{id}/capacity | 本店商家 | capacity、removeUnitIds，校验目标归属、去重后数量和房型限制 | 204 | 400 目标无效，409 拟移除隔间有未完成订单 |
| 上下架 | PATCH /rooms/{id}/status | 本店商家 | status 为 ONLINE 或 OFFLINE | 204 | 403 跨店，409 已删除 |
| 逻辑删除 | DELETE /rooms/{id} | 本店商家 | 房间编号 | 204 | 403 跨店，409 有未完成订单 |
| 查空房 | GET /rooms | 主人 | 查询 merchantId 整数，start、end 日期 | 房型、容量、全程可用隔间数、每宠每晚单价 | 400 日期错误 |
| 预约 | POST /orders | 主人 | petId、roomId 整数，start、end 日期，可选 services 数组，每项 serviceId、quantity | 201 含首批费用的订单摘要及隔间号 | 400 服务无效，409 预约冲突 |
| 追加服务 | POST /orders/{id}/service-batches | 本单主人 | requestId、services 数组，每项 serviceId、quantity | 201 批次号和应付金额，重试返回原批次 | 403 越权，409 非寄养中 |
| 追加付款 | POST /orders/{id}/service-batches/{batchNo}/pay | 本单主人 | 批次号 | 200 批次支付结果 | 403 越权，409 状态冲突 |
| 审核预约 | POST /orders/{id}/audit | 商家 | approved 布尔 | 订单状态 | 409 超时 |
| 付款、取消 | POST /orders/{id}/pay、/orders/{id}/cancel | 主人 | 取消传 reasonCode，可选 reason | 状态及支付或退款金额 | 409 状态冲突 |
| 追加明细退款 | POST /orders/{id}/services/{detailId}/refund | 本单主人 | 明细编号 | 200 原退款结果或新退款金额 | 409 已开始或未支付 |
| 隐藏订单 | PATCH /orders/{id}/visibility | 本单主人 | hidden=true | 204 仅隐藏主人列表 | 409 未结束 |
| 入住、离店 | POST /orders/{id}/check-in、/orders/{id}/check-out | 商家 | health 字符串，notes? 字符串 | 状态及时间 | 409 非法流转 |
| 拒绝入住 | POST /orders/{id}/reject-entry | 商家 | reason 字符串 | 已退款 | 409 已入住 |
| 照护、上报 | POST /orders/{id}/care、/orders/{id}/incidents | 商家 | details 对象，photos? 字符串数组，仅照护更正时传 correctRecordId 整数 | 201 记录编号 | 409 未入住 |
| 跟进异常 | PATCH /incidents/{id} | 商家 | status、details 字符串 | 当前进度 | 400 无效进度 |
| 查流水 | GET /payments | 登录用户 | orderId 可选 | 按本人、本店或平台过滤 | 403 越权 |
| 查看动态 | GET /orders/{id}/timeline | 主人、本店 | 无 | 分类图文、逐日总结和异常通知 | 403 越权 |
| 确认通知 | POST /incidents/{id}/ack | 本单主人 | 无 | 首次确认时间 | 403 越权 |
| 照护检查 | GET /care/compliance | 商家、管理员 | 日期 | 本店提醒或平台未达标清单 | 403 越权 |
| 评价 | POST /orders/{id}/review | 主人 | rating 整数，text? 字符串，photos? 数组，anonymous? 布尔 | 201 评价编号 | 409 未完成或重复 |
| 回复 | POST /reviews/{id}/reply | 本店商家 | text | 201 仅首次写入 | 409 已回复 |
| 举报 | POST /reviews/{id}/reports | 用户、商家 | reason | 201 待审核 | 400 原因缺失 |
| 审核举报 | PATCH /admin/review-reports/{id} | 管理员 | decision、reason | 审核结果 | 409 已处理 |
| 评价管理 | PATCH /admin/reviews/{id} | 管理员 | visible 布尔，reason? 字符串，隐藏必填 | 可见状态 | 400 缺少原因 |
| 账号管理 | PATCH /admin/users/{id} | 管理员 | enabled 布尔 | 启用状态 | 404 用户不存在 |
| 监管订单 | GET /admin/orders | 管理员 | 查询 merchantId? 整数、date? 日期、status? 字符串 | 订单与收退款明细 | 400 日期无效 |
| 发布、下线公告 | POST /admin/notices、PATCH /admin/notices/{id} | 管理员 | title、content、noticeType、audience、pinned 必填，publishedAt 省略时立即生效，下线传 visible=false | 公告状态 | 404 公告不存在 |
| 公告列表 | GET /notices | 登录用户 | 受众由会话角色确定 | 仅返回可见且已生效的匹配公告，按置顶、生效时间、编号降序 | 401 未登录 |
| 追溯操作 | GET /admin/operation-logs | 管理员 | targetType、targetId | 按操作时间及编号查询历史 | 403 非管理员 |
| 看板 | GET /dashboard | 商家、管理员 | 查询 start?、end? 日期 | 指标与趋势 | 400 日期无效 |

**预约示例**　POST /api/orders

```json
{"petId":1,"roomId":8,"start":"2027-01-01","end":"2027-01-05"}
```

每晚 80 元，返回 4 晚合计金额。

```json
{"id":42,"unitNo":1,"status":"PENDING_REVIEW","amount":320.00}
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
