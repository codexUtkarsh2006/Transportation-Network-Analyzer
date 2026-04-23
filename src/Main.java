import javax.swing.SwingUtilities;

/**
 * Entry point for the Transportation Network Application.
 * All Swing UI must be created on the Event Dispatch Thread (EDT).
 */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(MainFrame::new);
    }
}
