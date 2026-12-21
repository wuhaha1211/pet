# Day 01｜Java 实习面试问答

先用自己的话回答，再展开对照。[错题与运行结果](../daily/Day01.md)

<details>
<summary>1. Java 为什么能跨平台？</summary>

javac 生成统一格式的字节码，各平台的 JVM 负责执行。Java 17 默认生成主版本 61，Java 8 的 JVM 无法加载它。
</details>

<details>
<summary>2. == 和 equals 怎样选？</summary>

两个引用用 == 比较是否指向同一对象。equals 的语义取决于类的实现，String 按内容比较。包装数值比较还要留意拆箱和空值。
</details>

<details>
<summary>3. String 不可变，为什么还能给名字追加文字？</summary>

拼接后变量可以改为引用新字符串，原对象内容没变。不可变性使内容共享和哈希值缓存更简单。频繁拼接可用 StringBuilder。
</details>

<details>
<summary>4. Java 只有值传递，方法为什么能改宠物年龄？</summary>

形参得到引用值的副本。两份引用可以访问同一个 Pet，修改其年龄对调用方可见。给形参赋新对象不会替换调用方保存的引用。
</details>

<details>
<summary>5. 为什么不能用两个 Integer 的 == 判断订单归属？</summary>

相同小整数装箱可能复用缓存对象，较大数不保证复用。先从有效会话取得非空用户编号，再比较编号值，避免两个空值被当成授权依据。
</details>

<details>
<summary>6. 两数之和为什么先查再存，查询结果为什么用 Integer？</summary>

先查让候选下标严格小于当前下标。例如 [3,3] 找 6，第二次才匹配第一个 3。查不到时 Map.get 返回 null，直接赋给 int 会触发空指针异常。
</details>
