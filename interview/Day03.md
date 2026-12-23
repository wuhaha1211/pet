# Day 03｜集合与泛型面试卡

先用自己的话回答，再展开对照。[复盘与成绩](../daily/Day03.md)

<details>
<summary>1. List、Set、Map 怎么选？</summary>

按顺序保存档案用 List，收集不重复的名字用 Set，按宠物编号查档案用 Map。
</details>

<details>
<summary>2. ArrayList 与 LinkedList 各适合什么操作？</summary>

ArrayList 适合按下标查询。LinkedList 适合头尾增删，按下标找中间节点仍要遍历。
</details>

<details>
<summary>3. ArrayList 为什么要预留容量？</summary>

扩容时要创建新数组并复制元素。多留一些空间，后续添加就能少复制几次。
</details>

<details>
<summary>4. HashMap 如何处理冲突，什么时候扩容？</summary>

不同键落到同一个桶时，用链表或红黑树保存。键值对数量超过扩容阈值时，通常会扩大数组并重新分布节点。
</details>

<details>
<summary>5. 为什么只剩一个隔间还可能超卖？</summary>

两个请求可能同时看到有空位，随后都下单。要把检查和占位放进同一事务，并用数据库唯一约束防止重复占用。
</details>

<details>
<summary>6. HashSet 如何去重？</summary>

HashSet 把元素当作 HashMap 的键，先用哈希值定位，再比较引用或调用 equals 判断是否重复。
</details>

<details>
<summary>7. 泛型解决什么问题？为什么猫列表不能赋给宠物列表？</summary>

泛型让编译器提前发现类型错误，读取时也省去手动强转。如果能把猫列表赋给宠物列表，就能往猫列表里添加狗。
</details>
