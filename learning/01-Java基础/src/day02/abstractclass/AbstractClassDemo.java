package day02.abstractclass;

public class AbstractClassDemo {
    public static void main(String[] args) {
        Pet cat = new Cat("小白", 2);
        Pet dog = new Dog("旺财", 3);

        // 同一个普通方法 introduce() 会调用各自重写的 makeSound()。
        cat.introduce();
        dog.introduce();
    }
}
