package ui.screens;

import ui.theme.Theme;
import ui.components.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;

/**
 * Modern login screen with animated gradient background, glassmorphism card,
 * and credential validation (admin/admin123).
 */
public class LoginScreen extends JPanel {

    private ModernTextField usernameField;
    private ModernPasswordField passwordField;
    private JLabel errorLabel;
    private Runnable onLoginSuccess;

    // Animated gradient
    private float gradientShift = 0f;
    private Timer animTimer;

    public LoginScreen(Runnable onLoginSuccess) {
        this.onLoginSuccess = onLoginSuccess;
        setLayout(new GridBagLayout());
        setOpaque(true);

        // Start gradient animation
        animTimer = new Timer(30, e -> {
            gradientShift = (gradientShift + 0.003f) % 1f;
            repaint();
        });
        animTimer.start();

        buildUI();
    }

    private void buildUI() {
        JPanel card = createLoginCard();
        add(card);
    }

    private JPanel createLoginCard() {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth(), h = getHeight();
                // Card background with glass effect
                g2.setColor(new Color(0x252538));
                g2.fill(new RoundRectangle2D.Float(0, 0, w, h, Theme.RADIUS_XL, Theme.RADIUS_XL));
                // Subtle top highlight
                GradientPaint topHighlight = new GradientPaint(
                    0, 0, new Color(0xFF, 0xFF, 0xFF, 15),
                    0, h / 3, new Color(0xFF, 0xFF, 0xFF, 0));
                g2.setPaint(topHighlight);
                g2.fill(new RoundRectangle2D.Float(0, 0, w, h, Theme.RADIUS_XL, Theme.RADIUS_XL));
                // Border
                g2.setColor(new Color(0x313244));
                g2.setStroke(new BasicStroke(1f));
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, w - 1, h - 1, Theme.RADIUS_XL, Theme.RADIUS_XL));
                g2.dispose();
            }
            @Override public boolean isOpaque() { return false; }
        };
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(420, 520));
        card.setBorder(BorderFactory.createEmptyBorder(40, 44, 40, 44));

        // Logo / Icon
        JLabel logoIcon = new JLabel("\uD83D\uDCDA", SwingConstants.CENTER); // 📚
        logoIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 52));
        logoIcon.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Title
        JLabel title = new JLabel("Library System", SwingConstants.CENTER);
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.TEXT_PRIMARY);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Subtitle
        JLabel subtitle = new JLabel("Sign in to continue", SwingConstants.CENTER);
        subtitle.setFont(Theme.FONT_SMALL);
        subtitle.setForeground(Theme.TEXT_SECONDARY);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Username field
        JLabel userLabel = makeLabel("Username");
        usernameField = new ModernTextField("Enter username");
        usernameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.INPUT_HEIGHT));
        usernameField.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Password field
        JLabel passLabel = makeLabel("Password");
        passwordField = new ModernPasswordField("Enter password");
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.INPUT_HEIGHT));
        passwordField.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Error label
        errorLabel = new JLabel(" ");
        errorLabel.setFont(Theme.FONT_SMALL);
        errorLabel.setForeground(Theme.ERROR);
        errorLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        errorLabel.setHorizontalAlignment(SwingConstants.CENTER);

        // Login button
        ModernButton loginBtn = new ModernButton("Sign In");
        loginBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.BUTTON_HEIGHT));

        // Hint label
        JLabel hint = new JLabel("Default credentials: admin / admin123");
        hint.setFont(Theme.FONT_SMALL);
        hint.setForeground(Theme.TEXT_DISABLED);
        hint.setAlignmentX(Component.CENTER_ALIGNMENT);

        loginBtn.addActionListener(e -> attemptLogin());
        passwordField.addActionListener(e -> attemptLogin());

        card.add(logoIcon);
        card.add(Box.createVerticalStrut(12));
        card.add(title);
        card.add(Box.createVerticalStrut(4));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(32));
        card.add(userLabel);
        card.add(Box.createVerticalStrut(6));
        card.add(usernameField);
        card.add(Box.createVerticalStrut(16));
        card.add(passLabel);
        card.add(Box.createVerticalStrut(6));
        card.add(passwordField);
        card.add(Box.createVerticalStrut(8));
        card.add(errorLabel);
        card.add(Box.createVerticalStrut(8));
        card.add(loginBtn);
        card.add(Box.createVerticalStrut(16));
        card.add(hint);

        return card;
    }

    private JLabel makeLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(Theme.FONT_LABEL);
        lbl.setForeground(Theme.TEXT_SECONDARY);
        lbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        return lbl;
    }

    private void attemptLogin() {
        String user = usernameField.getText().trim();
        String pass = new String(passwordField.getPassword());

        if (user.isEmpty() || pass.isEmpty()) {
            showError("Please enter both username and password.");
            usernameField.setErrored(user.isEmpty());
            passwordField.setErrored(pass.isEmpty());
            return;
        }

        if ("admin".equals(user) && "admin123".equals(pass)) {
            animTimer.stop();
            onLoginSuccess.run();
        } else {
            showError("Invalid credentials. Try admin / admin123");
            usernameField.setErrored(true);
            passwordField.setErrored(true);
            // Shake animation
            shakeComponent(usernameField);
            shakeComponent(passwordField);
        }
    }

    private void showError(String msg) {
        errorLabel.setText(msg);
        Timer clearTimer = new Timer(3000, e -> errorLabel.setText(" "));
        clearTimer.setRepeats(false);
        clearTimer.start();
    }

    private void shakeComponent(JComponent comp) {
        Point origin = comp.getLocation();
        int[] offsets = {-8, 8, -6, 6, -4, 4, 0};
        Timer shaker = new Timer(40, null);
        int[] idx = {0};
        shaker.addActionListener(e -> {
            if (idx[0] < offsets.length) {
                comp.setLocation(origin.x + offsets[idx[0]], origin.y);
                idx[0]++;
            } else {
                comp.setLocation(origin);
                shaker.stop();
            }
        });
        shaker.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight();

        // Animated multi-stop gradient background
        float phase = gradientShift;
        Color c1 = hsl((0.65f + phase) % 1f, 0.55f, 0.12f);
        Color c2 = hsl((0.75f + phase) % 1f, 0.60f, 0.08f);
        Color c3 = hsl((0.55f + phase) % 1f, 0.50f, 0.14f);

        GradientPaint gp = new GradientPaint(0, 0, c1, w, h, c2);
        g2.setPaint(gp);
        g2.fillRect(0, 0, w, h);

        // Glowing orb top-left
        RadialGradientPaint orb1 = new RadialGradientPaint(
            new Point((int)(w * 0.2f), (int)(h * 0.15f)), w / 3,
            new float[]{0f, 1f},
            new Color[]{new Color(137, 180, 250, 40), new Color(0, 0, 0, 0)});
        g2.setPaint(orb1);
        g2.fillOval((int)(w * 0.2f) - w / 3, (int)(h * 0.15f) - w / 3, w * 2 / 3, w * 2 / 3);

        // Glowing orb bottom-right
        RadialGradientPaint orb2 = new RadialGradientPaint(
            new Point((int)(w * 0.8f), (int)(h * 0.85f)), w / 4,
            new float[]{0f, 1f},
            new Color[]{new Color(166, 227, 161, 35), new Color(0, 0, 0, 0)});
        g2.setPaint(orb2);
        g2.fillOval((int)(w * 0.8f) - w / 4, (int)(h * 0.85f) - w / 4, w / 2, w / 2);

        g2.dispose();
        super.paintComponent(g);
    }

    /** Convert HSL to RGB Color */
    private Color hsl(float h, float s, float l) {
        float c = (1 - Math.abs(2 * l - 1)) * s;
        float x = c * (1 - Math.abs((h * 6) % 2 - 1));
        float m = l - c / 2;
        float r, gr, b;
        int hi = (int)(h * 6);
        switch (hi % 6) {
            case 0 -> { r = c; gr = x; b = 0; }
            case 1 -> { r = x; gr = c; b = 0; }
            case 2 -> { r = 0; gr = c; b = x; }
            case 3 -> { r = 0; gr = x; b = c; }
            case 4 -> { r = x; gr = 0; b = c; }
            default -> { r = c; gr = 0; b = x; }
        }
        return new Color(
            Math.min(1f, r + m), Math.min(1f, gr + m), Math.min(1f, b + m));
    }
}
