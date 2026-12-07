package pokeranalityk.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/** Wspólna kolorystyka i czcionki interfejsu (ciemny motyw w stylu klientów online). */
public final class Theme {

    public static final Color BACKGROUND = new Color(14, 16, 20);
    public static final Color PANEL = new Color(24, 27, 33);
    public static final Color PANEL_LIGHT = new Color(34, 38, 46);
    public static final Color BORDER = new Color(70, 76, 88);
    public static final Color TEXT = new Color(230, 232, 236);
    public static final Color TEXT_DIM = new Color(150, 156, 168);
    public static final Color ACCENT = new Color(214, 40, 52);
    public static final Color ACCENT_DARK = new Color(150, 24, 34);
    public static final Color GOLD = new Color(240, 196, 80);
    public static final Color GOOD = new Color(70, 200, 110);
    public static final Color OK = new Color(240, 190, 60);
    public static final Color BAD = new Color(235, 70, 70);
    public static final Color FELT_CENTER = new Color(34, 120, 84);
    public static final Color FELT_EDGE = new Color(14, 66, 46);
    public static final Color RAIL = new Color(36, 39, 46);
    public static final Color RAIL_EDGE = new Color(70, 74, 84);
    public static final Color SEAT = new Color(20, 22, 27, 235);

    public static final String FONT_NAME = "SansSerif";

    private Theme() {
    }

    public static Font font(int style, float size) {
        return new Font(FONT_NAME, style, Math.round(size));
    }

    public static Graphics2D smooth(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        return g2;
    }

    /** Ramka panelu w stylu makiety: ciemne tło, jasna obwódka, zaokrąglone rogi. */
    public static void paintBox(Graphics2D g2, int x, int y, int w, int h) {
        g2.setColor(PANEL);
        g2.fillRoundRect(x, y, w - 1, h - 1, 12, 12);
        g2.setColor(BORDER);
        g2.setStroke(new BasicStroke(1.2f));
        g2.drawRoundRect(x, y, w - 1, h - 1, 12, 12);
    }

    public static Color withAlpha(Color c, int alpha) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), alpha);
    }
}
