package pokeranalityk.gui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/** Wspólna kolorystyka i czcionki interfejsu (ciemny motyw w stylu klientów online). */
public final class Motyw {

    public static final Color TLO = new Color(14, 16, 20);
    public static final Color PANEL = new Color(24, 27, 33);
    public static final Color PANEL_JASNY = new Color(34, 38, 46);
    public static final Color RAMKA = new Color(70, 76, 88);
    public static final Color TEKST = new Color(230, 232, 236);
    public static final Color TEKST_PRZYGASZONY = new Color(150, 156, 168);
    public static final Color AKCENT = new Color(214, 40, 52);
    public static final Color AKCENT_CIEMNY = new Color(150, 24, 34);
    public static final Color ZLOTY = new Color(240, 196, 80);
    public static final Color DOBRY = new Color(70, 200, 110);
    public static final Color OK = new Color(240, 190, 60);
    public static final Color ZLY = new Color(235, 70, 70);
    public static final Color SUKNO_SRODEK = new Color(34, 120, 84);
    public static final Color SUKNO_KRAWEDZ = new Color(14, 66, 46);
    public static final Color BANDA = new Color(36, 39, 46);
    public static final Color BANDA_KRAWEDZ = new Color(70, 74, 84);
    public static final Color MIEJSCE = new Color(20, 22, 27, 235);

    public static final String NAZWA_CZCIONKI = "SansSerif";

    private Motyw() {
    }

    /**
     * Zwraca czcionkę bezszeryfową w podanym stylu i rozmiarze.
     * @param style styl, np. Font.BOLD
     * @param size rozmiar w punktach
     * @return czcionka
     */
    public static Font czcionka(int style, float size) {
        return new Font(NAZWA_CZCIONKI, style, Math.round(size));
    }

    /**
     * Włącza wygładzanie krawędzi i tekstu dla podanego kontekstu graficznego.
     * @param g kontekst graficzny
     * @return ten sam kontekst jako Graphics2D
     */
    public static Graphics2D wygladz(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        return g2;
    }

    /** Ramka panelu w stylu makiety: ciemne tło, jasna obwódka, zaokrąglone rogi. */
    public static void rysujRamke(Graphics2D g2, int x, int y, int w, int h) {
        g2.setColor(PANEL);
        g2.fillRoundRect(x, y, w - 1, h - 1, 12, 12);
        g2.setColor(RAMKA);
        g2.setStroke(new BasicStroke(1.2f));
        g2.drawRoundRect(x, y, w - 1, h - 1, 12, 12);
    }

    /**
     * Zwraca kolor z podaną przezroczystością.
     * @param c kolor bazowy
     * @param alpha krycie 0–255
     * @return nowy kolor
     */
    public static Color zPrzezroczystoscia(Color c, int alpha) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), alpha);
    }
}
