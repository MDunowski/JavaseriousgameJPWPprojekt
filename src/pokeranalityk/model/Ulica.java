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

    /** Zwraca etykietę do wyświetlenia. */
    public String getEtykieta() {
        return etykieta;
    }

    /** Zwraca liczbę kart wspólnych na tej ulicy. */
    public int getKartyNaStole() {
        return kartyNaStole;
    }
}
