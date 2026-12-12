package gui;

import java.awt.Dimension;
import java.awt.FlowLayout;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import system.DispatchEngine;

public class StartWindow extends JFrame {

    public StartWindow() {
        setTitle("CLEDE - Get started");
        setSize(720, 460);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JLabel title = new JLabel("CLEDE");
        title.setFont(Theme.TITLE);
        title.setForeground(Theme.TEXT);

        JLabel subtitle = new JLabel("Campus Logistics & Emergency Dispatch Engine");
        subtitle.setFont(Theme.UI);
        subtitle.setForeground(Theme.MUTED);

        JLabel info = new JLabel("Loads buildings, roads, vehicles, students and parcels from the data folder.");
        info.setFont(Theme.UI);
        info.setForeground(Theme.TEXT);
        info.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        JPanel sample = Theme.box("Sample campus", info);
        sample.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));

        JButton start = Theme.primaryButton("Load sample campus");
        JButton exit = Theme.button("Exit");
        start.addActionListener(e -> {
            new MainWindow(new DispatchEngine("data")).setVisible(true);
            dispose();
        });
        exit.addActionListener(e -> System.exit(0));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        buttons.setBackground(Theme.BACKGROUND);
        buttons.add(start);
        buttons.add(Box.createHorizontalStrut(10));
        buttons.add(exit);

        title.setAlignmentX(LEFT_ALIGNMENT);
        subtitle.setAlignmentX(LEFT_ALIGNMENT);
        sample.setAlignmentX(LEFT_ALIGNMENT);
        buttons.setAlignmentX(LEFT_ALIGNMENT);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(Theme.BACKGROUND);
        content.setBorder(BorderFactory.createEmptyBorder(36, 40, 36, 40));
        content.add(title);
        content.add(Box.createVerticalStrut(6));
        content.add(subtitle);
        content.add(Box.createVerticalStrut(22));
        content.add(sample);
        content.add(Box.createVerticalStrut(22));
        content.add(buttons);

        setContentPane(content);
    }
}
