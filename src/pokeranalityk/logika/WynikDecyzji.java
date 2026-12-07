package pokeranalityk.logika;

import java.util.List;

import pokeranalityk.model.Decyzja;

/** Wynik oceny decyzji: ocena, EV, punkty i wskazówka edukacyjna. */
public class WynikDecyzji {

    private final Scenariusz scenariusz;
    private final Decyzja decyzja;
    private final Ocena ocena;
    private final double evWybrane;
    private final double evNajlepsze;
    private final int punkty;
    private final List<String> wskazowki;
    private final String podsumowanie;

    public WynikDecyzji(Scenariusz scenariusz, Decyzja decyzja, Ocena ocena, double evWybrane,
                          double evNajlepsze, int punkty, List<String> wskazowki, String podsumowanie) {
        this.scenariusz = scenariusz;
        this.decyzja = decyzja;
        this.ocena = ocena;
        this.evWybrane = evWybrane;
        this.evNajlepsze = evNajlepsze;
        this.punkty = punkty;
        this.wskazowki = wskazowki;
        this.podsumowanie = podsumowanie;
    }

    /** Krótkie, jednozdaniowe wyjaśnienie oceny. */
    public String getPodsumowanie() {
        return podsumowanie;
    }

    public Scenariusz getScenariusz() {
        return scenariusz;
    }

    public Decyzja getDecyzja() {
        return decyzja;
    }

    public Ocena getOcena() {
        return ocena;
    }

    public double getEvWybrane() {
        return evWybrane;
    }

    public double getEvNajlepsze() {
        return evNajlepsze;
    }

    /** Ile żetonów (średnio) kosztowała decyzja w porównaniu z najlepszą. */
    public double getStrataEv() {
        return Math.max(0, evNajlepsze - evWybrane);
    }

    public int getPunkty() {
        return punkty;
    }

    public List<String> getWskazowki() {
        return wskazowki;
    }
}
