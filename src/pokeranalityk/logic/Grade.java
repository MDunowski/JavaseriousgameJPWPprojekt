package pokeranalityk.logic;

/** Ocena decyzji gracza. */
public enum Grade {
    OPTIMAL("DECYZJA OPTYMALNA", "✔"),
    ACCEPTABLE("DECYZJA DOPUSZCZALNA", "≈"),
    MISTAKE("BŁĄD", "✘"),
    TIMEOUT("CZAS MINĄŁ", "⌛");

    private final String label;
    private final String symbol;

    Grade(String label, String symbol) {
        this.label = label;
        this.symbol = symbol;
    }

    public String getLabel() {
        return label;
    }

    public String getSymbol() {
        return symbol;
    }

    public boolean isCorrect() {
        return this == OPTIMAL;
    }
}
