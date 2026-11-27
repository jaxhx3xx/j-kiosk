package org.jkiosk.ui;

import com.formdev.flatlaf.FlatClientProperties;
import org.jkiosk.dao.OrderDao;
import org.jkiosk.model.OrderDetail;
import org.jkiosk.model.OrderSummary;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

// [관리자] 주문 내역 탭
// 위: 날짜 고르기 + 그날 요약 / 왼쪽: 주문 목록 / 오른쪽: 고른 주문의 상세
public class OrderHistoryPanel extends JPanel {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final OrderDao orderDao = new OrderDao();

    private LocalDate currentDate = LocalDate.now();        // 지금 보고 있는 날짜
    private List<OrderSummary> orders = new ArrayList<>();  // 지금 목록에 있는 주문들

    private final JLabel dateLabel;     // "2026-11-27 (금)"
    private final JLabel summaryLabel;  // "주문 3건 · 매출 25,800원"
    private final JLabel detailTitle;   // "주문 상세 · A-003"

    private final DefaultTableModel orderModel;   // 왼쪽 표의 데이터
    private final DefaultTableModel detailModel;  // 오른쪽 표의 데이터
    private final JTable orderTable;

    public OrderHistoryPanel() {
        setLayout(new BorderLayout());
        setBackground(Theme.WHITE);

        // ==================== 위쪽: 날짜 고르기 + 요약 ====================
        JPanel toolbar = new JPanel(null);
        toolbar.setBackground(Theme.WHITE);
        toolbar.setPreferredSize(new Dimension(1000, 64));

        JButton prevButton = smallButton("<");
        prevButton.setBounds(24, 14, 40, 36);
        prevButton.addActionListener(e -> changeDate(currentDate.minusDays(1)));  // 하루 전
        toolbar.add(prevButton);

        dateLabel = Theme.label("", Theme.bold(17), Theme.TEXT);
        dateLabel.setHorizontalAlignment(SwingConstants.CENTER);
        dateLabel.setBounds(68, 14, 170, 36);
        toolbar.add(dateLabel);

        JButton nextButton = smallButton(">");
        nextButton.setBounds(242, 14, 40, 36);
        nextButton.addActionListener(e -> changeDate(currentDate.plusDays(1)));   // 하루 뒤
        toolbar.add(nextButton);

        JButton todayButton = smallButton("오늘");
        todayButton.setBounds(294, 14, 64, 36);
        todayButton.addActionListener(e -> changeDate(LocalDate.now()));
        toolbar.add(todayButton);

        JButton refreshButton = smallButton("새로고침");
        refreshButton.setBounds(366, 14, 90, 36);
        refreshButton.addActionListener(e -> loadOrders());  // 키오스크에서 새 주문이 들어왔을 때
        toolbar.add(refreshButton);

        summaryLabel = Theme.label("", Theme.bold(16), Theme.BLUE);
        summaryLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        summaryLabel.setBounds(470, 14, 500, 36);
        toolbar.add(summaryLabel);

        add(toolbar, BorderLayout.NORTH);

        // ==================== 가운데: 왼쪽 목록 + 오른쪽 상세 ====================
        JPanel body = new JPanel(new GridLayout(1, 2, 16, 0));  // 1줄 2칸, 칸 사이 16px
        body.setBackground(Theme.WHITE);
        body.setBorder(BorderFactory.createEmptyBorder(0, 24, 24, 24));  // 바깥 여백

        // ----- 왼쪽: 주문 목록 -----
        orderModel = AdminTable.createModel(new String[]{"대기번호", "시간", "유형", "결제", "수량", "금액"});
        orderTable = AdminTable.create(orderModel);

        // 목록에서 줄을 고르면 오른쪽에 상세 보여주기
        orderTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {  // 선택이 끝난 순간에만 실행 (두 번 실행 방지)
                showSelectedOrder();
            }
        });

        JLabel orderTitle = Theme.label("주문 목록", Theme.bold(16), Theme.TEXT);
        body.add(makeSection(orderTitle, orderTable));

        // ----- 오른쪽: 주문 상세 -----
        detailModel = AdminTable.createModel(new String[]{"메뉴", "카테고리", "옵션", "수량", "금액"});
        JTable detailTable = AdminTable.create(detailModel);
        detailTable.getColumnModel().getColumn(2).setPreferredWidth(200);  // 옵션 칸은 넓게

        detailTitle = Theme.label("", Theme.bold(16), Theme.TEXT);
        body.add(makeSection(detailTitle, detailTable));

        add(body, BorderLayout.CENTER);

        // 처음엔 오늘 주문 보여주기
        changeDate(currentDate);
    }

    // 제목 + 표(스크롤) 묶음 만들기
    private JPanel makeSection(JLabel title, JTable table) {
        JPanel section = new JPanel(new BorderLayout(0, 10));  // 제목과 표 사이 10px
        section.setBackground(Theme.WHITE);
        section.add(title, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.LINE));
        section.add(scroll, BorderLayout.CENTER);

        return section;
    }

    // 날짜 바꾸기 → 그 날짜의 주문 다시 불러오기
    private void changeDate(LocalDate date) {
        currentDate = date;

        // "2026-11-27 (금)"
        String dayName = date.getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.KOREAN);
        dateLabel.setText(date + " (" + dayName + ")");

        loadOrders();
    }

    // DB에서 그 날짜의 주문 목록을 읽어서 왼쪽 표에 채우기
    private void loadOrders() {
        try {
            orders = orderDao.findByDate(currentDate);
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "주문 내역을 불러오지 못했어요.\n" + e.getMessage());
            orders = new ArrayList<>();
        }

        orderModel.setRowCount(0);  // 표 비우기
        int totalSales = 0;

        for (OrderSummary order : orders) {
            orderModel.addRow(new Object[]{
                    String.format("A-%03d", order.getWaitingNumber()),
                    order.getOrderTime().format(TIME_FORMAT),
                    typeName(order.getOrderType()),
                    payName(order.getPayMethod()),
                    order.getItemCount() + "개",
                    Theme.won(order.getTotalPrice())
            });
            totalSales = totalSales + order.getTotalPrice();
        }

        summaryLabel.setText("주문 " + orders.size() + "건 · 매출 " + Theme.won(totalSales));

        // 오른쪽 상세는 비우기
        detailModel.setRowCount(0);
        detailTitle.setText("주문 상세 (왼쪽에서 주문을 골라 주세요)");
    }

    // 왼쪽에서 고른 주문의 상세를 DB에서 읽어서 오른쪽 표에 채우기
    private void showSelectedOrder() {
        int row = orderTable.getSelectedRow();
        if (row < 0) {
            return;  // 고른 줄이 없음
        }

        OrderSummary order = orders.get(row);

        List<OrderDetail> items;
        try {
            items = orderDao.findItems(order.getOrderId());
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "주문 상세를 불러오지 못했어요.\n" + e.getMessage());
            return;
        }

        detailModel.setRowCount(0);
        for (OrderDetail item : items) {
            detailModel.addRow(new Object[]{
                    item.getMenuName(),
                    item.getCategoryName(),
                    item.getOptionText(),
                    item.getQuantity() + "개",
                    Theme.won(item.getTotalPrice())
            });
        }

        detailTitle.setText("주문 상세 · " + String.format("A-%03d", order.getWaitingNumber())
                + " (주문번호 " + order.getOrderId() + ")");
    }

    // DB 값 → 한글
    private String typeName(String orderType) {
        if ("STORE".equals(orderType)) {
            return "매장";
        } else {
            return "포장";
        }
    }

    private String payName(String payMethod) {
        if ("CARD".equals(payMethod)) {
            return "카드";
        } else {
            return "현금";
        }
    }

    // 위쪽 작은 버튼 모양
    private JButton smallButton(String text) {
        JButton button = new JButton(text);
        button.setFont(Theme.regular(14));
        button.putClientProperty(FlatClientProperties.STYLE, "arc: 12; focusWidth: 0; innerFocusWidth: 0");
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }
}