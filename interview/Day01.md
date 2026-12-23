# Day 01｜Java 实习面试问答

先用自己的话回答，再展开对照。[错题与运行结果](../daily/Day01.md)

<details>
<summary>1. Java 为什么能跨平台？</summary>

Java 代码先编译成字节码，各平台上兼容的 JVM 都能执行它。
</details>

<details>
<summary>2. == 和 equals 怎样选？</summary>

比较对象时，== 看是否指向同一个对象，equals 按类定义的规则比较。比如 String 用 equals 比内容。
</details>

<details>
<summary>3. String 不可变，为什么还能给名字追加文字？</summary>

拼接会生成新的字符串，变量改为指向它，原字符串保持不变。
</details>

<details>
<summary>4. Java 只有值传递，方法为什么能改宠物年龄？</summary>

方法拿到的是引用的副本，仍能修改同一只宠物的年龄。给形参重新赋值不会改变外面的引用。
</details>

<details>
<summary>5. 为什么不能用两个 Integer 的 == 判断订单归属？</summary>

两个 Integer 用 == 比的是对象身份。应先确认登录用户的编号有效，再用 equals 比较编号值。
</details>

<details>
<summary>6. 两数之和为什么先查再存，查询结果为什么用 Integer？</summary>

先查再存能避免同一个元素被用两次。查不到时会返回 null，用 Integer 接收可以避免直接拆箱报错。
</details>
