package org.jkiosk.ui;

import org.jkiosk.model.Admin;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

// 관리자 창 (키오스크와 따로 뜨는 창, 1000 x 720)
// 위: 헤더 / 그 아래: 탭 (주문 내역, 메뉴 관리) / 나머지: 탭 내용
// 로그인에 성공한 관리자(Admin) 정보를 받아서 만들어짐 (AdminLoginDialog → new AdminFrame(admin))
// 키오스크 창은 그대로 둔 채로 관리자 창만 따로 열림
public class AdminFrame extends JFrame {

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel pages = new JPanel(cardLayout);  // 탭 내용을 카드처럼 바꿔 끼움

    private final OrderHistoryPanel orderPanel;
    private final MenuManagePanel menuPanel;

    private final JLabel[] tabLabels = new JLabel[2];  // 탭 글씨
    private final JPanel[] tabLines = new JPanel[2];   // 탭 아래 파란 선

    public AdminFrame(Admin admin) {
        setTitle("J의 키오스크 - 관리자");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);  // 이 창만 닫힘 (키오스크는 계속 켜져 있음)
        setResizable(false);

        JPanel root = new JPanel(null);
        root.setBackground(Theme.WHITE);
        root.setPreferredSize(new Dimension(1000, 720));

        // ----- 헤더 -----
        root.add(new AdminHeader(admin, this));

        // ----- 탭 (키오스크 카테고리 탭과 같은 모양) -----
        String[] tabNames = {"주문 내역", "메뉴 관리"};
        int x = 24;
        for (int i = 0; i < tabNames.length; i++) {
            JLabel tab = Theme.label(tabNames[i], Theme.bold(17), Theme.TAB_GRAY);
            int width = tab.getPreferredSize().width;
            tab.setBounds(x, 82, width, 26);
            tab.setCursor(new Cursor(Cursor.HAND_CURSOR));

            final int index = i;  // 클릭 코드 안에서 쓰려면 final이어야 함
            tab.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    showTab(index);
                }
            });
            root.add(tab);
            tabLabels[i] = tab;

            JPanel line = new JPanel();
            line.setBackground(Theme.BLUE);
            line.setBounds(x, 117, width, 3);
            root.add(line);
            tabLines[i] = line;

            x = x + width + 28;
        }

        // 탭 아래 회색 선 (파란 선이 위에 보이도록 나중에 add)
        JPanel divider = new JPanel();
        divider.setBackground(Theme.LINE);
        divider.setBounds(0, 119, 1000, 1);
        root.add(divider);

        // ----- 탭 내용 -----
        orderPanel = new OrderHistoryPanel();
        menuPanel = new MenuManagePanel(this);

        pages.setBounds(0, 120, 1000, 600);
        pages.add(orderPanel, "orders");
        pages.add(menuPanel, "menus");
        root.add(pages);

        setContentPane(root);
        pack();
        setLocationRelativeTo(null);  // 모니터 가운데

        showTab(0);  // 처음엔 주문 내역
    }

    // 탭 바꾸기 (바꿀 때마다 DB에서 새로 불러옴)
    private void showTab(int index) {
        for (int i = 0; i < tabLabels.length; i++) {
            boolean selected = (i == index);

            if (selected) {
                tabLabels[i].setForeground(Theme.TEXT);
            } else {
                tabLabels[i].setForeground(Theme.TAB_GRAY);
            }
            tabLines[i].setVisible(selected);
        }

        if (index == 0) {
            orderPanel.refresh();
            cardLayout.show(pages, "orders");
        } else {
            menuPanel.refresh();
            cardLayout.show(pages, "menus");
        }
    }
}