package org.jkiosk.dao;

import org.jkiosk.db.DBUtil;
import org.jkiosk.model.Cart;
import org.jkiosk.model.CartItem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import org.jkiosk.model.OrderDetail;
import org.jkiosk.model.OrderSummary;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// orders, order_item 테이블에 주문을 저장하는 클래스
// - save(): 주문 저장 (orders 1줄 + order_item 여러 줄)
// - getWaitingNumber(): 대기번호 계산
public class OrderDao {

    // =====================================================================
    // 주문 저장
    // orders 1줄 + order_item 여러 줄을 "트랜잭션"으로 묶어서 저장함
    // → 전부 성공하면 확정(commit), 하나라도 실패하면 전부 취소(rollback)
    // 저장된 주문 번호(order_id)를 돌려줌
    // =====================================================================
    public int save(String orderType, String payMethod, Cart cart) throws SQLException {

        // ----- SQL 준비 -----
        // ? 자리는 비워두고, 실제 값은 아래에서 setString / setInt로 넣음 (PreparedStatement)
        // order_id, order_time은 안 적음 → DB가 자동으로 채워줌 (AUTO_INCREMENT, DEFAULT CURRENT_TIMESTAMP)
        String orderSql = "INSERT INTO orders (order_type, pay_method) VALUES (?, ?)";
        String itemSql = "INSERT INTO order_item "
                + "(order_id, menu_id, temp, size, shot, syrup, quantity, price) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        // try ( ) 안에서 연결하면 끝날 때 연결이 자동으로 닫힘
        try (Connection conn = DBUtil.getConnection()) {

            // ----- 트랜잭션 시작 -----
            // 원래는 SQL 한 줄마다 바로 확정(auto commit)되는데,
            // 이걸 끄면 commit()을 부를 때까지 확정을 미룸
            conn.setAutoCommit(false);

            try {
                // ----- 1. orders에 저장하고, 자동으로 만들어진 order_id 받아오기 -----
                int orderId;

                // RETURN_GENERATED_KEYS: INSERT하면서 DB가 자동으로 만든 번호를 돌려달라는 옵션
                try (PreparedStatement ps = conn.prepareStatement(orderSql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, orderType);  // 첫 번째 ? : "STORE"(매장) 또는 "TAKEOUT"(포장)
                    ps.setString(2, payMethod);  // 두 번째 ? : "CARD"(카드) 또는 "CASH"(현금)
                    ps.executeUpdate();          // INSERT 실행

                    // 방금 만들어진 order_id 꺼내기
                    // → 이 번호가 있어야 아래에서 order_item을 이 주문에 연결할 수 있음
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        keys.next();
                        orderId = keys.getInt(1);
                    }
                }

                // ----- 2. 장바구니 한 줄마다 order_item 저장 -----
                // 장바구니에 3줄이 있으면 INSERT가 3번 실행됨
                try (PreparedStatement ps = conn.prepareStatement(itemSql)) {
                    for (CartItem item : cart.getItems()) {
                        ps.setInt(1, orderId);                     // 위에서 받은 주문 번호 (외래키 → orders)
                        ps.setInt(2, item.getMenu().getMenuId());  // 메뉴 번호 (외래키 → menu)
                        ps.setString(3, item.getTemp());           // 온도 "HOT"/"ICE" (디저트는 null → DB에 NULL)
                        ps.setString(4, item.getSize());           // 사이즈 "R"/"L" (디저트는 null → DB에 NULL)
                        ps.setInt(5, item.getShot());              // 샷 추가 횟수 (없으면 0)
                        ps.setString(6, item.getSyrup());          // 시럽 (없으면 null → DB에 NULL)
                        ps.setInt(7, item.getQuantity());          // 수량
                        ps.setInt(8, item.getUnitPrice());         // 옵션 포함 1개 가격
                        // → 나중에 메뉴 가격이 바뀌어도 주문 당시 가격이 남도록 저장
                        ps.executeUpdate();                        // INSERT 실행
                    }
                }

                // ----- 3. 전부 성공하면 DB에 확정 -----
                conn.commit();
                return orderId;

            } catch (SQLException e) {
                // ----- 중간에 하나라도 실패하면 지금까지 저장한 것도 전부 취소 -----
                // 예) orders는 저장됐는데 order_item에서 오류 → orders까지 없던 일이 됨
                // → 메뉴가 빠진 "반쪽 주문"이 DB에 남지 않음
                conn.rollback();

                // 오류를 화면(PayingScreen) 쪽으로 넘겨서 "저장 실패" 안내를 띄우게 함
                throw e;
            }
        }
    }

    // =====================================================================
    // 대기번호 계산 (예: 오늘 27번째 주문 → "A-027")
    // 대기번호는 테이블에 저장하지 않고 order_time으로 계산함
    // → 계산할 수 있는 값을 저장하면 중복이 생기기 때문
    // =====================================================================
    public String getWaitingNumber(int orderId) throws SQLException {

        // DATE(order_time) = CURDATE() : 주문 시간 중 날짜만 비교해서 오늘 주문만
        // order_id <= ?                 : 방금 저장한 주문 번호 이하인 주문만
        // COUNT(*)                      : 그 개수 = 오늘 몇 번째 주문인지
        String sql = "SELECT COUNT(*) FROM orders "
                + "WHERE DATE(order_time) = CURDATE() AND order_id <= ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);  // ? 자리에 방금 저장한 주문 번호

            try (ResultSet rs = ps.executeQuery()) {  // SELECT 실행
                rs.next();
                int number = rs.getInt(1);  // COUNT(*) 결과

                // %03d : 숫자를 3자리로, 빈자리는 0으로 채움 (27 → 027)
                return String.format("A-%03d", number);
            }
        }
    }

    // =====================================================================
    // [관리자] 날짜별 주문 목록
    // - orders와 order_item을 JOIN해서 주문마다 수량, 금액을 합침 (GROUP BY + SUM)
    // - ROW_NUMBER(): 그날 주문을 순서대로 1, 2, 3... 번호 매기기 = 대기번호
    // - 최신 주문이 위로 오게 정렬
    // =====================================================================
    public List<OrderSummary> findByDate(LocalDate date) throws SQLException {
        String sql = "SELECT o.order_id, o.order_time, o.order_type, o.pay_method, "
                + "       ROW_NUMBER() OVER (ORDER BY o.order_id) AS waiting_number, "
                + "       SUM(i.quantity) AS item_count, "
                + "       SUM(i.price * i.quantity) AS total_price "
                + "FROM orders o "
                + "JOIN order_item i ON o.order_id = i.order_id "
                + "WHERE DATE(o.order_time) = ? "
                + "GROUP BY o.order_id, o.order_time, o.order_type, o.pay_method "
                + "ORDER BY o.order_id DESC";

        List<OrderSummary> list = new ArrayList<>();

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, date.toString());  // "2026-11-27" 형식

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new OrderSummary(
                            rs.getInt("order_id"),
                            rs.getInt("waiting_number"),
                            rs.getTimestamp("order_time").toLocalDateTime(),  // DB 시간 → Java 시간
                            rs.getString("order_type"),
                            rs.getString("pay_method"),
                            rs.getInt("item_count"),
                            rs.getInt("total_price")));
                }
            }
        }
        return list;
    }

    // =====================================================================
    // [관리자] 주문 상세 (주문 하나에 담긴 메뉴들)
    // - order_item에는 메뉴 번호만 있어서, menu와 JOIN해서 메뉴 이름을
    // - menu에는 카테고리 번호만 있어서, category와 JOIN해서 카테고리 이름을 가져옴
    // - 담은 순서(order_item_id)대로 정렬
    // =====================================================================
    public List<OrderDetail> findItems(int orderId) throws SQLException {
        String sql = "SELECT m.menu_id, m.name AS menu_name, c.name AS category_name, "
                + "       i.temp, i.size, i.shot, i.syrup, i.quantity, i.price "
                + "FROM order_item i "
                + "JOIN menu m ON i.menu_id = m.menu_id "
                + "JOIN category c ON m.category_id = c.category_id "
                + "WHERE i.order_id = ? "
                + "ORDER BY i.order_item_id";

        List<OrderDetail> list = new ArrayList<>();

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new OrderDetail(
                            rs.getInt("menu_id"),
                            rs.getString("menu_name"),
                            rs.getString("category_name"),
                            rs.getString("temp"),     // NULL이면 null
                            rs.getString("size"),
                            rs.getInt("shot"),
                            rs.getString("syrup"),
                            rs.getInt("quantity"),
                            rs.getInt("price")));
                }
            }
        }
        return list;
    }
}