package day02;

public class Dog extends Pet {
    public Dog(String petName, Integer age, double weight) {
        // 调用 Pet 的构造方法，复用名字、年龄和体重校验。
        super(petName, age, weight);
    }

    public String goForWalk() {
        return getPetName() + "正在散步";
    }
    @Override
    public void makeSound() {
        System.out.println("汪汪汪");
    }

}
