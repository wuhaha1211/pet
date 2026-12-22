package day02.abstractclass;

public class Cat extends Pet {
    public Cat(String petName, int age) {
        super(petName, age);
        System.out.println("Cat 构造方法执行完毕");
    }

    @Override
    public void makeSound() {
        System.out.println("喵喵喵");
    }
}
