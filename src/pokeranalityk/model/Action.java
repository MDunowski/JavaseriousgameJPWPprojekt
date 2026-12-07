package pokeranalityk.model;

/** Decyzja taktyczna gracza. */
public enum Action {
    FOLD("FOLD"),
    CALL("CALL"),
    RAISE("RAISE");

    private final String label;

    Action(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
