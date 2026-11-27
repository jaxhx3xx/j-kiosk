package org.jkiosk.model;

// [관리자] 메뉴 관리 카드 하나
// menu와 category를 JOIN한 결과를 담음 (카테고리 이름 포함)
public class AdminMenu {
    private final int menuId;
    private final String categoryName;  // category 테이블에서
    private final String name;
    private final int price;
    private final boolean soldOut;

    public AdminMenu(int menuId, String categoryName, String name, int price, boolean soldOut) {
        this.menuId = menuId;
        this.categoryName = categoryName;
        this.name = name;
        this.price = price;
        this.soldOut = soldOut;
    }

    public int getMenuId() { return menuId; }
    public String getCategoryName() { return categoryName; }
    public String getName() { return name; }
    public int getPrice() { return price; }
    public boolean isSoldOut() { return soldOut; }
}