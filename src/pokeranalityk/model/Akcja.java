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

    public String getEtykieta() {
        return etykieta;
    }
}
