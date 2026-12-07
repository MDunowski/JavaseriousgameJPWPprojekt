package pokeranalityk.gui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RadialGradientPaint;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Point2D;
import java.awt.geom.RoundRectangle2D;
import java.util.List;

import javax.swing.JPanel;

import pokeranalityk.logika.Scenariusz;
import pokeranalityk.model.Karta;
import pokeranalityk.model.Przeciwnik;

/**
 * Stół pokerowy: owalny filc, sześć miejsc, karty wspólne, pula i zakład
 * przeciwnika. Nad stołem może być wyświetlona nakładka z oceną decyzji.
 */
public class PanelStolu extends JPanel {

    private static final long serialVersionUID = 1L;

    private static final int SZER_KARTY = 52;
    private static final int WYS_KARTY = 74;
    private static final int SZER_MIEJSCA = 132;
    private static final int WYS_MIEJSCA = 46;

    private Scenariusz scenariusz;
    private boolean odkryjPrzeciwnika;
    private String tekstEquityGracza = "?";
    private String komunikat = "";

    /** Tworzy pusty panel stołu. */
    public PanelStolu() {
        setLayout(null);
        setBackground(Motyw.TLO);
        setOpaque(true);
    }

    /** Ustawia rozdanie do narysowania i tekst equity gracza. */
    public void setScenariusz(Scenariusz scenariusz, String tekstEquityGracza) {
        this.scenariusz = scenariusz;
        this.tekstEquityGracza = tekstEquityGracza;
        this.odkryjPrzeciwnika = false;
        repaint();
    }

    /** Ustawia, czy karty przeciwnika mają być odkryte. */
    public void setOdkryjPrzeciwnika(boolean odkryj) {
        this.odkryjPrzeciwnika = odkryj;
        repaint();
    }

    /** Ustawia tekst equity wyświetlany obok gracza. */
    public void setTekstEquityGracza(String tekst) {
        this.tekstEquityGracza = tekst;
        repaint();
    }

    /** Komunikat w środku stołu, gdy nie ma scenariusza (np. ładowanie). */
    public void setKomunikat(String komunikat) {
        this.komunikat = komunikat;
        repaint();
    }

    private int cx() {
        return getWidth() / 2;
    }

    private int cy() {
        return getHeight() / 2 - 8;
    }

    /** Środek miejsca przy stole (1-6, 3 = gracz). */
    Point srodekMiejsca(int miejsce) {
        int cx = cx();
        int cy = cy();
        int dx = 262;
        switch (miejsce) {
            case 1:
                return new Point(cx + dx, cy - 118);
            case 2:
                return new Point(cx + dx, cy + 118);
            case 3:
                return new Point(cx, cy + 252);
            case 4:
                return new Point(cx - dx, cy + 118);
            case 5:
                return new Point(cx - dx, cy - 118);
            default:
                return new Point(cx, cy - 250);
        }
    }

    /** Rysuje komponent (Java2D). */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = Motyw.wygladz(g.create());
        rysujStol(g2);
        if (scenariusz == null) {
            g2.setColor(Motyw.TEKST);
            g2.setFont(Motyw.czcionka(Font.BOLD, 18));
            rysujNaSrodku(g2, komunikat, cx(), cy());
        } else {
            rysujKartyWspolne(g2);
            List<Przeciwnik> przeciwnicy = scenariusz.getPrzeciwnicy();
            for (int i = 0; i < przeciwnicy.size(); i++) {
                rysujPrzeciwnika(g2, przeciwnicy.get(i));
            }
            rysujGracza(g2);
            rysujDealera(g2);
        }
        g2.dispose();
    }

    private void rysujStol(Graphics2D g2) {
        int w = 600;
        int h = 420;
        int x = cx() - w / 2;
        int y = cy() - h / 2;
        // poświata pod stołem
        g2.setPaint(new RadialGradientPaint(new Point2D.Float(cx(), cy()), w * 0.62f,
                new float[] {0f, 1f}, new Color[] {new Color(40, 60, 55, 120), new Color(0, 0, 0, 0)}));
        g2.fillRect(0, 0, getWidth(), getHeight());
        // banda
        RoundRectangle2D banda = new RoundRectangle2D.Float(x - 22, y - 22, w + 44, h + 44, h + 44, h + 44);
        g2.setPaint(new GradientPaint(0, y - 22, Motyw.BANDA_KRAWEDZ, 0, y + h + 22, Motyw.BANDA));
        g2.fill(banda);
        g2.setColor(new Color(0, 0, 0, 160));
        g2.setStroke(new BasicStroke(2f));
        g2.draw(banda);
        // filc
        RoundRectangle2D sukno = new RoundRectangle2D.Float(x, y, w, h, h, h);
        g2.setPaint(new RadialGradientPaint(new Point2D.Float(cx(), cy() - 30), w * 0.55f,
                new float[] {0f, 1f}, new Color[] {Motyw.SUKNO_SRODEK, Motyw.SUKNO_KRAWEDZ}));
        g2.fill(sukno);
        g2.setColor(new Color(255, 255, 255, 30));
        g2.setStroke(new BasicStroke(2f));
        g2.draw(new RoundRectangle2D.Float(x + 14, y + 14, w - 28, h - 28, h - 28, h - 28));
        // logo na filcu
        g2.setFont(Motyw.czcionka(Font.BOLD, 15));
        g2.setColor(new Color(255, 255, 255, 28));
        rysujNaSrodku(g2, "POKEROWY ANALITYK", cx(), cy() + 104);
    }

    private void rysujKartyWspolne(Graphics2D g2) {
        int[] kartyWspolne = scenariusz.getKartyWspolne();
        int odstep = 8;
        int suma = 5 * SZER_KARTY + 4 * odstep;
        int x0 = cx() - suma / 2;
        int y0 = cy() - WYS_KARTY / 2 + 6;
        for (int i = 0; i < 5; i++) {
            int x = x0 + i * (SZER_KARTY + odstep);
            if (i < kartyWspolne.length) {
                RysowanieKart.rysujKarte(g2, Karta.z(kartyWspolne[i]), x, y0, SZER_KARTY, WYS_KARTY);
            } else {
                RysowanieKart.rysujPustePole(g2, x, y0, SZER_KARTY, WYS_KARTY);
            }
        }
        // pula
        String pula = "Pula: " + scenariusz.getPulaZZakladem();
        g2.setFont(Motyw.czcionka(Font.BOLD, 15));
        FontMetrics fm = g2.getFontMetrics();
        int pw = fm.stringWidth(pula) + 26;
        int py = y0 - 40;
        g2.setColor(new Color(0, 0, 0, 120));
        g2.fillRoundRect(cx() - pw / 2, py, pw, 26, 26, 26);
        g2.setColor(Motyw.ZLOTY);
        rysujNaSrodku(g2, pula, cx(), py + 13);
        g2.setFont(Motyw.czcionka(Font.PLAIN, 11));
        g2.setColor(new Color(255, 255, 255, 150));
        rysujNaSrodku(g2, scenariusz.getUlica().getEtykieta(), cx(), y0 + WYS_KARTY + 16);
    }

    private void rysujPrzeciwnika(Graphics2D g2, Przeciwnik o) {
        Point c = srodekMiejsca(o.getMiejsce());
        boolean spasowany = o.czySpasowany();
        boolean przeciwnik = o == scenariusz.getPrzeciwnik();

        // karty nad boksem
        int cw = 36;
        int ch = 50;
        int kartyY = c.y - WYS_MIEJSCA / 2 - ch + 12;
        if (!spasowany) {
            if (odkryjPrzeciwnika && przeciwnik) {
                int[] kp = scenariusz.getKartyPrzeciwnika();
                RysowanieKart.rysujKarte(g2, Karta.z(kp[0]), c.x - cw - 2, kartyY - 8, cw + 4, ch + 8);
                RysowanieKart.rysujKarte(g2, Karta.z(kp[1]), c.x + 2, kartyY - 8, cw + 4, ch + 8);
            } else {
                RysowanieKart.rysujRewers(g2, c.x - cw + 2, kartyY, cw, ch);
                RysowanieKart.rysujRewers(g2, c.x - 2, kartyY, cw, ch);
            }
        }

        rysujMiejsce(g2, c, o.getNazwa(), spasowany ? "PAS" : String.valueOf(o.getZetony()), spasowany,
                przeciwnik ? Motyw.AKCENT : null);

        if (spasowany) {
            return; // spasowani gracze bez HUD-u – mniej szumu na stole
        }
        // HUD ze statystykami
        int hy = c.y + WYS_MIEJSCA / 2 + 2;
        int hw = 118;
        int hh = 44;
        g2.setColor(new Color(0, 0, 0, spasowany ? 90 : 150));
        g2.fillRoundRect(c.x - hw / 2, hy, hw, hh, 8, 8);
        g2.setFont(Motyw.czcionka(Font.PLAIN, 11));
        Color kolorHud = spasowany ? Motyw.TEKST_PRZYGASZONY : Motyw.TEKST;
        rysujLinieHud(g2, "VPIP:", o.getVpip() + "%", c.x - hw / 2 + 8, hy + 13, hw - 16, kolorHud);
        rysujLinieHud(g2, "PFR:", o.getPfr() + "%", c.x - hw / 2 + 8, hy + 26, hw - 16, kolorHud);
        rysujLinieHud(g2, "AF:", String.valueOf(o.getAf()), c.x - hw / 2 + 8, hy + 39, hw - 16, kolorHud);

        if (przeciwnik) {
            rysujZaklad(g2, c, scenariusz.getZaklad());
        }
    }

    private void rysujGracza(Graphics2D g2) {
        Point c = srodekMiejsca(Scenariusz.MIEJSCE_GRACZA);
        int[] kg = scenariusz.getKartyGracza();
        int w = 54;
        int h = 76;
        int y = c.y - WYS_MIEJSCA / 2 - h + 18;
        RysowanieKart.rysujKarte(g2, Karta.z(kg[0]), c.x - w - 1, y, w, h);
        RysowanieKart.rysujKarte(g2, Karta.z(kg[1]), c.x + 1, y, w, h);
        rysujMiejsce(g2, c, "TY (GRACZ 3)", String.valueOf(scenariusz.getZetonyGracza()), false, Motyw.ZLOTY);

        // equity obok boksu gracza
        int bx = c.x + SZER_MIEJSCA / 2 + 8;
        int by = c.y - 20;
        g2.setColor(new Color(0, 0, 0, 150));
        g2.fillRoundRect(bx, by, 96, 40, 8, 8);
        g2.setFont(Motyw.czcionka(Font.PLAIN, 11));
        g2.setColor(Motyw.TEKST_PRZYGASZONY);
        g2.drawString("Equity:", bx + 8, by + 15);
        g2.setFont(Motyw.czcionka(Font.BOLD, 15));
        g2.setColor(Motyw.ZLOTY);
        g2.drawString(tekstEquityGracza, bx + 8, by + 33);
    }

    private void rysujMiejsce(Graphics2D g2, Point c, String nazwa, String zetony, boolean spasowany,
                              Color wyroznienie) {
        int x = c.x - SZER_MIEJSCA / 2;
        int y = c.y - WYS_MIEJSCA / 2;
        g2.setColor(spasowany ? new Color(20, 22, 27, 150) : Motyw.MIEJSCE);
        g2.fillRoundRect(x, y, SZER_MIEJSCA, WYS_MIEJSCA, WYS_MIEJSCA, WYS_MIEJSCA);
        g2.setStroke(new BasicStroke(wyroznienie != null ? 2f : 1.2f));
        g2.setColor(wyroznienie != null ? wyroznienie : Motyw.RAMKA);
        g2.drawRoundRect(x, y, SZER_MIEJSCA, WYS_MIEJSCA, WYS_MIEJSCA, WYS_MIEJSCA);
        // awatar
        int a = WYS_MIEJSCA - 10;
        g2.setColor(spasowany ? new Color(60, 60, 66) : new Color(80, 86, 100));
        g2.fill(new Ellipse2D.Float(x + 5, y + 5, a, a));
        g2.setColor(spasowany ? Motyw.TEKST_PRZYGASZONY : Motyw.TEKST);
        g2.setFont(Motyw.czcionka(Font.BOLD, 13));
        String inicjal = nazwa.startsWith("TY") ? "TY" : nazwa.substring(nazwa.length() - 1);
        rysujNaSrodku(g2, inicjal, x + 5 + a / 2, y + 5 + a / 2);

        int tx = x + a + 12;
        g2.setFont(Motyw.czcionka(Font.BOLD, 12));
        g2.setColor(spasowany ? Motyw.TEKST_PRZYGASZONY : Motyw.TEKST);
        g2.drawString(nazwa, tx, y + 19);
        g2.setFont(Motyw.czcionka(Font.BOLD, 13));
        g2.setColor(spasowany ? Motyw.TEKST_PRZYGASZONY : Motyw.ZLOTY);
        g2.drawString(zetony, tx, y + 36);
    }

    private void rysujZaklad(Graphics2D g2, Point miejsce, int kwota) {
        // żetony między miejscem a środkiem stołu
        double t = 0.42;
        int bx = (int) (miejsce.x + (cx() - miejsce.x) * t);
        int by = (int) (miejsce.y + (cy() - miejsce.y) * t) + 8;
        if (miejsce.y < cy() - 200) {
            by = miejsce.y + 72;
        }
        for (int i = 0; i < 3; i++) {
            rysujZeton(g2, bx - 22, by - 4 - i * 4, i == 2 ? Motyw.AKCENT : new Color(40, 90, 200));
        }
        g2.setFont(Motyw.czcionka(Font.BOLD, 13));
        String s = String.valueOf(kwota);
        FontMetrics fm = g2.getFontMetrics();
        int w = fm.stringWidth(s) + 14;
        g2.setColor(new Color(0, 0, 0, 170));
        g2.fillRoundRect(bx - 4, by - 10, w, 20, 20, 20);
        g2.setColor(Color.WHITE);
        g2.drawString(s, bx + 3, by + 5);
    }

    private void rysujZeton(Graphics2D g2, int x, int y, Color c) {
        g2.setColor(c.darker());
        g2.fillOval(x, y + 2, 18, 10);
        g2.setColor(c);
        g2.fillOval(x, y, 18, 10);
        g2.setColor(new Color(255, 255, 255, 180));
        g2.setStroke(new BasicStroke(1.2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 1f,
                new float[] {3f, 3f}, 0f));
        g2.drawOval(x + 2, y + 1, 14, 8);
        g2.setStroke(new BasicStroke(1f));
    }

    private void rysujDealera(Graphics2D g2) {
        Point s = srodekMiejsca(scenariusz.getMiejsceDealera());
        int x;
        int y;
        if (scenariusz.getMiejsceDealera() == Scenariusz.MIEJSCE_GRACZA) {
            x = s.x - SZER_MIEJSCA / 2 - 26;
            y = s.y - 12;
        } else if (s.x < cx() - 50) {
            x = s.x + SZER_MIEJSCA / 2 + 4;
            y = s.y - 30;
        } else if (s.x > cx() + 50) {
            x = s.x - SZER_MIEJSCA / 2 - 26;
            y = s.y - 30;
        } else {
            x = s.x + SZER_MIEJSCA / 2 + 6;
            y = s.y - 12;
        }
        g2.setColor(new Color(245, 245, 245));
        g2.fillOval(x, y, 22, 22);
        g2.setColor(new Color(60, 60, 60));
        g2.drawOval(x, y, 22, 22);
        g2.setFont(Motyw.czcionka(Font.BOLD, 12));
        rysujNaSrodku(g2, "D", x + 11, y + 11);
    }

    private static void rysujLinieHud(Graphics2D g2, String etykieta, String wartosc, int x, int y, int w,
                                    Color barwa) {
        FontMetrics fm = g2.getFontMetrics();
        g2.setColor(Motyw.TEKST_PRZYGASZONY);
        g2.drawString(etykieta, x, y);
        g2.setColor(barwa);
        g2.drawString(wartosc, x + w - fm.stringWidth(wartosc), y);
    }

    /**
     * Rysuje tekst wyśrodkowany względem podanego punktu.
     * @param g2 kontekst graficzny
     * @param s tekst
     * @param x środek w poziomie
     * @param y środek w pionie
     */
    static void rysujNaSrodku(Graphics2D g2, String s, int x, int y) {
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(s, x - fm.stringWidth(s) / 2, y - fm.getHeight() / 2 + fm.getAscent());
    }
}
