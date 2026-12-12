package gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import model.Building;
import model.Incident;
import model.IncidentType;
import model.LogEntry;
import model.LogType;
import model.Parcel;
import model.Request;
import model.RequestType;
import model.Shift;
import model.Vehicle;
import model.VehicleStatus;
import model.VehicleType;
import system.DispatchEngine;
import system.Job;

public class MainWindow extends JFrame {

    private final DispatchEngine engine;
    private final TablePanel emergencies;
    private final TablePanel requests;
    private final TablePanel vehicles;
    private final TextPanel route;
    private final TextPanel loading;
    private final BuildingSearchPanel buildings;
    private final TextPanel log;
    private final JLabel time;
    private final JLabel lastAction;
    private int nextIncident = 1;
    private int nextRequest = 1;

    public MainWindow(DispatchEngine engine) {
        this.engine = engine;
        setTitle("CLEDE - Campus dispatch");
        setSize(1440, 780);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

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
        time = new JLabel();
        lastAction = new JLabel();

        emergencies.getButton().addActionListener(e -> act(() -> engine.dispatchNextEmergency()));
        requests.getButton().addActionListener(e -> act(() -> engine.processNextRequest()));
        vehicles.getButton().addActionListener(e -> act(this::setStatus));
        buildings.getSearchButton().addActionListener(e -> act(this::searchBuildings));

        setJMenuBar(createMenuBar());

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

        loading.setText("Press Load van to plan a van's load.");
        searchBuildings();
        refresh();
    }

    private JMenuBar createMenuBar() {
        JMenuBar bar = new JMenuBar();

        JMenu file = menu(bar, "File");
        JMenuItem exit = new JMenuItem("Exit");
        exit.setFont(Theme.UI);
        exit.addActionListener(e -> System.exit(0));
        file.add(exit);

        JMenu dispatch = menu(bar, "Dispatch");
        item(dispatch, "Report incident", this::reportIncident);
        item(dispatch, "Dispatch next", () -> engine.dispatchNextEmergency());
        item(dispatch, "Submit request", this::submitRequest);
        item(dispatch, "Process next request", () -> engine.processNextRequest());

        JMenu roads = menu(bar, "Roads");
        item(roads, "Block road", this::blockRoad);
        item(roads, "Unblock road", this::unblockRoad);

        JMenu planning = menu(bar, "Planning");
        item(planning, "Load van", this::loadVan);
        item(planning, "Plan shifts", this::planShifts);

        return bar;
    }

    private JMenu menu(JMenuBar bar, String name) {
        JMenu menu = new JMenu(name);
        menu.setFont(Theme.UI);
        bar.add(menu);
        return menu;
    }

    private void item(JMenu menu, String text, Runnable action) {
        JMenuItem item = new JMenuItem(text);
        item.setFont(Theme.UI);
        item.addActionListener(e -> act(action));
        menu.add(item);
    }

    private JPanel createToolbar() {
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setBackground(Theme.WHITE);

        JButton advance = Theme.primaryButton("Advance +5 min");
        advance.addActionListener(e -> act(engine::advanceTime));
        left.add(advance);
        toolButton(left, "Undo", engine::undo);
        toolButton(left, "Redo", engine::redo);
        toolButton(left, "Report incident", this::reportIncident);
        toolButton(left, "Submit request", this::submitRequest);
        toolButton(left, "Block road", this::blockRoad);
        toolButton(left, "Load van", this::loadVan);
        toolButton(left, "Plan shifts", this::planShifts);

        time.setFont(Theme.MONO);
        time.setForeground(Theme.BLUE);

        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setBackground(Theme.WHITE);
        toolbar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
                BorderFactory.createEmptyBorder(10, 4, 10, 12)));
        toolbar.add(left, BorderLayout.WEST);
        lastAction.setFont(Theme.UI);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 0));
        right.setBackground(Theme.WHITE);
        right.add(lastAction);
        right.add(time);
        toolbar.add(right, BorderLayout.EAST);
        return toolbar;
    }

    private void toolButton(JPanel bar, String text, Runnable action) {
        JButton b = Theme.button(text);
        b.addActionListener(e -> act(action));
        bar.add(b);
    }

    private void act(Runnable action) {
        try {
            action.run();
        } catch (RuntimeException ex) {
            engine.log(LogType.ERROR, "Invalid input: " + ex.getMessage());
        }
        refresh();
    }

    private String[] ask(String title, String[] labels, Object[] inputs) {
        JPanel form = new JPanel(new GridLayout(labels.length, 2, 8, 8));
        JComponent[] fields = new JComponent[labels.length];
        for (int i = 0; i < labels.length; i++) {
            JLabel label = new JLabel(labels[i]);
            label.setFont(Theme.UI);
            if (inputs[i] instanceof String[]) {
                fields[i] = new JComboBox<>((String[]) inputs[i]);
            } else {
                fields[i] = new JTextField((String) inputs[i], 14);
            }
            fields[i].setFont(Theme.MONO);
            form.add(label);
            form.add(fields[i]);
        }
        int choice = JOptionPane.showConfirmDialog(this, form, title,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (choice != JOptionPane.OK_OPTION) {
            return null;
        }
        String[] result = new String[labels.length];
        for (int i = 0; i < labels.length; i++) {
            if (fields[i] instanceof JComboBox) {
                result[i] = String.valueOf(((JComboBox<?>) fields[i]).getSelectedItem());
            } else {
                result[i] = ((JTextField) fields[i]).getText().trim();
            }
        }
        return result;
    }

    private String[] vehicleIds(VehicleType type) {
        Vehicle[] all = engine.getRoster().findAll();
        int count = 0;
        for (Vehicle v : all) {
            if (type == null || v.getType() == type) {
                count++;
            }
        }
        String[] ids = new String[count];
        int i = 0;
        for (Vehicle v : all) {
            if (type == null || v.getType() == type) {
                ids[i++] = v.getId();
            }
        }
        return ids;
    }

    private void reportIncident() {
        String[] in = ask("Report incident",
                new String[] {"Id", "Type", "Building", "Urgency (1 = critical)"},
                new Object[] {String.format("E%03d", nextIncident),
                        new String[] {"MEDICAL", "FIRE", "SECURITY"}, "203",
                        new String[] {"1", "2", "3", "4", "5"}});
        if (in == null) {
            return;
        }
        if (engine.reportIncident(in[0], IncidentType.valueOf(in[1]),
                Integer.parseInt(in[2]), Integer.parseInt(in[3]))) {
            nextIncident++;
        }
    }

    private void submitRequest() {
        String[] in = ask("Submit request",
                new String[] {"Id", "Type", "Building", "Parcel (empty for maintenance)"},
                new Object[] {String.format("R%03d", nextRequest),
                        new String[] {"DELIVERY", "MAINTENANCE"}, "201", "P001"});
        if (in == null) {
            return;
        }
        String parcel = in[3].isEmpty() ? null : in[3];
        if (engine.submitRequest(in[0], RequestType.valueOf(in[1]),
                Integer.parseInt(in[2]), parcel)) {
            nextRequest++;
        }
    }

    private void setStatus() {
        String[] in = ask("Set vehicle status",
                new String[] {"Vehicle", "Status"},
                new Object[] {vehicleIds(null), new String[] {"AVAILABLE", "BUSY", "OFFLINE"}});
        if (in == null) {
            return;
        }
        engine.setVehicleStatus(in[0], VehicleStatus.valueOf(in[1]));
    }

    private void blockRoad() {
        String[] in = ask("Block road", new String[] {"From building", "To building"},
                new String[] {"101", "106"});
        if (in == null) {
            return;
        }
        engine.blockRoad(Integer.parseInt(in[0]), Integer.parseInt(in[1]));
    }

    private void unblockRoad() {
        String[] in = ask("Unblock road", new String[] {"From building", "To building"},
                new String[] {"101", "106"});
        if (in == null) {
            return;
        }
        engine.unblockRoad(Integer.parseInt(in[0]), Integer.parseInt(in[1]));
    }

    private void loadVan() {
        String[] in = ask("Load van", new String[] {"Van"},
                new Object[] {vehicleIds(VehicleType.VAN)});
        if (in == null) {
            return;
        }
        Parcel[] chosen = engine.loadVan(in[0]);
        Vehicle van = engine.getRoster().findById(in[0]);
        if (van == null || chosen.length == 0) {
            loading.setText("No parcels loaded for " + in[0] + ".");
            return;
        }
        String ids = "";
        int weight = 0;
        int volume = 0;
        int value = 0;
        for (Parcel p : chosen) {
            ids += p.getId() + " ";
            weight += p.getWeight();
            volume += p.getVolume();
            value += p.getPriority();
        }
        loading.setText("van     " + van.getId()
                + "\nloaded  " + ids.trim()
                + "\nused    " + weight + " / " + van.getMaxWeight() + " kg, "
                + volume + " / " + van.getMaxVolume() + " units"
                + "\nvalue   " + value);
    }

    private void planShifts() {
        String[] in = ask("Plan shifts", new String[] {"Shifts (vehicle start end; ...)"},
                new String[] {"V01 0 60; V01 30 90; V01 70 120; V04 0 45; V04 40 80; V04 50 100"});
        if (in == null) {
            return;
        }
        String[] parts = in[0].split(";");
        Shift[] candidates = new Shift[parts.length];
        for (int i = 0; i < parts.length; i++) {
            String[] p = parts[i].trim().split("\\s+");
            candidates[i] = new Shift(p[0], Integer.parseInt(p[1]), Integer.parseInt(p[2]));
        }
        Shift[] planned = engine.planShifts(candidates);
        String text = "";
        for (Shift s : planned) {
            text += s + "\n";
        }
        JOptionPane.showMessageDialog(this, "Planned shifts:\n" + text, "Plan shifts",
                JOptionPane.PLAIN_MESSAGE);
    }

    private void searchBuildings() {
        Building[] found = engine.findBuildingsInRange(
                Integer.parseInt(buildings.getFrom()), Integer.parseInt(buildings.getTo()));
        String text = "";
        for (Building b : found) {
            text += b.getId() + " " + b.getName() + "\n";
        }
        buildings.showResult(found.length == 0 ? "No buildings in this range." : text);
    }

    private void refresh() {
        time.setText("time = " + engine.now() + " min");

        emergencies.clear();
        Incident incident = engine.getEmergencyDispatcher().peekNext();
        if (incident != null) {
            emergencies.addRow(incident.getId(), incident.getType(), incident.getBuildingId(),
                    incident.getUrgency(), incident.getPriority());
        }
        emergencies.setInfo(engine.getEmergencyDispatcher().size() + " waiting");

        requests.clear();
        Request request = engine.getRequestQueue().peek();
        if (request != null) {
            requests.addRow(request.getId(), request.getType(), request.getBuildingId(),
                    request.getParcelId() == null ? "-" : request.getParcelId());
        }
        requests.setInfo(engine.getRequestQueue().size() + " waiting");

        vehicles.clear();
        for (Vehicle v : engine.getRoster().findAll()) {
            vehicles.addRow(v.getId(), v.getType(), v.getStatus(), v.getLocationId());
        }

        Job[] jobs = engine.getActiveJobs();
        String routes = "";
        for (Job job : jobs) {
            routes += job.getVehicleId() + " -> " + job.describeTask() + "\n  "
                    + job.getRoute() + ", ends at t=" + job.getEndTime() + "\n";
        }
        route.setText(jobs.length == 0 ? "No active jobs." : routes);

        LogEntry[] entries = engine.getAuditLog().findAll();
        String lines = "";
        for (LogEntry entry : entries) {
            lines += entry + "\n";
        }
        log.setText(lines);

        if (entries.length > 0) {
            LogEntry last = entries[entries.length - 1];
            lastAction.setText(last.getMessage());
            lastAction.setForeground(last.getType() == LogType.ERROR ? Theme.RED : Theme.BLUE);
        }
    }
}
