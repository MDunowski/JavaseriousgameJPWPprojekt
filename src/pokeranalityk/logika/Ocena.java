package pokeranalityk.logika;

/** Ocena decyzji gracza. */
public enum Ocena {
    OPTYMALNA("DECYZJA OPTYMALNA", "✔"),
    DOPUSZCZALNA("DECYZJA DOPUSZCZALNA", "≈"),
    BLAD("BŁĄD", "✘"),
    KONIEC_CZASU("CZAS MINĄŁ", "⌛");

    private final String etykieta;
    private final String symbol;

    Ocena(String etykieta, String symbol) {
        this.etykieta = etykieta;
        this.symbol = symbol;
    }

    /** Zwraca etykietę do wyświetlenia. */
    public String getEtykieta() {
        return etykieta;
    }

    /** Zwraca symbol koloru, np. ♠. */
    public String getSymbol() {
        return symbol;
    }

    /** Sprawdza, czy decyzja jest optymalna. */
    public boolean czyPoprawna() {
        return this == OPTYMALNA;
    }
}
