package ui.components;

import ui.theme.Theme;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;

/**
 * A fully custom-rendered rounded button with hover & press animations.
 * Supports primary (filled), secondary (outlined), and danger variants.
 */
public class ModernButton extends JButton {

    public enum Variant { PRIMARY, SECONDARY, DANGER, SUCCESS, GHOST }

    private Variant variant;
    private float hoverProgress = 0f;
    private float pressProgress = 0f;
    private Timer hoverTimer;
    private boolean hovered = false;

    public ModernButton(String text) {
        this(text, Variant.PRIMARY);
    }

    public ModernButton(String text, Variant variant) {
        super(text);
        this.variant = variant;
        init();
    }

    private void init() {
        setOpaque(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setFont(Theme.FONT_SUBHEAD);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setPreferredSize(new Dimension(getPreferredSize().width + 32, Theme.BUTTON_HEIGHT));

        hoverTimer = new Timer(12, e -> {
            if (hovered) {
                hoverProgress = Math.min(1f, hoverProgress + 0.1f);
            } else {
                hoverProgress = Math.max(0f, hoverProgress - 0.1f);
            }
            repaint();
            if (!hovered && hoverProgress <= 0f) hoverTimer.stop();
        });

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hovered = true;
                hoverTimer.start();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hovered = false;
                hoverTimer.start();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                pressProgress = 1f;
                repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                pressProgress = 0f;
                repaint();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth(), h = getHeight();
        int arc = Theme.RADIUS_MD;
        RoundRectangle2D shape = new RoundRectangle2D.Float(0, 0, w, h, arc, arc);

        Color base, hover, text, border = null;
        switch (variant) {
            case PRIMARY -> {
                base  = Theme.ACCENT;
                hover = Theme.ACCENT_LIGHT;
                text  = new Color(0x1E1E2E);
            }
            case SECONDARY -> {
                base  = Theme.BG_OVERLAY;
                hover = Theme.BG_SURFACE;
                text  = Theme.TEXT_PRIMARY;
                border = Theme.BORDER;
            }
            case DANGER -> {
                base  = new Color(0xF38BA8);
                hover = new Color(0xFF9FC2);
                text  = new Color(0x1E1E2E);
            }
            case SUCCESS -> {
                base  = Theme.SUCCESS;
                hover = Theme.lighten(Theme.SUCCESS, 0.2f);
                text  = new Color(0x1E1E2E);
            }
            case GHOST -> {
                base  = new Color(0, 0, 0, 0);
                hover = Theme.BG_OVERLAY;
                text  = Theme.ACCENT;
            }
            default -> {
                base  = Theme.ACCENT;
                hover = Theme.ACCENT_LIGHT;
                text  = Theme.BG_MANTLE;
            }
        }

        // Mix colors based on hover/press progress
        Color currentBg = Theme.blend(hover, base, hoverProgress);
        if (pressProgress > 0) {
            currentBg = Theme.darken(currentBg, pressProgress * 0.15f);
        }

        if (!isEnabled()) {
            currentBg = Theme.BG_OVERLAY;
            text = Theme.TEXT_DISABLED;
        }

        // Fill button
        g2.setColor(currentBg);
        g2.fill(shape);

        // Border for secondary/ghost
        if (border != null) {
            g2.setColor(hovered ? Theme.BORDER_FOCUS : border);
            g2.setStroke(new BasicStroke(1.5f));
            g2.draw(new RoundRectangle2D.Float(0.75f, 0.75f, w - 1.5f, h - 1.5f, arc, arc));
        }

        // Text
        g2.setFont(getFont());
        g2.setColor(isEnabled() ? text : Theme.TEXT_DISABLED);
        FontMetrics fm = g2.getFontMetrics();
        String label = getText();
        int tx = (w - fm.stringWidth(label)) / 2;
        int ty = (h - fm.getHeight()) / 2 + fm.getAscent();
        g2.drawString(label, tx, ty);

        g2.dispose();
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(Theme.FONT_SUBHEAD);
        int textWidth = fm.stringWidth(getText());
        return new Dimension(textWidth + 48, Theme.BUTTON_HEIGHT);
    }
}
