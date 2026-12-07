package pokeranalityk.gui;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JComponent;

import pokeranalityk.logika.WynikDecyzji;
import pokeranalityk.logika.Ocena;

/** Historia ostatnich decyzji (najnowsze na górze). */
public class ListaHistorii extends JComponent {

    private static final long serialVersionUID = 1L;
    private static final int WIERSZ = 30;

    private final List<WynikDecyzji> pozycje = new ArrayList<WynikDecyzji>();

    /** Tworzy pustą listę historii decyzji. */
    public ListaHistorii() {
        setOpaque(false);
    }

    /**
     * Dodaje wynik decyzji na początek listy.
     * @param r wynik ocenionej decyzji
     */
    public void dodaj(WynikDecyzji r) {
        pozycje.add(0, r);
        repaint();
    }

    /** Usuwa wszystkie pozycje z listy. */
    public void wyczysc() {
        pozycje.clear();
        repaint();
    }

    /** Rysuje komponent (Java2D). */
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Motyw.wygladz(g.create());
        int w = getWidth();
        if (pozycje.isEmpty()) {
            g2.setColor(Motyw.TEKST_PRZYGASZONY);
            g2.setFont(Motyw.czcionka(Font.ITALIC, 11));
            g2.drawString("Brak decyzji", 4, 14);
        }
        int y = 0;
        for (int i = 0; i < pozycje.size() && y + WIERSZ <= getHeight(); i++) {
            WynikDecyzji r = pozycje.get(i);
            Color c = barwa(r.getOcena());
            g2.setColor(Motyw.PANEL_JASNY);
            g2.fillRoundRect(0, y, w, WIERSZ - 3, 6, 6);
            g2.setColor(c);
            g2.fillRect(0, y + 2, 3, WIERSZ - 7);

            g2.setFont(Motyw.czcionka(Font.BOLD, 11));
            g2.setColor(Motyw.TEKST);
            String naglowek = "#" + r.getScenariusz().getNumerRozdania() + " " + r.getScenariusz().getUlica().getEtykieta();
            g2.drawString(naglowek, 7, y + 12);
            String pkt = "+" + r.getPunkty();
            FontMetrics fm = g2.getFontMetrics();
            g2.setColor(c);
            g2.drawString(pkt, w - fm.stringWidth(pkt) - 4, y + 12);

            g2.setFont(Motyw.czcionka(Font.PLAIN, 10));
            g2.setColor(Motyw.TEKST_PRZYGASZONY);
            String linia = r.getOcena().getSymbol() + " " + r.getDecyzja().opisz()
                    + String.format(java.util.Locale.US, "  EV %+.0f", r.getEvWybrane());
            g2.drawString(linia, 7, y + 24);
            y += WIERSZ;
        }
        g2.dispose();
    }

    /**
     * Zwraca kolor odpowiadający ocenie decyzji (zielony, żółty lub czerwony).
     * @param g ocena decyzji
     * @return kolor oceny
     */
    static Color barwa(Ocena g) {
        switch (g) {
            case OPTYMALNA:
                return Motyw.DOBRY;
            case DOPUSZCZALNA:
                return Motyw.OK;
            default:
                return Motyw.ZLY;
        }
    }
}
