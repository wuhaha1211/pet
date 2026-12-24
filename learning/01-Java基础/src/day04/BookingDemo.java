package day04;

import java.io.BufferedReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class BookingDemo {
    public static void main(String[] args) throws IOException {
        LocalDate start = LocalDate.of(2027, 1, 1);
        LocalDate end = start.plusDays(4);
        BigDecimal total = BookingCalculator.calculateTotal(start, end, new BigDecimal("80.00"));
        String row = start + "," + end + "," + total + "," + OrderStatus.PENDING_REVIEW
                + "," + LocalDateTime.now();

        Path file = Files.createTempFile("boarding-", ".csv");
        try {
            Files.writeString(file, "入住日,离店日,总价,状态,导出时间\n" + row);
            try (BufferedReader reader = Files.newBufferedReader(file)) {
                System.out.println(reader.readLine());
                String saved = reader.readLine();
                if (!row.equals(saved)) {
                    throw new IOException("读回的订单与原订单不一致");
                }
                System.out.println(saved);
            }
        } finally {
            Files.deleteIfExists(file);
        }

        try {
            BookingCalculator.calculateNights(start, start);
        } catch (InvalidBookingDateException e) {
            System.out.println("预约失败：" + e.getMessage());
        }
    }
}
