package pokeranalityk.model;

import java.awt.Color;

/**
 * Kolor karty. Talia czterokolorowa (jak w klientach online):
 * piki - czarne, kiery - czerwone, karo - niebieskie, trefle - zielone.
 */
public enum Kolor {
    PIK("♠", "s", new Color(30, 30, 30)),
    KIER("♥", "h", new Color(200, 30, 40)),
    KARO("♦", "d", new Color(25, 90, 200)),
    TREFL("♣", "c", new Color(20, 140, 60));

    private final String symbol;
    private final String skrot;
    private final Color barwa;

    Kolor(String symbol, String skrot, Color barwa) {
        this.symbol = symbol;
        this.skrot = skrot;
        this.barwa = barwa;
    }

    /** Zwraca symbol koloru, np. ♠. */
    public String getSymbol() {
        return symbol;
    }

    /** Zwraca jednoliterowy skrót koloru. */
    public String getSkrot() {
        return skrot;
    }

    /** Zwraca kolor, którym rysowany jest symbol. */
    public Color getBarwa() {
        return barwa;
    }
}
