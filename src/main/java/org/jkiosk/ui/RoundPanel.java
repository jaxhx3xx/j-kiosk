package org.jkiosk.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

// 모서리가 둥근 패널. 피그마의 radius 값을 그대로 넣으면 됨
// Swing 기본 패널은 네모라서, paintComponent 에서 직접 둥근 사각형을 그림
// 카드, 버튼 배경, 칩 등 둥근 모양은 전부 이 클래스를 사용
public class RoundPanel extends JPanel {

    private final int radius;
    private Color borderColor;    // null이면 테두리 없음
    private int borderWidth = 1;  // 테두리 두께

    public RoundPanel(Color background, int radius) {
        this.radius = radius;
        setBackground(background);
        setOpaque(false);  // 기본 네모 배경은 칠하지 않고, 아래에서 둥근 모양을 직접 칠함
        setLayout(null);   // 안에 넣는 것도 피그마 좌표 그대로 배치
    }

    public void setBorderColor(Color borderColor) {
        this.borderColor = borderColor;
        repaint();
    }

    public void setBorderWidth(int borderWidth) {
        this.borderWidth = borderWidth;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();

        // 모서리를 부드럽게 그리기
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // 둥근 배경 칠하기
        g2.setColor(getBackground());
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius * 2, radius * 2);

        // 테두리 그리기 (있을 때만)
        if (borderColor != null) {
            g2.setColor(borderColor);
            g2.setStroke(new BasicStroke(borderWidth));

            // 선이 바깥으로 잘리지 않게 두께의 반만큼 안쪽에 그림
            float half = borderWidth / 2f;
            g2.draw(new RoundRectangle2D.Float(half, half,
                    getWidth() - borderWidth, getHeight() - borderWidth,
                    radius * 2, radius * 2));
        }

        g2.dispose();
        super.paintComponent(g);
    }
}