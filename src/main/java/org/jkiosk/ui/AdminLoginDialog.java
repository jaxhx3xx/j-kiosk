package org.jkiosk.ui;

import com.formdev.flatlaf.FlatClientProperties;
import org.jkiosk.dao.AdminDao;
import org.jkiosk.model.Admin;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

// =====================================================================
// 관리자 로그인 창 (시작 화면 로고를 5번 누르면 열림)
//
// [DB 사용] AdminDao.login() → SELECT ... FROM admin WHERE login_id = ?
//           비밀번호는 SHA-256 + 솔트 해시끼리 비교 (PasswordUtil)
// [보안]   5번 연속 틀리면 30초 동안 로그인 잠금
//           아이디/비밀번호 중 뭐가 틀렸는지 알려주지 않음
// =====================================================================
public class AdminLoginDialog extends JDialog {

    private static final int MAX_FAIL = 5;       // 연속으로 틀릴 수 있는 횟수
    private static final int LOCK_SECONDS = 30;  // 잠금 시간 (초)

    // static: 창을 닫았다 다시 열어도 틀린 횟수와 잠금이 유지되도록
    private static int failCount = 0;
    private static long lockUntil = 0;  // 이 시각(밀리초)까지 로그인 막기

    private final JTextField idField;
    private final JPasswordField passwordField;
    private final JLabel messageLabel;

    private final AdminDao adminDao = new AdminDao();

    public AdminLoginDialog(JFrame owner) {
        super(owner, "관리자 로그인", true);  // true = 이 창을 닫기 전에는 뒤의 키오스크를 못 누름
        setLayout(null);
        getContentPane().setBackground(Theme.WHITE);

        // ----- 로고 -----
        RoundPanel logoBox = new RoundPanel(Theme.BLUE, 12);
        logoBox.setBounds(32, 32, 44, 44);

        JLabel logoJ = Theme.label("J", Theme.bold(22), Theme.WHITE);
        logoJ.setHorizontalAlignment(SwingConstants.CENTER);
        logoJ.setBounds(0, 0, 44, 44);
        logoBox.add(logoJ);
        add(logoBox);

        // ----- 제목 -----
        JLabel title = Theme.label("관리자 로그인", Theme.bold(24), Theme.TEXT);
        title.setBounds(32, 92, 336, 34);
        add(title);

        JLabel subTitle = Theme.label("관리자 계정으로 로그인해 주세요", Theme.regular(14), Theme.SUB_TEXT);
        subTitle.setBounds(32, 128, 336, 20);
        add(subTitle);

        // ----- 아이디 입력칸 -----
        idField = new JTextField();
        Theme.styleInput(idField, Theme.regular(16));
        idField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "아이디");  // 빈칸일 때 회색 안내 글씨
        idField.setBounds(32, 172, 336, 52);
        add(idField);

        // ----- 비밀번호 입력칸 (입력하면 ●●●로 보임) -----
        passwordField = new JPasswordField();
        Theme.styleInput(passwordField, Theme.regular(16));
        passwordField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "비밀번호");
        passwordField.setBounds(32, 234, 336, 52);
        add(passwordField);

        // ----- 오류 메시지 (빨간 글씨) -----
        messageLabel = Theme.label("", Theme.regular(13), Theme.RED);
        messageLabel.setBounds(32, 294, 336, 20);
        add(messageLabel);

        // ----- 로그인 버튼 -----
        JButton loginButton = Theme.primaryButton("로그인");
        loginButton.setBounds(32, 324, 336, 56);
        loginButton.addActionListener(e -> tryLogin());
        add(loginButton);

        getRootPane().setDefaultButton(loginButton);  // Enter 키를 눌러도 로그인

        // ----- 아래 안내 -----
        JLabel note = Theme.label("5번 틀리면 30초 동안 로그인이 잠겨요", Theme.regular(12), Theme.TAB_GRAY);
        note.setHorizontalAlignment(SwingConstants.CENTER);
        note.setBounds(32, 394, 336, 18);
        add(note);

        // ----- 창 크기 -----
        getContentPane().setPreferredSize(new Dimension(400, 444));
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);  // 키오스크 창 가운데에 띄움
    }

    // 로그인 버튼을 눌렀을 때
    private void tryLogin() {
        long now = System.currentTimeMillis();  // 지금 시각 (밀리초)

        // 1. 잠겨 있으면 막기
        if (now < lockUntil) {
            long secondsLeft = (lockUntil - now) / 1000 + 1;
            messageLabel.setText("로그인이 잠겼어요. " + secondsLeft + "초 뒤에 다시 시도해 주세요.");
            return;
        }

        String loginId = idField.getText().trim();                   // 앞뒤 공백 제거
        String password = new String(passwordField.getPassword());   // char[] → String

        // 2. 빈칸 확인
        if (loginId.isEmpty() || password.isEmpty()) {
            messageLabel.setText("아이디와 비밀번호를 입력해 주세요.");
            return;
        }

        // 3. DB에서 확인
        Admin admin;
        try {
            // [DB] SELECT ... FROM admin WHERE login_id = ? → 해시 비교
            //      맞으면 Admin 객체, 틀리면 null
            admin = adminDao.login(loginId, password);
        } catch (SQLException e) {
            e.printStackTrace();
            messageLabel.setText("DB 연결에 실패했어요.");
            return;
        }

        // 4. 실패
        if (admin == null) {
            failCount = failCount + 1;
            passwordField.setText("");  // 비밀번호 칸 비우기

            if (failCount >= MAX_FAIL) {
                // 5번 틀리면 30초 잠금
                lockUntil = now + LOCK_SECONDS * 1000L;
                failCount = 0;
                messageLabel.setText(MAX_FAIL + "번 틀려서 " + LOCK_SECONDS + "초 동안 로그인이 잠겨요.");
            } else {
                // 아이디가 틀렸는지 비밀번호가 틀렸는지는 알려주지 않음 (보안)
                messageLabel.setText("아이디 또는 비밀번호가 맞지 않아요. (" + failCount + "/" + MAX_FAIL + ")");
            }
            return;
        }

        // 5. 성공 → 로그인 창 닫고 관리자 창 열기
        failCount = 0;
        dispose();
        new AdminFrame(admin).setVisible(true);
    }
}