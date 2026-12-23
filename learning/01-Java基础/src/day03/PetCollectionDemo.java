package day03;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class PetCollectionDemo {
    enum Species { CAT, DOG }

    // Java 17 的 record 用于保存一条档案快照，age 可以为 null。
    record Pet(long id, String name, Species species, Integer age) {}

    public static void main(String[] args) {
        List<Pet> pets = new ArrayList<>();
        pets.add(new Pet(1001L, "旺财", Species.DOG, 3));
        pets.add(new Pet(1002L, "旺财", Species.CAT, null));
        pets.add(new Pet(1003L, "小白", Species.CAT, 2));
        pets.add(new Pet(1004L, "小黑", Species.DOG, 5));

        // 名字可以重复。用编号作键，避免同名档案互相覆盖。
        Map<Long, Pet> byId = new HashMap<>();
        for (Pet pet : pets) {
            if (byId.putIfAbsent(pet.id(), pet) != null) {
                throw new IllegalArgumentException("重复编号 " + pet.id());
            }
        }
        System.out.println(find(byId, 1001L));
        System.out.println(find(byId, 1002L));
        System.out.println(find(byId, 9999L));

        List<String> cats = pets.stream()
                .filter(pet -> pet.species() == Species.CAT)
                .map(Pet::name)
                .toList();
        System.out.println("猫：" + cats);

        // 比较 Integer 时把未知年龄放在最后，保留原始列表顺序。
        List<Pet> sorted = pets.stream()
                .sorted(Comparator.comparing(Pet::age, Comparator.nullsLast(Integer::compareTo)))
                .toList();
        System.out.println("年龄升序：" + sorted.stream().map(Pet::id).toList());

        Map<Species, Long> counts = pets.stream()
                .collect(Collectors.groupingBy(Pet::species, Collectors.counting()));
        System.out.println("猫 " + counts.getOrDefault(Species.CAT, 0L)
                + " 只，狗 " + counts.getOrDefault(Species.DOG, 0L) + " 只");
        System.out.println("原始顺序：" + pets.stream().map(Pet::id).toList());
    }

    static String find(Map<Long, Pet> byId, long id) {
        Pet pet = byId.get(id);
        if (pet == null) {
            return id + " 未找到档案";
        }
        String age = pet.age() == null ? "年龄未知" : pet.age() + " 岁";
        return id + " " + pet.name() + " " + age;
    }
}
