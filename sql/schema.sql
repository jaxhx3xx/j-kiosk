-- =====================================================================
--  J의 키오스크 - DB 스키마 (MySQL 8)
--  테이블 5개: category / menu / orders / order_item / admin
--  정규화: 3NF (제3정규형)
--
--  [테이블 관계 한눈에 보기]
--    category 1 ──< N menu          (카테고리 하나에 메뉴 여러 개)
--    orders   1 ──< N order_item    (주문 하나에 주문 메뉴 여러 줄)
--    menu     1 ──< N order_item    (메뉴 하나가 여러 주문에 들어감)
--    admin    (다른 테이블과 연결 없음, 관리자 로그인 전용)
--
--  [설계 메모]
--  * 장바구니는 DB에 저장하지 않고 Java 메모리(List)에서만 관리
--    → 결제 버튼을 누르는 순간 orders + order_item 에 한 번에 저장
--  * 주문 총액, 대기번호처럼 "계산하면 나오는 값"은 저장하지 않음 (3NF)
--  * ⚠️ 이 파일을 실행하면 DB를 통째로 지우고 새로 만듦 (주문 기록도 사라짐)
--    → 처음 한 번만 실행하고, 그 다음에는 data.sql 을 실행
-- =====================================================================

-- 같은 이름의 DB가 이미 있으면 지움 (처음부터 깨끗하게 다시 만들기 위해)
DROP DATABASE IF EXISTS j_kiosk;

-- DB 만들기
-- utf8mb4: 한글, 이모지까지 깨지지 않고 저장되는 문자 방식
CREATE DATABASE j_kiosk DEFAULT CHARACTER SET utf8mb4;

-- 아래에서 만드는 테이블은 전부 j_kiosk DB 안에 만들어짐
USE j_kiosk;


-- =====================================================================
-- 1. category (카테고리)
--    키오스크 위쪽 탭: 커피 / 음료 / 디저트
--    사용하는 곳: CategoryDao.findAll() → 탭 만들기
--                 MenuDao.findAllForAdmin(), OrderDao.findItems() → JOIN 으로 이름 가져오기
-- =====================================================================
CREATE TABLE category (
    -- 카테고리 번호
    -- PRIMARY KEY: 이 테이블에서 한 줄을 딱 하나로 구분하는 값 (중복 X, 비어 있으면 X)
    -- AUTO_INCREMENT: INSERT 할 때 번호를 안 넣으면 1, 2, 3 ... 자동으로 붙음
    category_id  INT AUTO_INCREMENT PRIMARY KEY,

    -- 카테고리 이름 (예: '커피')
    -- VARCHAR(30): 최대 30글자까지 들어가는 글자 칸
    -- NOT NULL: 비워둘 수 없음
    name         VARCHAR(30) NOT NULL
);


-- =====================================================================
-- 2. menu (메뉴)
--    카테고리 1 : N 메뉴  (커피 카테고리 안에 아메리카노, 카페라떼 ...)
--    사용하는 곳: MenuDao.findByCategory()  → 손님 화면 메뉴 목록
--                 MenuDao.findAllForAdmin() → 관리자 메뉴 관리 (category JOIN)
--                 MenuDao.updateSoldOut()   → 품절 켜기/끄기
--                 MenuDao.updatePrice()     → 가격 변경
--
--    [3NF] 카테고리 '이름'은 여기 저장하지 않고 category_id(번호)만 저장
--          → 이름을 바꿔도 category 테이블 한 곳만 고치면 됨 (중복 저장 X)
-- =====================================================================
CREATE TABLE menu (
    -- 메뉴 번호 (자동 증가)
    menu_id      INT AUTO_INCREMENT PRIMARY KEY,

    -- 이 메뉴가 속한 카테고리 번호 (category 테이블의 category_id)
    category_id  INT NOT NULL,

    -- 메뉴 이름 (예: '아메리카노'), 최대 50글자
    name         VARCHAR(50) NOT NULL,

    -- 현재 판매 가격 (원 단위, 예: 2000)
    -- 관리자가 가격을 바꾸면 이 값이 바뀜
    price        INT NOT NULL,

    -- 품절 여부 (TRUE = 품절, FALSE = 판매 중)
    -- DEFAULT FALSE: INSERT 할 때 안 넣으면 '판매 중'으로 시작
    -- 품절이면 손님 화면에서 메뉴 카드가 회색 + 누를 수 없음
    sold_out     BOOLEAN NOT NULL DEFAULT FALSE,

    -- FOREIGN KEY(외래키): category_id 에는 category 테이블에 "실제로 있는" 번호만 넣을 수 있음
    -- → 없는 카테고리(예: 99번)에 메뉴를 넣으려 하면 MySQL이 에러를 내서 막아줌
    FOREIGN KEY (category_id) REFERENCES category(category_id)
);


-- =====================================================================
-- 3. orders (주문)
--    결제 1번 = orders 1줄
--    (order 는 SQL 예약어(ORDER BY)라서 테이블 이름을 orders 로 지음)
--    사용하는 곳: OrderDao.save()             → 결제할 때 INSERT
--                 OrderDao.getWaitingNumber() → 오늘 몇 번째 주문인지 = 대기번호
--                 OrderDao.findByDate()       → 관리자 주문 내역 (order_item JOIN)
--
--    [3NF] 주문 총액, 대기번호는 저장하지 않음
--          → order_item 으로 계산할 수 있는 값이라 따로 저장하면 중복이 생김
-- =====================================================================
CREATE TABLE orders (
    -- 주문 번호 (자동 증가)
    -- 결제할 때 이 번호를 Java로 돌려받아서 order_item 에 넣음 (RETURN_GENERATED_KEYS)
    order_id     INT AUTO_INCREMENT PRIMARY KEY,

    -- 먹고 가기 / 포장
    -- ENUM: 정해진 값 중 하나만 들어갈 수 있음 → 'STORE', 'TAKEOUT' 말고 다른 글자는 에러
    order_type   ENUM('STORE', 'TAKEOUT') NOT NULL,   -- STORE = 매장 식사 / TAKEOUT = 포장

    -- 결제 수단
    pay_method   ENUM('CARD', 'CASH') NOT NULL,       -- CARD = 카드 / CASH = 현금

    -- 주문 시각 (예: 2026-11-29 14:05:30)
    -- DEFAULT CURRENT_TIMESTAMP: INSERT 할 때 안 넣으면 "지금 시각"이 자동으로 들어감
    -- → Java 코드에서는 시간을 따로 안 넣음
    order_time   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);


-- =====================================================================
-- 4. order_item (주문 메뉴)
--    주문 1 : N 주문메뉴  (한 번 결제에 아메리카노 2잔 + 치즈케이크 1개 → 2줄)
--    메뉴 1 : N 주문메뉴  (아메리카노는 여러 주문에 계속 등장)
--    → orders 와 menu 의 N : M 관계를 이 테이블이 중간에서 풀어줌
--
--    사용하는 곳: OrderDao.save()       → 장바구니 한 줄마다 INSERT
--                 OrderDao.findByDate() → 수량, 금액 합계 (SUM)
--                 OrderDao.findItems()  → 주문 상세 (menu, category JOIN)
--
--    같은 메뉴라도 옵션이 다르면 다른 줄로 저장
--    (아이스 R 아메리카노 1잔 / 핫 L 아메리카노 1잔 → 2줄)
--
--    [3NF] price 는 menu.price 를 복사한 게 아니라 "주문 당시 1개 가격"
--          → 나중에 관리자가 메뉴 가격을 바꿔도 지난 주문 금액은 그대로 남아야 해서
--             여기에 따로 기록함 (menu.price 와 의미가 다른 값)
-- =====================================================================
CREATE TABLE order_item (
    -- 주문 메뉴 한 줄 번호 (자동 증가)
    order_item_id INT AUTO_INCREMENT PRIMARY KEY,

    -- 어느 주문에 들어 있는 줄인지 (orders 테이블의 order_id)
    order_id      INT NOT NULL,

    -- 어떤 메뉴인지 (menu 테이블의 menu_id)
    menu_id       INT NOT NULL,

    -- 온도: HOT / ICE
    -- NULL 허용 → 디저트는 온도가 없어서 NULL 로 저장
    temp          ENUM('HOT', 'ICE') NULL,

    -- 사이즈: R(레귤러) / L(라지, +500원)
    -- 디저트는 NULL
    size          ENUM('R', 'L') NULL,

    -- 샷 추가 횟수 (0 = 추가 안 함, 1번마다 +500원)
    -- 디저트는 0
    shot          INT NOT NULL DEFAULT 0,

    -- 시럽: 바닐라 / 헤이즐넛 / 카라멜 (+500원)
    -- NULL = 시럽 없음
    syrup         ENUM('VANILLA', 'HAZELNUT', 'CARAMEL') NULL,

    -- 수량 (같은 메뉴 + 같은 옵션을 몇 개 샀는지)
    quantity      INT NOT NULL DEFAULT 1,

    -- 1개 가격 (메뉴 가격 + 옵션 추가금, 주문 당시 기준)
    -- 이 줄의 금액 = price * quantity
    price         INT NOT NULL,

    -- 외래키: orders 에 실제로 있는 주문 번호만 들어갈 수 있음
    FOREIGN KEY (order_id) REFERENCES orders(order_id),

    -- 외래키: menu 에 실제로 있는 메뉴 번호만 들어갈 수 있음
    FOREIGN KEY (menu_id)  REFERENCES menu(menu_id)
);


-- =====================================================================
-- 5. admin (관리자)
--    관리자 로그인 전용 테이블 (키오스크 로고 5번 클릭 → 로그인 창)
--    사용하는 곳: AdminDao.login()          → 아이디로 찾고 비밀번호 확인
--                 AdminDao.changePassword() → 비밀번호 변경 (UPDATE)
--
--    [보안] 비밀번호를 그대로 저장하지 않음!
--           SHA-256(솔트 + 비밀번호) 로 암호화한 값(해시)만 저장
--           → DB가 유출돼도 원래 비밀번호를 알 수 없음
--           → 로그인할 때는 입력한 비밀번호를 같은 방법으로 암호화해서 해시끼리 비교
-- =====================================================================
CREATE TABLE admin (
    -- 관리자 번호 (자동 증가)
    -- 로그인 후 Java가 이 번호를 기억했다가, 비밀번호 변경 때 WHERE admin_id = ? 로 사용
    admin_id       INT AUTO_INCREMENT PRIMARY KEY,

    -- 로그인 아이디 (예: 'admin')
    -- UNIQUE: 같은 아이디를 두 번 넣을 수 없음 (중복 가입 방지)
    login_id       VARCHAR(30) NOT NULL UNIQUE,

    -- 암호화된 비밀번호
    -- SHA-256 결과는 항상 16진수 64글자라서 CHAR(64) (CHAR = 길이가 고정된 글자 칸)
    password_hash  CHAR(64) NOT NULL,

    -- 솔트: 암호화할 때 비밀번호 앞에 섞는 랜덤 글자 (16바이트 → 16진수 32글자)
    -- 계정마다 솔트가 달라서, 비밀번호가 같아도 해시 결과가 달라짐
    -- 비밀번호를 바꿀 때마다 솔트도 새로 만듦
    salt           CHAR(32) NOT NULL,

    -- 관리자 이름 (관리자 화면 헤더에 표시)
    name           VARCHAR(30) NOT NULL
);


-- =====================================================================
-- [참고] 주문 총액은 테이블에 저장하지 않고 필요할 때 계산
-- (총액을 orders 에 저장하면 order_item 과 값이 어긋날 수 있어서 → 3NF 위반)
--
--   SELECT SUM(price * quantity) FROM order_item WHERE order_id = ?;
--
-- 관리자 주문 내역에서는 OrderDao.findByDate() 가 GROUP BY + SUM 으로 계산함
-- =====================================================================
