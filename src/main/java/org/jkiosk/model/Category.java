package org.jkiosk.model;

// =====================================================================
// category 테이블 한 줄을 담는 클래스
// DB 에서 꺼낸 값을 Java 에서 쓰기 편하게 객체로 바꿔 담음
//   category_id → categoryId / name → name
// CategoryDao.findAll() 이 만들고, MenuScreen 이 탭을 그릴 때 사용
// =====================================================================
public class Category {
    private final int categoryId;  // category.category_id (예: 1)
    private final String name;     // category.name        (예: "커피")

    // final: 한 번 정하면 바꿀 수 없음 → 생성자에서만 값을 넣음

    public Category(int categoryId, String name) {
        this.categoryId = categoryId;
        this.name = name;
    }

    // getter: 밖에서 값을 읽기만 할 수 있게 해주는 메서드
    public int getCategoryId() { return categoryId; }
    public String getName() { return name; }
}