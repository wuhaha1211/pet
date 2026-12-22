package day02;

// 猫是一种宠物，通用档案由 Pet 管理。
public class Cat extends Pet {
    public Cat(String petName, Integer age, double weight) {
        super(petName, age, weight);
    }

    public String useLitterBox() {
        // petName 是父类的私有字段，通过继承的公开方法读取。
        return getPetName() + "正在使用猫砂盆";
    }
    @Override
    public void makeSound() {
        System.out.println("喵喵喵");
    }

}
