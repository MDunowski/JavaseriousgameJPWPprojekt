package pokeranalityk.model;

/** Etap rozdania. */
public enum Ulica {
    PREFLOP("PREFLOP", 0),
    FLOP("FLOP", 3),
    TURN("TURN", 4),
    RIVER("RIVER", 5);

    private final String etykieta;
    private final int kartyNaStole;

    Ulica(String etykieta, int kartyNaStole) {
        this.etykieta = etykieta;
        this.kartyNaStole = kartyNaStole;
    }

    public String getEtykieta() {
        return etykieta;
    }

    public int getKartyNaStole() {
        return kartyNaStole;
    }
}
