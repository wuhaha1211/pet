package day02.interfaces;

public class AppNotificationService implements NotificationService {
    @Override
    public void send(String message) {
        System.out.println("【App】" + message);
    }
}
