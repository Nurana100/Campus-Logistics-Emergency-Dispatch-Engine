package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.LineBorder;

public final class Theme {

    public static final Color BACKGROUND = new Color(0xFAFAFA);
    public static final Color WHITE = Color.WHITE;
    public static final Color BORDER = new Color(0xDDDDDD);
    public static final Color HEADER = new Color(0xF6F6F6);
    public static final Color TEXT = new Color(0x1F1F1F);
    public static final Color MUTED = new Color(0x6B6B6B);
    public static final Color BLUE = new Color(0x1F5FA8);
    public static final Color BLUE_LIGHT = new Color(0xEEF4FB);
    public static final Color GREEN = new Color(0x2E7D32);
    public static final Color AMBER = new Color(0xA86400);
    public static final Color RED = new Color(0xC62828);

    public static final Font UI = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font UI_BOLD = new Font("SansSerif", Font.BOLD, 13);
    public static final Font MONO = new Font("Monospaced", Font.PLAIN, 13);
    public static final Font TITLE = new Font("SansSerif", Font.BOLD, 28);

    private Theme() {}

    public static Color colorFor(String value) {
        switch (value) {
            case "AVAILABLE": return GREEN;
            case "BUSY": return AMBER;
            case "OFFLINE": return MUTED;
            case "MEDICAL": return RED;
            case "FIRE": return AMBER;
            case "SECURITY": return BLUE;
            default: return TEXT;
        }
    }

    public static JButton button(String text) {
        JButton b = new JButton(text);
        b.setFont(UI);
        b.setForeground(TEXT);
        b.setBackground(WHITE);
        b.setContentAreaFilled(false);
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(0xC9C9C9), 1, true),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)));
        return b;
    }

    public static JButton primaryButton(String text) {
        JButton b = button(text);
        b.setForeground(BLUE);
        b.setBackground(BLUE_LIGHT);
        return b;
    }

    public static JPanel box(String title, JComponent content) {
        JLabel header = new JLabel(title);
        header.setFont(UI_BOLD);
        header.setForeground(TEXT);
        header.setOpaque(true);
        header.setBackground(HEADER);
        header.setBorder(BorderFactory.createEmptyBorder(7, 10, 7, 10));

        JPanel box = new JPanel(new BorderLayout());
        box.setBackground(WHITE);
        box.setBorder(new LineBorder(BORDER, 1, true));
        box.add(header, BorderLayout.NORTH);
        box.add(content, BorderLayout.CENTER);
        return box;
    }
}
