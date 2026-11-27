package org.jkiosk.dao;

import org.jkiosk.db.DBUtil;
import org.jkiosk.model.Menu;
import org.jkiosk.model.AdminMenu;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;


// menu 테이블을 읽는 코드를 모아둔 클래스
public class MenuDao {

    // 카테고리별 메뉴 목록 (카테고리 탭 누를 때 사용)
    public List<Menu> findByCategory(int categoryId) throws SQLException {
        String sql = "SELECT menu_id, category_id, name, price, sold_out "
                + "FROM menu WHERE category_id = ? ORDER BY menu_id";
        List<Menu> list = new ArrayList<>();

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, categoryId);
            try (ResultSet rs = ps.executeQuery()) { // SELECT SQL 문을 실행하고, 조회 결과를 ResultSet 객체로 반환
                while (rs.next()) {
                    list.add(new Menu(
                            rs.getInt("menu_id"),
                            rs.getInt("category_id"),
                            rs.getString("name"),
                            rs.getInt("price"),
                            rs.getBoolean("sold_out")));
                }
            }
        }
        return list;
    }

    // =====================================================================
    // [관리자] 전체 메뉴 + 카테고리 이름
    // menu에는 카테고리 번호(category_id)만 있어서, category와 JOIN해서 이름을 가져옴
    // =====================================================================
    public List<AdminMenu> findAllForAdmin() throws SQLException {
        String sql = "SELECT m.menu_id, c.name AS category_name, m.name, m.price, m.sold_out "
                + "FROM menu m "
                + "JOIN category c ON m.category_id = c.category_id "
                + "ORDER BY m.menu_id";

        List<AdminMenu> list = new ArrayList<>();

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(new AdminMenu(
                        rs.getInt("menu_id"),
                        rs.getString("category_name"),
                        rs.getString("name"),
                        rs.getInt("price"),
                        rs.getBoolean("sold_out")));
            }
        }
        return list;
    }

    // =====================================================================
    // [관리자] 품절 여부 바꾸기 (true = 품절, false = 판매 중)
    // =====================================================================
    public void updateSoldOut(int menuId, boolean soldOut) throws SQLException {
        String sql = "UPDATE menu SET sold_out = ? WHERE menu_id = ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, soldOut);
            ps.setInt(2, menuId);
            ps.executeUpdate();  // UPDATE 실행
        }
    }

    // =====================================================================
    // [관리자] 가격 바꾸기
    // 이미 끝난 주문은 order_item.price에 주문 당시 가격이 따로 있어서 바뀌지 않음
    // =====================================================================
    public void updatePrice(int menuId, int price) throws SQLException {
        String sql = "UPDATE menu SET price = ? WHERE menu_id = ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, price);
            ps.setInt(2, menuId);
            ps.executeUpdate();
        }
    }
}