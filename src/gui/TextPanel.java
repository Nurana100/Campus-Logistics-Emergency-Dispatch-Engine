package gui;

import java.awt.BorderLayout;
import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

public class TextPanel extends JPanel {

    private final JTextArea area;

    public TextPanel(String title) {
        super(new BorderLayout());
        setOpaque(false);

        area = new JTextArea();
        area.setFont(Theme.MONO);
        area.setForeground(Theme.TEXT);
        area.setBackground(Theme.WHITE);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));

        JScrollPane scroll = new JScrollPane(area);
        scroll.setBorder(BorderFactory.createEmptyBorder());

        add(Theme.box(title, scroll), BorderLayout.CENTER);
    }

    public void setText(String text) {
        area.setText(text);
    }

    public void append(String line) {
        area.append(line + "\n");
    }
}
