package pokeranalityk.model;

/** Decyzja podjeta przez gracza wraz z czasem jej podjecia. */
public class Decyzja {

    private final Akcja akcja;
    /** Kwota, do ktorej gracz podbija (tylko dla RAISE). */
    private final int przebicieDo;
    private final double czasSek;
    private final boolean koniecCzasu;

    /**
     * Tworzy decyzję gracza.
     * @param akcja wybrana akcja
     * @param przebicieDo kwota przebicia (tylko dla RAISE)
     * @param czasSek czas podjęcia decyzji w sekundach
     * @param koniecCzasu czy decyzja wynika z upływu czasu
     */
    public Decyzja(Akcja akcja, int przebicieDo, double czasSek, boolean koniecCzasu) {
        this.akcja = akcja;
        this.przebicieDo = przebicieDo;
        this.czasSek = czasSek;
        this.koniecCzasu = koniecCzasu;
    }

    /** Zwraca wybraną akcję. */
    public Akcja getAkcja() {
        return akcja;
    }

    /** Zwraca kwotę, do której gracz przebija. */
    public int getPrzebicieDo() {
        return przebicieDo;
    }

    /** Zwraca czas podjęcia decyzji w sekundach. */
    public double getCzasSek() {
        return czasSek;
    }

    /** Sprawdza, czy decyzja wynika z upływu czasu. */
    public boolean czyKoniecCzasu() {
        return koniecCzasu;
    }

    /** Zwraca krótki opis decyzji, np. „RAISE 120”. */
    public String opisz() {
        if (koniecCzasu) {
            return "CZAS (FOLD)";
        }
        if (akcja == Akcja.RAISE) {
            return "RAISE " + przebicieDo;
        }
        return akcja.getEtykieta();
    }
}
