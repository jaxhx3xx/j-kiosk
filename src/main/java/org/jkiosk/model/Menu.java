package org.jkiosk.model;

// =====================================================================
// menu 테이블 한 줄을 담는 클래스 (손님 화면용)
// MenuDao.findByCategory() 가 만들고, MenuCard / OptionSheet / CartItem 이 사용
// =====================================================================
public class Menu {
    private final int menuId;        // menu.menu_id     (그림 파일 이름 images/menu/번호.png 에도 사용)
    private final int categoryId;    // menu.category_id (어느 카테고리 메뉴인지 → 디저트면 옵션 없음)
    private final String name;       // menu.name        (예: "아메리카노")
    private final int price;         // menu.price       (옵션 추가 전 기본 가격)
    private final boolean soldOut;   // menu.sold_out    (true 면 메뉴 카드가 회색 + 누를 수 없음)

    // final: 한 번 정하면 바꿀 수 없음 → 생성자에서만 값을 넣음

    public Menu(int menuId, int categoryId, String name, int price, boolean soldOut) {
        this.menuId = menuId;
        this.categoryId = categoryId;
        this.name = name;
        this.price = price;
        this.soldOut = soldOut;
    }

    // getter: 밖에서 값을 읽기만 할 수 있게 해주는 메서드
    public int getMenuId() { return menuId; }
    public int getCategoryId() { return categoryId; }
    public String getName() { return name; }
    public int getPrice() { return price; }
    public boolean isSoldOut() { return soldOut; }
}