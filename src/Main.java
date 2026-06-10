import ui.LibraryMainFrame;
import ui.theme.Theme;

import javax.swing.*;

/**
 * Application entry point.
 * Sets up global UI defaults and launches the main frame on the Event Dispatch Thread.
 */
public class Main {
    public static void main(String[] args) {
        // Apply system rendering hints for crisp text on Windows
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        SwingUtilities.invokeLater(() -> {
            try {
                // Use cross-platform LaF as a base (we override everything anyway)
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception e) {
                // Ignore – will still work fine
            }

            Theme.applyGlobalDefaults();
            new LibraryMainFrame();
        });
    }
}
