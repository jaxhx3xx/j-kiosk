package org.jkiosk.dao;

import org.jkiosk.db.DBUtil;
import org.jkiosk.model.Admin;
import org.jkiosk.util.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

// =====================================================================
// admin 테이블을 읽고 고치는 클래스
// 사용하는 컬럼: admin_id, login_id, password_hash, salt, name (전부)
//
// - login()         : 관리자 로그인 확인       (SELECT)
// - changePassword(): 비밀번호 변경            (SELECT 로 확인 → UPDATE)
//
// 비밀번호는 DB에 그대로 있지 않고 SHA-256(솔트 + 비밀번호) 해시로만 있음
// → 비교할 때도 입력값을 같은 방법으로 해시로 바꾼 뒤 "해시끼리" 비교
// =====================================================================
public class AdminDao {

    // 로그인 확인
    // 1. 아이디로 관리자를 찾고
    // 2. 입력한 비밀번호를 DB에 저장된 솔트로 똑같이 암호화해서
    // 3. 저장된 해시와 같으면 로그인 성공 → Admin 객체, 아니면 null
    // (5번 틀리면 30초 잠금은 AdminLoginDialog 에서 처리)
    public Admin login(String loginId, String password) throws SQLException {

        // SELECT admin_id, login_id, password_hash, salt, name : 관리자 정보 다섯 칸 전부
        // FROM admin WHERE login_id = ?                        : 입력한 아이디와 같은 줄만
        // login_id 는 UNIQUE 라서 결과는 0줄(없는 아이디) 또는 1줄
        // ※ WHERE 에 비밀번호를 넣지 않는 이유:
        //    솔트를 먼저 꺼내야 입력한 비밀번호를 암호화할 수 있기 때문
        String sql = "SELECT admin_id, login_id, password_hash, salt, name "
                + "FROM admin WHERE login_id = ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            // ? 자리에 입력한 아이디
            // PreparedStatement 라서 아이디 칸에 ' OR '1'='1 같은 글자를 넣어도
            // SQL 이 조작되지 않음 (SQL 인젝션 방지)
            ps.setString(1, loginId);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;  // 그런 아이디가 없음
                }

                String savedHash = rs.getString("password_hash");     // DB에 저장된 해시
                String salt = rs.getString("salt");                   // 이 계정의 솔트
                String inputHash = PasswordUtil.hash(password, salt); // 입력한 비밀번호를 같은 솔트로 암호화

                // 두 해시가 다르면 = 비밀번호가 다름
                if (!inputHash.equals(savedHash)) {
                    return null;  // 비밀번호가 틀림
                }

                // 로그인 성공 → 화면에서 쓸 정보만 담아서 돌려줌 (해시, 솔트는 안 담음)
                return new Admin(
                        rs.getInt("admin_id"),      // 비밀번호 변경 때 WHERE admin_id = ? 에 사용
                        rs.getString("login_id"),
                        rs.getString("name"));      // 관리자 화면 헤더에 표시
            }
        }
    }

    // =====================================================================
    // 비밀번호 변경
    // 1. 지금 비밀번호가 맞는지 먼저 확인 (자리를 비운 사이 다른 사람이 바꾸지 못하게)
    // 2. 새 솔트를 만들고, 새 비밀번호를 그 솔트로 암호화해서 UPDATE
    // 지금 비밀번호가 틀리면 false, 바꾸면 true
    // =====================================================================
    public boolean changePassword(int adminId, String currentPassword, String newPassword) throws SQLException {

        // [확인용] SELECT password_hash, salt FROM admin WHERE admin_id = ?
        //   : 로그인한 관리자의 지금 해시와 솔트를 가져옴
        String selectSql = "SELECT password_hash, salt FROM admin WHERE admin_id = ?";

        // [변경용] UPDATE admin SET password_hash = ?, salt = ? WHERE admin_id = ?
        //   : 해시와 솔트 두 칸을 한 번에 새 값으로 바꿈
        //   : WHERE admin_id = ? → 로그인한 관리자 한 명만 (WHERE 없으면 전부 바뀜 ⚠️)
        String updateSql = "UPDATE admin SET password_hash = ?, salt = ? WHERE admin_id = ?";

        // 연결 하나로 SELECT 와 UPDATE 를 차례대로 실행
        try (Connection conn = DBUtil.getConnection()) {

            // ----- 1. 지금 비밀번호 확인 -----
            try (PreparedStatement ps = conn.prepareStatement(selectSql)) {
                ps.setInt(1, adminId);  // ? 자리에 로그인한 관리자 번호

                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        return false;  // 그런 관리자가 없음
                    }

                    String savedHash = rs.getString("password_hash");
                    // 입력한 "지금 비밀번호"를 DB의 솔트로 암호화
                    String inputHash = PasswordUtil.hash(currentPassword, rs.getString("salt"));

                    if (!inputHash.equals(savedHash)) {
                        return false;  // 지금 비밀번호가 틀림
                    }
                }
            }

            // ----- 2. 새 솔트 + 새 해시로 바꾸기 -----
            // 솔트도 새로 만들어서, 같은 비밀번호로 바꿔도 해시가 완전히 다른 값이 됨
            String newSalt = PasswordUtil.newSalt();
            String newHash = PasswordUtil.hash(newPassword, newSalt);

            try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
                ps.setString(1, newHash);  // 첫 번째 ? : 새 해시 (64글자)
                ps.setString(2, newSalt);  // 두 번째 ? : 새 솔트 (32글자)
                ps.setInt(3, adminId);  // 로그인한 관리자 한 명만
                ps.executeUpdate();     // UPDATE 실행
            }

            return true;
        }
    }
}