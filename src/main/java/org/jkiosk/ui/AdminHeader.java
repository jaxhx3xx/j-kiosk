package org.jkiosk.ui;

import org.jkiosk.model.Admin;

import javax.swing.*;

// 관리자 창 맨 위 헤더 (로고 + "관리자" 배지 + 관리자 이름 + 비밀번호 변경 + 로그아웃)
// 관리자 이름은 로그인 때 DB(admin.name)에서 가져온 값
// 로그아웃 = 관리자 창만 닫기 (키오스크 창은 그대로)
public class AdminHeader extends JPanel {

    public AdminHeader(Admin admin, JFrame frame) {
        setLayout(null);
        setBackground(Theme.WHITE);
        setBounds(0, 0, 1000, 64);
        setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.LINE));  // 아래쪽 선

        // ----- 로고: 파란 네모 안에 J -----
        RoundPanel logoBox = new RoundPanel(Theme.BLUE, 9);
        logoBox.setBounds(24, 15, 34, 34);

        JLabel logoJ = Theme.label("J", Theme.bold(19), Theme.WHITE);
        logoJ.setHorizontalAlignment(SwingConstants.CENTER);
        logoJ.setBounds(0, 0, 34, 34);
        logoBox.add(logoJ);
        add(logoBox);

        JLabel logoText = Theme.label("J의 카페", Theme.bold(20), Theme.TEXT);
        int logoWidth = logoText.getPreferredSize().width;
        logoText.setBounds(68, 15, logoWidth, 34);
        add(logoText);

        // ----- "관리자" 배지 -----
        JLabel badgeText = Theme.label("관리자", Theme.bold(13), Theme.BLUE);
        badgeText.setHorizontalAlignment(SwingConstants.CENTER);
        int badgeWidth = badgeText.getPreferredSize().width + 20;  // 양옆 여백 10씩

        RoundPanel badge = new RoundPanel(Theme.BADGE_BG, 8);
        badge.setBounds(68 + logoWidth + 10, 20, badgeWidth, 24);
        badgeText.setBounds(0, 0, badgeWidth, 24);
        badge.add(badgeText);
        add(badge);

        // ----- 오른쪽 끝: 로그아웃 -----
        JButton logoutButton = Theme.outlineButton("로그아웃");
        int logoutWidth = logoutButton.getPreferredSize().width;
        logoutButton.setBounds(1000 - 24 - logoutWidth, 14, logoutWidth, 36);
        logoutButton.addActionListener(e -> frame.dispose());  // 로그아웃 = 관리자 창 닫기
        add(logoutButton);

        // ----- 그 왼쪽: 비밀번호 변경 -----
        JButton passwordButton = Theme.outlineButton("비밀번호 변경");
        int passwordWidth = passwordButton.getPreferredSize().width;
        passwordButton.setBounds(logoutButton.getX() - 8 - passwordWidth, 14, passwordWidth, 36);
        passwordButton.addActionListener(e -> {
            PasswordChangeDialog dialog = new PasswordChangeDialog(frame, admin);
            dialog.setVisible(true);  // 팝업이 닫힐 때까지 여기서 기다림

            // 바꿨으면 보안을 위해 로그아웃 → 새 비밀번호로 다시 로그인
            if (dialog.isChanged()) {
                JOptionPane.showMessageDialog(frame, "비밀번호를 바꿨어요.\n새 비밀번호로 다시 로그인해 주세요.");
                frame.dispose();
            }
        });
        add(passwordButton);

        // ----- 그 왼쪽: "관리자 (admin) 님" -----
        JLabel nameLabel = Theme.label(admin.getName() + " (" + admin.getLoginId() + ") 님",
                Theme.regular(14), Theme.SUB_TEXT);
        nameLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        nameLabel.setBounds(passwordButton.getX() - 12 - 300, 14, 300, 36);
        add(nameLabel);
    }
}