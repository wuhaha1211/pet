package day02;

import java.math.BigDecimal;
import java.time.LocalDate;
import static day02.Room.Species.*;
import static day02.Room.Type.*;

public class RoomDemo {
    public static void main(String[] args) {
        LocalDate first = LocalDate.of(2027, 1, 1);
        LocalDate second = first.plusDays(1);
        LocalDate third = first.plusDays(2);
        Room room = new Room("B201", new BigDecimal("68"), SHARED, DOG, 2);

        RoomUnit a = room.reserve(101, DOG, first, second);
        RoomUnit b = room.reserve(102, DOG, first, third);
        System.out.println("订单 101 和 102 的隔间号：" + a.getUnitNo() + "、" + b.getUnitNo());
        System.out.println("订单 102 两晚费用：" + room.calculateFee(first, third) + " 元");
        System.out.println("第一晚剩余：" + room.availableCount(first, second));
        System.out.println("第二晚剩余：" + room.availableCount(second, third));

        // 订单 103 在 101 离店当天接着使用 1 号隔间。
        RoomUnit next = room.reserve(103, DOG, second, third);
        if (a != next || a == b || !room.cancel(102)) {
            throw new AssertionError("隔间分配或取消错误");
        }
        System.out.println("取消 102 后可连续订两晚的隔间数：" + room.availableCount(first, third));
        System.out.println("新订单 104 获得隔间：" + room.reserve(104, DOG, first, third).getUnitNo());
    }
}
