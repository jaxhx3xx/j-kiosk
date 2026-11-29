package org.jkiosk.model;

// =====================================================================
// [관리자] 주문 상세의 한 줄
// order_item, menu, category를 JOIN한 결과를 담음
// OrderDao.findItems() 가 만들고, OrderItemRow 가 화면에 그림
// =====================================================================
public class OrderDetail {
    private final int menuId;           // 메뉴 그림을 보여주려고 (images/menu/번호.png)
    private final String menuName;      // menu 테이블에서     (m.name AS menu_name)
    private final String categoryName;  // category 테이블에서 (c.name AS category_name)
    private final String temp;          // order_item.temp    "HOT"/"ICE" (디저트는 null)
    private final String size;          // order_item.size    "R"/"L"     (디저트는 null)
    private final int shot;             // order_item.shot    샷 추가 횟수 (디저트는 0)
    private final String syrup;         // order_item.syrup   (없으면 null)
    private final int quantity;         // order_item.quantity 수량
    private final int price;            // 주문 당시 1개 가격 (order_item.price, 지금 menu.price 와 다를 수 있음)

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

        // temp 부터 시작해서 옵션을 " · " 로 이어 붙임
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
    // (SQL 의 i.price * i.quantity 와 같은 계산)
    public int getTotalPrice() {
        return price * quantity;
    }

    // getter: 밖에서 값을 읽기만 할 수 있게 해주는 메서드
    public int getMenuId() { return menuId; }
    public String getMenuName() { return menuName; }
    public String getCategoryName() { return categoryName; }
    public int getQuantity() { return quantity; }
    public int getPrice() { return price; }
}