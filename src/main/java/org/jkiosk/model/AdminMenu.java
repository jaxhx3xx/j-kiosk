package org.jkiosk.model;

// =====================================================================
// [관리자] 메뉴 관리 카드 하나
// menu와 category를 JOIN한 결과를 담음 (카테고리 이름 포함)
// MenuDao.findAllForAdmin() 이 만들고, MenuManageCard 가 화면에 그림
//
// Menu 클래스와 다른 점: categoryId(번호) 대신 categoryName(이름)을 가짐
// → 관리자 카드에 "커피" 같은 카테고리 이름을 보여줘야 해서
// =====================================================================
public class AdminMenu {
    private final int menuId;           // menu.menu_id     (품절/가격 UPDATE 의 WHERE menu_id = ? 에 사용)
    private final String categoryName;  // category 테이블에서 (SQL 의 c.name AS category_name)
    private final String name;          // menu.name
    private final int price;            // menu.price       (지금 판매 가격)
    private final boolean soldOut;      // menu.sold_out    (품절 토글 상태)

    // final: 한 번 정하면 바꿀 수 없음 → 생성자에서만 값을 넣음

    public AdminMenu(int menuId, String categoryName, String name, int price, boolean soldOut) {
        this.menuId = menuId;
        this.categoryName = categoryName;
        this.name = name;
        this.price = price;
        this.soldOut = soldOut;
    }

    // getter: 밖에서 값을 읽기만 할 수 있게 해주는 메서드
    public int getMenuId() { return menuId; }
    public String getCategoryName() { return categoryName; }
    public String getName() { return name; }
    public int getPrice() { return price; }
    public boolean isSoldOut() { return soldOut; }
}