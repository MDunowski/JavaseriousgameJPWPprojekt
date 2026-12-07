package pokeranalityk.gui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;

import javax.swing.JComponent;

/** Duży zegar odliczający czas na decyzję z paskiem postępu. */
public class WyswietlaczCzasu extends JComponent {

    private static final long serialVersionUID = 1L;

    private double pozostalo;
    private double limit = 1;
    private boolean trwa;

    /** Tworzy wyświetlacz stopera. */
    public WyswietlaczCzasu() {
        setOpaque(false);
    }

    /**
     * Ustawia stan stopera i odrysowuje go.
     * @param pozostalo pozostały czas w sekundach
     * @param limit limit czasu w sekundach
     * @param trwa czy odliczanie trwa
     */
    public void aktualizuj(double pozostalo, double limit, boolean trwa) {
        this.pozostalo = Math.max(0, pozostalo);
        this.limit = limit;
        this.trwa = trwa;
        repaint();
    }

    /** Rysuje komponent (Java2D). */
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Motyw.wygladz(g.create());
        int w = getWidth();
        int h = getHeight();
        g2.setColor(new Color(8, 9, 12));
        g2.fillRoundRect(0, 0, w, h - 10, 10, 10);
        g2.setColor(Motyw.RAMKA);
        g2.drawRoundRect(0, 0, w - 1, h - 11, 10, 10);

        int sekundy = (int) Math.ceil(pozostalo);
        String tekst = String.format("%02d:%02d", sekundy / 60, sekundy % 60);
        Color c = Motyw.TEKST;
        if (trwa && pozostalo <= 5) {
            c = Motyw.ZLY;
        } else if (!trwa) {
            c = Motyw.TEKST_PRZYGASZONY;
        }
        g2.setColor(c);
        g2.setFont(Motyw.czcionka(Font.BOLD, 30));
        PanelStolu.rysujNaSrodku(g2, tekst, w / 2, (h - 10) / 2);

        double ulamek = limit <= 0 ? 0 : pozostalo / limit;
        g2.setColor(Motyw.PANEL_JASNY);
        g2.setStroke(new BasicStroke(1f));
        g2.fillRoundRect(0, h - 6, w, 6, 6, 6);
        g2.setColor(ulamek > 0.33 ? Motyw.DOBRY : (ulamek > 0.15 ? Motyw.OK : Motyw.ZLY));
        g2.fillRoundRect(0, h - 6, (int) (w * ulamek), 6, 6, 6);
        g2.dispose();
    }
}
