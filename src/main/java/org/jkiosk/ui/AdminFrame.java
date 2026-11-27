package org.jkiosk.ui;

import org.jkiosk.model.Admin;

import javax.swing.*;
import java.awt.*;

// 관리자 창 (키오스크와 따로 뜨는 창)
// 다음 단계에서 가운데에 "주문 내역", "메뉴 관리" 탭을 넣을 예정
public class AdminFrame extends JFrame {

    public AdminFrame(Admin admin) {
        setTitle("J의 키오스크 - 관리자");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);  // 이 창만 닫힘 (키오스크는 계속 켜져 있음)
        setLayout(new BorderLayout());

        // ----- 위쪽 바: 제목 + 관리자 이름 + 로그아웃 -----
        JPanel topBar = new JPanel(null);
        topBar.setBackground(Theme.WHITE);
        topBar.setPreferredSize(new Dimension(1000, 64));
        topBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.LINE));  // 아래쪽 선

        JLabel title = Theme.label("관리자 페이지", Theme.bold(20), Theme.TEXT);
        title.setBounds(24, 0, 300, 64);
        topBar.add(title);

        // "관리자 (admin) 님"
        JLabel nameLabel = Theme.label(admin.getName() + " (" + admin.getLoginId() + ") 님",
                Theme.regular(15), Theme.SUB_TEXT);
        nameLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        nameLabel.setBounds(560, 0, 290, 64);
        topBar.add(nameLabel);

        JButton logoutButton = Theme.secondaryButton("로그아웃");
        logoutButton.setFont(Theme.bold(15));
        logoutButton.setBounds(866, 12, 110, 40);
        logoutButton.addActionListener(e -> dispose());  // 로그아웃 = 관리자 창 닫기
        topBar.add(logoutButton);

        add(topBar, BorderLayout.NORTH);

        // ----- 가운데 (다음 단계에서 탭으로 바꿀 자리) -----
        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(Theme.LIGHT_BG);

        JLabel temp = Theme.label("주문 내역, 메뉴 관리 (만드는 중)", Theme.bold(20), Theme.SUB_TEXT);
        temp.setHorizontalAlignment(SwingConstants.CENTER);
        center.add(temp, BorderLayout.CENTER);

        add(center, BorderLayout.CENTER);

        setSize(1000, 700);
        setLocationRelativeTo(null);  // 모니터 가운데
    }
}