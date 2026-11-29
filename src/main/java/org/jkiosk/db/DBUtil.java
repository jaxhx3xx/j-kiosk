package org.jkiosk.db;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

// =====================================================================
// DB 연결을 만들어주는 클래스
// 모든 DAO(CategoryDao, MenuDao, OrderDao, AdminDao)가
// DBUtil.getConnection() 을 불러서 MySQL 에 연결함
//
// DB 주소, 아이디, 비밀번호는 코드에 직접 쓰지 않고
// src/main/resources/db.properties 파일에서 읽어옴
// → db.properties 는 .gitignore 에 들어 있어서 깃허브에 올라가지 않음 (비밀번호 보호)
//
// db.properties 내용 예시
//   db.url=jdbc:mysql://localhost:3306/j_kiosk
//   db.user=root
//   db.password=본인_MySQL_비밀번호
// =====================================================================
public class DBUtil {

    // db.properties 의 "이름=값" 들을 담아두는 상자
    // static: 프로그램 전체에서 딱 하나만 있음
    private static final Properties props = new Properties();

    // static 블록: 이 클래스가 처음 쓰일 때 딱 한 번 실행됨
    // → 프로그램 시작 시 db.properties 를 한 번만 읽어두고 계속 재사용
    static {
        // getResourceAsStream: resources 폴더 안의 파일을 읽어옴
        // try ( ) 안에서 열면 다 읽은 뒤 파일이 자동으로 닫힘
        try (InputStream in = DBUtil.class.getClassLoader().getResourceAsStream("db.properties")) {
            // 파일이 없으면 null → 어디가 문제인지 알려주는 에러를 냄
            if (in == null) {
                throw new RuntimeException("db.properties를 찾을 수 없어요 (src/main/resources 확인)");
            }
            // 파일 내용을 props 에 넣기
            props.load(in);
        } catch (Exception e) {
            throw new RuntimeException("db.properties 읽기 실패", e);
        }
    }

    // DB 연결을 하나 만들어서 돌려줌
    // 쓰는 쪽에서 try (Connection conn = DBUtil.getConnection()) 로 받아서
    // 다 쓰면 자동으로 연결이 닫히게 함
    public static Connection getConnection() throws SQLException {
        // DriverManager: mysql-connector-j(MySQL JDBC 드라이버)를 이용해 실제로 연결해 줌
        return DriverManager.getConnection(
                props.getProperty("db.url"),       // 어느 DB 에 (jdbc:mysql://localhost:3306/j_kiosk)
                props.getProperty("db.user"),      // 어떤 아이디로
                props.getProperty("db.password")); // 어떤 비밀번호로
    }
}