# Java 集合速查｜宠物档案

[运行示例](src/day03/PetCollectionDemo.java) · [七题面试卡](../../interview/Day03.md)

## 两只宠物都叫旺财，怎样避免覆盖？

用 List 保存两条档案，用 Set 收集名字时只保留一个“旺财”。按编号建立 Map 时两只都保留。示例用 putIfAbsent 检查重复编号，防止误覆盖已有的非空档案。

| 调用 | 返回值 | 集合变化 |
| --- | --- | --- |
| set.add(x) | 是否新增 | 重复时保留旧元素 |
| map.put(k, v) | 先前的值 | 新增或替换 |
| map.get(k) | 当前值 | 无 |
| map.remove(k) | 被删除的值 | 存在时删除映射 |

HashMap 允许空值。get 返回 null 时，用 containsKey 区分缺失的键和已有的空值。

## 泛型如何约束读写？

假设 Cat 继承 Pet，集合可修改。

| 声明类型 | 安全读取为 | 可直接添加的非空对象 |
| --- | --- | --- |
| List&lt;Pet&gt; | Pet | Pet 及其子类 |
| List&lt;? extends Pet&gt; | Pet | 无法确定具体元素类型 |
| List&lt;? super Cat&gt; | Object | Cat 及其子类 |

## 从遍历到结果

- 遍历 ArrayList 时用迭代器自身的 remove 删除刚取出的元素。按条件批量删除可用 removeIf，判断函数接收元素并返回 boolean。
- filter 选猫，map 取名字，sorted 配合 nullsLast 把未知年龄放到最后。Stream.toList() 在 Java 17 返回不可修改的列表。原集合顺序不变。
- [第 217 题](../../algorithm/src/day03/ContainsDuplicate.java) 中，add 回答“新增了吗”，算法回答“重复了吗”。第二次看到同一数字时，前者为 false，后者为 true。
