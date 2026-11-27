package org.jkiosk.dao;

import org.jkiosk.db.DBUtil;
import org.jkiosk.model.Admin;
import org.jkiosk.util.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

// admin 테이블을 읽는 코드
public class AdminDao {

    // 로그인 확인
    // 1. 아이디로 관리자를 찾고
    // 2. 입력한 비밀번호를 DB에 저장된 솔트로 똑같이 암호화해서
    // 3. 저장된 해시와 같으면 로그인 성공 → Admin 객체, 아니면 null
    public Admin login(String loginId, String password) throws SQLException {
        String sql = "SELECT admin_id, login_id, password_hash, salt, name "
                + "FROM admin WHERE login_id = ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, loginId);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;  // 그런 아이디가 없음
                }

                String savedHash = rs.getString("password_hash");
                String salt = rs.getString("salt");
                String inputHash = PasswordUtil.hash(password, salt);

                if (!inputHash.equals(savedHash)) {
                    return null;  // 비밀번호가 틀림
                }

                return new Admin(
                        rs.getInt("admin_id"),
                        rs.getString("login_id"),
                        rs.getString("name"));
            }
        }
    }
}