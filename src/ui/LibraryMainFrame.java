package ui;

import storage.StorageManager;
import ui.screens.LoginScreen;
import ui.screens.DashboardScreen;
import ui.theme.Theme;

import javax.swing.*;
import java.awt.*;

/**
 * Top-level application window. Manages the transition between
 * the LoginScreen and the DashboardScreen.
 */
public class LibraryMainFrame extends JFrame {

    private LoginScreen loginScreen;
    private DashboardScreen dashboardScreen;
    private StorageManager storage;

    public LibraryMainFrame() {
        super("Library Management System");
        storage = StorageManager.getInstance();
        initFrame();
        showLogin();
    }

    private void initFrame() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 750);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);
        getContentPane().setBackground(Theme.BG_BASE);
    }

    private void showLogin() {
        loginScreen = new LoginScreen(this::showDashboard);
        setContentPane(loginScreen);
        revalidate();
        repaint();
        setVisible(true);
    }

    private void showDashboard() {
        dashboardScreen = new DashboardScreen(storage);
        setContentPane(dashboardScreen);
        dashboardScreen.refreshStats();
        revalidate();
        repaint();
    }
}
