# Java 面向对象速查｜从宠物档案到订单通知

[学习复盘](../../daily/Day02.md) · [面试卡](../../interview/Day02.md) · [示例目录](src/day02)

## 一只猫，两个引用

```java
Cat cat = new Cat("小白", 2, 3.5);
Pet pet = cat;
introduce(cat);
introduce(pet);
```

在 [OverrideOverloadDemo](src/day02/OverrideOverloadDemo.java) 中，两个变量指向同一只猫。把问题拆成两步。

| 问题 | 判断依据 | 本例结果 |
| --- | --- | --- |
| 调用哪个 introduce 重载？ | 编译时根据实参的声明类型等选择签名 | 先选 Cat 版本，再选 Pet 版本 |
| makeSound 执行哪个重写实现？ | 运行时看接收调用的实际对象 | 两次都是 Cat 的叫声 |

编译器先检查方法是否可用。Pet 没声明 useLitterBox，可以用 [模式匹配](src/day02/PolymorphismDemo.java) 安全取得 Cat 引用。

```java
if (pet instanceof Cat c) {
    System.out.println(c.useLitterBox());
}
```

## 让对象负责自己的数据

- [Pet](src/day02/Pet.java) 用 private 隐藏字段。构造方法和 setter 复用校验，避免创建和修改走两套规则。参数与字段同名时，用 this 指定当前对象的字段。
- [JavaBean 练习](src/day02/JavaBeanDemo.java) 用无参构造方法创建对象，通过 setter 写入，再用 getter 读取。全空格的名字被拒绝，原值仍保留。
- [抽象 Pet](src/day02/abstractclass/Pet.java) 的构造方法通过 super 调用，初始化同一个子类对象中的公共属性。构造方法能重载，不能被继承或重写。

## 如何选择继承、组合和接口

| 关系 | 项目中的例子 | 判断理由 |
| --- | --- | --- |
| 继承 | Cat extends Pet | 猫是一种宠物，可复用档案校验 |
| 组合 | [Room](src/day02/Room.java) 管理 RoomUnit | 房间由隔间组成，一个隔间归属一个房间 |
| 接口 | [OrderService](src/day02/interfaces/OrderService.java) 接收 NotificationService | 订单只调用 send，短信、邮件、微信、App 各自实现该接口 |

[通知入口](src/day02/interfaces/InterfaceDemo.java) 手动传入具体实现。增加渠道时添加实现并在入口选择它，审核方法保持不变。练习只打印消息。

## static 和 final 分别限制什么

[运行示例](src/day02/StaticFinalDemo.java) 中，static 计数由所有实例共享，每个实例的 final 编号在构造时确定。final 引用只能赋值一次，可变对象仍可以被修改。final 方法禁止重写，final 类禁止继承。

复习时问自己：把 b 改为指向 Python 之前，学习和开发两个词追加到了哪个对象？原来的 StringBuilder 保存 Java学习开发，新对象只保存 Python。

## 从数组过渡到集合

[第 26 题](../../algorithm/src/day02/RemoveDuplicates.java) 借助输入有序这一条件，只需比较当前值与最后一个保留值。若输入换成 2、1、2，相同值被隔开。Day 03 将用 Set 记录已经出现的值，解决无序数组的判重问题。
