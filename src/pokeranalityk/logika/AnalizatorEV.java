package pokeranalityk.logika;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import pokeranalityk.model.Karta;
import pokeranalityk.model.Przeciwnik;
import pokeranalityk.model.Ulica;

/**
 * Liczy wartość oczekiwaną (EV) decyzji gracza. Model upraszczający: po
 * decyzji gracza nie ma już dalszych zakładów (equity realizowane w całości),
 * przeciwnik na przebicie tylko pasuje albo sprawdza.
 *
 * <pre>
 * EV(fold)  = 0
 * EV(call)  = equity * (pula + 2 * bet) - bet
 * EV(raise) = P(fold) * (pula + bet)
 *           + (1 - P(fold)) * (equity_vs_call * (pula + 2 * raise) - raise)
 * </pre>
 */
public final class AnalizatorEV {

    public static final double[] MNOZNIKI_PRZEBICIA = {2.0, 2.5, 3.0, 4.0};
    public static final String[] ETYKIETY_PRZEBICIA = {"2x", "2.5x", "3x", "4x"};

    private static final int ITERACJE_GLOWNE = 6000;
    private static final int ITERACJE_PRZEBICIA = 2500;

    private AnalizatorEV() {
    }

    /**
     * Liczy pełną analizę scenariusza: equity, pot odds i EV wszystkich decyzji.
     * @param sc scenariusz
     * @param los generator liczb losowych
     * @return analiza scenariusza
     */
    public static Analiza analizuj(Scenariusz sc, Random los) {
        return analizuj(sc, los, ITERACJE_GLOWNE, ITERACJE_PRZEBICIA);
    }

    /** Szybka analiza (mniej iteracji) – do wybierania ciekawych scenariuszy. */
    public static double szybkieEquity(Scenariusz sc, Random los) {
        return KalkulatorEquity.oblicz(sc.getKartyGracza(), sc.getKartyWspolne(), sc.getZakresPrzeciwnika(), 800, los);
    }

    /**
     * Liczy analizę z podaną liczbą iteracji Monte Carlo.
     * @param sc scenariusz
     * @param los generator liczb losowych
     * @param iterGlowne iteracje dla equity
     * @param iterPrzebicia iteracje dla każdego wariantu przebicia
     * @return analiza scenariusza
     */
    static Analiza analizuj(Scenariusz sc, Random los, int iterGlowne, int iterPrzebicia) {
        int[] gracz = sc.getKartyGracza();
        int[] kartyWspolne = sc.getKartyWspolne();
        Zakres zakres = sc.getZakresPrzeciwnika();

        double eq = KalkulatorEquity.oblicz(gracz, kartyWspolne, zakres, iterGlowne, los);
        double eqLosowa = KalkulatorEquity.oblicz(gracz, kartyWspolne, zakres.jednolity(), iterGlowne / 2, los);
        int pula = sc.getPula();
        int zaklad = sc.getZaklad();
        double evCall = eq * (pula + 2.0 * zaklad) - zaklad;

        List<WariantPrzebicia> przebicia = new ArrayList<WariantPrzebicia>();
        int poprzedniaKwota = -1;
        for (int i = 0; i < MNOZNIKI_PRZEBICIA.length; i++) {
            int kwota = 5 * (int) Math.round(zaklad * MNOZNIKI_PRZEBICIA[i] / 5.0);
            kwota = Math.min(kwota, sc.getZetonyGracza());
            if (kwota <= zaklad || kwota == poprzedniaKwota) {
                continue;
            }
            poprzedniaKwota = kwota;
            String etykieta = kwota == sc.getZetonyGracza() ? "ALL-IN" : ETYKIETY_PRZEBICIA[i];
            przebicia.add(ocenPrzebicie(sc, etykieta, kwota, iterPrzebicia, los));
        }

        String nazwaReki = sc.getUlica() == Ulica.PREFLOP ? nazwaPreflop(gracz) : nazwaUkladu(gracz, kartyWspolne);
        int outy = policzOuty(gracz, kartyWspolne);
        return new Analiza(eq, eqLosowa, sc.getPotrzebneEquity(), evCall, przebicia, nazwaReki, outy);
    }

    /** Analiza dowolnej kwoty przebicia (np. własnej kwoty wpisanej przez gracza). */
    public static WariantPrzebicia ocenPrzebicie(Scenariusz sc, String etykieta, int przebicieDo, int iteracje,
                                            Random los) {
        Przeciwnik v = sc.getPrzeciwnik();
        Zakres zakres = sc.getZakresPrzeciwnika();
        double mnoznik = przebicieDo / (double) sc.getZaklad();
        double obrona = ModelZakresu.czescBroniona(v, sc.getUlica(), mnoznik);
        double prog = zakres.silaDlaNajlepszych(obrona);
        double pFold = zakres.udzialPonizej(prog);
        Zakres zakresSprawdzenia = zakres.zMinimalnaSila(prog);
        double eqPoSprawdzeniu = KalkulatorEquity.oblicz(sc.getKartyGracza(), sc.getKartyWspolne(), zakresSprawdzenia,
                iteracje, los);
        if (eqPoSprawdzeniu < 0) {
            eqPoSprawdzeniu = 0;
            pFold = 1.0;
        }
        int pula = sc.getPula();
        int zaklad = sc.getZaklad();
        double ev = pFold * (pula + zaklad) + (1 - pFold) * (eqPoSprawdzeniu * (pula + 2.0 * przebicieDo) - przebicieDo);
        return new WariantPrzebicia(etykieta, przebicieDo, pFold, eqPoSprawdzeniu, ev);
    }

    /** Liczba kart, które dają kolor lub strita (tylko flop/turn, gdy układu jeszcze nie ma). */
    static int policzOuty(int[] gracz, int[] kartyWspolne) {
        if (kartyWspolne.length < 3 || kartyWspolne.length >= 5) {
            return 0;
        }
        int[] karty = new int[2 + kartyWspolne.length + 1];
        karty[0] = gracz[0];
        karty[1] = gracz[1];
        System.arraycopy(kartyWspolne, 0, karty, 2, kartyWspolne.length);
        int biezacy = OcenaUkladu.kategoria(OcenaUkladu.ocen(karty, karty.length - 1));
        if (biezacy >= OcenaUkladu.STRIT) {
            return 0;
        }
        boolean[] uzyte = new boolean[52];
        for (int i = 0; i < karty.length - 1; i++) {
            uzyte[karty[i]] = true;
        }
        int[] stolPlus = new int[kartyWspolne.length + 1];
        System.arraycopy(kartyWspolne, 0, stolPlus, 0, kartyWspolne.length);
        int outy = 0;
        for (int c = 0; c < 52; c++) {
            if (uzyte[c]) {
                continue;
            }
            karty[karty.length - 1] = c;
            int kat = OcenaUkladu.kategoria(OcenaUkladu.ocen(karty, karty.length));
            if (kat == OcenaUkladu.STRIT || kat == OcenaUkladu.KOLOR
                    || kat == OcenaUkladu.POKER) {
                // nie liczymy outa, jeśli strit/kolor powstaje na samym stole
                stolPlus[kartyWspolne.length] = c;
                int katStolu = stolPlus.length >= 5
                        ? OcenaUkladu.kategoria(OcenaUkladu.ocen(stolPlus, stolPlus.length)) : 0;
                if (katStolu != kat) {
                    outy++;
                }
            }
        }
        return outy;
    }

    /**
     * Zwraca nazwę układu gracza na stole (np. „Top para”).
     * @param gracz karty gracza
     * @param kartyWspolne karty wspólne
     * @return nazwa układu
     */
    static String nazwaUkladu(int[] gracz, int[] kartyWspolne) {
        int[] karty = new int[2 + kartyWspolne.length];
        karty[0] = gracz[0];
        karty[1] = gracz[1];
        System.arraycopy(kartyWspolne, 0, karty, 2, kartyWspolne.length);
        int wynik = OcenaUkladu.ocen(karty, karty.length);
        int kat = OcenaUkladu.kategoria(wynik);
        String nazwa = OcenaUkladu.nazwaKategorii(kat);
        if (kat == OcenaUkladu.PARA) {
            int rangaPary = (wynik >> 16) & 0xF;
            int najwyzszaNaStole = 0;
            for (int i = 0; i < kartyWspolne.length; i++) {
                najwyzszaNaStole = Math.max(najwyzszaNaStole, Karta.rangaZ(kartyWspolne[i]));
            }
            boolean graczJaMa = Karta.rangaZ(gracz[0]) == rangaPary || Karta.rangaZ(gracz[1]) == rangaPary;
            if (!graczJaMa) {
                nazwa = "Para na stole";
            } else if (Karta.rangaZ(gracz[0]) == Karta.rangaZ(gracz[1])) {
                nazwa = rangaPary > najwyzszaNaStole ? "Overpara" : "Para w ręce (pocket pair)";
            } else if (rangaPary == najwyzszaNaStole) {
                nazwa = "Top para";
            } else {
                nazwa = "Środkowa/niska para";
            }
        }
        return nazwa;
    }

    /**
     * Zwraca opis ręki startowej, np. „AKs (top 3% rąk)”.
     * @param gracz karty gracza
     * @return opis ręki
     */
    static String nazwaPreflop(int[] gracz) {
        int r1 = Karta.rangaZ(gracz[0]);
        int r2 = Karta.rangaZ(gracz[1]);
        int hi = Math.max(r1, r2);
        int lo = Math.min(r1, r2);
        StringBuilder sb = new StringBuilder();
        sb.append(Karta.znakRangi(hi)).append(Karta.znakRangi(lo));
        if (hi != lo) {
            sb.append(Karta.kolorZ(gracz[0]) == Karta.kolorZ(gracz[1]) ? "s" : "o");
        }
        double proc = RankingPreflop.percentyl(gracz[0], gracz[1]);
        sb.append(" (top ").append(Math.max(1, Math.round(proc * 100))).append("% rąk)");
        return sb.toString();
    }
}
