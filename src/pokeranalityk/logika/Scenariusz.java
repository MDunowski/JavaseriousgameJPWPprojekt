package pokeranalityk.logika;

import java.util.ArrayList;
import java.util.List;

import pokeranalityk.model.Przeciwnik;
import pokeranalityk.model.Ulica;

/**
 * Losowy scenariusz rozdania: karty gracza, karty wspólne, pula, zagranie
 * przeciwnika oraz (ukryte do końca decyzji) wyniki analizy matematycznej.
 */
public class Scenariusz {

    public static final int MIEJSCE_GRACZA = 3;

    private final int numerRozdania;
    private final Ulica ulica;
    private final int[] kartyGracza;
    private final int[] kartyWspolne;
    /** Pula przed zakładem przeciwnika. */
    private final int pula;
    /** Zakład przeciwnika (kwota do sprawdzenia). */
    private final int zaklad;
    private final int zetonyGracza;
    private final Przeciwnik przeciwnik;
    private final List<Przeciwnik> przeciwnicy;
    private final int[] kartyPrzeciwnika;
    private final int miejsceDealera;
    private final List<String> historiaAkcji = new ArrayList<String>();
    private Zakres zakresPrzeciwnika;
    private Analiza analiza;

    /** Tworzy scenariusz rozdania. */
    public Scenariusz(int numerRozdania, Ulica ulica, int[] kartyGracza, int[] kartyWspolne, int pula, int zaklad,
                    int zetonyGracza, Przeciwnik przeciwnik, List<Przeciwnik> przeciwnicy, int[] kartyPrzeciwnika,
                    int miejsceDealera) {
        this.numerRozdania = numerRozdania;
        this.ulica = ulica;
        this.kartyGracza = kartyGracza;
        this.kartyWspolne = kartyWspolne;
        this.pula = pula;
        this.zaklad = zaklad;
        this.zetonyGracza = zetonyGracza;
        this.przeciwnik = przeciwnik;
        this.przeciwnicy = przeciwnicy;
        this.kartyPrzeciwnika = kartyPrzeciwnika;
        this.miejsceDealera = miejsceDealera;
    }

    /** Zwraca numer rozdania. */
    public int getNumerRozdania() {
        return numerRozdania;
    }

    /** Zwraca etap rozdania. */
    public Ulica getUlica() {
        return ulica;
    }

    /** Zwraca karty gracza (indeksy). */
    public int[] getKartyGracza() {
        return kartyGracza;
    }

    /** Zwraca karty wspólne (indeksy). */
    public int[] getKartyWspolne() {
        return kartyWspolne;
    }

    /** Zwraca pulę przed zakładem przeciwnika. */
    public int getPula() {
        return pula;
    }

    /** Zwraca zakład przeciwnika (kwotę do sprawdzenia). */
    public int getZaklad() {
        return zaklad;
    }

    /** Pula widoczna na stole razem z zakładem przeciwnika. */
    public int getPulaZZakladem() {
        return pula + zaklad;
    }

    /** Zwraca liczbę żetonów gracza. */
    public int getZetonyGracza() {
        return zetonyGracza;
    }

    /** Zwraca przeciwnika, który postawił zakład. */
    public Przeciwnik getPrzeciwnik() {
        return przeciwnik;
    }

    /** Zwraca wszystkich przeciwników przy stole. */
    public List<Przeciwnik> getPrzeciwnicy() {
        return przeciwnicy;
    }

    /** Zwraca karty przeciwnika (odkrywane po decyzji). */
    public int[] getKartyPrzeciwnika() {
        return kartyPrzeciwnika;
    }

    /** Zwraca numer miejsca z przyciskiem dealera. */
    public int getMiejsceDealera() {
        return miejsceDealera;
    }

    /** Zwraca listę akcji, które doprowadziły do tej sytuacji. */
    public List<String> getHistoriaAkcji() {
        return historiaAkcji;
    }

    /** Zwraca liczbę graczy, którzy nie spasowali (łącznie z graczem). */
    public int getAktywniGracze() {
        int aktywni = 1;
        for (int i = 0; i < przeciwnicy.size(); i++) {
            if (!przeciwnicy.get(i).czySpasowany()) {
                aktywni++;
            }
        }
        return aktywni;
    }

    /** Minimalna kwota przebicia (do 2x zakładu) ograniczona stackiem. */
    public int getMinPrzebicie() {
        return Math.min(zetonyGracza, zaklad * 2);
    }

    /** Wymagane equity do opłacalnego sprawdzenia: call / (pula po sprawdzeniu). */
    public double getPotrzebneEquity() {
        return zaklad / (double) (pula + 2 * zaklad);
    }

    /** Zwraca ważony zakres rąk przeciwnika. */
    public Zakres getZakresPrzeciwnika() {
        return zakresPrzeciwnika;
    }

    /** Ustawia ważony zakres rąk przeciwnika. */
    void setZakresPrzeciwnika(Zakres zakresPrzeciwnika) {
        this.zakresPrzeciwnika = zakresPrzeciwnika;
    }

    /** Zwraca analizę matematyczną scenariusza. */
    public Analiza getAnaliza() {
        return analiza;
    }

    /** Ustawia analizę matematyczną scenariusza. */
    void setAnaliza(Analiza analiza) {
        this.analiza = analiza;
    }
}
