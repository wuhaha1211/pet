package day02.interfaces;

public class OrderService {
    private final NotificationService notificationService;

    // 由调用方传入通知渠道，订单类只依赖接口。
    public OrderService(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    public void approveOrder(String orderNo) {
        notificationService.send("寄养订单 " + orderNo + " 审核通过");
    }
}
