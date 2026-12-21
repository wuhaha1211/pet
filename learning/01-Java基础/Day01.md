# Java 基础速查｜从宠物档案到两数之和

[每日复盘](../../daily/Day01.md) · [Pet 源码](src/day01/Pet.java) · [两数之和源码](../../algorithm/src/day01/TwoSum.java)

## 从源码到运行

JDK 提供编译器等开发工具及运行环境。JRE 是运行环境的概念，包含 JVM 和类库。现代 JDK 不一定单独提供 jre 文件夹。javac 将源码编译成字节码，java 启动 JVM 加载执行。跨平台仍需要兼容的字节码版本和运行依赖。

在本机项目根目录的 PowerShell 中复测。第一行加载仅本机存在的环境脚本，关闭终端后失效。其他电脑先准备 JDK 17，再从第二行开始。

```powershell
. .\.idea\pet-env.ps1
javac -version
$classes = New-Item -ItemType Directory -Path (Join-Path $env:TEMP ([guid]::NewGuid().ToString()))
javac -encoding UTF-8 -d $classes.FullName learning/01-Java基础/src/day01/Pet.java algorithm/src/day01/TwoSum.java
java -cp $classes.FullName day01.Pet
java -cp $classes.FullName day01.TwoSum
```

## 类型选择

| 基本类型 | 包装类 | 使用提示 |
| --- | --- | --- |
| byte、short、int、long | Byte、Short、Integer、Long | 依范围选择，ID 可用 long |
| float、double | Float、Double | 适合近似测量值，如体重 |
| char | Character | 一个 UTF-16 编码单元 |
| boolean | Boolean | 两种状态；还需表达未知时考虑可空包装类 |

成员变量有默认值，如 0、false、null。局部变量使用前要明确赋值。手机号用 String，金额用 new BigDecimal("0.10") 这类十进制字符串构造。

## 对象、引用与传参

```java
Pet a = new Pet();
Pet b = a;
b.age = 8;       // a.age 也为 8
b = new Pet();   // 现在 b.age 为 null，a.age 仍为 8
```

Java 传递变量保存的值。调用 update(a) 时，形参相当于 Pet b = a。修改 b.age 可以影响同一对象，给 b 重新赋值只改变 b。

## 字符串与相等性

- 引用之间的 == 判断对象身份。Object 默认的 equals 也比较身份，String 重写后比较内容。
- 字面量和编译期常量拼接可共享字符串常量池。普通变量参与运行期拼接时，比较内容用 equals。final 变量还需满足常量表达式条件才能折叠。
- String 内容不可变。StringBuilder.append 修改当前对象；StringBuffer 的同步方法支持并发访问，多个调用组成的操作仍需单独考虑一致性。

## 拆箱的两个陷阱

Integer 装箱时至少缓存 -128 至 127。不要依赖更大数的引用身份。两个包装值比较可用 Objects.equals，但权限校验先确认身份有效。

```java
Integer age = null;
boolean senior = age != null && age > 10;
```

左侧为 false 时右侧不执行。单独写 age > 10 会尝试拆箱并抛出 NullPointerException。两数之和中的 seen.get(need) 也可能为 null，所以先用 Integer 接收并判空。

## Git 操作顺序

git status 看状态，git diff 看未暂存的已跟踪改动，git add 选择文件，git diff --cached 复核暂存内容，git commit 生成本地提交，git push 上传提交。新文件显示 ?? 时先读文件本身。项目聊天快捷操作见[命令手册](../../docs/commands.md)。
