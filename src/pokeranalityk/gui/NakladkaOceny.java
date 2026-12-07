package pokeranalityk.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JEditorPane;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;

import pokeranalityk.logika.Analiza;
import pokeranalityk.logika.WynikDecyzji;
import pokeranalityk.logika.WariantPrzebicia;
import pokeranalityk.logika.Scenariusz;
import pokeranalityk.model.Akcja;
import pokeranalityk.model.Karta;

/**
 * Nakładka z oceną decyzji. Domyślnie pokazuje tylko to, co najważniejsze:
 * werdykt, pasek equity vs pot odds, EV opcji i jedno zdanie wyjaśnienia.
 * Pełna analiza jest dostępna pod przyciskiem "Szczegóły".
 */
public class NakladkaOceny extends JPanel {

    private static final long serialVersionUID = 1L;

    private final JLabel werdykt = new JLabel();
    private final JLabel punkty = new JLabel();
    private final JLabel ruchy = new JLabel();
    private final PasekEquity pasek = new PasekEquity();
    private final JLabel wierszEv = new JLabel();
    private final JLabel dlaczego = new JLabel();
    private final JLabel kartyPrzeciwnika = new JLabel();
    private final JEditorPane szczegoly = new JEditorPane();
    private final JScrollPane przewijanieSzczegolow;
    private final PrzyciskPokerowy dalej = new PrzyciskPokerowy("DALEJ  ▶", Motyw.AKCENT, 15, 160, 38);
    private final PrzyciskPokerowy podsumowanie = new PrzyciskPokerowy("ZAKOŃCZ SESJĘ", Motyw.PANEL_JASNY, 12, 140, 38);
    private final PrzyciskPokerowy wiecej = new PrzyciskPokerowy("SZCZEGÓŁY ▾", Motyw.PANEL_JASNY, 12, 130, 38);
    private Color akcent = Motyw.DOBRY;

    /** Tworzy nakładkę oceny z werdyktem, paskiem equity, tabelą EV, wyjaśnieniem i przyciskami. */
    public NakladkaOceny() {
        super(new BorderLayout(0, 8));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(16, 22, 14, 22));

        // nagłówek: werdykt + punkty
        JPanel naglowekOkna = new JPanel(new BorderLayout());
        naglowekOkna.setOpaque(false);
        werdykt.setFont(Motyw.czcionka(Font.BOLD, 24));
        punkty.setFont(Motyw.czcionka(Font.BOLD, 20));
        punkty.setForeground(Motyw.ZLOTY);
        naglowekOkna.add(werdykt, BorderLayout.WEST);
        naglowekOkna.add(punkty, BorderLayout.EAST);
        add(naglowekOkna, BorderLayout.NORTH);

        JPanel tresc = new JPanel();
        tresc.setOpaque(false);
        tresc.setLayout(new BoxLayout(tresc, BoxLayout.Y_AXIS));
        ruchy.setFont(Motyw.czcionka(Font.PLAIN, 14));
        ruchy.setForeground(Motyw.TEKST);
        dlaczego.setFont(Motyw.czcionka(Font.PLAIN, 14));
        dlaczego.setForeground(Motyw.TEKST);
        kartyPrzeciwnika.setFont(Motyw.czcionka(Font.PLAIN, 12));
        kartyPrzeciwnika.setForeground(Motyw.TEKST_PRZYGASZONY);
        dodajWiersz(tresc, ruchy, 12);
        dodajWiersz(tresc, pasek, 12);
        dodajWiersz(tresc, wierszEv, 12);
        dodajWiersz(tresc, dlaczego, 8);
        dodajWiersz(tresc, kartyPrzeciwnika, 8);

        szczegoly.setContentType("text/html");
        szczegoly.setEditable(false);
        szczegoly.setOpaque(false);
        szczegoly.setFocusable(false);
        przewijanieSzczegolow = new JScrollPane(szczegoly);
        przewijanieSzczegolow.setOpaque(false);
        przewijanieSzczegolow.getViewport().setOpaque(false);
        przewijanieSzczegolow.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Motyw.RAMKA));
        przewijanieSzczegolow.setAlignmentX(Component.LEFT_ALIGNMENT);
        przewijanieSzczegolow.setVisible(false);
        tresc.add(przewijanieSzczegolow);
        add(tresc, BorderLayout.CENTER);

        JPanel przyciski = new JPanel(new BorderLayout());
        przyciski.setOpaque(false);
        JPanel lewePrzyciski = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        lewePrzyciski.setOpaque(false);
        lewePrzyciski.add(wiecej);
        JPanel prawePrzyciski = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        prawePrzyciski.setOpaque(false);
        prawePrzyciski.add(podsumowanie);
        prawePrzyciski.add(dalej);
        przyciski.add(lewePrzyciski, BorderLayout.WEST);
        przyciski.add(prawePrzyciski, BorderLayout.EAST);
        add(przyciski, BorderLayout.SOUTH);

        wiecej.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                pokazSzczegoly(!przewijanieSzczegolow.isVisible());
            }
        });
    }

    private static void dodajWiersz(JPanel tresc, javax.swing.JComponent c, int odstepPo) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        tresc.add(c);
        tresc.add(Box.createVerticalStrut(odstepPo));
    }

    /**
     * Rejestruje akcję przycisku DALEJ.
     * @param l słuchacz zdarzenia
     */
    public void poKliknieciuDalej(ActionListener l) {
        dalej.addActionListener(l);
    }

    /**
     * Rejestruje akcję przycisku ZAKOŃCZ SESJĘ.
     * @param l słuchacz zdarzenia
     */
    public void poKliknieciuPodsumowania(ActionListener l) {
        podsumowanie.addActionListener(l);
    }

    /** Zwraca przycisk DALEJ (np. do ustawienia fokusu). */
    public PrzyciskPokerowy getPrzyciskDalej() {
        return dalej;
    }

    /** Sprawdza, czy szczegóły są rozwinięte. */
    public boolean czyRozwiniete() {
        return przewijanieSzczegolow.isVisible();
    }

    /** Wysokość nakładki bez szczegółów – tyle, ile potrzebuje treść. */
    public int wysokoscZwinieta(int width) {
        boolean bylo = przewijanieSzczegolow.isVisible();
        przewijanieSzczegolow.setVisible(false);
        int h = getPreferredSize().height;
        przewijanieSzczegolow.setVisible(bylo);
        return h;
    }

    private void pokazSzczegoly(boolean widoczny) {
        przewijanieSzczegolow.setVisible(widoczny);
        wiecej.setText(widoczny ? "UKRYJ \u25B4" : "SZCZEGÓŁY \u25BE");
        if (getParent() != null) {
            getParent().doLayout();
            getParent().repaint();
        }
        revalidate();
        repaint();
        przewinSzczegolyNaGore();
    }

    private void przewinSzczegolyNaGore() {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                szczegoly.setCaretPosition(0);
                przewijanieSzczegolow.getVerticalScrollBar().setValue(0);
            }
        });
    }

    /**
     * Wypełnia nakładkę danymi ocenionej decyzji i ją pokazuje.
     * @param r wynik decyzji
     */
    public void pokaz(WynikDecyzji r) {
        Scenariusz sc = r.getScenariusz();
        Analiza a = sc.getAnaliza();
        akcent = ListaHistorii.barwa(r.getOcena());

        werdykt.setText(r.getOcena().getSymbol() + "  " + r.getOcena().getEtykieta());
        werdykt.setForeground(akcent);
        punkty.setText("+" + r.getPunkty() + " pkt");

        ruchy.setText("<html>Twój ruch: <b>" + r.getDecyzja().opisz() + "</b>"
                + " &nbsp;&nbsp;·&nbsp;&nbsp; Najlepszy: <b><font color='#46C86E'>" + a.getNajlepszaAkcja()
                + "</font></b></html>");
        pasek.ustawWartosci(a.getEquityVsZakres(), a.getPotrzebneEquity());
        wierszEv.setText(htmlWierszaEv(r));
        int width = Math.max(300, getWidth() - 72);
        dlaczego.setText("<html><div style='width:" + width + "px'><b>Dlaczego?</b> " + zabezpiecz(r.getPodsumowanie())
                + "</div></html>");
        kartyPrzeciwnika.setText("<html>" + sc.getPrzeciwnik().getNazwa() + " miał: " + karty(sc.getKartyPrzeciwnika())
                + " &nbsp;·&nbsp; Twoja ręka: " + zabezpiecz(a.getNazwaRekiGracza()) + "</html>");
        szczegoly.setText(htmlSzczegolow(r));

        pokazSzczegoly(false);
        setVisible(true);
        repaint();
    }

    /** Rysuje komponent (Java2D). */
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Motyw.wygladz(g.create());
        g2.setColor(new Color(12, 14, 18, 242));
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
        g2.setColor(akcent);
        g2.setStroke(new java.awt.BasicStroke(2f));
        g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 18, 18);
        g2.dispose();
    }

    /** Tabelka EV: FOLD, CALL, najlepszy RAISE i (jeśli inny) wybrany RAISE. */
    private static String htmlWierszaEv(WynikDecyzji r) {
        Analiza a = r.getScenariusz().getAnaliza();
        double najlepsze = a.getNajlepszeEv();
        StringBuilder sb = new StringBuilder("<html><table cellspacing='4' cellpadding='0'><tr>");
        komorkaEv(sb, "FOLD", 0.0, czyWybrane(r, Akcja.FOLD, 0), najlepsze);
        komorkaEv(sb, "CALL", a.getEvCall(), czyWybrane(r, Akcja.CALL, 0), najlepsze);
        WariantPrzebicia najlepszePrzebicie = a.getNajlepszePrzebicie();
        if (najlepszePrzebicie != null) {
            komorkaEv(sb, "RAISE " + najlepszePrzebicie.getEtykieta(), najlepszePrzebicie.getEv(),
                    czyWybrane(r, Akcja.RAISE, najlepszePrzebicie.getPrzebicieDo()), najlepsze);
        }
        if (r.getDecyzja().getAkcja() == Akcja.RAISE && !r.getDecyzja().czyKoniecCzasu()
                && (najlepszePrzebicie == null || najlepszePrzebicie.getPrzebicieDo() != r.getDecyzja().getPrzebicieDo())) {
            komorkaEv(sb, "TWÓJ RAISE", r.getEvWybrane(), true, najlepsze);
        }
        sb.append("</tr></table></html>");
        return sb.toString();
    }

    private static boolean czyWybrane(WynikDecyzji r, Akcja akcja, int przebicieDo) {
        if (r.getDecyzja().czyKoniecCzasu()) {
            return akcja == Akcja.FOLD;
        }
        if (r.getDecyzja().getAkcja() != akcja) {
            return false;
        }
        return akcja != Akcja.RAISE || r.getDecyzja().getPrzebicieDo() == przebicieDo;
    }

    private static void komorkaEv(StringBuilder sb, String etykieta, double ev, boolean wybrany, double najlepsze) {
        boolean czyNajlepsze = ev >= najlepsze - 0.05;
        String bg = czyNajlepsze ? "#1E4A2E" : "#22262E";
        String ramka = wybrany ? "#F0C450" : (czyNajlepsze ? "#46C86E" : "#3A3F47");
        String barwaEv = ev > 0.05 ? "#46C86E" : (ev < -0.05 ? "#EB4646" : "#E6E8EC");
        sb.append("<td align='center' width='92' bgcolor='").append(bg).append("' style='border:2px solid ")
                .append(ramka).append("; padding:4px'>");
        sb.append("<font size='2' color='#C0C4CC'>").append(etykieta).append(wybrany ? " ★" : "")
                .append("</font><br>");
        sb.append("<font size='4' color='").append(barwaEv).append("'><b>")
                .append(String.format(Locale.US, "%+.0f", ev)).append("</b></font>");
        sb.append("</td>");
    }

    private static String htmlSzczegolow(WynikDecyzji r) {
        StringBuilder sb = new StringBuilder();
        sb.append("<html><body style='font-family:SansSerif; color:#E6E8EC; font-size:11px; margin:6px 0 0 0'>");
        sb.append("<ul style='margin-left:16px'>");
        List<String> wskazowki = r.getWskazowki();
        for (int i = 0; i < wskazowki.size(); i++) {
            sb.append("<li style='margin-bottom:4px'>").append(zabezpiecz(wskazowki.get(i))).append("</li>");
        }
        sb.append("</ul>");
        Analiza a = r.getScenariusz().getAnaliza();
        List<WariantPrzebicia> przebicia = a.getOpcjePrzebicia();
        sb.append("<div style='color:#969CA8'>Wszystkie przebicia: ");
        for (int i = 0; i < przebicia.size(); i++) {
            WariantPrzebicia o = przebicia.get(i);
            sb.append(i > 0 ? " · " : "").append(o.getEtykieta()).append(" (do ").append(o.getPrzebicieDo())
                    .append("): EV ").append(String.format(Locale.US, "%+.0f", o.getEv())).append(", fold ")
                    .append(Math.round(o.getSzansaFolda() * 100)).append("%");
        }
        sb.append("</div></body></html>");
        return sb.toString();
    }

    private static String karty(int[] karty) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < karty.length; i++) {
            Karta c = Karta.z(karty[i]);
            sb.append(i > 0 ? " " : "").append("<b><font color='").append(hex(rozjasnij(c.getKolor().getBarwa())))
                    .append("'>").append(Karta.znakRangi(c.getRanga())).append(c.getKolor().getSymbol())
                    .append("</font></b>");
        }
        return sb.toString();
    }

    private static Color rozjasnij(Color c) {
        if (c.getRed() < 60 && c.getGreen() < 60 && c.getBlue() < 60) {
            return new Color(235, 235, 235);
        }
        return new Color(Math.min(255, c.getRed() + 60), Math.min(255, c.getGreen() + 60),
                Math.min(255, c.getBlue() + 60));
    }

    /**
     * Zamienia kolor na zapis szesnastkowy HTML (#RRGGBB).
     * @param c kolor
     * @return zapis szesnastkowy
     */
    static String hex(Color c) {
        return String.format("#%02X%02X%02X", c.getRed(), c.getGreen(), c.getBlue());
    }

    private static String zabezpiecz(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
