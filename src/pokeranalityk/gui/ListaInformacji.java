package pokeranalityk.gui;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JComponent;

/**
 * Prosta lista wierszy "etykieta: wartość" rysowana ręcznie. Wiersz może być
 * wyróżniony kolorem (np. aktualna ulica).
 */
public class ListaInformacji extends JComponent {

    private static final long serialVersionUID = 1L;

    private final List<String[]> wiersze = new ArrayList<String[]>();
    private final List<Color> barwy = new ArrayList<Color>();
    private final List<Boolean> wyroznienia = new ArrayList<Boolean>();
    private int wysokoscWiersza = 17;

    /** Tworzy pustą listę wierszy informacyjnych. */
    public ListaInformacji() {
        setOpaque(false);
    }

    /** Ustawia wysokość wiersza w pikselach. */
    public void setWysokoscWiersza(int wysokoscWiersza) {
        this.wysokoscWiersza = wysokoscWiersza;
    }

    /** Usuwa wszystkie pozycje z listy. */
    public void wyczysc() {
        wiersze.clear();
        barwy.clear();
        wyroznienia.clear();
        repaint();
    }

    /**
     * Dodaje wiersz „etykieta: wartość” w domyślnym kolorze.
     * @param etykieta tekst po lewej
     * @param wartosc tekst po prawej
     */
    public void dodaj(String etykieta, String wartosc) {
        dodaj(etykieta, wartosc, Motyw.TEKST, false);
    }

    /**
     * Dodaje wiersz o podanym kolorze, opcjonalnie wyróżniony.
     * @param etykieta tekst po lewej
     * @param wartosc tekst po prawej lub null dla wiersza bez wartości
     * @param barwa kolor wartości
     * @param wyroznienie czy wiersz ma być podświetlony
     */
    public void dodaj(String etykieta, String wartosc, Color barwa, boolean wyroznienie) {
        wiersze.add(new String[] {etykieta, wartosc});
        barwy.add(barwa);
        wyroznienia.add(Boolean.valueOf(wyroznienie));
        repaint();
    }

    /** Rysuje komponent (Java2D). */
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Motyw.wygladz(g.create());
        int y = 0;
        int w = getWidth();
        for (int i = 0; i < wiersze.size(); i++) {
            String[] r = wiersze.get(i);
            boolean hl = wyroznienia.get(i).booleanValue();
            if (hl) {
                g2.setColor(Motyw.PANEL_JASNY);
                g2.fillRoundRect(0, y + 1, w, wysokoscWiersza - 1, 6, 6);
                g2.setColor(Motyw.AKCENT);
                g2.fillRect(0, y + 3, 3, wysokoscWiersza - 5);
            }
            int linia = y + wysokoscWiersza - 5;
            g2.setFont(Motyw.czcionka(hl ? Font.BOLD : Font.PLAIN, 12));
            if (r[1] == null) {
                g2.setColor(barwy.get(i));
                g2.drawString(r[0], 7, linia);
            } else {
                g2.setColor(Motyw.TEKST_PRZYGASZONY);
                g2.drawString(r[0], 4, linia);
                g2.setFont(Motyw.czcionka(Font.BOLD, 12));
                g2.setColor(barwy.get(i));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(r[1], w - fm.stringWidth(r[1]) - 2, linia);
            }
            y += wysokoscWiersza;
            if (y > getHeight()) {
                break;
            }
        }
        g2.dispose();
    }
}
