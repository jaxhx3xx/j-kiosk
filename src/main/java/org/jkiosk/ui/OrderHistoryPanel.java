package org.jkiosk.ui;

import org.jkiosk.dao.OrderDao;
import org.jkiosk.model.OrderDetail;
import org.jkiosk.model.OrderSummary;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

// [관리자] 주문 내역 탭 (1000 x 600)
// 위: 날짜 고르기 + 그날 요약 / 왼쪽: 주문 카드 목록 / 오른쪽: 고른 주문의 상세
//
// [DB 사용]
// - 왼쪽 목록  : OrderDao.findByDate(날짜)
//               → orders JOIN order_item + GROUP BY + SUM + ROW_NUMBER (대기번호, 수량, 금액)
// - 오른쪽 상세: OrderDao.findItems(주문번호)
//               → order_item JOIN menu JOIN category (메뉴 이름, 카테고리 이름, 옵션)
public class OrderHistoryPanel extends JPanel {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final int CARD_HEIGHT = 68;  // 주문 카드 높이
    private static final int CARD_GAP = 8;      // 카드 사이 간격
    private static final int ITEM_HEIGHT = 72;  // 상세 메뉴 한 줄 높이

    private final OrderDao orderDao = new OrderDao();  // 주문 조회 담당 (SQL 은 이 안에)

    private LocalDate currentDate = LocalDate.now();        // 지금 보고 있는 날짜
    private List<OrderSummary> orders = new ArrayList<>();  // 지금 목록에 있는 주문들
    private final List<OrderCard> cards = new ArrayList<>();

    // ----- 위쪽 -----
    private final JLabel dateLabel;
    private final RoundPanel summaryBox;
    private final JLabel summaryLabel;

    // ----- 왼쪽 -----
    private final JLabel countLabel;
    private final JPanel listPanel;

    // ----- 오른쪽 -----
    private final JLabel emptyLabel;
    private final JLabel numberLabel;
    private final JLabel detailTitle;
    private final JLabel metaLabel;
    private final RoundPanel itemsBox;
    private final JPanel itemsList;
    private final JScrollPane itemsScroll;
    private final RoundPanel totalBox;
    private final JLabel totalCountLabel;
    private final JLabel totalPriceLabel;

    public OrderHistoryPanel() {
        setLayout(null);
        setBackground(Theme.WHITE);

        // ==================== 위쪽: 날짜 고르기 ====================
        RoundPanel dateBox = new RoundPanel(Theme.WHITE, 10);
        dateBox.setBorderColor(Theme.LINE);
        dateBox.setBounds(24, 16, 200, 40);

        JLabel prevButton = iconButton("chevron_left", "<", () -> changeDate(currentDate.minusDays(1)));
        prevButton.setBounds(0, 0, 40, 40);
        dateBox.add(prevButton);

        dateLabel = Theme.label("", Theme.bold(15), Theme.TEXT);
        dateLabel.setHorizontalAlignment(SwingConstants.CENTER);
        dateLabel.setBounds(40, 0, 120, 40);
        dateBox.add(dateLabel);

        JLabel nextButton = iconButton("chevron_right", ">", () -> changeDate(currentDate.plusDays(1)));
        nextButton.setBounds(160, 0, 40, 40);
        dateBox.add(nextButton);

        add(dateBox);

        JButton todayButton = Theme.outlineButton("오늘");
        todayButton.setBounds(232, 16, 60, 40);
        todayButton.addActionListener(e -> changeDate(LocalDate.now()));
        add(todayButton);

        JButton refreshButton = Theme.outlineButton("새로고침");
        refreshButton.setIcon(Theme.icon("refresh", 16));
        refreshButton.setIconTextGap(6);
        refreshButton.setBounds(300, 16, 108, 40);
        refreshButton.addActionListener(e -> refresh());  // 키오스크에서 새 주문이 들어왔을 때
        add(refreshButton);

        // ----- 오른쪽 위 요약 ("주문 4건 · 매출 35,800원") -----
        summaryBox = new RoundPanel(Theme.LIGHT_BG, 10);
        summaryLabel = Theme.label("", Theme.regular(14), Theme.SUB_TEXT);
        summaryBox.add(summaryLabel);
        add(summaryBox);

        // ==================== 왼쪽: 주문 목록 ====================
        JLabel listTitle = Theme.label("주문 목록", Theme.bold(16), Theme.TEXT);
        int listTitleWidth = listTitle.getPreferredSize().width;
        listTitle.setBounds(24, 76, listTitleWidth, 24);
        add(listTitle);

        countLabel = Theme.label("", Theme.regular(14), Theme.SUB_TEXT);
        countLabel.setBounds(24 + listTitleWidth + 6, 76, 80, 24);
        add(countLabel);

        listPanel = new JPanel(null);
        listPanel.setBackground(Theme.WHITE);

        JScrollPane listScroll = new JScrollPane(listPanel);
        listScroll.setBounds(24, 108, 452, 468);
        listScroll.setBorder(BorderFactory.createEmptyBorder());
        listScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        listScroll.getVerticalScrollBar().setUnitIncrement(16);  // 마우스 휠 스크롤 속도
        add(listScroll);

        // ==================== 오른쪽: 주문 상세 ====================
        RoundPanel detailPanel = new RoundPanel(Theme.LIGHT_BG, 16);
        detailPanel.setBounds(492, 76, 484, 500);
        add(detailPanel);

        // 주문을 안 골랐을 때 보이는 안내
        emptyLabel = Theme.label("", Theme.regular(15), Theme.SUB_TEXT);
        emptyLabel.setHorizontalAlignment(SwingConstants.CENTER);
        emptyLabel.setBounds(0, 0, 484, 500);
        detailPanel.add(emptyLabel);

        // "A-003  주문 상세"
        numberLabel = Theme.label("", Theme.bold(24), Theme.BLUE);
        detailPanel.add(numberLabel);

        detailTitle = Theme.label("주문 상세", Theme.bold(18), Theme.TEXT);
        detailPanel.add(detailTitle);

        // "14:05:12 · 매장 식사 · 카드 결제 · 주문번호 12"
        metaLabel = Theme.label("", Theme.regular(13), Theme.SUB_TEXT);
        metaLabel.setBounds(20, 58, 444, 20);
        detailPanel.add(metaLabel);

        // 메뉴 목록 (흰 둥근 상자, 많으면 스크롤)
        itemsBox = new RoundPanel(Theme.WHITE, 12);
        detailPanel.add(itemsBox);

        itemsList = new JPanel(null);
        itemsList.setOpaque(false);

        itemsScroll = new JScrollPane(itemsList);
        itemsScroll.setBorder(BorderFactory.createEmptyBorder());
        itemsScroll.setOpaque(false);
        itemsScroll.getViewport().setOpaque(false);  // 흰 둥근 상자가 보이도록 투명하게
        itemsScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        itemsBox.add(itemsScroll);

        // 합계 (흰 둥근 상자)
        totalBox = new RoundPanel(Theme.WHITE, 12);
        totalBox.setBounds(20, 416, 444, 64);

        JLabel totalText = Theme.label("합계", Theme.bold(16), Theme.TEXT);
        int totalTextWidth = totalText.getPreferredSize().width;
        totalText.setBounds(20, 0, totalTextWidth, 64);
        totalBox.add(totalText);

        totalCountLabel = Theme.label("", Theme.regular(14), Theme.SUB_TEXT);
        totalCountLabel.setBounds(20 + totalTextWidth + 6, 0, 80, 64);
        totalBox.add(totalCountLabel);

        totalPriceLabel = Theme.label("", Theme.bold(24), Theme.BLUE);
        totalPriceLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        totalPriceLabel.setBounds(164, 0, 260, 64);
        totalBox.add(totalPriceLabel);

        detailPanel.add(totalBox);
    }

    // 탭을 누르거나 새로고침할 때 (AdminFrame에서도 호출)
    public void refresh() {
        loadOrders();
    }

    // 날짜 바꾸기
    private void changeDate(LocalDate date) {
        currentDate = date;
        loadOrders();
    }

    // DB에서 그 날짜의 주문을 읽어서 화면 채우기
    private void loadOrders() {
        // 1. 날짜 글씨 "2026-11-27 (금)"
        String dayName = currentDate.getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.KOREAN);
        dateLabel.setText(currentDate + " (" + dayName + ")");

        // 2. DB에서 주문 목록 읽기
        try {
            // [DB] orders JOIN order_item + GROUP BY + SUM + ROW_NUMBER
            //      → 주문마다 대기번호, 총 수량, 총 금액
            orders = orderDao.findByDate(currentDate);
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "주문 내역을 불러오지 못했어요.\n" + e.getMessage());
            orders = new ArrayList<>();
        }

        // 3. 왼쪽 카드 목록 다시 만들기
        listPanel.removeAll();
        cards.clear();
        int totalSales = 0;

        for (int i = 0; i < orders.size(); i++) {
            OrderSummary order = orders.get(i);

            OrderCard card = new OrderCard(order);
            card.setBounds(0, i * (CARD_HEIGHT + CARD_GAP), 440, CARD_HEIGHT);

            final int index = i;  // 클릭 코드 안에서 쓰려면 final이어야 함
            card.addMouseListener(onClick(() -> selectOrder(index)));

            listPanel.add(card);
            cards.add(card);
            totalSales = totalSales + order.getTotalPrice();  // 그날 매출 = 주문 총액들의 합
        }

        // 목록 전체 높이를 알려줘야 스크롤이 생김
        listPanel.setPreferredSize(new Dimension(440, orders.size() * (CARD_HEIGHT + CARD_GAP)));
        listPanel.revalidate();
        listPanel.repaint();

        // 4. 개수, 요약
        countLabel.setText(orders.size() + "건");

        summaryLabel.setText("<html>주문 <b><font color='#191F28'>" + orders.size() + "건</font></b>"
                + " &nbsp;·&nbsp; 매출 <b><font color='#3182F6'>" + Theme.won(totalSales) + "</font></b></html>");
        int summaryWidth = summaryLabel.getPreferredSize().width + 32;  // 양옆 여백 16씩
        summaryBox.setBounds(976 - summaryWidth, 16, summaryWidth, 40);   // 오른쪽 끝에 맞춤
        summaryLabel.setBounds(16, 0, summaryWidth - 32, 40);

        // 5. 오른쪽 상세: 주문이 있으면 가장 최근 주문, 없으면 안내
        if (orders.isEmpty()) {
            showEmpty("이 날짜에는 주문이 없어요");
        } else {
            selectOrder(0);
        }

        repaint();
    }

    // index번째 주문을 고르기 → 카드 선택 표시 + 오른쪽에 상세
    private void selectOrder(int index) {
        for (int i = 0; i < cards.size(); i++) {
            cards.get(i).setSelected(i == index);
        }

        OrderSummary order = orders.get(index);

        List<OrderDetail> items;
        try {
            // [DB] order_item JOIN menu JOIN category WHERE order_id = ?
            //      → 이 주문에 담긴 메뉴들 (이름, 카테고리, 옵션, 주문 당시 가격)
            items = orderDao.findItems(order.getOrderId());
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "주문 상세를 불러오지 못했어요.\n" + e.getMessage());
            return;
        }

        showDetail(order, items);
    }

    // 오른쪽에 안내 글씨만 보여주기
    private void showEmpty(String message) {
        emptyLabel.setText(message);
        emptyLabel.setVisible(true);

        numberLabel.setVisible(false);
        detailTitle.setVisible(false);
        metaLabel.setVisible(false);
        itemsBox.setVisible(false);
        totalBox.setVisible(false);
    }

    // 오른쪽에 주문 상세 보여주기
    private void showDetail(OrderSummary order, List<OrderDetail> items) {
        emptyLabel.setVisible(false);

        numberLabel.setVisible(true);
        detailTitle.setVisible(true);
        metaLabel.setVisible(true);
        itemsBox.setVisible(true);
        totalBox.setVisible(true);

        // ----- "A-003  주문 상세" -----
        numberLabel.setText(String.format("A-%03d", order.getWaitingNumber()));
        int numberWidth = numberLabel.getPreferredSize().width;
        numberLabel.setBounds(20, 18, numberWidth, 34);
        detailTitle.setBounds(20 + numberWidth + 8, 22, 200, 30);

        // ----- "14:05:12 · 매장 식사 · 카드 결제 · 주문번호 12" -----
        String typeText;
        if ("STORE".equals(order.getOrderType())) {
            typeText = "매장 식사";
        } else {
            typeText = "포장";
        }

        String payText;
        if ("CARD".equals(order.getPayMethod())) {
            payText = "카드 결제";
        } else {
            payText = "현금 결제";
        }

        metaLabel.setText(order.getOrderTime().format(TIME_FORMAT) + "  ·  " + typeText
                + "  ·  " + payText + "  ·  주문번호 " + order.getOrderId());

        // ----- 메뉴 목록 -----
        itemsList.removeAll();
        for (int i = 0; i < items.size(); i++) {
            boolean last = (i == items.size() - 1);
            OrderItemRow row = new OrderItemRow(items.get(i), last);
            row.setBounds(0, i * ITEM_HEIGHT, 444, ITEM_HEIGHT);
            itemsList.add(row);
        }

        int listHeight = items.size() * ITEM_HEIGHT;
        itemsList.setPreferredSize(new Dimension(444, listHeight));

        // 흰 상자 높이는 메뉴 개수만큼, 최대 304px (넘으면 스크롤)
        int boxHeight = Math.min(listHeight, 304);
        itemsBox.setBounds(20, 94, 444, boxHeight);
        itemsScroll.setBounds(0, 0, 444, boxHeight);

        itemsList.revalidate();
        itemsList.repaint();

        // ----- 합계 -----
        totalCountLabel.setText(order.getItemCount() + "개");
        totalPriceLabel.setText(Theme.won(order.getTotalPrice()));

        repaint();
    }

    // 아이콘 버튼 (아이콘 파일이 없으면 글씨로 대신)
    private JLabel iconButton(String iconName, String fallbackText, Runnable action) {
        JLabel button = new JLabel(Theme.icon(iconName, 18));
        if (button.getIcon() == null) {
            button.setText(fallbackText);
            button.setFont(Theme.bold(15));
            button.setForeground(Theme.BUTTON_TEXT);
        }
        button.setHorizontalAlignment(SwingConstants.CENTER);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.addMouseListener(onClick(action));
        return button;
    }

    // 클릭했을 때 action을 실행하는 MouseAdapter 만들기
    private MouseAdapter onClick(Runnable action) {
        return new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                action.run();
            }
        };
    }
}