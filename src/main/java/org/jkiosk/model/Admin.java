package org.jkiosk.model;

// 로그인한 관리자 정보 (비밀번호는 담지 않음)
public class Admin {
    private final int adminId;
    private final String loginId;
    private final String name;

    public Admin(int adminId, String loginId, String name) {
        this.adminId = adminId;
        this.loginId = loginId;
        this.name = name;
    }

    public int getAdminId() { return adminId; }
    public String getLoginId() { return loginId; }
    public String getName() { return name; }
}