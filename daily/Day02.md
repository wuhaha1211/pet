# Day 02 面向对象（进行中）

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

用户可有多只宠物，每宠仅一个主人。一个商家账号最多关联一家店铺。店铺与房间一对多，同店房名唯一，跨店可重名。联合唯一约束建议使用 (merchant_id, room_name)。宠物和隔间分别与订单一对多。按晚分别限制宠物和隔间唯一，防止同宠跨店重复预约及同隔间超卖。离店日可以衔接下一单。已更新规格，未实施数据库约束。订单与照护记录一对多。照护规则已同步至需求和 OpenSpec，尚未开发。每单从入住日到离店前一天每天至少一条带图记录，离店日选填，发布后只能追加更正。第 26 题有序数组去重：已答对重复时只移动 fast。下次从遇到新值时如何移动 slow 和写入开始。代码、测试、面试整理和每日复盘待完成。
