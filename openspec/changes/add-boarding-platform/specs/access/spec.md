# Spec Delta

## Purpose

宠物主人、商家和平台管理员通过各自的账号使用平台。系统根据角色和数据归属限制访问，防止其他用户读写宠物档案或他人订单。

## ADDED Requirements

### Requirement: 登录会话
系统 SHALL 支持注册、登录、退出和禁用后撤销会话。

#### Scenario: 登录
- **WHEN** 启用账号凭正确密码登录
- **THEN** 返回可用于本角色操作的令牌

#### Scenario: 撤销
- **WHEN** 退出或被禁用后使用原令牌
- **THEN** 返回 401，禁用期间不可重新登录

### Requirement: 宠物档案
系统 SHALL 允许主人维护自己的猫狗档案及照片。

#### Scenario: 建档
- **WHEN** 主人填写宠物名称、种类和疫苗信息
- **THEN** 个人中心可查看新档案

#### Scenario: 越权
- **WHEN** 主人修改他人宠物或读取他人订单
- **THEN** 返回 403，不泄露数据
