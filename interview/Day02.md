# Day 02｜Java 实习面试问答

先用自己的话讲 30 秒，再展开对照。[今日练习与错题](../daily/Day02.md)

<details>
<summary>1. 重载和重写有什么区别？为什么同一只猫能调用两个不同的 introduce 方法？</summary>

重载是同名方法的参数不同，编译时按声明类型选，所以同一只猫用 Cat 或 Pet 引用传入会选中不同版本。重写是子类重新实现父类方法，运行时看实际对象。
</details>

<details>
<summary>2. 用宠物档案解释封装、继承和多态。</summary>

封装让 Pet 自己校验名字，继承让 Cat 复用 Pet 的方法。多态让同一个 makeSound 调用发出猫叫或狗叫。
</details>

<details>
<summary>3. Pet pet = new Cat(...) 之后，为什么 pet.useLitterBox() 无法编译？</summary>

编译器只知道 pet 的声明类型是 Pet，而 Pet 没有这个方法。先用 instanceof 确认是猫，再通过 Cat 引用调用。
</details>

<details>
<summary>4. 抽象类不能直接实例化，为什么有构造方法？构造方法能重写吗？</summary>

子类通过 super 调用父类构造方法，初始化公共属性。构造方法可以重载，不能继承，所以也不能重写。
</details>

<details>
<summary>5. 抽象类和接口怎么选？订单通知为什么使用接口？</summary>

抽象类适合共享状态和代码，接口适合约定行为。短信和邮件都实现 send，订单服务就能用同一种方式发送通知。
</details>

<details>
<summary>6. static 和 final 各有什么作用？final 能让 StringBuilder 不可变吗？</summary>

static 成员属于类，final 变量只能赋值一次。final 引用仍能调用 append 修改内容，final 方法不能重写，final 类不能继承。
</details>

<details>
<summary>7. 有序数组原地去重时，为什么要先移动 slow，再写入新值？</summary>

slow 指向最后一个已保留的元素，直接写会覆盖它。遇到新值时先把 slow 移到下一格再写。
</details>
