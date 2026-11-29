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


// =====================================================================
// menu 테이블을 읽고 고치는 코드를 모아둔 클래스
// 사용하는 컬럼: menu_id, category_id, name, price, sold_out (전부)
//
// - findByCategory() : [손님]   카테고리별 메뉴 목록         (SELECT + WHERE)
// - findAllForAdmin(): [관리자] 전체 메뉴 + 카테고리 이름     (SELECT + JOIN)
// - updateSoldOut()  : [관리자] 품절 켜기 / 끄기              (UPDATE)
// - updatePrice()    : [관리자] 가격 바꾸기                   (UPDATE)
// =====================================================================
public class MenuDao {

    // =====================================================================
    // [손님] 카테고리별 메뉴 목록 (카테고리 탭 누를 때 사용)
    // 예) categoryId = 1 → 커피 메뉴 4개
    // =====================================================================
    public List<Menu> findByCategory(int categoryId) throws SQLException {

        // SELECT ...           : 메뉴 번호, 카테고리 번호, 이름, 가격, 품절 여부를 가져옴
        // FROM menu            : menu 테이블에서
        // WHERE category_id = ?: 누른 탭의 카테고리 메뉴만 (? 는 아래 setInt 로 채움)
        // ORDER BY menu_id     : 메뉴 번호 순서대로 (data.sql 에 넣은 순서 = 화면 순서)
        String sql = "SELECT menu_id, category_id, name, price, sold_out "
                + "FROM menu WHERE category_id = ? ORDER BY menu_id";
        List<Menu> list = new ArrayList<>();

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            // 첫 번째 ? 자리에 카테고리 번호 넣기
            // PreparedStatement 를 쓰면 값이 SQL 문장에 직접 붙지 않아서
            // 이상한 글자를 넣어 SQL 을 조작하는 공격(SQL 인젝션)을 막을 수 있음
            ps.setInt(1, categoryId);

            try (ResultSet rs = ps.executeQuery()) { // SELECT SQL 문을 실행하고, 조회 결과를 ResultSet 객체로 반환
                // 결과 한 줄 = 메뉴 하나
                while (rs.next()) {
                    list.add(new Menu(
                            rs.getInt("menu_id"),
                            rs.getInt("category_id"),
                            rs.getString("name"),
                            rs.getInt("price"),
                            rs.getBoolean("sold_out")));  // BOOLEAN 칸(MySQL 에서는 0/1) → true/false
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

        // SELECT m.menu_id, c.name AS category_name, ...
        //   m. = menu 테이블의 칸, c. = category 테이블의 칸
        //   menu 와 category 둘 다 name 칸이 있어서 헷갈리지 않게
        //   카테고리 이름은 AS 로 category_name 이라는 새 이름을 붙임
        // FROM menu m                                  : menu 테이블을 m 이라고 줄여 부름
        // JOIN category c ON m.category_id = c.category_id
        //   : 메뉴의 카테고리 번호와 같은 번호의 카테고리 줄을 옆에 붙임
        //     예) 아메리카노(category_id 1) + 카테고리 1(커피) → "커피 | 아메리카노"
        // ORDER BY m.menu_id                           : 메뉴 번호 순서대로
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
                        rs.getString("category_name"),  // AS 로 붙인 이름으로 꺼냄
                        rs.getString("name"),           // 메뉴 이름 (m.name)
                        rs.getInt("price"),
                        rs.getBoolean("sold_out")));
            }
        }
        return list;
    }

    // =====================================================================
    // [관리자] 품절 여부 바꾸기 (true = 품절, false = 판매 중)
    // 바꾸면 손님 화면에서 그 메뉴 카드가 바로 회색(품절)으로 보임
    // =====================================================================
    public void updateSoldOut(int menuId, boolean soldOut) throws SQLException {

        // UPDATE menu         : menu 테이블을 고침
        // SET sold_out = ?    : 품절 칸을 새 값으로 (첫 번째 ?)
        // WHERE menu_id = ?   : 이 메뉴 한 줄만 (두 번째 ?)
        //   ⚠️ WHERE 가 없으면 모든 메뉴가 바뀌어 버림
        String sql = "UPDATE menu SET sold_out = ? WHERE menu_id = ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, soldOut);  // 첫 번째 ? : 품절 여부
            ps.setInt(2, menuId);       // 두 번째 ? : 메뉴 번호
            ps.executeUpdate();  // UPDATE 실행 (INSERT / UPDATE / DELETE 는 executeUpdate)
        }
    }

    // =====================================================================
    // [관리자] 가격 바꾸기
    // 이미 끝난 주문은 order_item.price에 주문 당시 가격이 따로 있어서 바뀌지 않음
    // =====================================================================
    public void updatePrice(int menuId, int price) throws SQLException {

        // UPDATE menu SET price = ? : 가격 칸을 새 가격으로
        // WHERE menu_id = ?         : 이 메뉴 한 줄만
        String sql = "UPDATE menu SET price = ? WHERE menu_id = ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, price);   // 첫 번째 ? : 새 가격
            ps.setInt(2, menuId);  // 두 번째 ? : 메뉴 번호
            ps.executeUpdate();    // UPDATE 실행
        }
    }
}