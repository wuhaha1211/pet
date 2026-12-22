# Day 02｜Java 实习面试问答

先用自己的话讲 30 秒，再展开对照。[今日练习与错题](../daily/Day02.md)

<details>
<summary>1. 重载和重写有什么区别？为什么同一只猫能调用两个不同的 introduce 方法？</summary>

重载指方法同名、参数列表不同，仅改变返回类型不够。编译时根据实参的编译时类型等信息选择签名。重写是子类为继承的实例方法提供新实现，运行时按实际对象选择实现。

在 [OverrideOverloadDemo](../learning/01-Java基础/src/day02/OverrideOverloadDemo.java) 中，cat 和 pet 指向同一只猫，声明类型分别是 Cat 和 Pet。两次选中的 introduce 重载不同，最终执行的都是 Cat.makeSound()。
</details>

<details>
<summary>2. 用宠物档案解释封装、继承和多态。</summary>

封装让 Pet 通过 setter 校验名字，拒绝空白输入。继承让 Cat 和 Dog 复用 Pet 的公共行为。多态让同一行 pet.makeSound() 根据实际对象发出不同叫声。
</details>

<details>
<summary>3. Pet pet = new Cat(...) 之后，为什么 pet.useLitterBox() 无法编译？</summary>

编译器先检查声明类型 Pet 上是否有可访问的方法。useLitterBox 只在 Cat 上声明，可以用 if (pet instanceof Cat cat) 判断后通过 cat 调用。运行时分派的前提是调用能通过编译。
</details>

<details>
<summary>4. 抽象类不能直接实例化，为什么有构造方法？构造方法能重写吗？</summary>

创建 Cat 时，super(...) 调用 Pet 的构造方法，初始化同一个对象的公共属性。构造方法可以通过不同参数列表重载，但不会被继承，所以不能重写。
</details>

<details>
<summary>5. 抽象类和接口怎么选？订单通知为什么使用接口？</summary>

抽象类可以用实例字段和构造方法共享状态与初始化逻辑。接口可以约定行为，也能提供默认方法。一个类只能直接继承一个类，可以实现多个接口。

练习中的 OrderService 通过构造方法接收 NotificationService。增加 App 通知时，新增实现并在入口选择它，订单审核逻辑保持不变。
</details>

<details>
<summary>6. static 和 final 各有什么作用？final 能让 StringBuilder 不可变吗？</summary>

static 成员属于类，例如所有实例共享的计数。final 变量只能赋值一次，final 方法不能被重写，final 类不能被继承。

final 限制引用重新赋值。把 a 的引用复制给 b 后，两者都能修改同一个 StringBuilder。给 b 重新赋值只改变 b 的指向，之前追加的文字仍在原对象中。
</details>

<details>
<summary>7. 有序数组原地去重时，为什么要先移动 slow，再写入新值？</summary>

非空数组中，索引 0 到 slow 始终是已去重的有效部分。直接写入 slow 会覆盖最后一个有效值。遇到新值先移动 slow 再写，遇到重复值只移动 fast。结束时返回 slow + 1 得到长度，空数组直接返回 0。时间 O(n)，额外空间 O(1)。
</details>
