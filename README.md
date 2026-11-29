# ☕ J의 키오스크

> Java Swing과 MySQL로 만든 카페 주문 키오스크 + 관리자 프로그램

프랜차이즈 카페 키오스크의 **화면 흐름과 주문 구조**를 직접 설계하고 구현한 개인 프로젝트입니다.
손님은 매장/포장 선택부터 메뉴, 옵션, 장바구니, 결제까지 진행하고, 주문은 **MySQL 데이터베이스에 트랜잭션으로 저장**됩니다.
관리자는 **암호화된 계정으로 로그인**해서 주문 내역을 조회하고 메뉴의 품절, 가격을 관리할 수 있습니다.

- 개발 기간: 2026.10.20 ~ 2026.11.29
- 개발 인원: 1명 (기획, 디자인, DB 설계, 개발)

<table>
  <tr>
    <td align="center"><img src="docs/screenshots/03_menu.png" width="220"></td>
    <td align="center"><img src="docs/screenshots/a1_orders.png" width="540"></td>
  </tr>
  <tr>
    <td align="center">키오스크 (손님)</td>
    <td align="center">관리자</td>
  </tr>
</table>

<br>

## 📸 화면

<details>
<summary>키오스크 (손님) 화면 보기</summary>

| 시작 | 매장·포장 선택 | 메뉴 |
|:---:|:---:|:---:|
| ![시작](docs/screenshots/01_start.png) | ![매장·포장](docs/screenshots/02_place.png) | ![메뉴](docs/screenshots/03_menu.png) |

| 옵션 선택 | 장바구니 | 결제 수단 |
|:---:|:---:|:---:|
| ![옵션](docs/screenshots/06_option.png) | ![장바구니](docs/screenshots/08_cart.png) | ![결제](docs/screenshots/11_payment.png) |

| 결제 중 | 주문 완료 |
|:---:|:---:|
| ![결제 중](docs/screenshots/13_paying.png) | ![완료](docs/screenshots/14_done.png) |

</details>

<details>
<summary>관리자 화면 보기</summary>

| 로그인 | 주문 내역 |
|:---:|:---:|
| ![관리자 로그인](docs/screenshots/a0_login.png) | ![주문 내역](docs/screenshots/a1_orders.png) |

| 메뉴 관리 | 가격 변경 |
|:---:|:---:|
| ![메뉴 관리](docs/screenshots/a2_menus.png) | ![가격 변경](docs/screenshots/a3_price.png) |

</details>

<br>

## ✨ 주요 기능

<details>
<summary>키오스크 (손님) 기능 보기</summary>

| 기능 | 설명 |
|---|---|
| 매장 / 포장 선택 | 선택한 값이 주문에 함께 저장됨 |
| 카테고리별 메뉴 | 커피 · 음료 · 디저트 탭을 누르면 DB에서 해당 메뉴를 불러옴 |
| 품절 표시 | 품절 메뉴는 흐리게 표시되고 주문할 수 없음 |
| 옵션 선택 | 온도(HOT/ICE), 사이즈(레귤러/라지), 샷 추가, 시럽 · 디저트는 옵션 없음 |
| 실시간 금액 계산 | 옵션과 수량을 바꾸면 담기 금액이 바로 바뀜 |
| 장바구니 | 수량 변경, 삭제, 전체 삭제 · 같은 메뉴 + 같은 옵션은 수량만 증가 |
| 결제 | 카드 / 현금 선택 후 주문을 DB에 저장 (트랜잭션) |
| 대기번호 | 오늘 들어온 주문 순서로 계산 (예: `A-027`) |
| 자동 초기화 | 주문 완료 10초 뒤 처음 화면으로 돌아감 |

</details>

<details>
<summary>관리자 기능 보기</summary>

| 기능 | 설명 |
|---|---|
| 숨은 입구 | 시작 화면의 로고를 5번 누르면 관리자 로그인 창이 열림 |
| 관리자 로그인 | 비밀번호를 **SHA-256 + 솔트**로 암호화해서 비교 · **5번 틀리면 30초 잠금** |
| 주문 내역 | 날짜별 주문 목록, 주문 수 · 매출 요약, 주문 상세 (메뉴, 카테고리, 옵션, 금액) |
| 메뉴 관리 | 메뉴별 품절 처리 / 판매 재개, 가격 변경 → 키오스크에 바로 반영 |
| 비밀번호 변경 | 지금 비밀번호 확인 → 영문 + 숫자 8~20자 검사 → **새 솔트**로 다시 암호화해서 저장, 바꾸면 자동 로그아웃 |

</details>

<br>

## 🛠 기술 스택

| 구분 | 사용 기술 |
|---|---|
| Language | Java 17, SQL |
| GUI | Swing, [FlatLaf](https://github.com/JFormDesigner/FlatLaf) 3.7.2 |
| Database | MySQL 8 |
| DB 연결 | JDBC (MySQL Connector/J 9.7.0) · ORM 사용하지 않음 |
| Build | Maven |
| Design | Figma |
| IDE | IntelliJ IDEA |

<br>

## 🗂 DB 설계

### ERD

![ERD](docs/erd.png)

### 테이블

| 테이블 | 설명 | 관계 |
|---|---|---|
| `category` | 메뉴 카테고리 (커피, 음료, 디저트) | |
| `menu` | 메뉴 이름, 가격, 품절 여부 | `category` 1 : N `menu` |
| `orders` | 주문 한 건 (매장/포장, 결제 수단, 주문 시간) | |
| `order_item` | 주문에 담긴 메뉴 한 줄 (옵션, 수량, 주문 당시 가격) | `orders` 1 : N `order_item`<br>`menu` 1 : N `order_item` |
| `admin` | 관리자 계정 (아이디, 암호화된 비밀번호, 솔트, 이름) | |

### 정규화 (3NF)

- **1NF**: 한 칸에는 하나의 값만 저장했습니다. 옵션을 `"ICE,L,샷1"`처럼 한 칸에 몰아넣지 않고 `temp`, `size`, `shot`, `syrup` 칸으로 나눴고, 주문 하나에 메뉴가 여러 개면 `order_item`에 한 줄씩 저장합니다.
- **2NF**: 모든 테이블의 기본키가 칸 하나라서 기본키의 일부에만 의존하는 칸이 없습니다. `order_item`도 `(order_id, menu_id)` 대신 `order_item_id`를 기본키로 두어, 같은 메뉴를 옵션만 다르게 여러 줄 담을 수 있습니다.
- **3NF**: 기본키가 아닌 칸끼리 의존하지 않도록 나눴습니다.
  - 카테고리 이름은 `menu`에 쓰지 않고 `category`로 분리했습니다.
  - 메뉴 이름은 `order_item`에 쓰지 않고 `menu_id`로 연결했습니다.
  - 매장/포장, 결제 수단, 주문 시간은 `orders`에만 저장합니다.
  - **주문 총액**과 **대기번호**는 다른 칸으로 계산할 수 있어서 저장하지 않습니다.

> `order_item.price`는 `menu.price`와 중복이 아닙니다. `menu.price`는 **지금 가격**이고, `order_item.price`는 **주문했을 때의 가격 + 옵션 추가금**입니다.
> 관리자가 메뉴 가격을 바꿔도 이미 끝난 주문의 금액은 바뀌지 않도록 일부러 저장했습니다.

<br>

## 🔎 주요 SQL

<details>
<summary>주요 SQL 보기</summary>

| 사용하는 곳 | SQL | 사용한 개념 |
|---|---|---|
| 메뉴 화면 | `SELECT ... FROM menu WHERE category_id = ?` | PreparedStatement |
| 주문 저장 | `INSERT INTO orders` → `INSERT INTO order_item` (여러 줄) | **트랜잭션** (commit / rollback), 자동 생성 키 |
| 대기번호 | `SELECT COUNT(*) FROM orders WHERE DATE(order_time) = CURDATE() AND order_id <= ?` | 날짜 함수, 집계 |
| 관리자 로그인 | `SELECT ... FROM admin WHERE login_id = ?` | 해시 비교 |
| 비밀번호 변경 | `UPDATE admin SET password_hash = ?, salt = ? WHERE admin_id = ?` | UPDATE, 솔트 재생성 |
| 주문 목록 | `orders` **JOIN** `order_item` + `GROUP BY` + `SUM` + `ROW_NUMBER() OVER (...)` | JOIN, 집계, **윈도우 함수** |
| 주문 상세 | `order_item` **JOIN** `menu` **JOIN** `category` | 3개 테이블 JOIN |
| 메뉴 관리 | `menu` **JOIN** `category` / `UPDATE menu SET sold_out = ?` / `UPDATE menu SET price = ?` | JOIN, UPDATE |

</details>

<br>

## 📁 폴더 구조

<details>
<summary>폴더 구조 보기</summary>

```
j-kiosk
├── sql
│   ├── schema.sql                # DB 샘플: 테이블 5개 (실행하면 DB를 새로 만듦)
│   └── data.sql                  # DB 샘플: 카테고리, 메뉴 12개, 관리자 계정
├── docs
│   ├── erd.png                   # ERD
│   └── screenshots               # README 화면 캡처
└── src/main
    ├── java/org/jkiosk
    │   ├── Main.java             # 프로그램 시작
    │   ├── db
    │   │   └── DBUtil.java       # DB 연결 (db.properties 읽기)
    │   ├── util
    │   │   └── PasswordUtil.java # 비밀번호 암호화 (SHA-256 + 솔트)
    │   ├── model                 # 데이터를 담는 클래스
    │   │   ├── Category.java, Menu.java
    │   │   ├── CartItem.java     # 장바구니 한 줄 (= order_item 한 줄)
    │   │   ├── Cart.java         # 장바구니
    │   │   ├── Admin.java, AdminMenu.java
    │   │   └── OrderSummary.java, OrderDetail.java
    │   ├── dao                   # SQL을 실행하는 클래스
    │   │   ├── CategoryDao.java
    │   │   ├── MenuDao.java      # 메뉴 조회, 품절 / 가격 변경
    │   │   ├── OrderDao.java     # 주문 저장 (트랜잭션), 대기번호, 주문 내역 (JOIN)
    │   │   └── AdminDao.java     # 관리자 로그인, 비밀번호 변경
    │   └── ui                    # 화면
    │       ├── KioskFrame.java       # 키오스크 창 + 화면 전환 (CardLayout)
    │       ├── StartScreen.java      # 01 시작
    │       ├── PlaceScreen.java      # 02 매장·포장 선택
    │       ├── MenuScreen.java       # 03~05 메뉴
    │       ├── OptionSheet.java      # 06 옵션 선택
    │       ├── CartScreen.java       # 08 장바구니
    │       ├── PaymentScreen.java    # 11 결제 수단
    │       ├── PayingScreen.java     # 13 결제 중
    │       ├── DoneScreen.java       # 14 주문 완료
    │       ├── AdminLoginDialog.java # 관리자 로그인
    │       ├── AdminFrame.java       # 관리자 창 (주문 내역 / 메뉴 관리 탭)
    │       ├── OrderHistoryPanel.java, MenuManagePanel.java, PriceDialog.java
│       ├── PasswordChangeDialog.java # 비밀번호 변경
    │       └── ...                   # Theme, Header, 카드 등 공통 부품
    └── resources
        ├── images
        │   ├── menu              # 메뉴 이미지 (menu_id.png)
        │   └── icon              # 아이콘
        └── db.properties         # DB 접속 정보 (GitHub에 올리지 않음)
```

</details>

<br>

## ▶ 실행 방법

<details>
<summary>실행 방법 보기</summary>

### 1. DB 만들기
MySQL에서 아래 파일을 **순서대로 한 번씩** 실행합니다.
1. `sql/schema.sql` (테이블 만들기 · 기존 `j_kiosk` DB는 지워지고 새로 만들어짐)
2. `sql/data.sql` (메뉴, 관리자 계정 넣기)

### 2. DB 접속 정보 파일 만들기
`src/main/resources/db.properties` 파일을 만들고 아래 내용을 넣습니다.
(비밀번호가 들어 있어서 `.gitignore`로 GitHub에 올리지 않았습니다.)

```properties
db.url=jdbc:mysql://localhost:3306/j_kiosk?serverTimezone=Asia/Seoul&characterEncoding=UTF-8
db.user=root
db.password=본인_MySQL_비밀번호
```

### 3. 실행
IntelliJ에서 프로젝트를 열고 Maven 라이브러리를 불러온 뒤 `Main.java`를 실행합니다.

### 4. 관리자 화면
시작 화면 왼쪽 위 **J 로고를 5번** 누르면 관리자 로그인 창이 열립니다.
- 아이디: `admin`
- 비밀번호: `jkiosk1234`

</details>

<br>

## 💡 개발하면서 고민한 점

### 1. 주문 저장은 트랜잭션으로
`orders` 1줄과 `order_item` 여러 줄을 하나로 묶어서, 전부 성공하면 `commit`, 하나라도 실패하면 `rollback`해 메뉴가 빠진 "반쪽 주문"이 생기지 않게 했습니다.

### 2. 비밀번호는 암호화해서 저장
관리자 비밀번호는 **SHA-256 + 솔트**로 암호화한 값만 저장하고, **5번 틀리면 30초 동안 잠금**을 걸었습니다.

### 3. 계산할 수 있는 값은 저장하지 않기
주문 총액과 대기번호는 저장하지 않고 필요할 때 SQL로 계산해, 같은 정보가 두 군데에서 달라지는 일이 없게 했습니다.

### 4. DB 설계와 코드를 일치시키기
구현하지 않기로 한 스탬프 기능의 `customer` 테이블은 삭제해서, DB의 모든 테이블과 칸이 실제 코드에서 쓰이도록 맞췄습니다.

<br>

## 📝 앞으로 추가하고 싶은 기능

- 전화번호 스탬프 적립
- 관리자 매출 통계 (메뉴별 · 카테고리별)
- 주문 상태 관리 (제조 중 → 완료)
- 일정 시간 동안 누르지 않으면 처음 화면으로 돌아가기

<br>

## 👤 만든 사람

[@jaxhx3xx](https://github.com/jaxhx3xx)