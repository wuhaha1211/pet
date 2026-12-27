# 宠物寄养系统数据库设计

[字段与类型见数据字典](data-dictionary.md)。以下为逻辑模型，尚未执行正式建表。为便于阅读，完整关系按业务拆成三幅 Mermaid 图，重复出现的表是同一张表。

从左向右读，`||` 表示恰好一个，`o|` 表示零或一个，`o{` 表示零或多个。关系标签中的字段位于右侧表。图中使用逻辑关联，物理外键以将来的建表脚本为准。

## 账号、商家与房间

```mermaid
erDiagram
    sys_user ||..o{ pet : "拥有 owner_id"
    pet ||..o{ pet_photo : "相册 pet_id"
    sys_user ||..o| merchant : "经营 user_id"
    merchant ||..o{ merchant_photo : "环境照片 merchant_id"
    merchant ||..o{ room : "管理 merchant_id"
    room ||..o{ room_unit : "包含 room_id"
    room ||..o{ room_photo : "房间照片 room_id"
    room ||..o{ room_facility : "配备 room_id"
    merchant ||..o{ boarding_service : "提供 merchant_id"
    sys_user ||..o{ notice : "发布 publisher_id"
    sys_user ||..o{ admin_operation_log : "操作 admin_id"
```

## 订单、隔间占用与支付

```mermaid
erDiagram
    sys_user ||..o{ boarding_order : "下单 owner_id"
    pet ||..o{ boarding_order : "寄养 pet_id"
    merchant ||..o{ boarding_order : "接单 merchant_id"
    room ||..o{ boarding_order : "预订 room_id"
    room_unit ||..o{ boarding_order : "分配 unit_id"
    boarding_order ||..o{ room_occupancy : "逐晚占用 order_id"
    pet ||..o{ room_occupancy : "防重复预约 pet_id"
    room_unit ||..o{ room_occupancy : "防超卖 unit_id"
    boarding_order ||..o{ order_service : "选购 order_id"
    boarding_service ||..o{ order_service : "计价 service_id"
    boarding_order ||..o{ payment_record : "结算 order_id"
    payment_record |o..o{ payment_record : "原收款 original_payment_id"
```

## 照护、异常和评价

```mermaid
erDiagram
    boarding_order ||..o{ care_record : "照护 order_id"
    sys_user ||..o{ care_record : "记录 operator_id"
    care_record |o..o{ care_record : "更正 correction_of"
    care_record ||..o{ care_photo : "附图 record_id"
    boarding_order ||..o{ incident : "异常 order_id"
    sys_user ||..o{ incident : "上报 operator_id"
    incident ||..o{ incident_photo : "附图 incident_id"
    boarding_order ||..o| review : "评价 order_id"
    sys_user |o..o{ review : "管理 operator_id"
    review ||..o{ review_photo : "配图 review_id"
    review ||..o{ review_report : "被举报 review_id"
    sys_user ||..o{ review_report : "举报 reporter_id"
    sys_user |o..o{ review_report : "审核 operator_id"
```

## 设计检查

- **账号与身份**　merchant.user_id 唯一。主人可能没有店铺，商家最多一家。手机号在未注销账号中唯一，旧订单按原用户编号关联。
- **房间和隔间**　同店未删除房名唯一，隔间编号在房内唯一。独立房固定一个隔间，共享房有二至六个，维护期间不能新分配。数据库和业务层还要检查隔间属于所选房间、房间属于所选商家。
- **占用**　同一笔订单锁定一个隔间。1 月 1 日入住、4 日离店只写 1、2、3 日。隔间与日期、宠物与日期分别唯一。三晚中任一晚冲突，整笔回滚。取消后订单仍在，占用可为零行。
- **服务和支付**　order_service 连接订单和服务，保存购买时的价格。订单记录首笔金额，追加按批结算。退款关联原流水，target_id 含 0 占位值，不能直接作为服务明细外键。按订单汇总成功支付减退款，避免多条明细与流水联查造成金额倍增。
- **照护和评价**　更正只能关联同订单的原记录。评价的 order_id 非空且唯一，所以一单可以未评价，最多评价一次。作者由订单追溯，review.operator_id 指管理员。
- **公告与审计**　公告按受众、生效时间和可见状态筛选。评价表保留最近的操作，完整历史写入 admin_operation_log。target_type 与 target_id 一起定位业务记录，不将同一列同时设为五张表的外键。
