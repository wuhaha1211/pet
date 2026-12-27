# 宠物寄养系统数据字典

[查看完整 ER 图与关联规则](database-design.md)

## 用户表 sys_user

已确认 14 个业务字段，尚未建表。账号、手机号或已绑定的邮箱均可配合密码登录。每个账号只对应一种角色。

| 字段 | 类型 | 可空 | 用途与约束 |
|---|---|---|---|
| user_id | BIGINT | 否 | 自增主键，关联订单和宠物 |
| account | VARCHAR(32) | 否 | 登录账号，唯一 |
| password_hash | VARCHAR(255) | 否 | 密码哈希值 |
| nickname | VARCHAR(32) | 否 | 昵称，可重名 |
| phone | VARCHAR(20) | 否 | 未注销账号之间唯一，禁用期间仍占用 |
| email | VARCHAR(100) | 是 | 未绑定为 NULL，绑定后用于登录，须能唯一定位账号 |
| avatar | VARCHAR(500) | 是 | 头像地址 |
| gender | TINYINT | 是 | 性别 |
| role | VARCHAR(20) | 否 | OWNER、MERCHANT、ADMIN 三选一 |
| enabled | TINYINT | 否 | 1 启用，0 禁用 |
| deleted | TINYINT | 否 | 0 未注销，1 已注销 |
| last_login_at | DATETIME | 是 | 最后登录时间 |
| created_at | DATETIME | 否 | 注册时间 |
| updated_at | DATETIME | 否 | 最后修改时间 |

注销时禁用账号并撤销会话。原手机号可重新注册，新账号使用新 user_id。历史业务记录按原 user_id 关联。邮箱注销后能否复用待确认。

## 宠物档案表 pet

共 21 个字段。主人可以拥有多只宠物，同名宠物通过 pet_id 区分。

| 字段 | 类型 | 可空 | 用途与约束 |
|---|---|---|---|
| pet_id | BIGINT | 否 | 自增主键 |
| owner_id | BIGINT | 否 | 外键，关联 sys_user.user_id |
| pet_name | VARCHAR(16) | 否 | 宠物名称 |
| species | VARCHAR(10) | 否 | CAT 或 DOG |
| breed | VARCHAR(32) | 是 | 品种 |
| gender | TINYINT | 是 | 性别 |
| birthday | DATE | 是 | 确切出生日期，不能晚于今天 |
| estimated_birth_month | DATE | 是 | 估算出生月份，以当月 1 日存储，仅精确到月 |
| weight | DECIMAL(6,2) | 否 | 体重，单位 kg，须大于零 |
| vaccinated | TINYINT | 否 | 是否已接种疫苗 |
| vaccine_proof | VARCHAR(500) | 是 | 疫苗证明图片引用，按权限查看 |
| sterilized | TINYINT | 是 | 是否绝育 |
| avatar | VARCHAR(500) | 是 | 一张头像 |
| health_status | VARCHAR(255) | 是 | 健康状况 |
| allergy_info | VARCHAR(255) | 是 | 过敏信息 |
| feeding_notes | TEXT | 是 | 喂养注意事项 |
| personality | VARCHAR(255) | 是 | 性格与互动习惯 |
| care_notes | TEXT | 是 | 特殊照护需求 |
| deleted | TINYINT | 否 | 默认 0，逻辑删除后为 1 |
| created_at | DATETIME | 否 | 建档时间 |
| updated_at | DATETIME | 否 | 最后更新时间 |

生日与估算出生月份最多填一项。两者均空显示“年龄未知”。从估算切换到准确生日时清空估算月份。

## 宠物相册明细表 pet_photo

一张照片一行，头像和疫苗证明单独保存在宠物档案中。

| 字段 | 类型 | 可空 | 用途与约束 |
|---|---|---|---|
| photo_id | BIGINT | 否 | 自增主键 |
| pet_id | BIGINT | 否 | 外键，关联 pet.pet_id |
| image_ref | VARCHAR(500) | 否 | 图片引用 |
| created_at | DATETIME | 否 | 上传时间 |

## 商家表 merchant

每个商家账号经营一家店。店名允许重复，页面同时展示地址，关联数据使用 merchant_id。以下 21 个字段为设计稿。

| 字段 | 类型 | 可空 | 用途与约束 |
|---|---|---|---|
| merchant_id | BIGINT | 否 | 自增主键 |
| user_id | BIGINT | 否 | 唯一外键，关联 sys_user.user_id |
| merchant_name | VARCHAR(64) | 否 | 店名，不设唯一约束 |
| logo | VARCHAR(500) | 是 | 店铺头像引用 |
| manager_name | VARCHAR(32) | 否 | 负责人姓名 |
| phone | VARCHAR(20) | 否 | 店铺联系电话 |
| province | VARCHAR(32) | 否 | 省级行政区 |
| city | VARCHAR(32) | 否 | 城市 |
| district | VARCHAR(32) | 否 | 区县 |
| address | VARCHAR(255) | 否 | 详细地址 |
| longitude | DECIMAL(10,7) | 否 | 经度，-180 至 180 |
| latitude | DECIMAL(9,7) | 否 | 纬度，-90 至 90 |
| description | TEXT | 是 | 店铺介绍 |
| business_hours | VARCHAR(100) | 否 | 对外展示的营业时间 |
| business_license | VARCHAR(500) | 否 | 营业执照引用，仅授权查看 |
| audit_status | VARCHAR(20) | 否 | PENDING、APPROVED、REJECTED |
| audit_reason | VARCHAR(255) | 是 | 驳回时必填 |
| business_status | VARCHAR(20) | 否 | 默认 CLOSED，获批后商家主动改为 OPEN |
| deleted | TINYINT | 否 | 默认 0，1 表示已逻辑删除 |
| created_at | DATETIME | 否 | 创建时间 |
| updated_at | DATETIME | 否 | 最近修改时间 |

平均分查询时按公开评价计算，保留一位小数。无公开评价显示“暂无评分”。

## 店铺环境照片表 merchant_photo

同一商家可上传多张环境照片，每张一行。

| 字段 | 类型 | 可空 | 用途与约束 |
|---|---|---|---|
| photo_id | BIGINT | 否 | 自增主键 |
| merchant_id | BIGINT | 否 | 外键，关联 merchant.merchant_id |
| image_ref | VARCHAR(500) | 否 | 环境照片引用 |
| created_at | DATETIME | 否 | 上传时间 |

## 房间表 room

| 字段 | 类型 | 可空 | 用途与约束 |
|---|---|---|---|
| room_id | BIGINT | 否 | 自增主键 |
| merchant_id | BIGINT | 否 | 外键，关联 merchant.merchant_id |
| room_name | VARCHAR(16) | 否 | 去掉首尾空白，禁止空名 |
| room_type | VARCHAR(20) | 否 | 独立房或共享房 |
| species | VARCHAR(10) | 否 | CAT 或 DOG |
| price | DECIMAL(10,2) | 否 | 每宠每晚正数单价，所有日期统一 |
| capacity | TINYINT UNSIGNED | 否 | 独立房 1， 共享房 2～6，维修不改变容量 |
| area | DECIMAL(6,2) | 是 | 面积，平方米 |
| cover_image | VARCHAR(500) | 是 | 单张封面引用 |
| description | TEXT | 是 | 房间介绍 |
| facility_notes | TEXT | 是 | 商家补充说明，固定选项见 room_facility |
| status | VARCHAR(20) | 否 | ONLINE 或 OFFLINE，默认下架 |
| deleted | TINYINT | 否 | 默认 0，删除时置 1 并下架 |
| created_at | DATETIME | 否 | 创建时间 |
| updated_at | DATETIME | 否 | 修改时间 |
| active_room_name | VARCHAR(16) | 是 | 生成列，未删除时取房名，否则为 NULL |

唯一索引 (merchant_id, active_room_name) 允许删除后复用名称。成交价格写入订单快照，调价不重算旧订单。

## 隔间表 room_unit

| 字段 | 类型 | 可空 | 用途与约束 |
|---|---|---|---|
| unit_id | BIGINT | 否 | 自增主键，历史订单保留原引用 |
| room_id | BIGINT | 否 | 外键，关联 room.room_id |
| unit_no | VARCHAR(16) | 否 | 与 room_id 联合唯一 |
| status | VARCHAR(20) | 否 | AVAILABLE 可用、MAINTENANCE 维修、DISABLED 缩容停用 |
| created_at | DATETIME | 否 | 创建时间 |
| updated_at | DATETIME | 否 | 修改时间 |

容量统计可用和维修中的隔间。可订数量只统计可用且所选日期全程空闲的隔间，按日占用另记。

## 房间照片表 room_photo

每张环境照片一行，封面单独保存在 room。

| 字段 | 类型 | 可空 | 用途与约束 |
|---|---|---|---|
| photo_id | BIGINT | 否 | 自增主键 |
| room_id | BIGINT | 否 | 外键，关联 room.room_id |
| image_ref | VARCHAR(500) | 否 | 图片引用 |
| created_at | DATETIME | 否 | 上传时间 |

## 房间设施表 room_facility

平台维护固定选项，每个已选设施一行，联合主键 (room_id, facility_code) 防止重复勾选。

| 字段 | 类型 | 可空 | 用途与约束 |
|---|---|---|---|
| room_id | BIGINT | 否 | 外键，关联 room.room_id |
| facility_code | VARCHAR(32) | 否 | 平台选项编码，例如空调 AC |

## 寄养服务表 boarding_service

商家维护当前服务目录。同一服务可出现在多笔订单中。

| 字段 | 类型 | 可空 | 用途与约束 |
|---|---|---|---|
| service_id | BIGINT | 否 | 自增主键 |
| merchant_id | BIGINT | 否 | 外键，关联 merchant.merchant_id |
| service_name | VARCHAR(32) | 否 | 服务名称 |
| service_type | VARCHAR(20) | 否 | BASIC 基础、EXTRA 增值 |
| charge_type | VARCHAR(20) | 否 | FREE 免费、PER_USE 按次、PER_DAY 按天 |
| price | DECIMAL(10,2) | 否 | 基础服务免费为 0，增值服务单价为正 |
| species | VARCHAR(10) | 否 | CAT、DOG、ALL |
| description | TEXT | 是 | 服务说明 |
| status | VARCHAR(20) | 否 | ONLINE、OFFLINE |
| deleted | TINYINT | 否 | 默认 0，逻辑删除后保留历史关联 |
| created_at | DATETIME | 否 | 创建时间 |
| updated_at | DATETIME | 否 | 修改时间 |

## 订单服务明细表 order_service

一行记录一批中的一项服务。同一订单可以分批购买相同服务。批次内同一服务用数量表示，联合唯一键为 (order_id, batch_no, service_id)。

| 字段 | 类型 | 可空 | 用途与约束 |
|---|---|---|---|
| order_service_id | BIGINT | 否 | 自增主键 |
| order_id | BIGINT | 否 | 外键，关联 boarding_order.order_id |
| batch_no | VARCHAR(64) | 否 | INITIAL 为首批，后续每次追加使用独立编号 |
| service_id | BIGINT | 否 | 外键，关联 boarding_service.service_id |
| service_name_snapshot | VARCHAR(32) | 否 | 购买时的服务名称 |
| charge_type_snapshot | VARCHAR(20) | 否 | 购买时的计价方式 |
| unit_price | DECIMAL(10,2) | 否 | 成交单价 |
| quantity | INT | 否 | 正整数，按次填次数，按天填天数 |
| subtotal | DECIMAL(12,2) | 否 | 服务端按单价乘数量计算 |
| execution_status | VARCHAR(20) | 否 | 未执行、执行中、已完成或已取消，已开始不可直接全退 |
| created_at | DATETIME | 否 | 选购时间 |

支付记录通过订单编号和批次号区分首笔与追加。服务明细只表示选购内容，实付以支付流水为准。

## 寄养订单表 boarding_order

| 字段 | 类型 | 可空 | 用途与约束 |
|---|---|---|---|
| order_id | BIGINT | 否 | 自增主键 |
| order_no | VARCHAR(32) | 否 | 业务订单号，全局唯一 |
| owner_id | BIGINT | 否 | 主人编号 |
| pet_id | BIGINT | 否 | 宠物编号 |
| merchant_id | BIGINT | 否 | 商家编号 |
| room_id | BIGINT | 否 | 房间编号 |
| unit_id | BIGINT | 否 | 分配的隔间编号 |
| pet_name_snapshot | VARCHAR(16) | 否 | 宠物名快照 |
| merchant_name_snapshot | VARCHAR(64) | 否 | 店名快照 |
| room_name_snapshot | VARCHAR(16) | 否 | 房名快照 |
| unit_price | DECIMAL(10,2) | 否 | 成交每晚单价 |
| start_date | DATE | 否 | 入住日期 |
| end_date | DATE | 否 | 离店日期，不计费 |
| nights | INT | 否 | 寄养晚数 |
| boarding_amount | DECIMAL(12,2) | 否 | 寄养费 |
| service_amount | DECIMAL(12,2) | 否 | 首批服务费 |
| total_amount | DECIMAL(12,2) | 否 | 首批合计，不含追加 |
| check_in_time | DATETIME | 是 | 实际入住时间 |
| check_out_time | DATETIME | 是 | 实际离店时间 |
| order_status | VARCHAR(24) | 否 | 订单状态 |
| payment_status | VARCHAR(20) | 否 | 仅表示首批支付状态 |
| remark | VARCHAR(500) | 是 | 主人备注 |
| merchant_remark | VARCHAR(500) | 是 | 商家内部备注，不向主人返回 |
| reject_reason | VARCHAR(255) | 是 | 拒绝原因 |
| cancel_reason_code | VARCHAR(32) | 是 | 主人取消时选固定原因 |
| cancel_reason | VARCHAR(255) | 是 | 取消补充说明 |
| approved_at | DATETIME | 是 | 审核通过时间 |
| cancelled_at | DATETIME | 是 | 取消时间 |
| owner_hidden | TINYINT | 否 | 默认0，仅影响主人列表 |
| created_at | DATETIME | 否 | 创建时间 |
| updated_at | DATETIME | 否 | 修改时间 |

个人列表隐藏只适用于已拒绝、已取消、已退款和已完成的订单。追加服务退款不改变首批金额、首批支付状态或主订单状态。

## 房间占用表 room_occupancy

| 字段 | 类型 | 可空 | 用途与约束 |
|---|---|---|---|
| occupancy_id | BIGINT | 否 | 自增主键 |
| order_id | BIGINT | 否 | 外键，关联 boarding_order.order_id |
| unit_id | BIGINT | 否 | 外键，关联 room_unit.unit_id |
| pet_id | BIGINT | 否 | 外键，关联 pet.pet_id |
| occupy_date | DATE | 否 | 住宿夜日期，含入住日、不含离店日 |
| created_at | DATETIME | 否 | 提交预约时创建 |

全程分配同一可用隔间，每晚一行。分别对 (unit_id, occupy_date) 和 (pet_id, occupy_date) 建唯一索引。任一晚冲突则整笔预约回滚。拒单、取消、超时关闭或整单退款仅释放本单占用。追加服务单独退款不释放隔间。

## 支付记录表 payment_record

每行表示一次模拟收款或退款。失败重试复用同一业务记录，成功后不重复记账。

| 字段 | 类型 | 可空 | 用途与约束 |
|---|---|---|---|
| payment_id | BIGINT | 否 | 自增主键 |
| payment_no | VARCHAR(64) | 否 | 唯一流水号 |
| order_id | BIGINT | 否 | 外键，关联 boarding_order.order_id |
| batch_no | VARCHAR(64) | 否 | INITIAL 为首批，追加每批独立编号 |
| operation_type | VARCHAR(10) | 否 | PAY 收款、REFUND 退款 |
| target_id | BIGINT | 否 | 批次收款和首批全退填 0，追加退款填 order_service_id |
| original_payment_id | BIGINT | 是 | 退款时必填，指向同订单同批次的成功收款 |
| amount | DECIMAL(12,2) | 否 | 正数，按操作类型加减 |
| status | VARCHAR(16) | 否 | PENDING、SUCCESS、FAILED |
| created_at | DATETIME | 否 | 创建时间 |
| succeeded_at | DATETIME | 是 | 成功时间 |

唯一索引 (order_id, batch_no, operation_type, target_id) 区分不同退款明细并防止重复记账。只统计成功流水，批次累计退款不得超过该批实收。

请求超时先查原流水，未成功可在原期限内重试。满足退款条件时立即新增模拟退款流水。已成功的金额不可修改。查询范围为主人本人、商家本店、管理员全平台。

## 照护记录表 care_record

| 字段 | 类型 | 可空 | 用途与约束 |
|---|---|---|---|
| record_id | BIGINT | 否 | 自增主键 |
| order_id | BIGINT | 否 | 关联寄养订单 |
| operator_id | BIGINT | 否 | 记录人用户编号 |
| care_type | VARCHAR(32) | 否 | 饮食、饮水、排便、活动、精神、健康等固定分类 |
| content | TEXT | 否 | 照护内容及补充说明 |
| health_status | VARCHAR(32) | 是 | 健康状态 |
| care_time | DATETIME | 否 | 实际照护时间 |
| correction_of | BIGINT | 是 | 同一订单的原记录编号，只追加更正 |
| created_at | DATETIME | 否 | 发布时间 |

按北京时间和订单汇总每日记录、照片与异常。入住日至离店前一天每天至少一条带图记录，缺失时提醒商家并供平台核查。

## 异常记录表 incident

| 字段 | 类型 | 可空 | 用途与约束 |
|---|---|---|---|
| incident_id | BIGINT | 否 | 自增主键 |
| order_id | BIGINT | 否 | 关联寄养订单 |
| operator_id | BIGINT | 否 | 上报人 |
| occurred_at | DATETIME | 否 | 发生时间 |
| details | TEXT | 否 | 异常情况 |
| contact_notes | TEXT | 是 | 电话联系情况 |
| status | VARCHAR(20) | 否 | 待处理、处理中、已处理 |
| result | TEXT | 是 | 完成处理时填写 |
| notified_at | DATETIME | 是 | 主人站内通知时间 |
| acknowledged_at | DATETIME | 是 | 本单主人首次确认时间，独立于处理状态 |

## 服务评价表 review

| 字段 | 类型 | 可空 | 用途与约束 |
|---|---|---|---|
| review_id | BIGINT | 否 | 自增主键 |
| order_id | BIGINT | 否 | 已完成订单，唯一，管理员可据此追溯作者 |
| rating | TINYINT | 否 | 综合评分 1～5 |
| content | TEXT | 是 | 评价内容 |
| anonymous | TINYINT | 否 | 匿名时公开接口不返回作者身份 |
| reply_content | TEXT | 是 | 本店一次回复，仅允许从空值写入 |
| reply_time | DATETIME | 是 | 回复时间 |
| visible | TINYINT | 否 | 公开标记，同步控制图片和回复 |
| hide_reason | VARCHAR(255) | 是 | 隐藏时必填 |
| operator_id | BIGINT | 是 | 最近操作管理员 |
| created_at | DATETIME | 否 | 评价时间 |
| updated_at | DATETIME | 否 | 最近更新 |

## 举报表 review_report

| 字段 | 类型 | 可空 | 用途与约束 |
|---|---|---|---|
| report_id | BIGINT | 否 | 自增主键 |
| review_id | BIGINT | 否 | 被举报评价 |
| reporter_id | BIGINT | 否 | 举报人账号 |
| reason | TEXT | 否 | 举报原因 |
| status | VARCHAR(20) | 否 | 待审核、成立、驳回 |
| operator_id | BIGINT | 是 | 审核管理员 |
| result | TEXT | 是 | 审核说明 |
| created_at | DATETIME | 否 | 举报时间 |
| handled_at | DATETIME | 是 | 审核时间 |

## 三张图片明细表

每表均有自增主键 photo_id BIGINT、图片引用 image_ref VARCHAR(500)、上传时间 created_at DATETIME 和下列一个外键，均非空。每张照片一行，读取时检查所属记录的权限。

| 表名 | 外键 BIGINT | 关联对象 |
|---|---|---|
| care_photo | record_id | care_record |
| incident_photo | incident_id | incident |
| review_photo | review_id | review |

## 系统公告表 notice

管理员可立即或定时发布、置顶和下线公告。首版不跟踪个人已读状态。

| 字段 | 类型 | 可空 | 用途与约束 |
|---|---|---|---|
| notice_id | BIGINT | 否 | 自增主键 |
| publisher_id | BIGINT | 否 | 发布管理员 |
| title | VARCHAR(100) | 否 | 公告标题 |
| notice_type | VARCHAR(24) | 否 | 系统通知、平台公告、维护通知、活动公告 |
| audience | VARCHAR(16) | 否 | ALL、OWNER 或 MERCHANT |
| pinned | TINYINT | 否 | 默认 0，置顶为 1 |
| content | TEXT | 否 | 正文 |
| visible | TINYINT | 否 | 发布后可见，下线后保留 |
| published_at | DATETIME | 否 | 北京时间生效时间，立即发布取当前时间 |
| updated_at | DATETIME | 否 | 最近操作时间 |

仅查询 visible=1、生效时间已到且受众匹配的公告。先按置顶、再按生效时间、最后按公告编号降序排列。下线后立即停止展示。

## 管理员操作日志表 admin_operation_log

| 字段 | 类型 | 可空 | 用途与约束 |
|---|---|---|---|
| log_id | BIGINT | 否 | 自增主键 |
| admin_id | BIGINT | 否 | 外键，关联 sys_user.user_id，从会话获取 |
| action | VARCHAR(32) | 否 | 操作类型，如隐藏评价、恢复评价 |
| target_type | VARCHAR(32) | 否 | USER、MERCHANT、REVIEW、REVIEW_REPORT 或 NOTICE |
| target_id | BIGINT | 否 | 对应业务记录编号，结合目标类型解析 |
| before_status | VARCHAR(32) | 是 | 操作前状态，新建时为空 |
| after_status | VARCHAR(32) | 否 | 操作后状态 |
| reason | VARCHAR(255) | 是 | 隐藏评价、驳回入驻等需说明原因 |
| created_at | DATETIME | 否 | 实际操作时间，区别于公告生效时间 |

按 (target_type, target_id, created_at, log_id) 建索引。同一目标的历史按时间和日志编号排序。日志只追加，不记录密码、令牌或整份请求。
