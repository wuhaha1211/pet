# Day 03｜集合与泛型复盘

已学习 List、Set、Map、泛型通配符、Iterator、Lambda 和 Stream。综合题 6/6，能按顺序推导筛选、去重、排序和映射结果，并判断原列表不变。

## 错题回顾

- ArrayList 的 remove(1) 按下标删除，remove(Integer.valueOf(1)) 按值删除。默认 HashMap 负载因子为 0.75，普通情况下第 13、25 个不同键触发扩容。
- Set.add 返回是否新增。Map.put 返回旧值，get 读取当前值。最后一组输出全对，注意 size 为 1 时集合内容为 {1001=小黑}。
- List<? extends Pet> 的实际元素类型未知，不能直接写入 Cat。Predicate<String> 接收字符串，判断结果为 boolean。

## 集合实战

[PetCollectionDemo](../learning/01-Java基础/src/day03/PetCollectionDemo.java) 已用 JDK 17 核对全部七行输出。同名档案按编号区分，未知编号有提示，未知年龄排最后，猫狗各两只，排序后原列表不变。仅内存练习。

面试复习：为什么使用迭代器自身的 remove？它能同步预期修改次数。直接修改 ArrayList 可能触发快速失败，单线程也可能发生。

## 第 217 题｜存在重复元素

[Java 代码](../algorithm/src/day03/ContainsDuplicate.java) 通过 JDK 17 本地 7 组测试，独立重写未测。输入无序，用 HashSet 保存已见数字，平均时间 O(n)，最坏额外空间 O(n)。

口述 3/4。已理解第二个 3 会让 add 返回 false，算法立即返回 true，跳过 9。错因是把全部新增成功理解为存在重复。遍历结束仍无重复时返回 false。

## 模拟面试与复习重点

[Java 速查](../learning/01-Java基础/Day03.md) · [七题面试卡](../interview/Day03.md)

| 题目 | 分数 | 下次复习 |
| --- | ---: | --- |
| 集合选型 | 85 | Map 的值可以重复 |
| 数组与链表 | 70 | 链表头删 O(1)，下标随机访问优先选数组 |
| ArrayList 扩容 | 65 | 普通逐个添加时 10 → 15 → 22 → 33 |
| HashMap 原理 | 90 | 冲突可由同桶链表处理 |
| 并发预约 | 60 | 同一 ID 不能阻止两个请求同时通过余量检查 |
| HashSet 去重 | 85 | equals 相等要求哈希值相同 |
| 泛型 | 60 | 区分对象向上转型、泛型不变性和通配符读写 |

合计 515/700，平均 73.6 分。泛型的作用已能复述，下一步结合宠物查询解释键值类型和赋值方向。集合练习与算法均已本地验证，业务实现进度不变。

## Day 04 计划｜异常处理与业务建模

- [ ] 从离店日期不晚于入住日期的例子开始，区分 Exception、Error、受检和运行时异常，练习 try/catch/finally、throw、throws 与自定义异常。
- [ ] 用枚举表示订单状态，用 LocalDate 计算晚数，LocalDateTime 记录操作时间，BigDecimal 计算费用。核对 1 月 1 日至 5 日每晚 80 元共 320 元，拒绝同日和倒置日期。
- [ ] 学习 Java IO，绘制业务流程图和功能结构图，检查第一阶段学习目标。
- [ ] 第 242 题「有效的字母异位词」，整理面试题并复盘。
