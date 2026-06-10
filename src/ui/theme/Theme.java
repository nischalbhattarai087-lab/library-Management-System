package ui.theme;

import java.awt.*;
import javax.swing.UIDefaults;

/**
 * Centralized design system with colors, fonts, and dimensions
 * for a modern premium dark theme (Catppuccin Mocha-inspired).
 */
public class Theme {

    // ─── COLORS ──────────────────────────────────────────────────────────────────

    /** Deep dark background */
    public static final Color BG_BASE      = new Color(0x1E1E2E);
    /** Sidebar / slightly darker panels */
    public static final Color BG_MANTLE    = new Color(0x181825);
    /** Elevated card / form backgrounds */
    public static final Color BG_SURFACE   = new Color(0x252538);
    /** Active/selected state surface */
    public static final Color BG_OVERLAY   = new Color(0x2E2E45);

    /** Primary accent – Lavender Blue */
    public static final Color ACCENT       = new Color(0x89B4FA);
    /** Accent hover */
    public static final Color ACCENT_DARK  = new Color(0x6C9EE8);
    /** Accent pressed */
    public static final Color ACCENT_LIGHT = new Color(0xB4D0FF);

    /** Success – Green */
    public static final Color SUCCESS      = new Color(0xA6E3A1);
    /** Warning – Yellow */
    public static final Color WARNING      = new Color(0xF9E2AF);
    /** Error – Red */
    public static final Color ERROR        = new Color(0xF38BA8);
    /** Info – Sky blue */
    public static final Color INFO         = new Color(0x89DCEB);

    /** Primary text */
    public static final Color TEXT_PRIMARY  = new Color(0xCDD6F4);
    /** Secondary / muted text */
    public static final Color TEXT_SECONDARY= new Color(0xA6ADC8);
    /** Disabled/placeholder text */
    public static final Color TEXT_DISABLED = new Color(0x6C7086);

    /** Subtle borders */
    public static final Color BORDER        = new Color(0x313244);
    /** Bright border / focus ring */
    public static final Color BORDER_FOCUS  = new Color(0x89B4FA);

    // ─── FONTS ────────────────────────────────────────────────────────────────────

    private static Font baseFont;

    static {
        // Try modern fonts, fall back to system sans-serif
        String[] preferred = {"Segoe UI", "Inter", "SF Pro Display", "Helvetica Neue", "Arial"};
        String chosen = "SansSerif";
        for (String name : preferred) {
            Font test = new Font(name, Font.PLAIN, 14);
            if (!test.getFamily().equalsIgnoreCase("Dialog")) {
                chosen = name;
                break;
            }
        }
        baseFont = new Font(chosen, Font.PLAIN, 14);
    }

    public static Font font(int style, float size) {
        return baseFont.deriveFont(style, size);
    }

    public static final Font FONT_TITLE    = font(Font.BOLD, 26f);
    public static final Font FONT_HEADING  = font(Font.BOLD, 18f);
    public static final Font FONT_SUBHEAD  = font(Font.BOLD, 14f);
    public static final Font FONT_BODY     = font(Font.PLAIN, 14f);
    public static final Font FONT_SMALL    = font(Font.PLAIN, 12f);
    public static final Font FONT_LABEL    = font(Font.PLAIN, 13f);
    public static final Font FONT_NAV      = font(Font.BOLD, 13f);
    public static final Font FONT_INPUT    = font(Font.PLAIN, 14f);
    public static final Font FONT_TABLE_HEADER = font(Font.BOLD, 12f);
    public static final Font FONT_TABLE_BODY   = font(Font.PLAIN, 13f);

    // ─── DIMENSIONS ──────────────────────────────────────────────────────────────

    public static final int RADIUS_SM  = 8;
    public static final int RADIUS_MD  = 12;
    public static final int RADIUS_LG  = 18;
    public static final int RADIUS_XL  = 24;

    public static final int BUTTON_HEIGHT = 40;
    public static final int INPUT_HEIGHT  = 42;
    public static final int NAV_WIDTH     = 220;
    public static final int TABLE_ROW_HEIGHT = 44;
    public static final int PADDING       = 16;

    // ─── HELPER METHODS ──────────────────────────────────────────────────────────

    /** Apply dark theme defaults to all Swing components globally */
    public static void applyGlobalDefaults() {
        UIDefaults defs = javax.swing.UIManager.getDefaults();

        defs.put("Panel.background", BG_BASE);
        defs.put("ScrollPane.background", BG_BASE);
        defs.put("Viewport.background", BG_BASE);
        defs.put("OptionPane.background", BG_SURFACE);
        defs.put("OptionPane.messageForeground", TEXT_PRIMARY);
        defs.put("Label.foreground", TEXT_PRIMARY);
        defs.put("Label.font", FONT_BODY);
        defs.put("Button.font", FONT_BODY);
        defs.put("TextField.font", FONT_INPUT);
        defs.put("PasswordField.font", FONT_INPUT);
        defs.put("ComboBox.font", FONT_BODY);
        defs.put("Table.font", FONT_TABLE_BODY);
        defs.put("TableHeader.font", FONT_TABLE_HEADER);
        defs.put("ToolTip.background", BG_OVERLAY);
        defs.put("ToolTip.foreground", TEXT_PRIMARY);
        defs.put("ToolTip.border", javax.swing.BorderFactory.createLineBorder(BORDER));
    }

    /** Create a color that is lighter by a given factor (0..1) */
    public static Color lighten(Color c, float factor) {
        int r = Math.min(255, (int)(c.getRed() + (255 - c.getRed()) * factor));
        int g = Math.min(255, (int)(c.getGreen() + (255 - c.getGreen()) * factor));
        int b = Math.min(255, (int)(c.getBlue() + (255 - c.getBlue()) * factor));
        return new Color(r, g, b);
    }

    /** Create a color that is darker by a given factor (0..1) */
    public static Color darken(Color c, float factor) {
        int r = Math.max(0, (int)(c.getRed() * (1 - factor)));
        int g = Math.max(0, (int)(c.getGreen() * (1 - factor)));
        int b = Math.max(0, (int)(c.getBlue() * (1 - factor)));
        return new Color(r, g, b);
    }

    /** Blend two colors */
    public static Color blend(Color c1, Color c2, float ratio) {
        float inv = 1f - ratio;
        return new Color(
            (int)(c1.getRed() * ratio + c2.getRed() * inv),
            (int)(c1.getGreen() * ratio + c2.getGreen() * inv),
            (int)(c1.getBlue() * ratio + c2.getBlue() * inv)
        );
    }
}
