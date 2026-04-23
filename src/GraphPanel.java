import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;
/**
 * The visual canvas where cities and roads are drawn.
 * Handles mouse clicks to add/move cities interactively.
 */
public class GraphPanel extends JPanel {
    private final Graph graph;
    private MainFrame mainFrame;
    // Track which city is being dragged
    private City draggingCity = null;

    // Highlight settings (set by algorithms)
    Set<Road> highlightedRoads = new HashSet<>();  // Roads to draw in a special color
    Map<City, Color> cityColors = new HashMap<>(); // City color overrides

    // Color scheme
    static final Color CITY_COLOR       = new Color(70, 130, 200);
    static final Color ROAD_COLOR       = new Color(180, 180, 180);
    static final Color MST_COLOR        = new Color(50, 200, 100);
    static final Color UNREACHABLE_COLOR= new Color(220, 80, 80);
    static final Color SOURCE_COLOR     = new Color(255, 165, 0);
    static final int   CITY_RADIUS      = 22;

    public GraphPanel(Graph graph) {
        this.graph = graph;
        setBackground(new Color(30, 30, 40)); // Dark background for better visibility

        // ── Mouse click: add city ──
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                // Check if user clicked ON an existing city (for dragging)
                for (City c : graph.cities) {
                    int dx = c.x - e.getX();
                    int dy = c.y - e.getY();
                    if (dx * dx + dy * dy <= CITY_RADIUS * CITY_RADIUS) {
                        draggingCity = c;
                        return;
                    }
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                draggingCity = null;
            }
        });

        // ── Mouse drag: move city ──
        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                if (draggingCity != null) {
                    draggingCity.x = e.getX();
                    draggingCity.y = e.getY();
                    repaint();
                }
            }
        });
    }

    public void setMainFrame(MainFrame mf) {
        this.mainFrame = mf;
    }

    /**
     * Main drawing method — called automatically whenever repaint() is called.
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        // Enable smooth rendering
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        drawRoads(g2);
        drawCities(g2);
    }

    private void drawRoads(Graphics2D g2) {
        for (Road road : graph.roads) {
            // MST roads draw in green, others in grey
            if (highlightedRoads.contains(road)) {
                g2.setColor(MST_COLOR);
                g2.setStroke(new BasicStroke(3f));
            } else {
                g2.setColor(ROAD_COLOR);
                g2.setStroke(new BasicStroke(1.5f));
            }

            g2.drawLine(road.from.x, road.from.y, road.to.x, road.to.y);

            // Draw distance label at midpoint
            int mx = (road.from.x + road.to.x) / 2;
            int my = (road.from.y + road.to.y) / 2;
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Arial", Font.BOLD, 12));
            g2.drawString(String.valueOf(road.distance), mx + 4, my - 4);
        }
    }

    private void drawCities(Graphics2D g2) {
        for (City city : graph.cities) {
            // Pick color based on algorithm result
            Color color = cityColors.getOrDefault(city, CITY_COLOR);

            // Draw circle
            g2.setColor(color);
            g2.fillOval(city.x - CITY_RADIUS, city.y - CITY_RADIUS,
                    CITY_RADIUS * 2, CITY_RADIUS * 2);

            // Draw border
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(2f));
            g2.drawOval(city.x - CITY_RADIUS, city.y - CITY_RADIUS,
                    CITY_RADIUS * 2, CITY_RADIUS * 2);

            // City name
            g2.setFont(new Font("Arial", Font.BOLD, 12));
            FontMetrics fm = g2.getFontMetrics();
            int tw = fm.stringWidth(city.name);
            g2.drawString(city.name, city.x - tw / 2, city.y + 5);
        }
    }

    /** Clear all algorithm highlights */
    public void clearHighlights() {
        highlightedRoads.clear();
        cityColors.clear();
        repaint();
    }
}