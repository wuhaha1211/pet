package day04;

public enum OrderStatus {
    PENDING_REVIEW, PENDING_PAYMENT, PENDING_CHECK_IN, BOARDING,
    COMPLETED, CANCELLED, REJECTED, REFUNDED;

    // 模拟主人取消，已付款的待入住订单走退款分支。
    public OrderStatus cancelByOwner() {
        return switch (this) {
            case PENDING_REVIEW, PENDING_PAYMENT -> CANCELLED;
            case PENDING_CHECK_IN -> REFUNDED;
            default -> throw new IllegalStateException("当前状态不允许取消");
        };
    }
}
