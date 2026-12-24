package day04;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class BookingCalculator {
    public static long calculateNights(LocalDate start, LocalDate end) {
        if (start == null || end == null) {
            throw new InvalidBookingDateException("请填写入住和离店日期");
        }
        if (!end.isAfter(start)) {
            throw new InvalidBookingDateException("离店日期必须晚于入住日期");
        }
        // 离店当天不计费。
        return ChronoUnit.DAYS.between(start, end);
    }

    public static BigDecimal calculateTotal(LocalDate start, LocalDate end, BigDecimal price) {
        long nights = calculateNights(start, end);
        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("每晚单价必须大于零");
        }
        if (price.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException("单价最多保留两位有效小数");
        }
        return price.multiply(BigDecimal.valueOf(nights)).setScale(2);
    }
}
