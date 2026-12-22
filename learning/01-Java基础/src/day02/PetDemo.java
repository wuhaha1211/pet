package day02;

public class PetDemo {
    public static void main(String[] args) {
        Pet pet = new Pet("旺财", 3, 12.5);
        pet.setPetId(10001L);
        pet.setBreed("金毛");
        pet.setVaccinated(true);
        pet.setOwnerPhone("13812345678");
        System.out.println(pet.getPetName() + "，" + pet.getAge() + " 岁，" + pet.getWeight() + " kg");

        // 在另一个类中不能直接写 pet.age = -10，只能通过公开方法修改。
        try {
            pet.setAge(-10);
        } catch (IllegalArgumentException e) {
            System.out.println("修改失败：" + e.getMessage());
        }
        System.out.println("修改失败后，年龄仍为 " + pet.getAge() + " 岁");

        Pet kitten = new Pet("小白", null, 1.2);
        if (kitten.getAge() == null) {
            System.out.println(kitten.getPetName() + "的年龄未知");
        }
    }
}
