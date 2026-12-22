package day02;

public class PolymorphismDemo {
    public static void main(String[] args) {
        showPet(new Cat("小白", 2, 3.5));
        showPet(new Dog("旺财", 3, 12.5));
    }

    private static void showPet(Pet pet) {
        System.out.println(pet.getPetName());
        pet.makeSound();

        // pet.useLitterBox() 无法编译，因为 Pet 没有声明这个方法。
        if (pet instanceof Cat cat) {
            System.out.println(cat.useLitterBox());
        }
    }
}
