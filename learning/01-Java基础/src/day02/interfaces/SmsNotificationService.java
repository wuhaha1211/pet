package day02.interfaces;

public class SmsNotificationService implements NotificationService {
    @Override
    public void send(String message) {
        System.out.println("【短信】" + message);
    }
}
