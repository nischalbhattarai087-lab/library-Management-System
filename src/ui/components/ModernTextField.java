package ui.components;

import ui.theme.Theme;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;

/**
 * A custom rounded text field with placeholder text,
 * animated focus ring, and dark theme styling.
 */
public class ModernTextField extends JTextField {

    private String placeholder;
    private boolean focused = false;
    private float focusProgress = 0f;
    private Timer focusTimer;
    private Color fieldBg = Theme.BG_SURFACE;
    private boolean errored = false;

    public ModernTextField() {
        this("");
    }

    public ModernTextField(String placeholder) {
        this.placeholder = placeholder;
        init();
    }

    private void init() {
        setOpaque(false);
        setBorder(new EmptyBorder(10, 14, 10, 14));
        setFont(Theme.FONT_INPUT);
        setForeground(Theme.TEXT_PRIMARY);
        setCaretColor(Theme.ACCENT);
        setPreferredSize(new Dimension(200, Theme.INPUT_HEIGHT));

        focusTimer = new Timer(12, e -> {
            if (focused) focusProgress = Math.min(1f, focusProgress + 0.1f);
            else focusProgress = Math.max(0f, focusProgress - 0.1f);
            repaint();
            if (!focused && focusProgress <= 0f) focusTimer.stop();
        });

        addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) {
                focused = true;
                errored = false;
                focusTimer.start();
            }
            @Override public void focusLost(FocusEvent e) {
                focused = false;
                focusTimer.start();
            }
        });
    }

    public void setPlaceholder(String placeholder) {
        this.placeholder = placeholder;
        repaint();
    }

    public String getPlaceholder() { return placeholder; }

    public void setErrored(boolean errored) {
        this.errored = errored;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth(), h = getHeight();
        int arc = Theme.RADIUS_MD;

        // Background
        g2.setColor(isEnabled() ? fieldBg : Theme.BG_OVERLAY);
        g2.fill(new RoundRectangle2D.Float(0, 0, w, h, arc, arc));

        // Border
        Color borderColor;
        if (errored) borderColor = Theme.ERROR;
        else if (focused) borderColor = Theme.blend(Theme.BORDER_FOCUS, Theme.BORDER, focusProgress);
        else borderColor = Theme.BORDER;
        g2.setColor(borderColor);
        float strokeWidth = errored ? 2f : (focused ? 1.5f + focusProgress * 0.5f : 1.5f);
        g2.setStroke(new BasicStroke(strokeWidth));
        g2.draw(new RoundRectangle2D.Float(0.75f, 0.75f, w - 1.5f, h - 1.5f, arc, arc));

        g2.dispose();
        super.paintComponent(g);

        // Placeholder
        if (getText().isEmpty() && placeholder != null && !placeholder.isEmpty()) {
            Graphics2D pg = (Graphics2D) g.create();
            pg.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            pg.setFont(getFont());
            pg.setColor(Theme.TEXT_DISABLED);
            Insets ins = getInsets();
            FontMetrics fm = pg.getFontMetrics();
            pg.drawString(placeholder, ins.left, (h - fm.getHeight()) / 2 + fm.getAscent());
            pg.dispose();
        }
    }

    @Override
    public boolean isOpaque() { return false; }
}
