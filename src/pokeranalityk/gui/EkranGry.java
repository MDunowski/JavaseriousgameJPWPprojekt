package pokeranalityk.gui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.List;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JMenu;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JRadioButtonMenuItem;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.Timer;

import pokeranalityk.zapis.ZapisPostepow;
import pokeranalityk.logika.WynikDecyzji;
import pokeranalityk.logika.SesjaGry;
import pokeranalityk.logika.Ocena;
import pokeranalityk.logika.Scenariusz;
import pokeranalityk.model.Akcja;
import pokeranalityk.model.Decyzja;
import pokeranalityk.model.PoziomTrudnosci;
import pokeranalityk.model.Przeciwnik;
import pokeranalityk.model.Ulica;

/**
 * Ekran rozgrywki: stół w środku, panele informacyjne po bokach, pasek
 * decyzji na dole. Steruje przebiegiem: scenariusz → analiza → decyzja w
 * limicie czasu → ocena EV i wskazówka → kolejne rozdanie.
 */
public class EkranGry extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final int SZER_BOKU = 176;

    private final OknoGlowne oknoGlowne;
    private final ZapisPostepow postepy;

    private final PanelStolu panelStolu = new PanelStolu() {
        private static final long serialVersionUID = 1L;

        @Override
        public void doLayout() {
            int maxH = getHeight() - 196;
            int w = getWidth() - 32;
            int h = nakladka.czyRozwiniete() ? maxH : Math.min(maxH, nakladka.wysokoscZwinieta(w));
            nakladka.setBounds(16, 34 + (maxH - h) / 3, w, h);
            nakladka.validate();
        }
    };
    private final NakladkaOceny nakladka = new NakladkaOceny();
    private final DolnyPasek dolnyPasek = new DolnyPasek();
    private final ListaInformacji panelAkcji = new ListaInformacji();
    private final ListaInformacji panelInfo = new ListaInformacji();
    private final ListaInformacji panelPrzeciwnika = new ListaInformacji();
    private final WyswietlaczCzasu zegar = new WyswietlaczCzasu();
    private final ListaHistorii historia = new ListaHistorii();
    private final JTextArea notatki = new JTextArea();

    private final Timer stoper;
    private SesjaGry sesja;
    private Scenariusz scenariusz;
    private boolean czekaNaDecyzje;
    private long poczatekOdcinka;
    private double uplynieteWczesniej;

    /**
     * Tworzy ekran gry: panele boczne, stół, nakładkę oceny i dolny pasek.
     * @param oknoGlowne główne okno aplikacji
     * @param postepy obiekt zapisu postępów gracza
     */
    public EkranGry(OknoGlowne oknoGlowne, ZapisPostepow postepy) {
        super(new BorderLayout());
        this.oknoGlowne = oknoGlowne;
        this.postepy = postepy;
        setBackground(Motyw.TLO);

        add(zbudujLewyPanel(), BorderLayout.WEST);
        add(zbudujPrawyPanel(), BorderLayout.EAST);
        add(panelStolu, BorderLayout.CENTER);
        add(dolnyPasek, BorderLayout.SOUTH);
        panelStolu.add(nakladka);
        nakladka.setVisible(false);

        stoper = new Timer(100, new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                takt();
            }
        });

        podepnijPrzyciski();
    }

    private JPanel zbudujLewyPanel() {
        JPanel p = kolumna();
        p.add(new PanelSekcji("AKCJE", panelAkcji, 150));
        p.add(Box.createVerticalStrut(8));
        p.add(new PanelSekcji("INFORMACJE", panelInfo, 140));
        panelInfo.setToolTipText("<html><b>Potrzebne equity</b> (pot odds) = do sprawdzenia / (pula + do sprawdzenia).<br>"
                + "Jeśli Twoje equity jest wyższe – CALL się opłaca.</html>");
        p.add(Box.createVerticalStrut(8));

        notatki.setLineWrap(true);
        notatki.setWrapStyleWord(true);
        notatki.setBackground(Motyw.PANEL_JASNY);
        notatki.setForeground(Motyw.TEKST);
        notatki.setCaretColor(Motyw.TEKST);
        notatki.setFont(Motyw.czcionka(Font.PLAIN, 12));
        notatki.setBorder(BorderFactory.createEmptyBorder(4, 5, 4, 5));
        JScrollPane sp = new JScrollPane(notatki);
        sp.setBorder(BorderFactory.createEmptyBorder());
        p.add(new PanelSekcji("NOTATKI", sp, 0));
        return p;
    }

    private JPanel zbudujPrawyPanel() {
        JPanel p = kolumna();
        p.add(new PanelSekcji("CZAS", zegar, 104));
        p.add(Box.createVerticalStrut(8));
        p.add(new PanelSekcji("PRZECIWNIK", panelPrzeciwnika, 130));
        p.add(Box.createVerticalStrut(8));
        p.add(new PanelSekcji("HISTORIA", historia, 0));
        return p;
    }

    private static JPanel kolumna() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(10, 8, 10, 8));
        p.setPreferredSize(new Dimension(SZER_BOKU, 600));
        return p;
    }

    private void podepnijPrzyciski() {
        dolnyPasek.przyciskCall.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                zdecyduj(Akcja.CALL, 0);
            }
        });
        dolnyPasek.przyciskFold.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                zdecyduj(Akcja.FOLD, 0);
            }
        });
        dolnyPasek.przyciskRaise.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (scenariusz != null) {
                    zdecyduj(Akcja.RAISE, kwotaPrzebicia(dolnyPasek.getWybranyMnoznik()));
                }
            }
        });
        dolnyPasek.przyciskWlasnaKwota.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                zapytajOKwote();
            }
        });
        dolnyPasek.addPropertyChangeListener("raiseSize", new PropertyChangeListener() {
            public void propertyChange(PropertyChangeEvent zdarzenie) {
                odswiezPrzyciskRaise();
            }
        });
        dolnyPasek.przyciskMenu.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                pokazMenu((Component) e.getSource());
            }
        });
        nakladka.poKliknieciuDalej(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                nastepneRozdanie();
            }
        });
        nakladka.poKliknieciuPodsumowania(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                zakonczSesje();
            }
        });
    }

    // ------------------------------------------------------------------ przebieg gry

    /**
     * Rozpoczyna nową sesję treningową na wybranym poziomie i pokazuje pierwsze rozdanie.
     * @param poziomTrudnosci poziom trudności sesji
     */
    public void rozpocznijSesje(PoziomTrudnosci poziomTrudnosci) {
        sesja = new SesjaGry(poziomTrudnosci);
        historia.wyczysc();
        notatki.setText("");
        dolnyPasek.setTekstPoziomu(poziomTrudnosci.getPoziom() + " – " + poziomTrudnosci.getEtykieta());
        dolnyPasek.setTekstWyniku("0");
        nastepneRozdanie();
    }

    /** Sprawdza, czy trwa sesja z co najmniej jedną decyzją. */
    public boolean czyAktywnaSesja() {
        return sesja != null && sesja.getStatystyki().getRozdania() > 0;
    }

    private void nastepneRozdanie() {
        nakladka.setVisible(false);
        scenariusz = sesja.nastepnyScenariusz();
        PoziomTrudnosci d = sesja.getPoziomTrudnosci();
        String tekstEq = d.czyPokazEquity() ? proc(scenariusz.getAnaliza().getEquityVsZakres()) : "?";
        panelStolu.setScenariusz(scenariusz, tekstEq);
        odswiezPanele();
        odswiezPrzyciskRaise();
        dolnyPasek.przyciskCall.setPodpis(String.valueOf(scenariusz.getZaklad()));
        dolnyPasek.setDecyzjaAktywna(true);
        czekaNaDecyzje = true;
        uplynieteWczesniej = 0;
        poczatekOdcinka = System.nanoTime();
        stoper.start();
        takt();
    }

    private void takt() {
        if (sesja == null) {
            return;
        }
        double limit = sesja.getPoziomTrudnosci().getLimitCzasuSek();
        double pozostalo = limit - uplyniete();
        zegar.aktualizuj(pozostalo, limit, czekaNaDecyzje);
        if (czekaNaDecyzje && pozostalo <= 0) {
            zakonczDecyzje(new Decyzja(Akcja.FOLD, 0, limit, true));
        }
    }

    private double uplyniete() {
        if (!stoper.isRunning()) {
            return uplynieteWczesniej;
        }
        return uplynieteWczesniej + (System.nanoTime() - poczatekOdcinka) / 1e9;
    }

    /** Wstrzymanie stopera na czas okien dialogowych. */
    private void wstrzymajStoper() {
        if (stoper.isRunning()) {
            uplynieteWczesniej = uplyniete();
            stoper.stop();
        }
    }

    private void wznowStoper() {
        if (czekaNaDecyzje && !stoper.isRunning()) {
            poczatekOdcinka = System.nanoTime();
            stoper.start();
        }
    }

    private void zdecyduj(Akcja akcja, int przebicieDo) {
        if (!czekaNaDecyzje) {
            return;
        }
        double uzyte = uplyniete();
        zakonczDecyzje(new Decyzja(akcja, przebicieDo, uzyte, false));
    }

    private void zakonczDecyzje(Decyzja d) {
        czekaNaDecyzje = false;
        stoper.stop();
        uplynieteWczesniej = d.getCzasSek();
        dolnyPasek.setDecyzjaAktywna(false);
        WynikDecyzji r = sesja.ocen(d);
        postepy.zapiszDecyzje(r);
        if (r.getOcena() == Ocena.OPTYMALNA || r.getOcena() == Ocena.DOPUSZCZALNA) {
            oknoGlowne.getDzwiek().zagrajDobrze();
        } else {
            oknoGlowne.getDzwiek().zagrajZle();
        }
        historia.dodaj(r);
        dolnyPasek.setTekstWyniku(String.valueOf(sesja.getStatystyki().getWynik()));
        panelStolu.setOdkryjPrzeciwnika(true);
        panelStolu.setTekstEquityGracza(proc(scenariusz.getAnaliza().getEquityVsZakres()));
        zegar.aktualizuj(sesja.getPoziomTrudnosci().getLimitCzasuSek() - d.getCzasSek(),
                sesja.getPoziomTrudnosci().getLimitCzasuSek(), false);
        odswiezPanele();
        panelStolu.doLayout();
        nakladka.pokaz(r);
        nakladka.getPrzyciskDalej().requestFocusInWindow();
    }

    private int kwotaPrzebicia(double mnoznik) {
        int kwota = 5 * (int) Math.round(scenariusz.getZaklad() * mnoznik / 5.0);
        return Math.min(kwota, scenariusz.getZetonyGracza());
    }

    private void odswiezPrzyciskRaise() {
        if (scenariusz != null) {
            dolnyPasek.przyciskRaise.setPodpis("do " + kwotaPrzebicia(dolnyPasek.getWybranyMnoznik()));
        }
    }

    private void zapytajOKwote() {
        if (!czekaNaDecyzje) {
            return;
        }
        wstrzymajStoper();
        int min = scenariusz.getMinPrzebicie();
        int max = scenariusz.getZetonyGracza();
        String wejscie = JOptionPane.showInputDialog(this,
                "Podbij do kwoty (" + min + " – " + max + "):", "Własna kwota przebicia",
                JOptionPane.QUESTION_MESSAGE);
        wznowStoper();
        if (wejscie == null || !czekaNaDecyzje) {
            return;
        }
        try {
            int kwota = Integer.parseInt(wejscie.trim());
            if (kwota < min || kwota > max) {
                throw new NumberFormatException();
            }
            zdecyduj(Akcja.RAISE, kwota);
        } catch (NumberFormatException ex) {
            wstrzymajStoper();
            JOptionPane.showMessageDialog(this, "Podaj liczbę całkowitą z przedziału " + min + " – " + max + ".",
                    "Nieprawidłowa kwota", JOptionPane.WARNING_MESSAGE);
            wznowStoper();
        }
    }

    // ------------------------------------------------------------------ panele

    private void odswiezPanele() {
        PoziomTrudnosci d = sesja.getPoziomTrudnosci();
        Ulica ulica = scenariusz.getUlica();

        panelAkcji.wyczysc();
        Ulica[] ulice = Ulica.values();
        for (int i = 0; i < ulice.length; i++) {
            boolean biezacy = ulice[i] == ulica;
            panelAkcji.dodaj(ulice[i].getEtykieta(), null,
                    ulice[i].ordinal() <= ulica.ordinal() ? Motyw.TEKST : Motyw.TEKST_PRZYGASZONY, biezacy);
        }
        List<String> wpisy = scenariusz.getHistoriaAkcji();
        for (int i = Math.max(0, wpisy.size() - 2); i < wpisy.size(); i++) {
            panelAkcji.dodaj("› " + skroc(wpisy.get(i)), null, Motyw.TEKST_PRZYGASZONY, false);
        }

        panelInfo.wyczysc();
        boolean odkryj = !czekaNaDecyzje;
        panelInfo.dodaj("Rozdanie:", "#" + scenariusz.getNumerRozdania());
        panelInfo.dodaj("Pula:", String.valueOf(scenariusz.getPulaZZakladem()), Motyw.ZLOTY, false);
        panelInfo.dodaj("Do sprawdzenia:", String.valueOf(scenariusz.getZaklad()));
        panelInfo.dodaj("Potrzebne equity:", d.czyPokazPotOdds() || odkryj ? proc0(scenariusz.getPotrzebneEquity()) : "?",
                Motyw.ZLOTY, false);
        panelInfo.dodaj("Twoje żetony:", String.valueOf(scenariusz.getZetonyGracza()));
        panelInfo.dodaj("Seria:", String.valueOf(sesja.getStatystyki().getSeria()));

        Przeciwnik v = scenariusz.getPrzeciwnik();
        panelPrzeciwnika.wyczysc();
        panelPrzeciwnika.dodaj(v.getNazwa(), null, Motyw.AKCENT, false);
        String typ = d == PoziomTrudnosci.LATWY || odkryj ? krotkiTyp(v) : "?";
        panelPrzeciwnika.dodaj("Typ:", typ, Motyw.ZLOTY, false);
        panelPrzeciwnika.dodaj("VPIP:", v.getVpip() + "%");
        panelPrzeciwnika.dodaj("PFR:", v.getPfr() + "%");
        panelPrzeciwnika.dodaj("AF:", String.valueOf(v.getAf()));
        panelPrzeciwnika.setToolTipText(d == PoziomTrudnosci.LATWY || odkryj
                ? "<html><b>" + v.getTyp().getEtykieta() + "</b><br>" + v.getTyp().getOpis() + "<br><br>"
                + OPIS_STATYSTYK + "</html>"
                : "<html>" + OPIS_STATYSTYK + "</html>");
    }

    private static String krotkiTyp(Przeciwnik v) {
        String etykieta = v.getTyp().getEtykieta();
        int p = etykieta.indexOf(" (");
        return p > 0 ? etykieta.substring(0, p) : etykieta;
    }

    private static String skroc(String s) {
        return s.length() > 24 ? s.substring(0, 23) + "…" : s;
    }

    private static final String OPIS_STATYSTYK =
            "<b>VPIP</b> – jak często gra rękę (im więcej, tym słabszy zakres)<br>"
            + "<b>PFR</b> – jak często podbija przed flopem<br>"
            + "<b>AF</b> – agresja: niski = bet to zwykle silna ręka, wysoki = dużo blefów";

    /** Formatuje ułamek jako procent bez miejsc po przecinku (0.253 → „25%”). */
    static String proc0(double v) {
        return Math.round(v * 100) + "%";
    }

    /** Formatuje ułamek jako procent z jednym miejscem po przecinku (0.253 → „25.3%”). */
    static String proc(double v) {
        return String.format(Locale.US, "%.1f%%", v * 100);
    }

    // ------------------------------------------------------------------ menu

    private void pokazMenu(Component kotwica) {
        JPopupMenu popup = new JPopupMenu();
        JMenu menuPoziomu = new JMenu("Poziom trudności (nowa sesja)");
        PoziomTrudnosci[] wszystkie = PoziomTrudnosci.values();
        for (int i = 0; i < wszystkie.length; i++) {
            final PoziomTrudnosci d = wszystkie[i];
            JRadioButtonMenuItem pozycja = new JRadioButtonMenuItem(d.getPoziom() + ". " + d.getEtykieta() + " – "
                    + d.getLimitCzasuSek() + " s");
            pozycja.setSelected(sesja != null && sesja.getPoziomTrudnosci() == d);
            pozycja.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    zmienPoziom(d);
                }
            });
            menuPoziomu.add(pozycja);
        }
        popup.add(menuPoziomu);
        final javax.swing.JCheckBoxMenuItem pozycjaDzwieku = new javax.swing.JCheckBoxMenuItem("Dźwięk",
                oknoGlowne.getDzwiek().czyWlaczony());
        pozycjaDzwieku.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                oknoGlowne.getDzwiek().setWlaczony(pozycjaDzwieku.isSelected());
            }
        });
        popup.add(pozycjaDzwieku);
        popup.add(pozycja("Jak grać?", new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                wstrzymajStoper();
                TekstyPomocy.pokazInstrukcje(EkranGry.this);
                wznowStoper();
            }
        }));
        popup.addSeparator();
        popup.add(pozycja("Zakończ sesję (podsumowanie)", new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                zakonczSesje();
            }
        }));
        popup.add(pozycja("Wyjście z gry", new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                oknoGlowne.zamknijAplikacje();
            }
        }));
        popup.show(kotwica, 0, -popup.getPreferredSize().height - 4);
    }

    private static JMenuItem pozycja(String tekst, ActionListener l) {
        JMenuItem it = new JMenuItem(tekst);
        it.addActionListener(l);
        return it;
    }

    private void zmienPoziom(PoziomTrudnosci d) {
        if (sesja != null && sesja.getPoziomTrudnosci() == d) {
            return;
        }
        wstrzymajStoper();
        if (czyAktywnaSesja()) {
            int ok = JOptionPane.showConfirmDialog(this,
                    "Zmiana poziomu rozpocznie nową sesję. Bieżąca sesja zostanie zapisana. Kontynuować?",
                    "Poziom trudności", JOptionPane.YES_NO_OPTION);
            if (ok != JOptionPane.YES_OPTION) {
                wznowStoper();
                return;
            }
            postepy.zapiszKoniecSesji(sesja.getStatystyki());
        }
        stoper.stop();
        oknoGlowne.setPoziomTrudnosci(d);
        rozpocznijSesje(d);
    }

    /** Kończy sesję: zatrzymuje stoper, zapisuje postępy i pokazuje podsumowanie. */
    public void zakonczSesje() {
        stoper.stop();
        czekaNaDecyzje = false;
        dolnyPasek.setDecyzjaAktywna(false);
        if (sesja == null) {
            oknoGlowne.pokazMenu();
            return;
        }
        postepy.zapiszKoniecSesji(sesja.getStatystyki());
        String html = TekstyPomocy.htmlPodsumowania(sesja.getStatystyki(), sesja.getPoziomTrudnosci(), postepy);
        int wybor = OknoInformacji.pokaz(this, "Podsumowanie sesji", html,
                new String[] {"Menu główne", "Nowa sesja"}, 520, 500);
        if (wybor == 1) {
            rozpocznijSesje(sesja.getPoziomTrudnosci());
        } else {
            sesja = null;
            oknoGlowne.pokazMenu();
        }
    }

    /** Wywoływane przy zamykaniu okna. */
    public void zapiszPrzyWyjsciu() {
        if (sesja != null && sesja.getStatystyki().getRozdania() > 0) {
            postepy.zapiszKoniecSesji(sesja.getStatystyki());
            sesja = null;
        }
        stoper.stop();
    }
}
