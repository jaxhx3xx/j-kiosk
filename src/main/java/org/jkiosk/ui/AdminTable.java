package org.jkiosk.ui;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

// 관리자 화면에서 쓰는 표(JTable)를 같은 모양으로 만들어주는 클래스
public class AdminTable {

    // 표의 데이터(모델) 만들기. 칸 이름만 정하고, 줄은 나중에 addRow로 추가
    public static DefaultTableModel createModel(String[] columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;  // 표를 더블클릭해도 글씨를 고칠 수 없게
            }
        };
    }

    // 표 만들기 (글꼴, 줄 높이, 가운데 정렬, 한 줄만 선택)
    public static JTable create(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setFont(Theme.regular(14));
        table.setRowHeight(36);
        table.getTableHeader().setFont(Theme.bold(14));
        table.getTableHeader().setReorderingAllowed(false);            // 칸 순서를 끌어서 못 바꾸게
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);   // 한 번에 한 줄만 선택

        // 모든 칸 글씨를 가운데 정렬
        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        table.setDefaultRenderer(Object.class, center);

        return table;
    }
}