package gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JTextField;

public class BuildingSearchPanel extends JPanel {

    private final JTextField from;
    private final JTextField to;
    private final JButton search;
    private final JTextArea result;

    public BuildingSearchPanel() {
        super(new BorderLayout());
        setOpaque(false);

        from = new JTextField("200", 5);
        to = new JTextField("299", 5);
        from.setFont(Theme.MONO);
        to.setFont(Theme.MONO);
        search = Theme.button("Search");

        JLabel fromLabel = new JLabel("From");
        JLabel toLabel = new JLabel("to");
        fromLabel.setFont(Theme.UI);
        toLabel.setFont(Theme.UI);
        fromLabel.setForeground(Theme.MUTED);
        toLabel.setForeground(Theme.MUTED);

        JPanel inputs = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        inputs.setBackground(Theme.WHITE);
        inputs.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER));
        inputs.add(fromLabel);
        inputs.add(from);
        inputs.add(toLabel);
        inputs.add(to);
        inputs.add(search);

        result = new JTextArea();
        result.setFont(Theme.MONO);
        result.setEditable(false);
        result.setLineWrap(true);
        result.setWrapStyleWord(true);
        result.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));

        JPanel inner = new JPanel(new BorderLayout());
        inner.setBackground(Theme.WHITE);
        inner.add(inputs, BorderLayout.NORTH);
        inner.add(result, BorderLayout.CENTER);

        add(Theme.box("Buildings (range search)", inner), BorderLayout.CENTER);
    }

    public String getFrom() {
        return from.getText().trim();
    }

    public String getTo() {
        return to.getText().trim();
    }

    public JButton getSearchButton() {
        return search;
    }

    public void showResult(String text) {
        result.setText(text);
    }
}
