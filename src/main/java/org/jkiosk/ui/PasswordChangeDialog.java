package org.jkiosk.ui;

import com.formdev.flatlaf.FlatClientProperties;
import org.jkiosk.dao.AdminDao;
import org.jkiosk.model.Admin;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

// =====================================================================
// [관리자] 비밀번호 변경 팝업
// 지금 비밀번호 확인 → 새 비밀번호 규칙 검사 → DB에 저장
//
// [DB 사용] AdminDao.changePassword()
//   SELECT password_hash, salt FROM admin WHERE admin_id = ?   (지금 비밀번호 확인)
//   UPDATE admin SET password_hash = ?, salt = ? WHERE admin_id = ? (새 솔트 + 새 해시)
// 바꾸면 AdminHeader 가 로그아웃시킴 → 새 비밀번호로 다시 로그인
// =====================================================================
public class PasswordChangeDialog extends JDialog {

    private final Admin admin;
    private final JPasswordField currentField;  // 지금 비밀번호
    private final JPasswordField newField;      // 새 비밀번호
    private final JPasswordField confirmField;  // 새 비밀번호 확인
    private final JLabel helpLabel;             // 규칙 안내 (틀리면 빨간 글씨)

    private final AdminDao adminDao = new AdminDao();
    private boolean changed = false;  // 바꾸는 데 성공했는지

    public PasswordChangeDialog(JFrame owner, Admin admin) {
        super(owner, "비밀번호 변경", true);  // true = 이 창을 닫기 전에는 뒤의 창을 못 누름
        this.admin = admin;

        setLayout(null);
        getContentPane().setBackground(Theme.WHITE);

        // ----- 제목 -----
        JLabel title = Theme.label("비밀번호 변경", Theme.bold(22), Theme.TEXT);
        title.setBounds(32, 28, 336, 32);
        add(title);

        JLabel subTitle = Theme.label("보안을 위해 지금 비밀번호를 먼저 확인해요", Theme.regular(14), Theme.SUB_TEXT);
        subTitle.setBounds(32, 62, 336, 20);
        add(subTitle);

        // ----- 입력칸 3개 -----
        currentField = addPasswordField("지금 비밀번호", "지금 비밀번호", 100);
        newField = addPasswordField("새 비밀번호", "영문 + 숫자 8~20자", 192);
        confirmField = addPasswordField("새 비밀번호 확인", "새 비밀번호를 한 번 더", 284);

        // ----- 안내 (틀리면 빨간 글씨로 바뀜) -----
        helpLabel = Theme.label("영문과 숫자를 섞어 8~20자로 정해 주세요", Theme.regular(12), Theme.SUB_TEXT);
        helpLabel.setBounds(32, 372, 336, 18);
        add(helpLabel);

        // ----- 버튼 -----
        JButton cancelButton = Theme.secondaryButton("취소");
        cancelButton.setBounds(32, 408, 164, 56);
        cancelButton.addActionListener(e -> dispose());
        add(cancelButton);

        JButton okButton = Theme.primaryButton("변경하기");
        okButton.setBounds(204, 408, 164, 56);
        okButton.addActionListener(e -> tryChange());
        add(okButton);

        getRootPane().setDefaultButton(okButton);  // Enter 키로도 변경

        // ----- 창 크기 -----
        getContentPane().setPreferredSize(new Dimension(400, 496));
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    // "제목 + 비밀번호 입력칸" 한 묶음 만들기 (y 위치에)
    private JPasswordField addPasswordField(String titleText, String placeholder, int y) {
        JLabel fieldTitle = Theme.label(titleText, Theme.regular(14), Theme.BUTTON_TEXT);
        fieldTitle.setBounds(32, y, 336, 20);
        add(fieldTitle);

        JPasswordField field = new JPasswordField();
        Theme.styleInput(field, Theme.regular(16));
        field.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholder);
        field.setBounds(32, y + 26, 336, 52);
        add(field);

        return field;
    }

    // "변경하기"를 눌렀을 때
    private void tryChange() {
        String current = new String(currentField.getPassword());
        String newPassword = new String(newField.getPassword());
        String confirm = new String(confirmField.getPassword());

        // 1. 빈칸 확인
        if (current.isEmpty() || newPassword.isEmpty() || confirm.isEmpty()) {
            showError("빈칸을 모두 입력해 주세요.");
            return;
        }

        // 2. 길이 확인 (8~20자)
        if (newPassword.length() < 8 || newPassword.length() > 20) {
            showError("새 비밀번호는 8~20자로 정해 주세요.");
            return;
        }

        // 3. 영문과 숫자가 둘 다 들어 있는지 확인
        //    .*[A-Za-z].* = 어딘가에 영문이 한 글자 이상, .*[0-9].* = 어딘가에 숫자가 한 글자 이상
        if (!newPassword.matches(".*[A-Za-z].*") || !newPassword.matches(".*[0-9].*")) {
            showError("새 비밀번호에 영문과 숫자를 모두 넣어 주세요.");
            return;
        }

        // 4. 지금 비밀번호와 같으면 안 됨
        if (newPassword.equals(current)) {
            showError("지금 비밀번호와 다른 비밀번호로 정해 주세요.");
            return;
        }

        // 5. 새 비밀번호 확인 칸과 같은지
        if (!newPassword.equals(confirm)) {
            showError("새 비밀번호 확인이 맞지 않아요.");
            confirmField.setText("");
            return;
        }

        // 6. DB에서 지금 비밀번호 확인 후 변경
        boolean success;
        try {
            // [DB] 로그인한 관리자 번호(admin_id)로 지금 비밀번호 확인 → 맞으면 UPDATE
            success = adminDao.changePassword(admin.getAdminId(), current, newPassword);
        } catch (SQLException e) {
            e.printStackTrace();
            showError("DB 연결에 실패했어요.");
            return;
        }

        if (!success) {
            showError("지금 비밀번호가 맞지 않아요.");
            currentField.setText("");
            return;
        }

        changed = true;
        dispose();
    }

    // 안내 글씨를 빨간 오류 메시지로 바꾸기
    private void showError(String message) {
        helpLabel.setText(message);
        helpLabel.setForeground(Theme.RED);
    }

    // 비밀번호를 바꿨는지 (취소했으면 false)
    public boolean isChanged() {
        return changed;
    }
}