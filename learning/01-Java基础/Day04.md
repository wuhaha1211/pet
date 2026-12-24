# Day 04｜一笔寄养订单里的 Java 基础

[订单示例](src/day04/BookingDemo.java) · [面试简答](../../interview/Day04.md) · [复盘](../../daily/Day04.md)

## 从预约到计费

1. 用 LocalDate 表示入住日和离店日。离店日必须更晚，日期缺失或顺序不对时，用 throw 抛出 [InvalidBookingDateException](src/day04/InvalidBookingDateException.java)。
2. 用 ChronoUnit.DAYS.between 计算晚数。1 月 1 日入住、5 日离店，共四晚，离店日可以接下一单。
3. [计费方法](src/day04/BookingCalculator.java)先检查单价为正，去掉末尾零后最多两位小数。80.500 可按 80.50 展示，80.501 应拒绝。四晚每晚 80.50 元，合计 322.00 元。
4. [订单状态](src/day04/OrderStatus.java)决定主人取消的结果。待审核、待支付转已取消，待入住转已退款，寄养中和已完成均拒绝取消。

## 为什么计算了却没有变化？

```java
date = date.plusDays(5);
total = total.add(new BigDecimal("20.00"));
```

LocalDate 和 BigDecimal 的运算都会返回结果。忘记接收结果时，原变量保持原值。比较金额用 compareTo，返回 0 表示数值相等。equals 还要求 scale 相同。

## 异常如何传递？

| 场景 | 处理方式 |
| --- | --- |
| 日期不合法 | throw 抛出异常对象。这里继承 RuntimeException，编译器不强制捕获 |
| 文件读取失败 | IOException 是受检异常，捕获处理或在方法上用 throws 声明 |
| try 中返回 | 先计算返回值，再执行 finally。避免在 finally 中 return，以免覆盖原结果或吞掉异常 |
| 导出 CSV | 字符流读写文本，try-with-resources 关闭读取器，finally 清理临时文件 |

## 算法复习

[有效的字母异位词](../../algorithm/src/day04/ValidAnagram.java)要求每种字母出现次数相等。下标代表字母，数组里的值代表次数差。对 aab 和 abb，差值为 1 和 -1，合计为零仍然不匹配。
