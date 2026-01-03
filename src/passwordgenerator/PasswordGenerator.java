package passwordgenerator;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Main entry point for SafePass.
 */
public class PasswordGenerator {
    public static void main(String[] args) {
        // Use system look and feel or cross-platform
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Fallback to default
        }

        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
