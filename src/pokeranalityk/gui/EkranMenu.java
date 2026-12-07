package pokeranalityk.gui;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.geom.Point2D;
import java.awt.geom.RoundRectangle2D;

import javax.swing.JPanel;

import pokeranalityk.model.Karta;
import pokeranalityk.model.PoziomTrudnosci;
import pokeranalityk.model.Kolor;

/** Menu główne gry. */
public class EkranMenu extends JPanel {

    private static final long serialVersionUID = 1L;

    private final OknoGlowne oknoGlowne;
    private final PrzyciskPokerowy przyciskPoziomu;
    private final PrzyciskPokerowy przyciskDzwieku;

    /**
     * Tworzy menu główne z przyciskami: start, poziom, postępy, instrukcja, wyjście i dźwięk.
     * @param oknoGlowneGry główne okno aplikacji
     */
    public EkranMenu(OknoGlowne oknoGlowneGry) {
        this.oknoGlowne = oknoGlowneGry;
        setLayout(null);
        setBackground(Motyw.TLO);

        int w = 300;
        int h = 50;
        int x = (1024 - w) / 2;
        int y = 330;

        PrzyciskPokerowy przyciskStart = new PrzyciskPokerowy("ROZPOCZNIJ TRENING", Motyw.AKCENT, 18);
        przyciskStart.setBounds(x, y, w, h);
        przyciskStart.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                oknoGlowne.rozpocznijGre();
            }
        });
        add(przyciskStart);

        przyciskPoziomu = new PrzyciskPokerowy("", Motyw.PANEL_JASNY, 15);
        przyciskPoziomu.setBounds(x, y + 62, w, h);
        przyciskPoziomu.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                PoziomTrudnosci[] wszystkie = PoziomTrudnosci.values();
                PoziomTrudnosci dalej = wszystkie[(oknoGlowne.getPoziomTrudnosci().ordinal() + 1) % wszystkie.length];
                oknoGlowne.setPoziomTrudnosci(dalej);
            }
        });
        add(przyciskPoziomu);

        PrzyciskPokerowy postepy = new PrzyciskPokerowy("TWOJE POSTĘPY", Motyw.PANEL_JASNY, 15);
        postepy.setBounds(x, y + 124, w, h);
        postepy.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                oknoGlowne.pokazPostepy();
            }
        });
        add(postepy);

        PrzyciskPokerowy pomoc = new PrzyciskPokerowy("JAK GRAĆ?", Motyw.PANEL_JASNY, 15);
        pomoc.setBounds(x, y + 186, w, h);
        pomoc.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                TekstyPomocy.pokazInstrukcje(EkranMenu.this);
            }
        });
        add(pomoc);

        PrzyciskPokerowy przyciskWyjscie = new PrzyciskPokerowy("WYJŚCIE", Motyw.PANEL_JASNY, 15);
        przyciskWyjscie.setBounds(x, y + 248, w, h);
        przyciskWyjscie.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                oknoGlowne.zamknijAplikacje();
            }
        });
        add(przyciskWyjscie);
        przyciskDzwieku = new PrzyciskPokerowy("", Motyw.PANEL_JASNY, 12);
        przyciskDzwieku.setBounds(1024 - 160 - 16, 16, 160, 32);
        przyciskDzwieku.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                oknoGlowne.getDzwiek().setWlaczony(!oknoGlowne.getDzwiek().czyWlaczony());
                odswiezPrzyciskDzwieku();
            }
        });
        add(przyciskDzwieku);
        odswiezPoziom();
    }

    private void odswiezPrzyciskDzwieku() {
        boolean on = oknoGlowne.getDzwiek().czyWlaczony();
        przyciskDzwieku.setText(on ? "\u266B  DŹWIĘK: WŁ" : "\u266B  DŹWIĘK: WYŁ");
        przyciskDzwieku.setSelected(on);
    }

    /** Odświeża napisy przycisków poziomu trudności i dźwięku. */
    public void odswiezPoziom() {
        PoziomTrudnosci d = oknoGlowne.getPoziomTrudnosci();
        przyciskPoziomu.setText("POZIOM: " + d.getEtykieta().toUpperCase() + "  \u25B8");
        odswiezPrzyciskDzwieku();
        repaint();
    }

    /** Rysuje komponent (Java2D). */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = Motyw.wygladz(g.create());
        int w = getWidth();
        int h = getHeight();
        // stół w tle
        g2.setPaint(new RadialGradientPaint(new Point2D.Float(w / 2f, h / 2f), w * 0.55f,
                new float[] {0f, 1f}, new Color[] {new Color(24, 70, 52), Motyw.TLO}));
        g2.fillRect(0, 0, w, h);
        g2.setColor(new Color(255, 255, 255, 14));
        g2.setStroke(new java.awt.BasicStroke(3f));
        g2.draw(new RoundRectangle2D.Float(90, 120, w - 180, h - 200, h - 200, h - 200));

        // karty dekoracyjne
        RysowanieKart.rysujKarte(g2, Karta.z(14, Kolor.PIK), w / 2 - 70, 56, 64, 90);
        RysowanieKart.rysujKarte(g2, Karta.z(13, Kolor.KIER), w / 2 + 6, 56, 64, 90);

        g2.setFont(Motyw.czcionka(Font.BOLD, 46));
        g2.setColor(Motyw.TEKST);
        PanelStolu.rysujNaSrodku(g2, "POKEROWY ANALITYK", w / 2, 196);
        g2.setFont(Motyw.czcionka(Font.PLAIN, 17));
        g2.setColor(Motyw.ZLOTY);
        PanelStolu.rysujNaSrodku(g2, "Poligon doświadczalny Texas Hold'em", w / 2, 240);
        g2.setFont(Motyw.czcionka(Font.PLAIN, 13));
        g2.setColor(Motyw.TEKST_PRZYGASZONY);
        PanelStolu.rysujNaSrodku(g2, "Trenuj szacowanie equity, pot odds i decyzje według EV", w / 2, 268);
        PanelStolu.rysujNaSrodku(g2, oknoGlowne.getPoziomTrudnosci().getOpis(), w / 2, 300);

        g2.setFont(Motyw.czcionka(Font.PLAIN, 11));
        g2.setColor(new Color(120, 126, 138));
        PanelStolu.rysujNaSrodku(g2, "Michał Dunowski, s203152, EiT 2A · Języki programowania wysokiego poziomu",
                w / 2, h - 18);
        g2.dispose();
    }
}
