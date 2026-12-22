# Day 02｜Java 面向对象与寄养业务建模

## 今日复盘

- 已完成面向对象练习、业务关系分析、第 26 题和七题口述。复习入口见 [Java 速查](../learning/01-Java基础/Day02.md)。
- JDK 17 下 9 个示例已运行，第 26 题 7 组测试通过。Agent 编写并验证代码，学生已口述思路，独立重写未测。
- [需求](../docs/requirements.md)与 [OpenSpec 设计](../openspec/changes/add-boarding-platform/design.md)已更新并通过规格校验。业务开发 0/28，未建业务表，未接入真实通知。
- 首批代码与规格已随 c76635b 推送。本次新增算法、面试卡及复盘资料需单独提交。

## 构造方法与封装

已练习构造方法、this、封装、继承和 super。Room 管理房间，RoomUnit 表示隔间。学习示例与业务实现分开。

## 多态与重写

能用“猫是一种宠物”解释向上转型。易错点是以为实际对象是猫就能通过 Pet 引用调用猫专属方法。

面试题：编译器和 JVM 分别看什么？编译器根据引用的声明类型检查方法，运行时根据实际对象选择被重写的实例方法实现。

JDK 17 已编译 day02，运行 [PolymorphismDemo](../learning/01-Java基础/src/day02/PolymorphismDemo.java) 验证猫狗叫声。临时反例确认 pet.useLitterBox() 编译失败。用 instanceof Cat cat 安全取得猫引用，再打印返回值。

## 重写和重载（已验证）

[运行示例](../learning/01-Java基础/src/day02/OverrideOverloadDemo.java) 中，同一只猫分别以 Cat 和 Pet 类型传入，选中的 introduce 重载不同，叫声相同。猫和狗都进入 introduce(Pet) 时，实际对象不同，执行的 makeSound 重写版本不同。仅改变返回类型不能构成重载。

## 抽象类（JDK 17 已验证）

[示例入口](../learning/01-Java基础/src/day02/abstractclass/AbstractClassDemo.java)。为什么抽象类有构造方法？子类用 super 初始化同一个对象的公共属性。Pet.introduce() 调用猫狗各自的 makeSound()。编译反例确认不能直接 new Pet，具体子类缺少 makeSound 实现也会报错。

## 接口与构造方法注入（JDK 17 已验证）

[InterfaceDemo](../learning/01-Java基础/src/day02/interfaces/InterfaceDemo.java) 手动注入四种实现，四笔订单各输出一次模拟通知。面试题：新增渠道改哪里？新增实现类并在入口选择它，OrderService 和已有渠道无需修改。未接入 Spring 或真实发送服务。

## static、final 与 JavaBean（JDK 17 已验证）

[计数和引用](../learning/01-Java基础/src/day02/StaticFinalDemo.java)：共享计数 3，各实例保存编号 1、2、3。错因是把 append 的内容当成跟着变量移动。两个 StringBuilder 分别保存 Java学习开发 和 Python。final 只阻止 a 重新赋值。

[JavaBean 示例](../learning/01-Java基础/src/day02/JavaBeanDemo.java)：Pet 的 setter 去掉两端空格，拒绝空白名并保留原值。面试题：为什么用 setter？可以统一校验后再修改字段。

## 业务对象关系（已确认，未建表）

```mermaid
erDiagram
    USER ||--o{ PET : 拥有
    USER ||--o| MERCHANT : 关联
    MERCHANT ||--o{ ROOM : 管理
    ROOM ||--|{ ROOM_UNIT : 包含
    PET ||--o{ BOARDING_ORDER : 预约
    ROOM_UNIT ||--o{ BOARDING_ORDER : 承接
    BOARDING_ORDER ||--o{ CARE_RECORD : 记录
```

隔间可以承接不同日期的订单。设计中分别用 (unit_id, occupy_date) 和 (pet_id, occupy_date) 限制同晚占用，避免同隔间超卖和同宠跨店重复预约。

用户可有多只宠物，每宠仅一个主人。一个商家账号最多关联一家店铺。店铺与房间一对多，同店房名唯一，跨店可重名。联合唯一约束建议使用 (merchant_id, room_name)。宠物和隔间分别与订单一对多。按晚分别限制宠物和隔间唯一，防止同宠跨店重复预约及同隔间超卖。离店日可以衔接下一单。已更新规格，未实施数据库约束。订单与照护记录一对多。照护规则已同步至需求和 OpenSpec，尚未开发。每单从入住日到离店前一天每天至少一条带图记录，离店日选填，发布后只能追加更正。

## 第 26 题 · 删除有序数组中的重复项

[Java 实现与测试](../algorithm/src/day02/RemoveDuplicates.java) 已用 JDK 17 验证 7 组输入。重复时只移动 fast。遇到新值先移动 slow 再写，否则会覆盖最后一个有效元素。非空数组中，slow = 3 表示下标 0 到 3 有效，返回 slow + 1 得到长度 4，slow 本身不变。空数组直接返回 0。时间 O(n)，额外空间 O(1)。

[7 道面试题](../interview/Day02.md)已完成口述，平均 81.4 分。

## 模拟面试反馈

重载与重写 70，三大特性 85，多态与转型 75，抽象类 90，接口 85，static 与 final 90，有序数组去重 75。合计 570/700。

- 已能解释 final 不能重新赋值但可变对象仍可修改。复习时优先口述重载的编译期选择、重写的运行时分派以及 instanceof 安全转型。
- 第 7 题答对了先移动 slow 再写入和长度计算。易错点是把元素不同理解为 fast 没动。fast 每轮前进，slow 只在发现新值时前进。全相同的非空数组中 slow 一直为 0。时间 O(n)，额外空间 O(1)。

## 尚待巩固

优先复习重载与重写（70 分）。能用同一只猫的两个引用分别解释编译期选择和运行期调用，再说明为什么构造方法只能重载。通知示例中是多个类实现同一个接口。

## Day 03 计划｜集合与泛型

- [ ] 从同名但编号不同的两只宠物入手，解释 List、Set 和 Map 的选择。区分 Collection 与 Map。
- [ ] 比较 ArrayList 与 LinkedList，学习泛型、Iterator、Lambda 和 Stream 基础。
- [ ] 用 List 保存宠物，Map 按编号查询，按类型筛选、年龄排序并统计各类数量。验证同名档案不丢失、未知编号有明确结果。
- [ ] 第 217 题「存在重复元素」用 HashSet 处理无序数组，比较与第 26 题的输入条件和空间开销。
- [ ] 复习 ArrayList 扩容、HashMap 结构和线程安全、HashSet 去重、泛型的作用，完成复盘。
