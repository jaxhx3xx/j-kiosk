package org.jkiosk.dao;

import org.jkiosk.db.DBUtil;
import org.jkiosk.model.Category;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// =====================================================================
// category 테이블을 읽는 클래스 (DAO = Data Access Object, DB 담당 코드)
// 사용하는 컬럼: category_id, name
// 사용하는 곳: MenuScreen → 위쪽 카테고리 탭(커피 / 음료 / 디저트) 만들기
// =====================================================================
public class CategoryDao {

    // =====================================================================
    // 카테고리 전체 목록
    // =====================================================================
    public List<Category> findAll() throws SQLException {

        // SELECT category_id, name : 번호와 이름 두 칸을 가져옴
        // FROM category            : category 테이블에서
        // ORDER BY category_id     : 번호 순서대로 (1 커피 → 2 음료 → 3 디저트 = 탭 순서)
        // ? 가 없는 SQL 이라 값을 넣을 필요 없음
        String sql = "SELECT category_id, name FROM category ORDER BY category_id";

        // 결과를 담을 빈 리스트
        List<Category> list = new ArrayList<>();

        // try ( ) 안에 연결 / SQL / 결과를 만들면 끝날 때 전부 자동으로 닫힘
        try (Connection conn = DBUtil.getConnection();           // 1. DB 연결
             PreparedStatement ps = conn.prepareStatement(sql);  // 2. SQL 준비
             ResultSet rs = ps.executeQuery()) {                 // 3. SELECT 실행 → 결과표(ResultSet)

            // rs.next(): 결과표의 다음 줄로 이동 (줄이 있으면 true, 끝나면 false)
            // → 카테고리 3줄이면 3번 반복
            while (rs.next()) {
                // 지금 줄의 칸 값을 꺼내서 Category 객체로 만들어 리스트에 추가
                list.add(new Category(
                        rs.getInt("category_id"),   // INT 칸 → int
                        rs.getString("name")));     // VARCHAR 칸 → String
            }
        }
        return list;
    }
}