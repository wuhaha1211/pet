package day02.interfaces;

public class EmailNotificationService implements NotificationService {
    @Override
    public void send(String message) {
        System.out.println("【邮件】" + message);
    }
}
