package ui.theme;

import java.awt.Color;
import java.awt.Font;

public final class InstaTheme {

    // Paleta estilo Instagram
    public static final Color BG_MAIN = new Color(0xFA, 0xFA, 0xFA);
    public static final Color BG_CARD = new Color(0xFF, 0xFF, 0xFF);
    public static final Color BG_INPUT = new Color(0xEF, 0xEF, 0xEF);
    public static final Color BG_HOVER = new Color(0xF5, 0xF5, 0xF5);
    public static final Color BG_BUBBLE_IN = new Color(0xEF, 0xEF, 0xEF);

    public static final Color BORDER_SUBTLE = new Color(0xDB, 0xDB, 0xDB);
    public static final Color TEXT_PRIMARY = new Color(0x26, 0x26, 0x26);
    public static final Color TEXT_SECONDARY = new Color(0x73, 0x73, 0x73);
    public static final Color TEXT_MUTED = new Color(0x8E, 0x8E, 0x8E);

    public static final Color ACCENT_BLUE = new Color(0x00, 0x95, 0xF6);
    public static final Color ACCENT_BLUE_HOVER = new Color(0x18, 0x77, 0xF2);
    public static final Color HEART_RED = new Color(0xED, 0x49, 0x56);
    public static final Color SUCCESS_GREEN = new Color(0x1E, 0x8E, 0x3E);
    public static final Color ERROR_RED = new Color(0xD9, 0x30, 0x25);

    // Tipografía
    public static final Font FONT_BRAND = new Font("SansSerif", Font.BOLD | Font.ITALIC, 24);
    public static final Font FONT_TITLE = new Font("SansSerif", Font.BOLD, 18);
    public static final Font FONT_SUBTITLE = new Font("SansSerif", Font.BOLD, 14);
    public static final Font FONT_BODY = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONT_BODY_BOLD = new Font("SansSerif", Font.BOLD, 13);
    public static final Font FONT_SMALL = new Font("SansSerif", Font.PLAIN, 12);
    public static final Font FONT_TINY = new Font("SansSerif", Font.PLAIN, 11);

    // Dimensiones
    public static final int FEED_COLUMN_WIDTH = 470;
    public static final int NAVBAR_HEIGHT = 56;
    public static final int CARD_ARC = 10;

    private InstaTheme() {
    }
}