import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
/**
 * Main application window.
 * Contains the graph canvas on the left and a control panel on the right.
 */
public class MainFrame extends JFrame {
    private final Graph graph = new Graph();
    private final GraphPanel graphPanel = new GraphPanel(graph);
    private final JTextArea outputArea = new JTextArea(20, 30);
    public MainFrame() {
        setTitle("Transportation Network Analyzer");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1200, 700);
        setLayout(new BorderLayout());

        graphPanel.setMainFrame(this);
        graphPanel.setPreferredSize(new Dimension(780, 650));
        // ── Right control panel ──
        JPanel controlPanel = new JPanel();
        controlPanel.setLayout(new BoxLayout(controlPanel, BoxLayout.Y_AXIS));
        controlPanel.setBackground(new Color(45, 45, 58));
        controlPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Title
        JLabel title = new JLabel("Transportation Network");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 16));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        controlPanel.add(title);
        controlPanel.add(Box.createVerticalStrut(10));

        // ── Buttons ──
        controlPanel.add(makeSectionLabel("── Network Builder ──"));
        controlPanel.add(makeButton("➕ Add City",       e -> addCity()));
        controlPanel.add(makeButton("➖ Remove City",    e -> removeCity()));
        controlPanel.add(makeButton("🔗 Add Road",       e -> addRoad()));
        controlPanel.add(makeButton("✂️ Remove Road",    e -> removeRoad()));
        controlPanel.add(Box.createVerticalStrut(10));
        controlPanel.add(makeSectionLabel("── Algorithms ──"));
        controlPanel.add(makeButton("📍 Shortest Paths (Dijkstra)", e -> runDijkstra()));
        controlPanel.add(makeButton("🔍 BFS Traversal",             e -> runBFS()));
        controlPanel.add(makeButton("🌐 Reachability Check",        e -> runReachability()));
        controlPanel.add(makeButton("🌳 Min Cost Network (Prim's)", e -> runPrims()));
        controlPanel.add(Box.createVerticalStrut(10));
        controlPanel.add(makeButton("🗑️ Clear Highlights",          e -> {
            graphPanel.clearHighlights();
            outputArea.setText("Highlights cleared.\n");
        }));
        controlPanel.add(makeButton("🔄 Reset All",                 e -> resetAll()));
        controlPanel.add(Box.createVerticalStrut(10));
        controlPanel.add(makeSectionLabel("── Output ──"));
        // Output text area
        outputArea.setEditable(false);
        outputArea.setBackground(new Color(30, 30, 40));
        outputArea.setForeground(new Color(180, 255, 180));
        outputArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scroll = new JScrollPane(outputArea);
        scroll.setPreferredSize(new Dimension(350, 250));
        scroll.setMaximumSize(new Dimension(350, 250));
        controlPanel.add(scroll);

        add(graphPanel, BorderLayout.CENTER);
        add(controlPanel, BorderLayout.EAST);

        loadSampleNetwork(); // Load 5 cities by default
        setLocationRelativeTo(null);
        setVisible(true);
    }

    // ─── Button factory ────────────────────────────────────────

    private JButton makeButton(String text, ActionListener action) {
        JButton btn = new JButton(text);
        btn.addActionListener(action);
        btn.setMaximumSize(new Dimension(300, 36));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setBackground(new Color(60, 90, 140));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JLabel makeSectionLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setForeground(new Color(150, 180, 220));
        lbl.setFont(new Font("Arial", Font.BOLD, 12));
        lbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        return lbl;
    }

    // ─── Sample network (5 cities preloaded) ──────────────────
    private void loadSampleNetwork() {
        graph.addCity("Delhi",   200, 150);
        graph.addCity("Mumbai",  150, 380);
        graph.addCity("Chennai", 400, 480);
        graph.addCity("Kolkata", 580, 180);
        graph.addCity("Jaipur",  300, 300);
        graph.addRoad("Delhi",   "Mumbai",  1400);
        graph.addRoad("Delhi",   "Kolkata", 1500);
        graph.addRoad("Delhi",   "Jaipur",   280);
        graph.addRoad("Mumbai",  "Chennai",  1330);
        graph.addRoad("Chennai", "Kolkata",  1650);
        graph.addRoad("Jaipur",  "Mumbai",   1150);
        graph.addRoad("Jaipur",  "Chennai",  1450);
        outputArea.setText("✅ Sample network loaded with 5 cities.\n" +
                "You can drag cities to reposition them.\n");
        graphPanel.repaint();
    }
    // ─── Network builder actions ───────────────────────────────
    private void addCity() {
        String name = JOptionPane.showInputDialog(this,
                "Enter city name:", "Add City", JOptionPane.PLAIN_MESSAGE);
        if (name == null || name.trim().isEmpty()) return;
        if (graph.getCityByName(name.trim()) != null) {
            showError("City '" + name + "' already exists!");
            return;
        }
        // Place at a random position on the canvas
        int x = 100 + (int)(Math.random() * 580);
        int y = 80  + (int)(Math.random() * 480);
        graph.addCity(name.trim(), x, y);
        outputArea.setText("✅ City '" + name.trim() + "' added.\n");
        graphPanel.repaint();
    }

    private void removeCity() {
        String name = JOptionPane.showInputDialog(this,
                "Enter city name to remove:", "Remove City", JOptionPane.PLAIN_MESSAGE);
        if (name == null || name.trim().isEmpty()) return;
        if (graph.getCityByName(name.trim()) == null) {
            showError("City not found!"); return;
        }
        graph.removeCity(name.trim());
        graphPanel.clearHighlights();
        outputArea.setText("🗑️ City '" + name.trim() + "' and its roads removed.\n");
        graphPanel.repaint();
    }

    private void addRoad() {
        if (graph.cities.size() < 2) {
            showError("Need at least 2 cities to add a road."); return;
        }
        JTextField fromField = new JTextField();
        JTextField toField   = new JTextField();
        JTextField distField = new JTextField();
        Object[] fields = {
                "From city:", fromField,
                "To city:",   toField,
                "Distance:",  distField
        };
        int result = JOptionPane.showConfirmDialog(this, fields,
                "Add Road", JOptionPane.OK_CANCEL_OPTION);
        if (result != JOptionPane.OK_OPTION) return;

        String from = fromField.getText().trim();
        String to   = toField.getText().trim();
        int dist;
        try {
            dist = Integer.parseInt(distField.getText().trim());
            if (dist <= 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            showError("Invalid distance. Enter a positive integer."); return;
        }

        if (!graph.addRoad(from, to, dist)) {
            showError("Could not add road. Check city names or duplicate road."); return;
        }
        outputArea.setText("✅ Road added: " + from + " ↔ " + to +
                " [" + dist + " km]\n");
        graphPanel.repaint();
    }

    private void removeRoad() {
        JTextField fromField = new JTextField();
        JTextField toField   = new JTextField();
        Object[] fields = { "From city:", fromField, "To city:", toField };
        int result = JOptionPane.showConfirmDialog(this, fields,
                "Remove Road", JOptionPane.OK_CANCEL_OPTION);
        if (result != JOptionPane.OK_OPTION) return;
        graph.removeRoad(fromField.getText().trim(), toField.getText().trim());
        graphPanel.clearHighlights();
        outputArea.setText("✂️ Road removed.\n");
        graphPanel.repaint();
    }

    // ─── Algorithm actions ──────────────────────────────────────

    private void runDijkstra() {
        City source = pickSourceCity(); if (source == null) return;
        graphPanel.clearHighlights();

        graph.runDijkstra(source);
        graph.runBFS(source); // BFS for traversal order

        // Color source orange
        graphPanel.cityColors.put(source, GraphPanel.SOURCE_COLOR);

        StringBuilder sb = new StringBuilder();
        sb.append("📍 Shortest paths from [").append(source.name).append("]:\n");
        sb.append("─────────────────────────────\n");

        for (City c : graph.cities) {
            int d = graph.shortestDistances.get(c);
            if (c == source) continue;
            if (d == Integer.MAX_VALUE) {
                sb.append("  → ").append(c.name).append(": ∞ (unreachable)\n");
                graphPanel.cityColors.put(c, GraphPanel.UNREACHABLE_COLOR);
            } else {
                sb.append(String.format("  → %-12s : %d km%n", c.name, d));
            }
        }

        outputArea.setText(sb.toString());
        graphPanel.repaint();
    }

    private void runBFS() {
        City source = pickSourceCity(); if (source == null) return;
        graphPanel.clearHighlights();
        graph.runBFS(source);

        graphPanel.cityColors.put(source, GraphPanel.SOURCE_COLOR);

        // Color visited cities with gradient shades
        Color[] palette = {
                new Color(60, 160, 60),
                new Color(100, 200, 80),
                new Color(150, 220, 100),
                new Color(200, 230, 120)
        };

        StringBuilder sb = new StringBuilder();
        sb.append("🔍 BFS Traversal from [").append(source.name).append("]:\n");
        sb.append("─────────────────────────────\n");
        for (int i = 0; i < graph.bfsOrder.size(); i++) {
            City c = graph.bfsOrder.get(i);
            sb.append("  Step ").append(i + 1).append(": ").append(c.name).append("\n");
            if (c != source)
                graphPanel.cityColors.put(c, palette[Math.min(i, palette.length - 1)]);
        }

        outputArea.setText(sb.toString());
        graphPanel.repaint();
    }

    private void runReachability() {
        City source = pickSourceCity(); if (source == null) return;
        graphPanel.clearHighlights();
        graph.runBFS(source);

        graphPanel.cityColors.put(source, GraphPanel.SOURCE_COLOR);

        StringBuilder sb = new StringBuilder();
        sb.append("🌐 Reachability from [").append(source.name).append("]:\n");
        sb.append("─────────────────────────────\n");

        boolean allReachable = true;
        for (City c : graph.cities) {
            if (c == source) continue;
            if (graph.reachableCities.contains(c)) {
                sb.append("  ✅ ").append(c.name).append(": REACHABLE\n");
                graphPanel.cityColors.put(c, new Color(50, 200, 100));
            } else {
                sb.append("  ❌ ").append(c.name).append(": UNREACHABLE\n");
                graphPanel.cityColors.put(c, GraphPanel.UNREACHABLE_COLOR);
                allReachable = false;
            }
        }

        sb.append("─────────────────────────────\n");
        sb.append(allReachable
                ? "✅ All cities are reachable!\n"
                : "⚠️  Some cities are NOT reachable.\n");

        outputArea.setText(sb.toString());
        graphPanel.repaint();
    }

    private void runPrims() {
        if (graph.cities.isEmpty()) { showError("No cities in network."); return; }
        graphPanel.clearHighlights();

        City source = graph.cities.get(0);
        graph.runPrims(source);

        // Highlight MST roads in green
        for (Road r : graph.mstEdges)
            graphPanel.highlightedRoads.add(r);

        StringBuilder sb = new StringBuilder();
        sb.append("🌳 Minimum Cost Network (Prim's MST):\n");
        sb.append("─────────────────────────────\n");
        for (Road r : graph.mstEdges)
            sb.append(String.format("  %s ↔ %-12s : %d km%n",
                    r.from.name, r.to.name, r.distance));
        sb.append("─────────────────────────────\n");
        sb.append("  Total Cost: ").append(graph.mstTotalCost).append(" km\n");

        if (graph.mstEdges.size() < graph.cities.size() - 1)
            sb.append("  ⚠️ Network is disconnected. MST spans only reachable cities.\n");

        outputArea.setText(sb.toString());
        graphPanel.repaint();
    }

    // ─── Helpers ────────────────────────────────────────────────

    private City pickSourceCity() {
        if (graph.cities.isEmpty()) { showError("No cities in network."); return null; }
        String name = JOptionPane.showInputDialog(this,
                "Enter source city name:", "Select Source", JOptionPane.PLAIN_MESSAGE);
        if (name == null || name.trim().isEmpty()) return null;
        City c = graph.getCityByName(name.trim());
        if (c == null) { showError("City not found: " + name); return null; }
        return c;
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void resetAll() {
        graph.cities.clear();
        graph.roads.clear();
        graphPanel.clearHighlights();
        outputArea.setText("🔄 Network reset.\n");
        graphPanel.repaint();
    }
}