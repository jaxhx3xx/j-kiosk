package org.jkiosk.ui;

import com.formdev.flatlaf.FlatClientProperties;
import org.jkiosk.model.AdminMenu;

import javax.swing.*;

// [관리자] 메뉴 관리 카드 하나. 크기 226 x 140
// 위: 그림 + 카테고리/이름/가격 + 상태 / 아래: 품절 버튼, 가격 변경 버튼
// 버튼을 누르면 직접 DB 를 건드리지 않고 MenuManagePanel 에 부탁함
// (toggleSoldOut / changePrice → 거기서 MenuDao 로 UPDATE)
public class MenuManageCard extends RoundPanel {

    public MenuManageCard(AdminMenu menu, MenuManagePanel panel) {
        super(Theme.WHITE, 16);
        setBorderColor(Theme.LINE);

        boolean soldOut = menu.isSoldOut();
        if (soldOut) {
            setBackground(Theme.LIGHT_BG);  // 품절이면 카드 배경을 연한 회색으로
        }

        // ----- 오른쪽 위 상태 표시 ("판매 중" / "품절") -----
        RoundPanel statusBox;
        JLabel statusLabel;
        if (soldOut) {
            statusBox = new RoundPanel(Theme.RED_BG, 6);
            statusLabel = Theme.label("품절", Theme.bold(12), Theme.RED);
        } else {
            statusBox = new RoundPanel(Theme.BADGE_BG, 6);
            statusLabel = Theme.label("판매 중", Theme.bold(12), Theme.BLUE);
        }
        statusBox.setBounds(158, 16, 52, 22);
        statusLabel.setHorizontalAlignment(SwingConstants.CENTER);
        statusLabel.setBounds(0, 0, 52, 22);
        statusBox.add(statusLabel);
        add(statusBox);

        // ----- 메뉴 그림 -----
        RoundPanel imageBox = new RoundPanel(Theme.LIGHT_BG, 12);
        imageBox.setBounds(16, 16, 52, 52);

        JLabel image = new JLabel(Theme.menuImage(menu.getMenuId(), 42));
        image.setBounds(5, 5, 42, 42);
        if (soldOut) {
            image.setEnabled(false);  // 꺼진 라벨은 그림이 흐리게 그려짐
        }
        imageBox.add(image);
        add(imageBox);

        // ----- 카테고리, 이름, 가격 -----
        JLabel categoryLabel = Theme.label(menu.getCategoryName(), Theme.regular(12), Theme.SUB_TEXT);
        categoryLabel.setBounds(80, 16, 76, 18);
        add(categoryLabel);

        JLabel nameLabel = Theme.label(menu.getName(), Theme.bold(15), Theme.TEXT);
        if (soldOut) {
            nameLabel.setForeground(Theme.SUB_TEXT);
        }
        nameLabel.setBounds(80, 34, 134, 22);
        add(nameLabel);

        JLabel priceLabel = Theme.label(Theme.won(menu.getPrice()), Theme.regular(14), Theme.BUTTON_TEXT);
        priceLabel.setBounds(80, 56, 134, 20);
        add(priceLabel);

        // ----- 아래 버튼 2개 -----
        JButton soldOutButton;
        if (soldOut) {
            // 품절이면 "판매 재개" (연한 파랑 버튼)
            soldOutButton = Theme.outlineButton("판매 재개");
            soldOutButton.setBackground(Theme.BADGE_BG);
            soldOutButton.setForeground(Theme.BLUE);
            soldOutButton.putClientProperty(FlatClientProperties.STYLE,
                    "arc: 20; borderWidth: 0; focusWidth: 0; innerFocusWidth: 0");
        } else {
            soldOutButton = Theme.outlineButton("품절로 변경");
        }
        soldOutButton.setFont(Theme.regular(13));
        soldOutButton.setBounds(16, 88, 93, 36);
        soldOutButton.addActionListener(e -> panel.toggleSoldOut(menu));
        add(soldOutButton);

        JButton priceButton = Theme.outlineButton("가격 변경");
        priceButton.setFont(Theme.regular(13));
        priceButton.setBounds(117, 88, 93, 36);
        priceButton.addActionListener(e -> panel.changePrice(menu));
        add(priceButton);
    }
}