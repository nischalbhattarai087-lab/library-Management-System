package ui.components;

import ui.theme.Theme;
import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/**
 * A card panel with rounded corners, subtle border, and optional gradient/glass look.
 * Used for dashboard stat panels and form container panels.
 */
public class ModernCard extends JPanel {

    private Color bgColor;
    private Color accentColor;
    private boolean showAccentStrip;
    private String cardTitle;
    private String cardValue;
    private String cardSub;
    private int cornerRadius;

    /** General purpose card */
    public ModernCard() {
        this(Theme.BG_SURFACE, Theme.BORDER, false, null, null, null);
    }

    /** Stat card for dashboard */
    public ModernCard(String title, String value, String subtitle, Color accent) {
        this(Theme.BG_SURFACE, accent, true, title, value, subtitle);
    }

    private ModernCard(Color bg, Color accent, boolean showStrip, String title, String value, String sub) {
        this.bgColor = bg;
        this.accentColor = accent;
        this.showAccentStrip = showStrip;
        this.cardTitle = title;
        this.cardValue = value;
        this.cardSub = sub;
        this.cornerRadius = Theme.RADIUS_LG;
        setOpaque(false);
        setLayout(new BorderLayout());
        int pad = Theme.PADDING + 4;
        setBorder(BorderFactory.createEmptyBorder(pad, pad + 4, pad, pad + 4));
    }

    public void setCornerRadius(int r) { this.cornerRadius = r; }

    public void updateValue(String value) {
        this.cardValue = value;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth(), h = getHeight();
        int arc = cornerRadius;

        // Background fill
        g2.setColor(bgColor);
        g2.fill(new RoundRectangle2D.Float(0, 0, w, h, arc, arc));

        // Subtle highlight border
        g2.setColor(Theme.BORDER);
        g2.setStroke(new BasicStroke(1f));
        g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, w - 1f, h - 1f, arc, arc));

        // Left accent strip
        if (showAccentStrip) {
            int stripW = 4;
            g2.setColor(accentColor);
            g2.fillRoundRect(0, 12, stripW, h - 24, 3, 3);
        }

        // If stat card, paint title / value / sub directly
        if (cardTitle != null) {
            int pad = Theme.PADDING + 4;
            int x = pad + 8;

            // Title
            g2.setFont(Theme.FONT_SMALL);
            g2.setColor(Theme.TEXT_SECONDARY);
            g2.drawString(cardTitle.toUpperCase(), x, 28);

            // Value
            g2.setFont(Theme.font(Font.BOLD, 36f));
            g2.setColor(accentColor);
            if (cardValue != null) g2.drawString(cardValue, x, 68);

            // Sub
            if (cardSub != null) {
                g2.setFont(Theme.FONT_SMALL);
                g2.setColor(Theme.TEXT_DISABLED);
                g2.drawString(cardSub, x, 88);
            }
        }

        g2.dispose();
        super.paintComponent(g);
    }

    @Override
    public boolean isOpaque() { return false; }
}
