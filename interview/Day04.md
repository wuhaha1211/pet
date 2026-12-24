# Day 04｜Java 面试卡

<details>
<summary>Exception 和 Error 有什么区别？</summary>

两者都继承 Throwable。程序可以处理许多 Exception，而 Error 通常表示难以恢复的严重问题。
</details>

<details>
<summary>受检异常与运行时异常有什么区别？</summary>

IOException 等受检异常必须捕获或声明。NullPointerException 等运行时异常没有这个要求。
</details>

<details>
<summary>throw 和 throws 怎么用？</summary>

throw 在方法体中抛出异常对象，throws 在方法声明中列出可能抛出的异常类型。
</details>

<details>
<summary>try 中有 return，finally 还会执行吗？</summary>

通常先计算返回值，再执行 finally。finally 中再 return 会覆盖原结果，甚至吞掉异常。
</details>

<details>
<summary>为什么订单状态用枚举？</summary>

枚举限制可选状态，避免拼写错误，还能通过方法封装取消规则。
</details>

<details>
<summary>金额为什么用 BigDecimal？</summary>

从十进制字符串构造能避免引入浮点误差。比较金额用 compareTo，equals 还会比较小数位数。
</details>

<details>
<summary>怎样计算寄养晚数？</summary>

LocalDate 只表示日期，LocalDateTime 还包含时间。校验离店日晚于入住日后，用 ChronoUnit.DAYS.between(start, end) 计算晚数。
</details>
