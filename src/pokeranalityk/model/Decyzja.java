package pokeranalityk.model;

/** Decyzja podjeta przez gracza wraz z czasem jej podjecia. */
public class Decyzja {

    private final Akcja akcja;
    /** Kwota, do ktorej gracz podbija (tylko dla RAISE). */
    private final int przebicieDo;
    private final double czasSek;
    private final boolean koniecCzasu;

    public Decyzja(Akcja akcja, int przebicieDo, double czasSek, boolean koniecCzasu) {
        this.akcja = akcja;
        this.przebicieDo = przebicieDo;
        this.czasSek = czasSek;
        this.koniecCzasu = koniecCzasu;
    }

    public Akcja getAkcja() {
        return akcja;
    }

    public int getPrzebicieDo() {
        return przebicieDo;
    }

    public double getCzasSek() {
        return czasSek;
    }

    public boolean czyKoniecCzasu() {
        return koniecCzasu;
    }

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
