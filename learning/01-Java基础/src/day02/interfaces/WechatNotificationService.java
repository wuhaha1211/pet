package day02.interfaces;

public class WechatNotificationService implements NotificationService {
    @Override
    public void send(String message) {
        System.out.println("【微信】" + message);
    }
}
