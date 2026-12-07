package pokeranalityk.model;

import java.awt.Color;

/**
 * Kolor karty. Talia czterokolorowa (jak w klientach online):
 * piki - czarne, kiery - czerwone, karo - niebieskie, trefle - zielone.
 */
public enum Suit {
    SPADES("♠", "s", new Color(30, 30, 30)),
    HEARTS("♥", "h", new Color(200, 30, 40)),
    DIAMONDS("♦", "d", new Color(25, 90, 200)),
    CLUBS("♣", "c", new Color(20, 140, 60));

    private final String symbol;
    private final String shortName;
    private final Color color;

    Suit(String symbol, String shortName, Color color) {
        this.symbol = symbol;
        this.shortName = shortName;
        this.color = color;
    }

    public String getSymbol() {
        return symbol;
    }

    public String getShortName() {
        return shortName;
    }

    public Color getColor() {
        return color;
    }
}
