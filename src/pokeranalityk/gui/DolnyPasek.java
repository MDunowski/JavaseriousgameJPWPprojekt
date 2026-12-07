package pokeranalityk.gui;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GradientPaint;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JPanel;

/**
 * Dolny pasek nawigacyjny (zgodnie z wymaganiem: menu w dolnej części ekranu):
 * poziom i wynik, przyciski decyzji CALL / FOLD / RAISE, wielkość przebicia,
 * przycisk MENU oraz logo.
 */
public class DolnyPasek extends JPanel {

    private static final long serialVersionUID = 1L;
    public static final int WYSOKOSC = 100;
    public static final double[] WIELKOSCI = {2.0, 2.5, 3.0, 4.0};
    private static final String[] ETYKIETY_WIELKOSCI = {"2x", "2.5x", "3x", "4x"};

    final PrzyciskPokerowy przyciskCall = new PrzyciskPokerowy("CALL", new java.awt.Color(40, 110, 200), 20);
    final PrzyciskPokerowy przyciskFold = new PrzyciskPokerowy("FOLD", new java.awt.Color(90, 96, 108), 20);
    final PrzyciskPokerowy przyciskRaise = new PrzyciskPokerowy("RAISE", Motyw.AKCENT, 20);
    final PrzyciskPokerowy[] przyciskiWielkosci = new PrzyciskPokerowy[WIELKOSCI.length];
    final PrzyciskPokerowy przyciskWlasnaKwota = new PrzyciskPokerowy("Własna kwota", Motyw.PANEL_JASNY, 11);
    final PrzyciskPokerowy przyciskMenu = new PrzyciskPokerowy("MENU", Motyw.PANEL_JASNY, 14);

    private String tekstPoziomu = "";
    private String tekstWyniku = "0";
    private int wybranaWielkosc = 1;

    /** Tworzy dolny pasek z przyciskami decyzji, wyborem wielkości przebicia i przyciskiem MENU. */
    public DolnyPasek() {
        setLayout(null);
        setPreferredSize(new Dimension(1024, WYSOKOSC));
        setOpaque(true);

        przyciskCall.setBounds(196, 14, 140, 62);
        przyciskFold.setBounds(348, 14, 140, 62);
        przyciskRaise.setBounds(500, 14, 140, 62);
        add(przyciskCall);
        add(przyciskFold);
        add(przyciskRaise);

        for (int i = 0; i < WIELKOSCI.length; i++) {
            final int idx = i;
            PrzyciskPokerowy b = new PrzyciskPokerowy(ETYKIETY_WIELKOSCI[i], Motyw.PANEL_JASNY, 12);
            b.setBounds(652 + i * 46, 14, 42, 28);
            b.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    wybierzWielkosc(idx);
                }
            });
            przyciskiWielkosci[i] = b;
            add(b);
        }
        przyciskWlasnaKwota.setBounds(652, 48, 180, 28);
        add(przyciskWlasnaKwota);

        przyciskMenu.setBounds(852, 12, 160, 36);
        add(przyciskMenu);
        wybierzWielkosc(1);
    }

    /**
     * Zaznacza wybraną wielkość przebicia (2x, 2.5x, 3x, 4x) i powiadamia o zmianie.
     * @param idx indeks wielkości w tablicy WIELKOSCI
     */
    public void wybierzWielkosc(int idx) {
        wybranaWielkosc = idx;
        for (int i = 0; i < przyciskiWielkosci.length; i++) {
            przyciskiWielkosci[i].setSelected(i == idx);
        }
        firePropertyChange("raiseSize", -1, idx);
    }

    /** Zwraca wybrany mnożnik przebicia (2, 2.5, 3 lub 4). */
    public double getWybranyMnoznik() {
        return WIELKOSCI[wybranaWielkosc];
    }

    /** Włącza lub wyłącza przyciski decyzji. */
    public void setDecyzjaAktywna(boolean wlaczony) {
        przyciskCall.setEnabled(wlaczony);
        przyciskFold.setEnabled(wlaczony);
        przyciskRaise.setEnabled(wlaczony);
        przyciskWlasnaKwota.setEnabled(wlaczony);
        for (int i = 0; i < przyciskiWielkosci.length; i++) {
            przyciskiWielkosci[i].setEnabled(wlaczony);
        }
    }

    /** Ustawia tekst pola POZIOM. */
    public void setTekstPoziomu(String tekstPoziomu) {
        this.tekstPoziomu = tekstPoziomu;
        repaint();
    }

    /** Ustawia tekst pola WYNIK. */
    public void setTekstWyniku(String tekstWyniku) {
        this.tekstWyniku = tekstWyniku;
        repaint();
    }

    /** Rysuje komponent (Java2D). */
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Motyw.wygladz(g.create());
        g2.setPaint(new GradientPaint(0, 0, new java.awt.Color(28, 31, 38), 0, getHeight(), Motyw.TLO));
        g2.fillRect(0, 0, getWidth(), getHeight());
        g2.setColor(Motyw.RAMKA);
        g2.drawLine(0, 0, getWidth(), 0);

        rysujPoleInfo(g2, 12, 12, 168, 34, "POZIOM:", tekstPoziomu);
        rysujPoleInfo(g2, 12, 54, 168, 34, "WYNIK:", tekstWyniku);

        // logo
        int lx = 852;
        int ly = 54;
        Motyw.rysujRamke(g2, lx, ly, 160, 34);
        g2.setFont(Motyw.czcionka(Font.BOLD, 16));
        g2.setColor(Motyw.AKCENT);
        g2.drawString("♠", lx + 12, ly + 23);
        g2.setColor(Motyw.TEKST);
        g2.setFont(Motyw.czcionka(Font.BOLD, 11));
        g2.drawString("POKEROWY", lx + 32, ly + 15);
        g2.setColor(Motyw.ZLOTY);
        g2.drawString("ANALITYK", lx + 32, ly + 28);
        g2.dispose();
    }

    private static void rysujPoleInfo(Graphics2D g2, int x, int y, int w, int h, String etykieta, String wartosc) {
        Motyw.rysujRamke(g2, x, y, w, h);
        g2.setFont(Motyw.czcionka(Font.PLAIN, 12));
        g2.setColor(Motyw.TEKST_PRZYGASZONY);
        g2.drawString(etykieta, x + 10, y + 22);
        g2.setFont(Motyw.czcionka(Font.BOLD, 14));
        g2.setColor(Motyw.TEKST);
        g2.drawString(wartosc, x + 74, y + 22);
    }
}
