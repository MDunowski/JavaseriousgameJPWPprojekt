package pokeranalityk.model;

/**
 * Pojedyncza karta. Karty sa niezmienne i przechowywane w pamieci podrecznej,
 * wiec mozna je porownywac przez ==. Indeks 0..51 = (ranga - 2) * 4 + kolor.
 */
public final class Karta {

    private static final Karta[] WSZYSTKIE = new Karta[52];
    private static final String ZNAKI_RANG = "23456789TJQKA";

    static {
        for (int i = 0; i < 52; i++) {
            WSZYSTKIE[i] = new Karta(i);
        }
    }

    private final int indeks;

    private Karta(int indeks) {
        this.indeks = indeks;
    }

    /** Zwraca kartę o podanym indeksie 0–51. */
    public static Karta z(int indeks) {
        return WSZYSTKIE[indeks];
    }

    /** Zwraca kartę o podanej randze i kolorze. */
    public static Karta z(int ranga, Kolor kolor) {
        return WSZYSTKIE[(ranga - 2) * 4 + kolor.ordinal()];
    }

    /** Zwraca rangę (2–14) karty o podanym indeksie. */
    public static int rangaZ(int indeks) {
        return indeks / 4 + 2;
    }

    /** Zwraca numer koloru (0–3) karty o podanym indeksie. */
    public static int kolorZ(int indeks) {
        return indeks % 4;
    }

    /** Zwraca indeks karty (0–51). */
    public int getIndeks() {
        return indeks;
    }

    /** Ranga 2..14 (14 = as). */
    public int getRanga() {
        return rangaZ(indeks);
    }

    /** Zwraca kolor karty. */
    public Kolor getKolor() {
        return Kolor.values()[kolorZ(indeks)];
    }

    /** Zwraca znak rangi, np. T dla dziesiątki i A dla asa. */
    public static char znakRangi(int ranga) {
        return ZNAKI_RANG.charAt(ranga - 2);
    }

    /** Ranga do wyswietlenia na karcie (10 zamiast T). */
    public String getOpisRangi() {
        int r = getRanga();
        return r == 10 ? "10" : String.valueOf(znakRangi(r));
    }

    /** Zwraca zapis karty, np. „A♠”. */
    @Override
    public String toString() {
        return znakRangi(getRanga()) + getKolor().getSymbol();
    }
}
