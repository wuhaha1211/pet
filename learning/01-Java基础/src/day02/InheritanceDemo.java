package day02;

public class InheritanceDemo {
    public static void main(String[] args) {
        Cat cat = new Cat("小白", null, 4.2);
        Dog dog = new Dog("旺财", 3, 12.5);

        // 两个子类都可以使用 Pet 的公开方法。
        cat.setBreed("布偶猫");
        dog.setBreed("金毛");
        printProfile(cat);
        printProfile(dog);

        // 两种宠物分别调用自己定义的方法。
        System.out.println(cat.useLitterBox());
        System.out.println(dog.goForWalk());

        try {
            dog.setAge(-1);
        } catch (IllegalArgumentException e) {
            System.out.println("修改失败：" + e.getMessage());
        }
        System.out.println("旺财的年龄仍为 " + dog.getAge() + " 岁");
    }

    private static void printProfile(Pet pet) {
        String age = pet.getAge() == null ? "年龄未知" : pet.getAge() + " 岁";
        System.out.println(pet.getPetName() + "，" + pet.getBreed() + "，"
                + age + "，" + pet.getWeight() + " kg");
    }
}
