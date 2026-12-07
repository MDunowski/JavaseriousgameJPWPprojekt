package pokeranalityk.logika;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import pokeranalityk.model.Przeciwnik;
import pokeranalityk.model.TypGracza;
import pokeranalityk.model.Ulica;

/**
 * Generator losowych scenariuszy rozdań. Spośród kilku wylosowanych sytuacji
 * częściej wybiera te "na granicy" (equity blisko wymaganego), bo na nich
 * najlepiej uczy się liczenia pot odds.
 */
public class GeneratorScenariuszy {

    private static final int[] MIEJSCA_PRZECIWNIKOW = {1, 2, 4, 5, 6};
    private static final double[] WIELKOSCI_ZAKLADU = {0.33, 0.5, 0.66, 0.75, 1.0, 1.25};
    private static final int KANDYDACI = 5;
    private static final double SZANSA_WYBORU_GRANICZNEGO = 0.65;
    public static final int MALY_BLIND = 10;
    public static final int DUZY_BLIND = 20;

    private final Random los;

    /**
     * Tworzy generator.
     * @param los generator liczb losowych
     */
    public GeneratorScenariuszy(Random los) {
        this.los = los;
    }

    /**
     * Losuje kilka scenariuszy i częściej wybiera ten z decyzją „na granicy”, po czym liczy dla niego analizę.
     * @param numerRozdania numer rozdania w sesji
     * @return scenariusz z analizą
     */
    public Scenariusz generuj(int numerRozdania) {
        Scenariusz najlepsze = null;
        double najlepszaBliskosc = Double.MAX_VALUE;
        Scenariusz pierwszy = null;
        for (int i = 0; i < KANDYDACI; i++) {
            Scenariusz sc = losowyScenariusz(numerRozdania);
            if (pierwszy == null) {
                pierwszy = sc;
            }
            double eq = AnalizatorEV.szybkieEquity(sc, los);
            double bliskosc = Math.abs(eq - sc.getPotrzebneEquity());
            if (bliskosc < najlepszaBliskosc) {
                najlepszaBliskosc = bliskosc;
                najlepsze = sc;
            }
        }
        Scenariusz wybrany = los.nextDouble() < SZANSA_WYBORU_GRANICZNEGO ? najlepsze : pierwszy;
        wybrany.setAnaliza(AnalizatorEV.analizuj(wybrany, los));
        return wybrany;
    }

    private Scenariusz losowyScenariusz(int numerRozdania) {
        while (true) {
            Scenariusz sc = sprobujLosowyScenariusz(numerRozdania);
            if (sc != null) {
                return sc;
            }
        }
    }

    private Scenariusz sprobujLosowyScenariusz(int numerRozdania) {
        TypGracza[] typy = TypGracza.values();
        List<Przeciwnik> przeciwnicy = new ArrayList<Przeciwnik>();
        for (int i = 0; i < MIEJSCA_PRZECIWNIKOW.length; i++) {
            int miejsce = MIEJSCA_PRZECIWNIKOW[i];
            TypGracza typ = typy[los.nextInt(typy.length)];
            przeciwnicy.add(Przeciwnik.losowy("GRACZ " + miejsce, miejsce, typ, los));
        }
        Przeciwnik przeciwnik = przeciwnicy.get(los.nextInt(przeciwnicy.size()));
        for (int i = 0; i < przeciwnicy.size(); i++) {
            Przeciwnik o = przeciwnicy.get(i);
            o.setSpasowany(o != przeciwnik);
        }

        Ulica ulica = losowaUlica();
        int[] talia = potasowanaTalia();
        int[] gracz = {talia[0], talia[1]};
        int[] kartyWspolne = new int[ulica.getKartyNaStole()];
        for (int i = 0; i < kartyWspolne.length; i++) {
            kartyWspolne[i] = talia[2 + i];
        }

        int pula;
        int zaklad;
        List<String> wpisy = new ArrayList<String>();
        if (ulica == Ulica.PREFLOP) {
            pula = MALY_BLIND + DUZY_BLIND;
            zaklad = DUZY_BLIND * 2 + 5 * (2 + los.nextInt(5)); // 50..70
            wpisy.add("Blindy " + MALY_BLIND + "/" + DUZY_BLIND);
            wpisy.add("G" + przeciwnik.getMiejsce() + " RAISE " + zaklad);
            wpisy.add("Pozostali: FOLD");
        } else {
            pula = 10 * (6 + los.nextInt(35)); // 60..400
            double ulamek = WIELKOSCI_ZAKLADU[los.nextInt(WIELKOSCI_ZAKLADU.length)];
            zaklad = Math.max(DUZY_BLIND, 5 * (int) Math.round(pula * ulamek / 5.0));
            String kto = "G" + przeciwnik.getMiejsce();
            wpisy.add(przeciwnik.getPfr() * 2 >= przeciwnik.getVpip() ? "PREFLOP: " + kto + " RAISE" : "PREFLOP: " + kto + " LIMP");
            wpisy.add("PREFLOP: Ty CALL");
            if (ulica.ordinal() > Ulica.FLOP.ordinal()) {
                wpisy.add("FLOP: CHECK, CHECK");
            }
            if (ulica.ordinal() > Ulica.TURN.ordinal()) {
                wpisy.add("TURN: CHECK, CHECK");
            }
            wpisy.add(ulica.getEtykieta() + ": " + kto + " BET " + zaklad);
        }
        int zetonyGracza = Math.max(10 * (60 + los.nextInt(141)), zaklad * 5);
        if (przeciwnik.getZetony() < zaklad * 4) {
            przeciwnik.setZetony(zaklad * 4 + 10 * los.nextInt(50));
        }

        int[] martwe = new int[2 + kartyWspolne.length];
        martwe[0] = gracz[0];
        martwe[1] = gracz[1];
        System.arraycopy(kartyWspolne, 0, martwe, 2, kartyWspolne.length);
        Zakres zakres = ModelZakresu.zakresZakladu(przeciwnik, ulica, kartyWspolne, martwe);
        double suma = zakres.sumaWag();
        if (suma < 3.0) {
            return null;
        }
        int idx = zakres.losuj(los, suma);
        int[] kartyPrzeciwnika = {zakres.karta1(idx), zakres.karta2(idx)};

        int dealer = ulica == Ulica.PREFLOP ? Scenariusz.MIEJSCE_GRACZA : 1 + los.nextInt(6);
        Scenariusz sc = new Scenariusz(numerRozdania, ulica, gracz, kartyWspolne, pula, zaklad, zetonyGracza, przeciwnik,
                przeciwnicy, kartyPrzeciwnika, dealer);
        sc.getHistoriaAkcji().addAll(wpisy);
        sc.setZakresPrzeciwnika(zakres);
        return sc;
    }

    private Ulica losowaUlica() {
        double x = los.nextDouble();
        if (x < 0.15) {
            return Ulica.PREFLOP;
        } else if (x < 0.50) {
            return Ulica.FLOP;
        } else if (x < 0.75) {
            return Ulica.TURN;
        }
        return Ulica.RIVER;
    }

    private int[] potasowanaTalia() {
        int[] talia = new int[52];
        for (int i = 0; i < 52; i++) {
            talia[i] = i;
        }
        for (int i = 51; i > 0; i--) {
            int j = los.nextInt(i + 1);
            int t = talia[i];
            talia[i] = talia[j];
            talia[j] = t;
        }
        return talia;
    }
}
