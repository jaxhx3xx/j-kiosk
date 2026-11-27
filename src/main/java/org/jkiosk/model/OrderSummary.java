package org.jkiosk.model;

import java.time.LocalDateTime;

// [관리자] 주문 목록의 한 줄
// orders와 order_item을 JOIN하고 GROUP BY로 주문마다 합친 결과를 담음
public class OrderSummary {
    private final int orderId;
    private final int waitingNumber;      // 그날 몇 번째 주문인지 (대기번호)
    private final LocalDateTime orderTime;
    private final String orderType;       // "STORE" / "TAKEOUT"
    private final String payMethod;       // "CARD" / "CASH"
    private final int itemCount;          // 총 수량
    private final int totalPrice;         // 총 금액

    public OrderSummary(int orderId, int waitingNumber, LocalDateTime orderTime,
                        String orderType, String payMethod, int itemCount, int totalPrice) {
        this.orderId = orderId;
        this.waitingNumber = waitingNumber;
        this.orderTime = orderTime;
        this.orderType = orderType;
        this.payMethod = payMethod;
        this.itemCount = itemCount;
        this.totalPrice = totalPrice;
    }

    public int getOrderId() { return orderId; }
    public int getWaitingNumber() { return waitingNumber; }
    public LocalDateTime getOrderTime() { return orderTime; }
    public String getOrderType() { return orderType; }
    public String getPayMethod() { return payMethod; }
    public int getItemCount() { return itemCount; }
    public int getTotalPrice() { return totalPrice; }
}