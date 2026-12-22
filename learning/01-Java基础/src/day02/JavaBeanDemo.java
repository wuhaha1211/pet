package day02;

public class JavaBeanDemo {
    public static void main(String[] args) {
        Pet pet = new Pet();
        pet.setPetName("  旺财  ");
        System.out.println("宠物名：[" + pet.getPetName() + "]");

        try {
            pet.setPetName("   ");
            throw new AssertionError("空白名字应被拒绝");
        } catch (IllegalArgumentException e) {
            System.out.println("空白名字被拒绝，原名：" + pet.getPetName());
        }
    }
}
