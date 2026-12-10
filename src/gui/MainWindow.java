package gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;

public class MainWindow extends JFrame {

    private final TablePanel emergencies;
    private final TablePanel requests;
    private final TablePanel vehicles;
    private final TextPanel route;
    private final TextPanel loading;
    private final BuildingSearchPanel buildings;
    private final TextPanel log;
    private final JLabel time;

    public MainWindow() {
        setTitle("CLEDE - Campus dispatch");
        setSize(1440, 780);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        setJMenuBar(createMenuBar());

        emergencies = new TablePanel("Emergency queue (min-heap)",
                new String[] {"id", "type", "bldg", "urg", "P"}, "Dispatch next");
        requests = new TablePanel("Routine requests (FIFO)",
                new String[] {"id", "type", "bldg", "parcel"}, "Process next");
        vehicles = new TablePanel("Vehicles",
                new String[] {"id", "type", "status", "at"}, "Set status");
        route = new TextPanel("Route (Dijkstra)");
        loading = new TextPanel("Van loading (knapsack)");
        buildings = new BuildingSearchPanel();
        log = new TextPanel("Audit log");
        time = new JLabel("time = 0 min");

        JPanel grid = new JPanel(new GridLayout(2, 3, 12, 12));
        grid.setBackground(Theme.BACKGROUND);
        grid.add(emergencies);
        grid.add(requests);
        grid.add(vehicles);
        grid.add(route);
        grid.add(loading);
        grid.add(buildings);

        log.setPreferredSize(new Dimension(0, 200));

        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setBackground(Theme.BACKGROUND);
        content.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        content.add(grid, BorderLayout.CENTER);
        content.add(log, BorderLayout.SOUTH);

        JPanel root = new JPanel(new BorderLayout());
        root.add(createToolbar(), BorderLayout.NORTH);
        root.add(content, BorderLayout.CENTER);
        setContentPane(root);
    }

    private JMenuBar createMenuBar() {
        JMenuBar bar = new JMenuBar();
        bar.add(createMenu("File", "Exit"));
        bar.add(createMenu("Dispatch", "Report incident", "Dispatch next", "Submit request", "Process next request"));
        bar.add(createMenu("Roads", "Block road", "Unblock road"));
        bar.add(createMenu("Planning", "Load van", "Plan shifts"));
        bar.add(createMenu("Help", "About"));
        return bar;
    }

    private JMenu createMenu(String name, String... items) {
        JMenu menu = new JMenu(name);
        menu.setFont(Theme.UI);
        for (String item : items) {
            JMenuItem menuItem = new JMenuItem(item);
            menuItem.setFont(Theme.UI);
            menu.add(menuItem);
        }
        return menu;
    }

    private JPanel createToolbar() {
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setBackground(Theme.WHITE);
        left.add(Theme.primaryButton("Advance +5 min"));
        String[] names = {"Undo", "Redo", "Report incident", "Submit request", "Block road", "Load van", "Plan shifts"};
        for (String name : names) {
            JButton b = Theme.button(name);
            left.add(b);
        }

        time.setFont(Theme.MONO);
        time.setForeground(Theme.BLUE);

        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setBackground(Theme.WHITE);
        toolbar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
                BorderFactory.createEmptyBorder(10, 4, 10, 12)));
        toolbar.add(left, BorderLayout.WEST);
        toolbar.add(time, BorderLayout.EAST);
        return toolbar;
    }
}
