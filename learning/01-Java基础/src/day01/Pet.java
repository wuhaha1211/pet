package day01;

public class Pet {
    // 每只宠物都有自己的一组档案信息。
    long petId;
    String petName;
    Integer age; // 年龄未知时可以填 null
    double weight;
    String breed;
    boolean vaccinated;
    String ownerPhone; // 手机号作为文本保存，保留开头的 0 等字符

    public static void main(String[] args) {
        // 创建一个宠物对象，使用示例数据填写档案。
        Pet pet = new Pet();
        pet.petId = 10001L;
        pet.petName = "旺财";
        pet.age = 3;
        pet.weight = 12.5;
        pet.breed = "金毛";
        pet.vaccinated = true;
        pet.ownerPhone = "13812345678";

        System.out.println("========== 宠物档案 ==========");
        System.out.println("宠物ID：" + pet.petId);
        System.out.println("宠物名称：" + pet.petName);
        if (pet.age == null) {
            System.out.println("宠物年龄：未知");
        } else {
            System.out.println("宠物年龄：" + pet.age + "岁");
        }
        System.out.println("宠物体重：" + pet.weight + "kg");
        System.out.println("宠物品种：" + pet.breed);
        System.out.println("是否接种疫苗：" + pet.vaccinated);
        System.out.println("主人手机号：" + pet.ownerPhone);
        System.out.println("==============================");
    }
}
