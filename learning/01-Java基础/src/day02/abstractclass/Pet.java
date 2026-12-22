package day02.abstractclass;

public abstract class Pet {
    private final String petName;
    private final int age;

    // 创建子类对象时，统一初始化它的公共属性。
    protected Pet(String petName, int age) {
        if (petName == null || petName.isBlank()) {
            throw new IllegalArgumentException("宠物名不能为空");
        }
        if (age < 0) {
            throw new IllegalArgumentException("年龄不能为负数");
        }
        this.petName = petName;
        this.age = age;
        System.out.println("Pet 构造方法：" + petName + "，" + age + " 岁");
    }

    public void introduce() {
        System.out.print(petName + "（" + age + " 岁）：");
        makeSound();
    }

    public abstract void makeSound();
}
