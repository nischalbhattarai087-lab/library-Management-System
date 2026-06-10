package ui.components;

import ui.theme.Theme;
import model.Transaction;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/**
 * Custom JTable with dark theme, sleek headers, zebra striping,
 * tall rows, and a status-badge cell renderer.
 */
public class ModernTable extends JTable {

    public ModernTable(TableModel model) {
        super(model);
        configure();
    }

    public ModernTable() {
        super();
        configure();
    }

    private void configure() {
        setFont(Theme.FONT_TABLE_BODY);
        setForeground(Theme.TEXT_PRIMARY);
        setBackground(Theme.BG_SURFACE);
        setSelectionBackground(Theme.BG_OVERLAY);
        setSelectionForeground(Theme.ACCENT);
        setGridColor(Theme.BORDER);
        setShowVerticalLines(false);
        setShowHorizontalLines(true);
        setRowHeight(Theme.TABLE_ROW_HEIGHT);
        setIntercellSpacing(new Dimension(0, 0));
        setFillsViewportHeight(true);
        setOpaque(true);
        getTableHeader().setReorderingAllowed(false);

        // Custom header renderer
        getTableHeader().setDefaultRenderer(new ModernHeaderRenderer());
        getTableHeader().setBackground(Theme.BG_MANTLE);
        getTableHeader().setForeground(Theme.TEXT_SECONDARY);
        getTableHeader().setFont(Theme.FONT_TABLE_HEADER);
        getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER));
        ((JComponent) getTableHeader()).setOpaque(true);
    }

    @Override
    public Component prepareRenderer(TableCellRenderer renderer, int row, int column) {
        Component comp = super.prepareRenderer(renderer, row, column);
        if (!isRowSelected(row)) {
            comp.setBackground(row % 2 == 0 ? Theme.BG_SURFACE : Theme.darken(Theme.BG_SURFACE, 0.05f));
        } else {
            comp.setBackground(Theme.BG_OVERLAY);
        }
        if (comp instanceof JComponent jc) {
            jc.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
        }
        return comp;
    }

    /** Returns a status badge renderer for a specific column index */
    public static TableCellRenderer statusBadgeRenderer() {
        return new StatusBadgeRenderer();
    }

    // ─── Inner: Header Renderer ───────────────────────────────────────────────

    private static class ModernHeaderRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int col) {
            JLabel lbl = new JLabel(value != null ? value.toString() : "");
            lbl.setFont(Theme.FONT_TABLE_HEADER);
            lbl.setForeground(Theme.TEXT_SECONDARY);
            lbl.setBackground(Theme.BG_MANTLE);
            lbl.setOpaque(true);
            lbl.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
            lbl.setHorizontalAlignment(SwingConstants.LEFT);
            return lbl;
        }
    }

    // ─── Inner: Status Badge Renderer ─────────────────────────────────────────

    private static class StatusBadgeRenderer extends JPanel implements TableCellRenderer {
        private String text = "";
        private Color bgColor = Theme.ACCENT;
        private Color textColor = Theme.BG_MANTLE;

        StatusBadgeRenderer() {
            setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int col) {
            text = value != null ? value.toString() : "";
            if ("ISSUED".equalsIgnoreCase(text)) {
                bgColor = Theme.WARNING;
                textColor = new Color(0x1E1E2E);
            } else if ("RETURNED".equalsIgnoreCase(text)) {
                bgColor = Theme.SUCCESS;
                textColor = new Color(0x1E1E2E);
            } else if ("OVERDUE".equalsIgnoreCase(text)) {
                bgColor = Theme.ERROR;
                textColor = Color.WHITE;
            } else {
                bgColor = Theme.BG_OVERLAY;
                textColor = Theme.TEXT_PRIMARY;
            }
            setBackground(isSelected ? Theme.BG_OVERLAY : (row % 2 == 0 ? Theme.BG_SURFACE : Theme.darken(Theme.BG_SURFACE, 0.05f)));
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (text.isEmpty()) return;
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            FontMetrics fm = g2.getFontMetrics(Theme.FONT_SMALL.deriveFont(Font.BOLD, 11f));
            int tw = fm.stringWidth(text);
            int badgeW = tw + 20, badgeH = 22;
            int bx = 12, by = (getHeight() - badgeH) / 2;

            g2.setColor(bgColor);
            g2.fill(new RoundRectangle2D.Float(bx, by, badgeW, badgeH, 11, 11));

            g2.setFont(Theme.FONT_SMALL.deriveFont(Font.BOLD, 11f));
            g2.setColor(textColor);
            g2.drawString(text, bx + 10, by + fm.getAscent() + (badgeH - fm.getHeight()) / 2);
            g2.dispose();
        }
    }

    /** Utility: darken color (delegate to Theme) */
    private static Color darken(Color c, float f) { return Theme.darken(c, f); }
}
