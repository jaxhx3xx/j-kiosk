package org.jkiosk;

import com.formdev.flatlaf.FlatLightLaf;
import org.jkiosk.ui.KioskFrame;

import javax.swing.SwingUtilities;

// =====================================================================
// 프로그램 시작점 (IntelliJ 에서 이 파일을 실행)
// 하는 일: 화면 크기 설정 → FlatLaf 디자인 적용 → 키오스크 창(KioskFrame) 띄우기
//
// [실행 전 준비]
// 1. MySQL 에서 sql/schema.sql → sql/data.sql 순서로 한 번 실행
// 2. src/main/resources/db.properties 에 본인 MySQL 비밀번호 입력
// =====================================================================
public class Main {

    // main: Java 프로그램은 항상 여기서부터 실행됨
    public static void main(String[] args) {
        // 윈도우 화면 배율(125%, 150%)을 무시하고 실제 크기로 띄우기 (창이 작아짐)
        // 너무 작으면 "1.0"을 "1.25"로 바꿔보기
        System.setProperty("sun.java2d.uiScale", "1.0");

        // FlatLaf 디자인 적용 (화면을 만들기 전에 해야 함)
        FlatLightLaf.setup();

        // Swing 화면은 SwingUtilities.invokeLater 안에서 만드는 게 규칙
        // (화면 그리는 일을 Swing 전용 스레드에서 하게 해서 화면이 꼬이지 않게 함)
        SwingUtilities.invokeLater(() -> {
            KioskFrame frame = new KioskFrame();  // 키오스크 창 만들기 (시작 화면부터)
            frame.setVisible(true);               // 창을 화면에 보이게
        });
    }
}