package gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class TablePanel extends JPanel {

    private final DefaultTableModel model;
    private final JButton button;

    public TablePanel(String title, String[] columns, String buttonText) {
        super(new BorderLayout());
        setOpaque(false);

        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(model);
        table.setFont(Theme.MONO);
        table.setRowHeight(26);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setFillsViewportHeight(true);
        table.setBackground(Theme.WHITE);
        table.getTableHeader().setFont(Theme.UI);
        table.getTableHeader().setForeground(Theme.MUTED);
        table.getTableHeader().setBackground(Theme.WHITE);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Theme.WHITE);

        JPanel inner = new JPanel(new BorderLayout());
        inner.setBackground(Theme.WHITE);
        inner.add(scroll, BorderLayout.CENTER);

        button = Theme.button(buttonText);
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        bar.setBackground(Theme.WHITE);
        bar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER));
        bar.add(button);
        inner.add(bar, BorderLayout.SOUTH);

        add(Theme.box(title, inner), BorderLayout.CENTER);
    }

    public void addRow(Object... values) {
        model.addRow(values);
    }

    public void clear() {
        model.setRowCount(0);
    }

    public JButton getButton() {
        return button;
    }
}
