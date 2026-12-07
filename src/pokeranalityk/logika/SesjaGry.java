package pokeranalityk.logika;

import java.util.List;
import java.util.Random;

import pokeranalityk.model.Akcja;
import pokeranalityk.model.Decyzja;
import pokeranalityk.model.PoziomTrudnosci;

/**
 * Logika sesji treningowej niezależna od interfejsu: losuje scenariusze,
 * ocenia decyzje względem EV, przyznaje punkty i zbiera statystyki.
 */
public class SesjaGry {

    /** Tolerancja oceny jako ułamek puli – różnice EV poniżej tego progu traktujemy jako równe. */
    private static final double TOLERANCJA = 0.03;
    private static final int PUNKTY_BAZOWE = 100;
    private static final int PREMIA_ZA_SZYBKOSC = 50;
    private static final int PUNKTY_DOPUSZCZALNA = 40;

    private final Random los;
    private final GeneratorScenariuszy generator;
    private final PoziomTrudnosci poziomTrudnosci;
    private final StatystykiSesji statystyki = new StatystykiSesji();
    private Scenariusz biezacy;

    public SesjaGry(PoziomTrudnosci poziomTrudnosci) {
        this(poziomTrudnosci, new Random());
    }

    public SesjaGry(PoziomTrudnosci poziomTrudnosci, Random los) {
        this.poziomTrudnosci = poziomTrudnosci;
        this.los = los;
        this.generator = new GeneratorScenariuszy(los);
    }

    public PoziomTrudnosci getPoziomTrudnosci() {
        return poziomTrudnosci;
    }

    public StatystykiSesji getStatystyki() {
        return statystyki;
    }

    public Scenariusz getBiezacy() {
        return biezacy;
    }

    public Scenariusz nastepnyScenariusz() {
        biezacy = generator.generuj(statystyki.getRozdania() + 1);
        return biezacy;
    }

    public WynikDecyzji ocen(Decyzja d) {
        Scenariusz sc = biezacy;
        Analiza a = sc.getAnaliza();
        double najlepsze = a.getNajlepszeEv();
        double tolerancja = Math.max(1.0, TOLERANCJA * sc.getPulaZZakladem());

        WariantPrzebicia wybranePrzebicie = null;
        double evWybrane;
        if (d.czyKoniecCzasu() || d.getAkcja() == Akcja.FOLD) {
            evWybrane = 0;
        } else if (d.getAkcja() == Akcja.CALL) {
            evWybrane = a.getEvCall();
        } else {
            wybranePrzebicie = znajdzPrzebicie(a.getOpcjePrzebicia(), d.getPrzebicieDo());
            if (wybranePrzebicie == null) {
                wybranePrzebicie = AnalizatorEV.ocenPrzebicie(sc, "własna", d.getPrzebicieDo(), 2500, los);
            }
            evWybrane = wybranePrzebicie.getEv();
            // gracz mógł znaleźć wielkość lepszą od standardowych
            najlepsze = Math.max(najlepsze, evWybrane);
        }

        Ocena ocena;
        if (d.czyKoniecCzasu()) {
            ocena = Ocena.KONIEC_CZASU;
        } else if (evWybrane >= najlepsze - tolerancja) {
            ocena = Ocena.OPTYMALNA;
        } else if (evWybrane > 0) {
            ocena = Ocena.DOPUSZCZALNA;
        } else {
            ocena = Ocena.BLAD;
        }

        int punkty = 0;
        double limit = poziomTrudnosci.getLimitCzasuSek();
        if (ocena == Ocena.OPTYMALNA) {
            double szybkosc = Math.max(0, (limit - d.getCzasSek()) / limit);
            punkty = (int) Math.round((PUNKTY_BAZOWE + PREMIA_ZA_SZYBKOSC * szybkosc) * poziomTrudnosci.getMnoznikPunktow());
        } else if (ocena == Ocena.DOPUSZCZALNA) {
            punkty = (int) Math.round(PUNKTY_DOPUSZCZALNA * poziomTrudnosci.getMnoznikPunktow());
        }

        List<String> wskazowki = GeneratorWskazowek.zbuduj(sc, d, ocena, wybranePrzebicie, evWybrane);
        String podsumowanie = GeneratorWskazowek.zbudujKrotko(sc, d, ocena, wybranePrzebicie, evWybrane);
        WynikDecyzji rezultat = new WynikDecyzji(sc, d, ocena, evWybrane, najlepsze, punkty, wskazowki, podsumowanie);
        statystyki.dodaj(rezultat);
        return rezultat;
    }

    private static WariantPrzebicia znajdzPrzebicie(List<WariantPrzebicia> opcje, int przebicieDo) {
        for (int i = 0; i < opcje.size(); i++) {
            if (opcje.get(i).getPrzebicieDo() == przebicieDo) {
                return opcje.get(i);
            }
        }
        return null;
    }
}
