package org.jkiosk.ui;

import org.jkiosk.dao.MenuDao;
import org.jkiosk.model.AdminMenu;

import javax.swing.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// [관리자] 메뉴 관리 탭 (1000 x 600)
// 메뉴 카드 4 x 3, 카드마다 품절 켜기/끄기, 가격 바꾸기 (DB에 UPDATE)
// 바꾼 내용은 키오스크에서 메뉴 탭을 다시 누르면 반영됨
//
// [DB 사용]
// - 목록   : MenuDao.findAllForAdmin() → menu JOIN category (카테고리 이름까지)
// - 품절   : MenuDao.updateSoldOut()   → UPDATE menu SET sold_out = ? WHERE menu_id = ?
// - 가격   : MenuDao.updatePrice()     → UPDATE menu SET price = ? WHERE menu_id = ?
public class MenuManagePanel extends JPanel {

    private final JFrame owner;  // 가격 변경 팝업을 띄울 창
    private final MenuDao menuDao = new MenuDao();

    private final JLabel countLabel;
    private final RoundPanel soldOutChip;
    private final JLabel soldOutLabel;
    private final JPanel grid;  // 메뉴 카드들이 들어가는 곳

    public MenuManagePanel(JFrame owner) {
        this.owner = owner;

        setLayout(null);
        setBackground(Theme.WHITE);

        // ----- "전체 메뉴 12개 [품절 1개]" -----
        JLabel title = Theme.label("전체 메뉴", Theme.bold(18), Theme.TEXT);
        int titleWidth = title.getPreferredSize().width;
        title.setBounds(24, 16, titleWidth, 40);
        add(title);

        countLabel = Theme.label("", Theme.regular(15), Theme.SUB_TEXT);
        countLabel.setBounds(24 + titleWidth + 8, 16, 50, 40);
        add(countLabel);

        soldOutChip = new RoundPanel(Theme.RED_BG, 6);
        soldOutLabel = Theme.label("", Theme.bold(12), Theme.RED);
        soldOutLabel.setHorizontalAlignment(SwingConstants.CENTER);
        soldOutChip.add(soldOutLabel);
        add(soldOutChip);

        // ----- 새로고침 -----
        JButton refreshButton = Theme.outlineButton("새로고침");
        refreshButton.setIcon(Theme.icon("refresh", 16));
        refreshButton.setIconTextGap(6);
        refreshButton.setBounds(868, 16, 108, 40);
        refreshButton.addActionListener(e -> refresh());
        add(refreshButton);

        // ----- 카드 영역 -----
        grid = new JPanel(null);
        grid.setOpaque(false);
        grid.setBounds(24, 76, 952, 500);
        add(grid);
    }

    // DB에서 메뉴를 읽어서 카드 다시 만들기 (탭을 누를 때, 바꾼 뒤에 호출)
    public void refresh() {
        List<AdminMenu> menus;
        try {
            // [DB] SELECT ... FROM menu m JOIN category c ON m.category_id = c.category_id
            menus = menuDao.findAllForAdmin();
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "메뉴를 불러오지 못했어요.\n" + e.getMessage());
            menus = new ArrayList<>();
        }

        grid.removeAll();
        int soldOutCount = 0;

        for (int i = 0; i < menus.size(); i++) {
            AdminMenu menu = menus.get(i);
            int col = i % 4;  // 한 줄에 4개
            int row = i / 4;

            MenuManageCard card = new MenuManageCard(menu, this);
            card.setBounds(col * 242, row * 156, 226, 140);  // 카드 226 + 간격 16, 카드 140 + 간격 16
            grid.add(card);

            if (menu.isSoldOut()) {
                soldOutCount = soldOutCount + 1;
            }
        }

        grid.revalidate();
        grid.repaint();

        // "12개", "품절 1개"
        countLabel.setText(menus.size() + "개");
        int countWidth = countLabel.getPreferredSize().width;

        soldOutLabel.setText("품절 " + soldOutCount + "개");
        int chipWidth = soldOutLabel.getPreferredSize().width + 16;
        soldOutChip.setBounds(countLabel.getX() + countWidth + 8, 25, chipWidth, 22);
        soldOutLabel.setBounds(0, 0, chipWidth, 22);
        soldOutChip.setVisible(soldOutCount > 0);  // 품절이 없으면 숨김

        repaint();
    }

    // 카드의 "품절로 변경" / "판매 재개"
    public void toggleSoldOut(AdminMenu menu) {
        try {
            // [DB] UPDATE menu SET sold_out = ? WHERE menu_id = ?
            menuDao.updateSoldOut(menu.getMenuId(), !menu.isSoldOut());  // 지금과 반대로
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "품절 상태를 바꾸지 못했어요.\n" + e.getMessage());
            return;
        }
        refresh();  // 바뀐 상태로 카드 다시 그리기 (DB 에서 다시 읽음)
    }

    // 카드의 "가격 변경"
    public void changePrice(AdminMenu menu) {
        PriceDialog dialog = new PriceDialog(owner, menu);
        dialog.setVisible(true);  // 팝업이 닫힐 때까지 여기서 기다림

        Integer newPrice = dialog.getNewPrice();
        if (newPrice == null) {
            return;  // 취소를 눌렀음
        }

        try {
            // [DB] UPDATE menu SET price = ? WHERE menu_id = ?
            menuDao.updatePrice(menu.getMenuId(), newPrice);
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "가격을 바꾸지 못했어요.\n" + e.getMessage());
            return;
        }
        refresh();
    }
}