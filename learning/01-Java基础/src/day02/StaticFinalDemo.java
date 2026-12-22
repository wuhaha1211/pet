package day02;

public class StaticFinalDemo {
    private static int count;      // 本次运行中，所有实例共享计数
    private final int number;      // 每个实例各自保存创建时的编号

    public StaticFinalDemo() {
        count++;
        number = count;
    }

    public static void main(String[] args) {
        StaticFinalDemo first = new StaticFinalDemo();
        StaticFinalDemo second = new StaticFinalDemo();
        StaticFinalDemo third = new StaticFinalDemo();
        System.out.println("共享计数：" + count);
        System.out.println("独立编号：" + first.number + "、" + second.number + "、" + third.number);

        final StringBuilder a = new StringBuilder("Java");
        StringBuilder b = a;
        b.append("学习");
        a.append("开发");
        System.out.println("重新赋值前是否指向同一对象：" + (a == b));
        b = new StringBuilder("Python");
        System.out.println("重新赋值后是否指向同一对象：" + (a == b));
        System.out.println("a = " + a);
        System.out.println("b = " + b);
    }
}
