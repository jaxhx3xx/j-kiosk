package org.jkiosk.ui;

import org.jkiosk.dao.OrderDao;

import javax.swing.*;
import java.sql.SQLException;

// =====================================================================
// 13 결제 진행 중 화면. 2초 뒤 DB에 주문을 저장하고 완료 화면으로
//
// [DB 사용] ★ 손님 쪽에서 DB 에 "쓰는" 곳은 여기 한 군데
// - OrderDao.save()            : orders 1줄 + order_item 여러 줄 INSERT (트랜잭션)
// - OrderDao.getWaitingNumber(): 오늘 몇 번째 주문인지 COUNT → "A-003"
// =====================================================================
public class PayingScreen extends JPanel {

    private final KioskFrame frame;
    private final Header header;
    private final LoadingCircle loading;
    private final JLabel subText;

    private final OrderDao orderDao = new OrderDao();  // 주문 저장 담당
    private String payMethod;  // "CARD" / "CASH" (결제 수단 화면에서 고른 값)

    public PayingScreen(KioskFrame frame) {
        this.frame = frame;

        setLayout(null);
        setBackground(Theme.WHITE);

        // ----- 헤더 (결제 중에는 "처음으로" 못 누르게) -----
        header = new Header(frame);
        header.setHomeEnabled(false);
        add(header);

        // ----- 로딩 원 -----
        loading = new LoadingCircle();
        loading.setBounds(200, 300, 140, 140);
        add(loading);

        // ----- 글씨 (가운데 정렬) -----
        JLabel title = Theme.label("결제 중이에요", Theme.bold(30), Theme.TEXT);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        title.setBounds(0, 470, 540, 44);
        add(title);

        subText = Theme.label("", Theme.regular(16), Theme.SUB_TEXT);
        subText.setHorizontalAlignment(SwingConstants.CENTER);
        subText.setBounds(0, 520, 540, 24);
        add(subText);
    }

    // 결제 시작 (결제 수단 화면에서 "결제하기"를 누르면 호출)
    public void start(String payMethod) {
        this.payMethod = payMethod;
        header.setOrderType(frame.getOrderType());

        if ("CARD".equals(payMethod)) {
            subText.setText("카드를 빼지 말고 잠시만 기다려 주세요");
        } else {
            subText.setText("주문을 접수하고 있어요");
        }

        loading.start();

        // 실제 카드 리더기가 없으니 2초(2000ms) 기다린 뒤 주문 저장
        Timer timer = new Timer(2000, e -> saveOrder());
        timer.setRepeats(false);  // 한 번만 실행
        timer.start();
    }

    // DB에 주문 저장 → 성공하면 완료 화면, 실패하면 결제 수단 화면으로
    private void saveOrder() {
        loading.stop();

        try {
            // [DB] 1. 주문 저장 (orders + order_item, 트랜잭션) → 새 주문 번호 받기
            int orderId = orderDao.save(frame.getOrderType(), payMethod, frame.getCart());
            // [DB] 2. 그 주문 번호로 오늘 몇 번째인지 세기 → "A-003"
            String waitingNumber = orderDao.getWaitingNumber(orderId);
            // 3. 완료 화면에 대기번호 보여주기
            frame.showDone(waitingNumber, payMethod);

        } catch (SQLException e) {
            // 저장 실패 → OrderDao 에서 rollback 됐으니 DB 에는 아무것도 안 남음
            // 장바구니는 그대로 있어서 결제 수단 화면에서 다시 시도 가능
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "주문 저장에 실패했어요.\n" + e.getMessage());
            frame.showPayment();
        }
    }
}