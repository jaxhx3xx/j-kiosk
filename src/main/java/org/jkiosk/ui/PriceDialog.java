package org.jkiosk.ui;

import com.formdev.flatlaf.FlatClientProperties;
import org.jkiosk.model.AdminMenu;

import javax.swing.*;
import java.awt.*;

// =====================================================================
// [관리자] 가격 변경 팝업
// "변경하기"를 누르면 입력한 가격을 확인하고 저장, "취소"를 누르면 그냥 닫힘
// 이 창은 입력 확인만 하고 DB 에는 직접 안 씀
// → MenuManagePanel.changePrice() 가 getNewPrice() 로 값을 받아서
//   MenuDao.updatePrice() (UPDATE menu SET price = ? WHERE menu_id = ?) 실행
// =====================================================================
public class PriceDialog extends JDialog {

    private final JTextField priceField;
    private final JLabel helpLabel;

    private Integer newPrice = null;  // 변경하기를 누르면 여기에 저장 (취소하면 null 그대로)

    public PriceDialog(JFrame owner, AdminMenu menu) {
        super(owner, "가격 변경", true);  // true = 이 창을 닫기 전에는 뒤의 창을 못 누름
        setLayout(null);
        getContentPane().setBackground(Theme.WHITE);

        // ----- 제목 -----
        JLabel title = Theme.label("가격 변경", Theme.bold(22), Theme.TEXT);
        title.setBounds(32, 28, 336, 32);
        add(title);

        // ----- 메뉴 그림 + 이름 + 지금 가격 -----
        RoundPanel imageBox = new RoundPanel(Theme.LIGHT_BG, 12);
        imageBox.setBounds(32, 76, 56, 56);

        JLabel image = new JLabel(Theme.menuImage(menu.getMenuId(), 46));
        image.setBounds(5, 5, 46, 46);
        imageBox.add(image);
        add(imageBox);

        JLabel nameLabel = Theme.label(menu.getName(), Theme.bold(17), Theme.TEXT);
        nameLabel.setBounds(102, 80, 266, 24);
        add(nameLabel);

        JLabel nowLabel = Theme.label("지금 가격 " + Theme.won(menu.getPrice()), Theme.regular(14), Theme.SUB_TEXT);
        nowLabel.setBounds(102, 106, 266, 20);
        add(nowLabel);

        // ----- 새 가격 입력칸 (오른쪽에 "원") -----
        JLabel fieldTitle = Theme.label("새 가격", Theme.regular(14), Theme.BUTTON_TEXT);
        fieldTitle.setBounds(32, 152, 336, 20);
        add(fieldTitle);

        priceField = new JTextField(String.valueOf(menu.getPrice()));
        Theme.styleInput(priceField, Theme.bold(20));

        JLabel wonLabel = Theme.label("원", Theme.regular(16), Theme.SUB_TEXT);
        priceField.putClientProperty(FlatClientProperties.TEXT_FIELD_TRAILING_COMPONENT, wonLabel);  // 입력칸 안 오른쪽

        priceField.setBounds(32, 178, 336, 56);
        add(priceField);

        // ----- 안내 (틀리면 빨간 글씨로 바뀜) -----
        helpLabel = Theme.label("100원 단위로, 100원 ~ 100,000원까지 입력할 수 있어요",
                Theme.regular(12), Theme.SUB_TEXT);
        helpLabel.setBounds(32, 242, 336, 18);
        add(helpLabel);

        // ----- 버튼 -----
        JButton cancelButton = Theme.secondaryButton("취소");
        cancelButton.setBounds(32, 280, 164, 56);
        cancelButton.addActionListener(e -> dispose());  // 그냥 닫기 (newPrice는 null)
        add(cancelButton);

        JButton okButton = Theme.primaryButton("변경하기");
        okButton.setBounds(204, 280, 164, 56);
        okButton.addActionListener(e -> tryChange());
        add(okButton);

        getRootPane().setDefaultButton(okButton);  // Enter 키로도 변경

        // ----- 창 크기 -----
        getContentPane().setPreferredSize(new Dimension(400, 368));
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    // "변경하기"를 눌렀을 때: 입력값 확인 → 맞으면 저장하고 닫기
    private void tryChange() {
        // "2,500"처럼 쉼표를 넣어도 되게 쉼표 빼기
        String input = priceField.getText().trim().replace(",", "");

        // 숫자인지 확인
        int price;
        try {
            price = Integer.parseInt(input);
        } catch (NumberFormatException e) {
            showError("숫자만 입력해 주세요.");
            return;
        }

        // 범위 확인: 100원 ~ 100,000원, 100원 단위
        if (price < 100 || price > 100000 || price % 100 != 0) {
            showError("100원 ~ 100,000원 사이, 100원 단위로 입력해 주세요.");
            return;
        }

        newPrice = price;
        dispose();
    }

    // 안내 글씨를 빨간 오류 메시지로 바꾸기
    private void showError(String message) {
        helpLabel.setText(message);
        helpLabel.setForeground(Theme.RED);
    }

    // 입력한 새 가격 (취소했으면 null)
    public Integer getNewPrice() {
        return newPrice;
    }
}