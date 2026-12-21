# Proposal

## Why

主人需要知道哪间房可订、宠物在店期间过得怎样。商家需要避免重复接单，平台需要核查订单、评价和收入。

## What Changes

- 支持多商家猫狗寄养，从主人建档、预约到离店评价。
- 商家记录照护与异常，管理员审核入驻并监管订单，双方按权限查看看板。
- 第一版仅模拟支付和退款，不含提前离店、延期、额外消费或追评。

## Capabilities

### New Capabilities

- `access`: 账号、角色及宠物档案归属
- `booking`: 房间、按晚预约、审核和支付退款
- `care`: 入住、每日照护、异常和离店
- `reviews`: 评价、违规处理和公开评分
- `operations`: 入驻审核、订单监管、公告和分角色看板

### Modified Capabilities

## Impact

新增一个 Spring Boot 服务和一个 Vue 3 工程，配套 MySQL、Redis、图片存储和 Swagger 文档。现有 Java 练习独立保留。
