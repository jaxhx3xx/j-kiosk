package org.jkiosk.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

// =====================================================================
// 비밀번호 암호화 (SHA-256 + 솔트)
// DB에는 비밀번호를 그대로 저장하지 않고, 암호화한 값(해시)만 저장함
// → DB가 유출돼도 원래 비밀번호를 알 수 없음
//
// SHA-256: 글자를 넣으면 항상 64글자(16진수) 값이 나오는 "되돌릴 수 없는" 암호화
//   - 같은 입력 → 항상 같은 결과 (그래서 로그인할 때 비교 가능)
//   - 결과만 보고 원래 글자를 알아낼 수 없음
//
// 사용하는 곳: AdminDao.login(), AdminDao.changePassword()
// DB 칸: admin.password_hash CHAR(64), admin.salt CHAR(32)
// =====================================================================
public class PasswordUtil {

    // 솔트 + 비밀번호를 SHA-256으로 바꿔서 64글자 16진수 문자열로 돌려줌
    // 솔트: 계정마다 다른 랜덤 글자. 같은 비밀번호라도 해시 결과가 달라지게 함
    public static String hash(String password, String salt) {
        try {
            // SHA-256 암호화 도구 준비
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            // 솔트 + 비밀번호를 이어 붙임 → 글자를 byte 로 바꿈(UTF-8) → 암호화 → byte 32개
            byte[] bytes = digest.digest((salt + password).getBytes(StandardCharsets.UTF_8));

            // byte 32개 → 16진수 글자 64개로 바꾸기 (예: 10 → "0a")
            StringBuilder hex = new StringBuilder();
            // %02x : 16진수 2글자로, 한 글자면 앞에 0을 채움
            for (byte b : bytes) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();

        } catch (NoSuchAlgorithmException e) {
            // SHA-256은 Java에 기본으로 들어 있어서 실제로는 일어나지 않음
            throw new RuntimeException(e);
        }
    }

    // 새 솔트 만들기: 예측할 수 없는 랜덤 16바이트 → 16진수 32글자 (DB salt 칸이 CHAR(32))
    // 비밀번호를 바꿀 때마다 솔트도 새로 만들어서, 예전 해시와 전혀 다른 값이 되게 함
    public static String newSalt() {
        SecureRandom random = new SecureRandom();  // 보안용 랜덤 (일반 Random보다 예측하기 어려움)
        byte[] bytes = new byte[16];   // 빈 칸 16개
        random.nextBytes(bytes);       // 16칸을 랜덤 값으로 채움

        // byte 16개 → 16진수 글자 32개
        StringBuilder hex = new StringBuilder();
        for (byte b : bytes) {
            hex.append(String.format("%02x", b));
        }
        return hex.toString();
    }
}