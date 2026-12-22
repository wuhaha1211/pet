package day02;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Map;

// 课堂模型：一个 Room 实例管理一间房的预约，记录只保存在内存中。
public final class Room {
    public enum Type { PRIVATE, SHARED }
    public enum Species { CAT, DOG }

    private String roomName;
    private BigDecimal price;
    private final Type type;
    private final Species species;
    private final RoomUnit[] units;
    private final Map<Long, Booking> bookings = new HashMap<>();

    // 每次预约只占一个隔间，入住日包含在内，离店日不占用。
    private record Booking(RoomUnit unit, LocalDate start, LocalDate end) {}

    public Room(String roomName, BigDecimal price, Type type, Species species, Integer capacity) {
        if (type == null || species == null || capacity == null) {
            throw new IllegalArgumentException("房型、宠物种类和容量必填");
        }
        if (type == Type.PRIVATE && capacity != 1) {
            throw new IllegalArgumentException("独立房只能有 1 个隔间");
        }
        if (type == Type.SHARED && (capacity < 2 || capacity > 6)) {
            throw new IllegalArgumentException("共享房需要 2 到 6 个隔间");
        }
        this.type = type;
        this.species = species;
        setRoomName(roomName);
        setPrice(price);

        units = new RoomUnit[capacity];
        for (int i = 0; i < capacity; i++) {
            units[i] = new RoomUnit(i + 1);
        }
    }

    public void setRoomName(String roomName) {
        if (roomName == null || roomName.isBlank()) {
            throw new IllegalArgumentException("房名不能为空");
        }
        String name = roomName.strip();
        if (name.codePointCount(0, name.length()) > 16) {
            throw new IllegalArgumentException("房名最多 16 个字符");
        }
        this.roomName = name;
    }

    public void setPrice(BigDecimal price) {
        if (price == null || price.signum() <= 0) {
            throw new IllegalArgumentException("每宠每晚价格必须大于零");
        }
        // 允许 88.500，拒绝 88.501，避免静默四舍五入。
        try {
            this.price = price.setScale(2, RoundingMode.UNNECESSARY);
        } catch (ArithmeticException e) {
            throw new IllegalArgumentException("单价最多保留两位小数", e);
        }
    }

    public String getRoomName() { return roomName; }
    public BigDecimal getPrice() { return price; }
    public Type getType() { return type; }
    public Species getSpecies() { return species; }

    // 容量取自真实隔间数量，不提供可单独修改容量的 Setter。
    public int getCapacity() { return units.length; }

    public BigDecimal calculateFee(LocalDate start, LocalDate end) {
        checkDates(start, end);
        return price.multiply(BigDecimal.valueOf(ChronoUnit.DAYS.between(start, end)));
    }

    private static void checkDates(LocalDate start, LocalDate end) {
        if (start == null || end == null || !start.isBefore(end)) {
            throw new IllegalArgumentException("离店日期必须晚于入住日期");
        }
    }

    private boolean isAvailable(RoomUnit unit, LocalDate start, LocalDate end) {
        for (Booking booked : bookings.values()) {
            // 同一隔间只要有一晚重叠，就不能用于这次连住。
            if (booked.unit() == unit && start.isBefore(booked.end()) && end.isAfter(booked.start())) {
                return false;
            }
        }
        return true;
    }

    public synchronized int availableCount(LocalDate start, LocalDate end) {
        checkDates(start, end);
        int count = 0;
        for (RoomUnit unit : units) {
            if (isAvailable(unit, start, end)) {
                count++;
            }
        }
        return count;
    }

    public synchronized RoomUnit reserve(long orderId, Species petSpecies, LocalDate start, LocalDate end) {
        checkDates(start, end);
        if (petSpecies != species) {
            throw new IllegalArgumentException("宠物种类与房间不匹配");
        }
        if (bookings.containsKey(orderId)) {
            throw new IllegalStateException("订单已分配隔间");
        }
        for (RoomUnit unit : units) {
            if (isAvailable(unit, start, end)) {
                bookings.put(orderId, new Booking(unit, start, end));
                return unit;
            }
        }
        throw new IllegalStateException("没有全程可用的隔间");
    }

    public synchronized boolean cancel(long orderId) {
        return bookings.remove(orderId) != null;
    }
}
