package org.jkiosk.model;

// [관리자] 주문 상세의 한 줄
// order_item, menu, category를 JOIN한 결과를 담음
public class OrderDetail {
    private final int menuId;           // 메뉴 그림을 보여주려고 (images/menu/번호.png)
    private final String menuName;      // menu 테이블에서
    private final String categoryName;  // category 테이블에서
    private final String temp;
    private final String size;
    private final int shot;
    private final String syrup;
    private final int quantity;
    private final int price;            // 주문 당시 1개 가격

    public OrderDetail(int menuId, String menuName, String categoryName, String temp, String size,
                       int shot, String syrup, int quantity, int price) {
        this.menuId = menuId;
        this.menuName = menuName;
        this.categoryName = categoryName;
        this.temp = temp;
        this.size = size;
        this.shot = shot;
        this.syrup = syrup;
        this.quantity = quantity;
        this.price = price;
    }

    // 옵션 글씨: "ICE · 레귤러 · 샷 1 추가 · 바닐라" (디저트는 "옵션 없음")
    public String getOptionText() {
        if (temp == null) {
            return "옵션 없음";
        }

        String text = temp;
        if ("L".equals(size)) {
            text = text + " · 라지";
        } else {
            text = text + " · 레귤러";
        }
        if (shot > 0) {
            text = text + " · 샷 " + shot + " 추가";
        }
        if (syrup != null) {
            text = text + " · " + CartItem.syrupName(syrup);
        }
        return text;
    }

    // 1개 가격 x 수량
    public int getTotalPrice() {
        return price * quantity;
    }

    public int getMenuId() { return menuId; }
    public String getMenuName() { return menuName; }
    public String getCategoryName() { return categoryName; }
    public int getQuantity() { return quantity; }
    public int getPrice() { return price; }
}