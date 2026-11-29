package org.jkiosk.ui;

import org.jkiosk.model.OrderDetail;

import javax.swing.*;

// [관리자] 주문 상세의 메뉴 한 줄. 크기 444 x 72
// 왼쪽: 메뉴 그림 / 가운데: 이름 + 카테고리·옵션 / 오른쪽: 금액 + 단가 × 수량
// 보여주는 값은 전부 OrderDetail (OrderDao.findItems 의 결과 한 줄)
// 단가는 주문 당시 가격(order_item.price)이라 지금 메뉴 가격과 다를 수 있음
public class OrderItemRow extends JPanel {

    // last: 마지막 줄이면 아래 선을 안 그림
    public OrderItemRow(OrderDetail item, boolean last) {
        setLayout(null);
        setOpaque(false);  // 뒤의 흰 둥근 상자가 보이도록 배경을 칠하지 않음

        if (!last) {
            setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.LINE));  // 아래쪽 선
        }

        // ----- 메뉴 그림 -----
        RoundPanel imageBox = new RoundPanel(Theme.LIGHT_BG, 10);
        imageBox.setBounds(16, 12, 48, 48);

        JLabel image = new JLabel(Theme.menuImage(item.getMenuId(), 38));
        image.setBounds(5, 5, 38, 38);
        imageBox.add(image);
        add(imageBox);

        // ----- 이름 + "커피 · ICE · 레귤러" -----
        JLabel nameLabel = Theme.label(item.getMenuName(), Theme.regular(15), Theme.TEXT);
        nameLabel.setBounds(78, 14, 220, 22);
        add(nameLabel);

        JLabel optionLabel = Theme.label(item.getCategoryName() + " · " + item.getOptionText(),
                Theme.regular(12), Theme.SUB_TEXT);
        optionLabel.setBounds(78, 38, 220, 18);
        add(optionLabel);

        // ----- 금액 + "2,500원 × 2" (오른쪽 정렬) -----
        JLabel totalLabel = Theme.label(Theme.won(item.getTotalPrice()), Theme.bold(15), Theme.TEXT);
        totalLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        totalLabel.setBounds(228, 14, 200, 22);
        add(totalLabel);

        JLabel unitLabel = Theme.label(Theme.won(item.getPrice()) + " × " + item.getQuantity(),
                Theme.regular(12), Theme.SUB_TEXT);
        unitLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        unitLabel.setBounds(228, 38, 200, 18);
        add(unitLabel);
    }
}