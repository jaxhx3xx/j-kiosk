package org.jkiosk.model;

// =====================================================================
// 로그인한 관리자 정보 (비밀번호는 담지 않음)
// admin 테이블 한 줄 중에서 화면에 필요한 칸만 담음
//   admin_id → adminId / login_id → loginId / name → name
// password_hash, salt 는 로그인 확인(AdminDao)에서만 쓰고 여기엔 안 담음
// → 화면 쪽 코드에 비밀번호 관련 값이 돌아다니지 않게 하기 위해
// =====================================================================
public class Admin {
    private final int adminId;     // admin.admin_id   (비밀번호 변경 때 WHERE admin_id = ? 에 사용)
    private final String loginId;  // admin.login_id   (로그인 아이디)
    private final String name;     // admin.name       (관리자 화면 헤더에 표시)

    // final: 한 번 정하면 바꿀 수 없음 → 생성자에서만 값을 넣음

    public Admin(int adminId, String loginId, String name) {
        this.adminId = adminId;
        this.loginId = loginId;
        this.name = name;
    }

    // getter: 밖에서 값을 읽기만 할 수 있게 해주는 메서드
    public int getAdminId() { return adminId; }
    public String getLoginId() { return loginId; }
    public String getName() { return name; }
}