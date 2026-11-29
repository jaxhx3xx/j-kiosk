package org.jkiosk.model;

import java.time.LocalDateTime;

// =====================================================================
// [관리자] 주문 목록의 한 줄
// orders와 order_item을 JOIN하고 GROUP BY로 주문마다 합친 결과를 담음
// OrderDao.findByDate() 가 만들고, OrderCard 가 화면에 그림
//
// waitingNumber, itemCount, totalPrice 는 DB 칸이 아니라 SQL 로 "계산한 값"
// (테이블에 저장하지 않는 값이라 3NF 를 지킴)
// =====================================================================
public class OrderSummary {
    private final int orderId;            // orders.order_id (상세 보기 누를 때 findItems(orderId) 에 사용)
    private final int waitingNumber;      // 그날 몇 번째 주문인지 (대기번호) ← ROW_NUMBER() 결과
    private final LocalDateTime orderTime;// orders.order_time (DB DATETIME → Java LocalDateTime)
    private final String orderType;       // "STORE" / "TAKEOUT"  ← orders.order_type
    private final String payMethod;       // "CARD" / "CASH"      ← orders.pay_method
    private final int itemCount;          // 총 수량  ← SUM(i.quantity)
    private final int totalPrice;         // 총 금액  ← SUM(i.price * i.quantity)

    // final: 한 번 정하면 바꿀 수 없음 → 생성자에서만 값을 넣음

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

    // getter: 밖에서 값을 읽기만 할 수 있게 해주는 메서드
    public int getOrderId() { return orderId; }
    public int getWaitingNumber() { return waitingNumber; }
    public LocalDateTime getOrderTime() { return orderTime; }
    public String getOrderType() { return orderType; }
    public String getPayMethod() { return payMethod; }
    public int getItemCount() { return itemCount; }
    public int getTotalPrice() { return totalPrice; }
}