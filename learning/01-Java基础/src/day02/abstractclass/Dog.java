package day02.abstractclass;

public class Dog extends Pet {
    public Dog(String petName, int age) {
        super(petName, age);
        System.out.println("Dog 构造方法执行完毕");
    }

    @Override
    public void makeSound() {
        System.out.println("汪汪汪");
    }
}
