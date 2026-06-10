package ui.screens;

import storage.StorageManager;
import ui.components.*;
import ui.theme.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;

/**
 * Main dashboard screen with a collapsible sidebar, animated stat cards,
 * and a CardLayout content area switching between all management screens.
 */
public class DashboardScreen extends JPanel {

    private StorageManager storage;
    private JPanel contentArea;
    private CardLayout cardLayout;

    private JButton selectedNavBtn = null;

    // Screens (lazy init)
    private BookManagementScreen bookScreen;
    private StudentManagementScreen studentScreen;
    private IssueReturnScreen issueReturnScreen;
    private ReportScreen reportScreen;

    // Stat cards
    private ModernCard totalBooksCard;
    private ModernCard issuedCard;
    private ModernCard availableCard;
    private ModernCard studentsCard;

    // Nav section names
    private static final String SCREEN_BOOKS    = "BOOKS";
    private static final String SCREEN_STUDENTS = "STUDENTS";
    private static final String SCREEN_ISSUE    = "ISSUE";
    private static final String SCREEN_REPORTS  = "REPORTS";
    private static final String SCREEN_DASH     = "DASHBOARD";

    public DashboardScreen(StorageManager storage) {
        this.storage = storage;
        setLayout(new BorderLayout());
        setBackground(Theme.BG_BASE);

        add(buildSidebar(), BorderLayout.WEST);
        add(buildMainArea(), BorderLayout.CENTER);

        // Start on dashboard home
        showScreen(SCREEN_DASH);
        refreshStats();
    }

    // ─── SIDEBAR ─────────────────────────────────────────────────────────────────

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(Theme.BG_MANTLE);
                g2.fillRect(0, 0, getWidth(), getHeight());
                // Right border
                g2.setColor(Theme.BORDER);
                g2.setStroke(new BasicStroke(1f));
                g2.drawLine(getWidth() - 1, 0, getWidth() - 1, getHeight());
                g2.dispose();
            }
        };
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setPreferredSize(new Dimension(Theme.NAV_WIDTH, 0));
        sidebar.setOpaque(false);

        // Logo area
        JPanel logoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 16));
        logoPanel.setOpaque(false);
        JLabel logoIcon = new JLabel("\uD83D\uDCDA"); // 📚
        logoIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 26));
        JLabel logoText = new JLabel("LibraryMS");
        logoText.setFont(Theme.FONT_HEADING);
        logoText.setForeground(Theme.TEXT_PRIMARY);
        logoPanel.add(logoIcon);
        logoPanel.add(logoText);

        // Separator
        JSeparator sep1 = new JSeparator();
        sep1.setForeground(Theme.BORDER);
        sep1.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));

        // Nav section label
        JLabel navLabel = makeSectionLabel("NAVIGATION");

        // Nav buttons
        JButton dashBtn      = makeNavButton("\u2302  Dashboard",   SCREEN_DASH);
        JButton booksBtn     = makeNavButton("\uD83D\uDCD6  Books",        SCREEN_BOOKS);
        JButton studentsBtn  = makeNavButton("\uD83C\uDF93  Students",     SCREEN_STUDENTS);
        JButton issueBtn     = makeNavButton("\uD83D\uDD04  Issue / Return", SCREEN_ISSUE);
        JButton reportsBtn   = makeNavButton("\uD83D\uDCCA  Reports",      SCREEN_REPORTS);

        // Bottom section
        JSeparator sep2 = new JSeparator();
        sep2.setForeground(Theme.BORDER);
        sep2.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));

        JLabel adminLabel = new JLabel("  Logged in as Admin");
        adminLabel.setFont(Theme.FONT_SMALL);
        adminLabel.setForeground(Theme.TEXT_DISABLED);
        adminLabel.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 8));

        sidebar.add(logoPanel);
        sidebar.add(sep1);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(navLabel);
        sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(dashBtn);
        sidebar.add(booksBtn);
        sidebar.add(studentsBtn);
        sidebar.add(issueBtn);
        sidebar.add(reportsBtn);
        sidebar.add(Box.createVerticalGlue());
        sidebar.add(sep2);
        sidebar.add(adminLabel);

        // Select dashboard by default
        setNavSelected(dashBtn);
        return sidebar;
    }

    private JButton makeNavButton(String text, String screenKey) {
        JButton btn = new JButton(text) {
            boolean hovered = false;
            boolean selected = false;

            {
                setOpaque(false);
                setContentAreaFilled(false);
                setBorderPainted(false);
                setFocusPainted(false);
                setFont(Theme.FONT_NAV);
                setForeground(Theme.TEXT_SECONDARY);
                setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                setHorizontalAlignment(SwingConstants.LEFT);
                setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
                setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

                addMouseListener(new MouseAdapter() {
                    @Override public void mouseEntered(MouseEvent e) { hovered = true; repaint(); }
                    @Override public void mouseExited(MouseEvent e) { hovered = false; repaint(); }
                });

                addActionListener(e -> {
                    showScreen(screenKey);
                    setNavSelected(this);
                });

                putClientProperty("selected", false);
            }

            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                boolean sel = Boolean.TRUE.equals(getClientProperty("selected"));
                int w = getWidth(), h = getHeight();

                if (sel) {
                    // Selected pill highlight
                    g2.setColor(new Color(137, 180, 250, 30));
                    g2.fill(new RoundRectangle2D.Float(8, 3, w - 16, h - 6, 10, 10));
                    // Left indicator bar
                    g2.setColor(Theme.ACCENT);
                    g2.fillRoundRect(0, 8, 3, h - 16, 3, 3);
                    setForeground(Theme.ACCENT);
                } else if (hovered) {
                    g2.setColor(new Color(255, 255, 255, 12));
                    g2.fill(new RoundRectangle2D.Float(8, 3, w - 16, h - 6, 10, 10));
                    setForeground(Theme.TEXT_PRIMARY);
                } else {
                    setForeground(Theme.TEXT_SECONDARY);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        return btn;
    }

    private void setNavSelected(JButton btn) {
        if (selectedNavBtn != null) {
            selectedNavBtn.putClientProperty("selected", false);
            selectedNavBtn.repaint();
        }
        btn.putClientProperty("selected", true);
        btn.repaint();
        selectedNavBtn = btn;
    }

    private JLabel makeSectionLabel(String text) {
        JLabel lbl = new JLabel("  " + text);
        lbl.setFont(Theme.FONT_SMALL.deriveFont(Font.BOLD, 10f));
        lbl.setForeground(Theme.TEXT_DISABLED);
        lbl.setBorder(BorderFactory.createEmptyBorder(8, 12, 4, 12));
        lbl.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        return lbl;
    }

    // ─── MAIN CONTENT AREA ───────────────────────────────────────────────────────

    private JPanel buildMainArea() {
        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(Theme.BG_BASE);

        // Top bar
        main.add(buildTopBar(), BorderLayout.NORTH);

        // Card layout content switcher
        cardLayout = new CardLayout();
        contentArea = new JPanel(cardLayout);
        contentArea.setBackground(Theme.BG_BASE);

        // Dashboard home (stat cards)
        contentArea.add(buildDashboardHome(), SCREEN_DASH);

        // Lazy-load screens on first use
        bookScreen = new BookManagementScreen(storage, this::refreshStats);
        studentScreen = new StudentManagementScreen(storage, this::refreshStats);
        issueReturnScreen = new IssueReturnScreen(storage, this::refreshStats);
        reportScreen = new ReportScreen(storage);

        contentArea.add(bookScreen, SCREEN_BOOKS);
        contentArea.add(studentScreen, SCREEN_STUDENTS);
        contentArea.add(issueReturnScreen, SCREEN_ISSUE);
        contentArea.add(reportScreen, SCREEN_REPORTS);

        main.add(contentArea, BorderLayout.CENTER);
        return main;
    }

    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(Theme.BG_BASE);
                g.fillRect(0, 0, getWidth(), getHeight());
                g.setColor(Theme.BORDER);
                g.drawLine(0, getHeight() - 1, getWidth(), getHeight() - 1);
            }
        };
        bar.setOpaque(false);
        bar.setPreferredSize(new Dimension(0, 60));
        bar.setBorder(BorderFactory.createEmptyBorder(0, 24, 0, 24));

        JLabel titleLbl = new JLabel("Library Management System");
        titleLbl.setFont(Theme.FONT_HEADING);
        titleLbl.setForeground(Theme.TEXT_PRIMARY);

        JLabel dateLbl = new JLabel(java.time.LocalDate.now().toString() + "  |  Admin");
        dateLbl.setFont(Theme.FONT_SMALL);
        dateLbl.setForeground(Theme.TEXT_SECONDARY);

        bar.add(titleLbl, BorderLayout.WEST);
        bar.add(dateLbl, BorderLayout.EAST);
        return bar;
    }

    private JPanel buildDashboardHome() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Theme.BG_BASE);
        panel.setBorder(BorderFactory.createEmptyBorder(28, 28, 28, 28));

        // Header
        JLabel header = new JLabel("Dashboard Overview");
        header.setFont(Theme.FONT_HEADING);
        header.setForeground(Theme.TEXT_PRIMARY);
        JLabel sub = new JLabel("Welcome back, Admin. Here's what's happening.");
        sub.setFont(Theme.FONT_BODY);
        sub.setForeground(Theme.TEXT_SECONDARY);

        JPanel headerPanel = new JPanel();
        headerPanel.setOpaque(false);
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.add(header);
        headerPanel.add(Box.createVerticalStrut(4));
        headerPanel.add(sub);

        // Stat cards grid
        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 16, 0));
        statsPanel.setOpaque(false);
        statsPanel.setPreferredSize(new Dimension(0, 120));

        totalBooksCard  = new ModernCard("Total Books",    "0", "In the library", Theme.ACCENT);
        issuedCard      = new ModernCard("Issued",         "0", "Currently issued", Theme.WARNING);
        availableCard   = new ModernCard("Available",      "0", "Ready to issue", Theme.SUCCESS);
        studentsCard    = new ModernCard("Students",       "0", "Registered", Theme.INFO);

        statsPanel.add(totalBooksCard);
        statsPanel.add(issuedCard);
        statsPanel.add(availableCard);
        statsPanel.add(studentsCard);

        // Quick actions
        JPanel quickPanel = new JPanel();
        quickPanel.setOpaque(false);
        quickPanel.setLayout(new BoxLayout(quickPanel, BoxLayout.Y_AXIS));

        JLabel qLabel = new JLabel("Quick Actions");
        qLabel.setFont(Theme.FONT_SUBHEAD);
        qLabel.setForeground(Theme.TEXT_PRIMARY);

        JPanel actionBtns = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        actionBtns.setOpaque(false);

        ModernButton addBookBtn  = new ModernButton("+ Add Book");
        ModernButton addStudBtn  = new ModernButton("+ Add Student");
        ModernButton issueBtn    = new ModernButton("Issue Book", ModernButton.Variant.SECONDARY);
        ModernButton reportBtn   = new ModernButton("View Reports", ModernButton.Variant.GHOST);

        addBookBtn.addActionListener(e -> showScreen(SCREEN_BOOKS));
        addStudBtn.addActionListener(e -> showScreen(SCREEN_STUDENTS));
        issueBtn.addActionListener(e -> showScreen(SCREEN_ISSUE));
        reportBtn.addActionListener(e -> showScreen(SCREEN_REPORTS));

        actionBtns.add(addBookBtn);
        actionBtns.add(addStudBtn);
        actionBtns.add(issueBtn);
        actionBtns.add(reportBtn);

        quickPanel.add(qLabel);
        quickPanel.add(Box.createVerticalStrut(12));
        quickPanel.add(actionBtns);

        // Layout
        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.add(Box.createVerticalStrut(28));
        center.add(statsPanel);
        center.add(Box.createVerticalStrut(32));
        center.add(quickPanel);

        panel.add(headerPanel, BorderLayout.NORTH);
        panel.add(center, BorderLayout.CENTER);
        return panel;
    }

    public void showScreen(String key) {
        cardLayout.show(contentArea, key);
        if (key.equals(SCREEN_REPORTS)) reportScreen.refresh();
    }

    public void refreshStats() {
        totalBooksCard.updateValue(String.valueOf(storage.getTotalBooks()));
        issuedCard.updateValue(String.valueOf(storage.getIssuedCount()));
        availableCard.updateValue(String.valueOf(
                storage.getAllBooks().stream().mapToInt(b -> b.getAvailableQuantity()).sum()));
        studentsCard.updateValue(String.valueOf(storage.getTotalStudents()));
    }
}
