package day02.interfaces;

public class InterfaceDemo {
    public static void main(String[] args) {
        // 四次独立模拟，每笔订单只使用一种渠道。
        OrderService smsOrder = new OrderService(new SmsNotificationService());
        smsOrder.approveOrder("P001");

        OrderService emailOrder = new OrderService(new EmailNotificationService());
        emailOrder.approveOrder("P002");

        OrderService wechatOrder = new OrderService(new WechatNotificationService());
        wechatOrder.approveOrder("P003");

        // 新增 App 渠道时，订单类保持不变。
        OrderService appOrder = new OrderService(new AppNotificationService());
        appOrder.approveOrder("P004");
    }
}
