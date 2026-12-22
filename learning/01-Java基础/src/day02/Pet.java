package day02;

public class Pet {
    private long petId;
    private String petName;
    private Integer age;
    private double weight;
    private String breed;
    private boolean vaccinated;
    private String ownerPhone;

    // 无参构造用于逐项填写档案，尚未填写的年龄为 null。
    public Pet() {
    }

    // 创建和修改都经过同一套校验。
    public Pet(String petName, Integer age, double weight) {
        setPetName(petName);
        setAge(age);
        setWeight(weight);
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        // null 表示未知，0 表示不满一岁。先判空，避免自动拆箱异常。
        if (age != null && age < 0) {
            throw new IllegalArgumentException("年龄不能为负数");
        }
        this.age = age;
    }

    public double getWeight() {
        return weight;
    }

    public void setWeight(double weight) {
        if (!Double.isFinite(weight) || weight <= 0) {
            throw new IllegalArgumentException("体重必须是大于 0 的有限数值");
        }
        this.weight = weight;
    }

    public String getPetName() {
        return petName;
    }

    public void setPetName(String petName) {
        if (petName == null || petName.isBlank()) {
            throw new IllegalArgumentException("宠物名称不能为空");
        }
        this.petName = petName.strip();
    }

    public long getPetId() {
        return petId;
    }

    public void setPetId(long petId) {
        this.petId = petId;
    }

    public String getBreed() {
        return breed;
    }

    public void setBreed(String breed) {
        this.breed = breed;
    }

    public boolean isVaccinated() {
        return vaccinated;
    }

    public void setVaccinated(boolean vaccinated) {
        this.vaccinated = vaccinated;
    }

    public String getOwnerPhone() {
        return ownerPhone;
    }

    public void setOwnerPhone(String ownerPhone) {
        this.ownerPhone = ownerPhone;
    }
    public void makeSound() {
        System.out.println("宠物发出声音");
    }

}
