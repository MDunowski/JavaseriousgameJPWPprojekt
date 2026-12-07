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

    /** Tworzy wynik oceny decyzji. */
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

    /** Zwraca scenariusz rozdania. */
    public Scenariusz getScenariusz() {
        return scenariusz;
    }

    /** Zwraca ocenioną decyzję. */
    public Decyzja getDecyzja() {
        return decyzja;
    }

    /** Zwraca ocenę decyzji. */
    public Ocena getOcena() {
        return ocena;
    }

    /** Zwraca EV decyzji wybranej przez gracza. */
    public double getEvWybrane() {
        return evWybrane;
    }

    /** Zwraca EV najlepszej decyzji. */
    public double getEvNajlepsze() {
        return evNajlepsze;
    }

    /** Ile żetonów (średnio) kosztowała decyzja w porównaniu z najlepszą. */
    public double getStrataEv() {
        return Math.max(0, evNajlepsze - evWybrane);
    }

    /** Zwraca przyznane punkty. */
    public int getPunkty() {
        return punkty;
    }

    /** Zwraca akapity pełnej wskazówki edukacyjnej. */
    public List<String> getWskazowki() {
        return wskazowki;
    }
}
