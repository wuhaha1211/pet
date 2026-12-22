package day02;

public class OverrideOverloadDemo {
    public static void main(String[] args) {
        Cat cat = new Cat("小白", 2, 3.5);
        Pet pet = cat; // 两个变量指向同一只猫
        Dog dog = new Dog("旺财", 3, 12.5);

        introduce(cat);
        introduce(pet);
        introduce(dog);
    }

    // 重载：方法同名，参数类型不同。编译器根据实参的声明类型选择方法。
    private static void introduce(Cat cat) {
        System.out.print("introduce(Cat) → " + cat.getPetName() + "：");
        cat.makeSound();
    }

    private static void introduce(Pet pet) {
        System.out.print("introduce(Pet) → " + pet.getPetName() + "：");
        // 重写：同一行代码，运行时由实际对象决定执行哪种叫声。
        pet.makeSound();
    }
}
