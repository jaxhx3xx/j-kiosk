package org.jkiosk.ui;

import org.jkiosk.model.OrderSummary;

import javax.swing.*;
import java.awt.*;
import java.time.format.DateTimeFormatter;

// [관리자] 주문 목록의 카드 하나. 크기 440 x 68
// 왼쪽: 대기번호 + 시간 / 가운데: 매장·포장, 카드·현금 칩 / 오른쪽: 금액 + 수량
// 보여주는 값은 전부 OrderSummary (OrderDao.findByDate 의 결과 한 줄)
public class OrderCard extends RoundPanel {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final JLabel numberLabel;

    public OrderCard(OrderSummary order) {
        super(Theme.WHITE, 12);
        setCursor(new Cursor(Cursor.HAND_CURSOR));

        // ----- 대기번호 + 시간 -----
        numberLabel = Theme.label(String.format("A-%03d", order.getWaitingNumber()), Theme.bold(18), Theme.TEXT);
        numberLabel.setBounds(18, 12, 100, 24);
        add(numberLabel);

        JLabel timeLabel = Theme.label(order.getOrderTime().format(TIME_FORMAT), Theme.regular(13), Theme.SUB_TEXT);
        timeLabel.setBounds(18, 38, 100, 18);
        add(timeLabel);

        // ----- 칩 2개 (매장/포장, 카드/현금) -----
        String typeText;
        if ("STORE".equals(order.getOrderType())) {
            typeText = "매장";
        } else {
            typeText = "포장";
        }

        String payText;
        if ("CARD".equals(order.getPayMethod())) {
            payText = "카드";
        } else {
            payText = "현금";
        }

        RoundPanel typeChip = makeChip(typeText, 124);
        makeChip(payText, 124 + typeChip.getWidth() + 6);

        // ----- 금액 + 수량 (오른쪽 정렬) -----
        JLabel priceLabel = Theme.label(Theme.won(order.getTotalPrice()), Theme.bold(16), Theme.TEXT);
        priceLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        priceLabel.setBounds(240, 12, 182, 24);
        add(priceLabel);

        JLabel countLabel = Theme.label(order.getItemCount() + "개", Theme.regular(13), Theme.SUB_TEXT);
        countLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        countLabel.setBounds(240, 38, 182, 18);
        add(countLabel);

        setSelected(false);
    }

    // 회색 작은 칩 만들기 (x 위치에)
    private RoundPanel makeChip(String text, int x) {
        JLabel label = Theme.label(text, Theme.regular(12), Theme.BUTTON_TEXT);
        label.setHorizontalAlignment(SwingConstants.CENTER);
        int width = label.getPreferredSize().width + 16;  // 양옆 여백 8씩

        RoundPanel chip = new RoundPanel(Theme.LIGHT_BG, 6);
        chip.setBounds(x, 22, width, 24);
        label.setBounds(0, 0, width, 24);
        chip.add(label);
        add(chip);

        return chip;
    }

    // 선택 표시 (선택되면 연한 파랑 + 파란 테두리 + 파란 번호)
    public void setSelected(boolean selected) {
        if (selected) {
            setBackground(Theme.BADGE_BG);
            setBorderColor(Theme.BLUE);
            setBorderWidth(2);
            numberLabel.setForeground(Theme.BLUE);
        } else {
            setBackground(Theme.WHITE);
            setBorderColor(Theme.LINE);
            setBorderWidth(1);
            numberLabel.setForeground(Theme.TEXT);
        }
    }
}