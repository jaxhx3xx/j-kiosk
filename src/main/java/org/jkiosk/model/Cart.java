package org.jkiosk.model;

import java.util.ArrayList;
import java.util.List;

// =====================================================================
// 장바구니. DB가 아니라 메모리(List)에만 있다가, 결제할 때 DB에 저장함
// → 담았다 뺐다 하는 동안은 DB 를 건드리지 않음
// → 결제 완료 순간 OrderDao.save() 가 orders 1줄 + order_item 여러 줄로 저장
// KioskFrame 이 장바구니를 하나 가지고 있고, 처음 화면으로 돌아가면 clear() 로 비움
// =====================================================================
public class Cart {

    // 담긴 메뉴 목록 (한 칸 = CartItem 하나 = 나중에 order_item 한 줄)
    private final List<CartItem> items = new ArrayList<>();

    // 담기: 같은 메뉴 + 같은 옵션이 이미 있으면 수량만 더하기
    public void add(CartItem newItem) {
        for (CartItem item : items) {
            if (item.isSameAs(newItem)) {
                item.setQuantity(item.getQuantity() + newItem.getQuantity());
                return;
            }
        }
        items.add(newItem);
    }

    // 빼기: 장바구니 화면에서 X(삭제) 버튼
    public void remove(CartItem item) {
        items.remove(item);
    }

    // 전부 비우기: 처음 화면으로 돌아갈 때 (KioskFrame.goHome)
    public void clear() {
        items.clear();
    }

    // 담긴 메뉴 목록 (장바구니 화면 그릴 때, 결제 저장할 때 사용)
    public List<CartItem> getItems() {
        return items;
    }

    // 전체 수량 (아메리카노 2잔 + 크로플 1개 = 3)
    public int getTotalCount() {
        int count = 0;
        for (CartItem item : items) {
            count = count + item.getQuantity();
        }
        return count;
    }

    // 전체 금액
    public int getTotalPrice() {
        int total = 0;
        for (CartItem item : items) {
            total = total + item.getTotalPrice();
        }
        return total;
    }

    // 이 메뉴가 장바구니에 있는지 (메뉴 카드 파란 테두리용)
    public boolean contains(int menuId) {
        for (CartItem item : items) {
            if (item.getMenu().getMenuId() == menuId) {
                return true;
            }
        }
        return false;
    }
}