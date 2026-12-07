package pokeranalityk.model;

/** Decyzja taktyczna gracza. */
public enum Akcja {
    FOLD("FOLD"),
    CALL("CALL"),
    RAISE("RAISE");

    private final String etykieta;

    Akcja(String etykieta) {
        this.etykieta = etykieta;
    }

    /** Zwraca etykietę do wyświetlenia. */
    public String getEtykieta() {
        return etykieta;
    }
}
