package ui.components;

import ui.theme.Theme;
import javax.swing.*;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;

/**
 * Custom JScrollPane with a sleek, minimal dark-mode scrollbar.
 */
public class ModernScrollPane extends JScrollPane {

    public ModernScrollPane(Component view) {
        super(view);
        configure();
    }

    private void configure() {
        setBorder(null);
        setBackground(Theme.BG_SURFACE);
        getViewport().setBackground(Theme.BG_SURFACE);

        getVerticalScrollBar().setUI(new SlimScrollBarUI());
        getHorizontalScrollBar().setUI(new SlimScrollBarUI());
        getVerticalScrollBar().setPreferredSize(new Dimension(6, 0));
        getHorizontalScrollBar().setPreferredSize(new Dimension(0, 6));
        getVerticalScrollBar().setBackground(Theme.BG_MANTLE);
        getHorizontalScrollBar().setBackground(Theme.BG_MANTLE);
    }

    // ─── Slim Scrollbar ───────────────────────────────────────────────────────

    private static class SlimScrollBarUI extends BasicScrollBarUI {
        @Override protected void configureScrollBarColors() {
            thumbColor = Theme.BG_OVERLAY;
            trackColor = Theme.BG_MANTLE;
        }

        @Override protected JButton createDecreaseButton(int orientation) { return emptyBtn(); }
        @Override protected JButton createIncreaseButton(int orientation) { return emptyBtn(); }

        private JButton emptyBtn() {
            JButton btn = new JButton();
            btn.setPreferredSize(new Dimension(0, 0));
            btn.setMinimumSize(new Dimension(0, 0));
            btn.setMaximumSize(new Dimension(0, 0));
            return btn;
        }

        @Override protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(isDragging ? Theme.ACCENT : Theme.BG_OVERLAY);
            int arc = 4;
            if (scrollbar.getOrientation() == JScrollBar.VERTICAL) {
                g2.fillRoundRect(r.x + 1, r.y + 2, r.width - 2, r.height - 4, arc, arc);
            } else {
                g2.fillRoundRect(r.x + 2, r.y + 1, r.width - 4, r.height - 2, arc, arc);
            }
            g2.dispose();
        }

        @Override protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
            g.setColor(trackColor);
            g.fillRect(r.x, r.y, r.width, r.height);
        }
    }
}
