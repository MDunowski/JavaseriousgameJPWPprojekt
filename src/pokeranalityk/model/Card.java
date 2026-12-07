package pokeranalityk.model;

/**
 * Pojedyncza karta. Karty sa niezmienne i przechowywane w pamieci podrecznej,
 * wiec mozna je porownywac przez ==. Indeks 0..51 = (ranga - 2) * 4 + kolor.
 */
public final class Card {

    private static final Card[] ALL = new Card[52];
    private static final String RANK_CHARS = "23456789TJQKA";

    static {
        for (int i = 0; i < 52; i++) {
            ALL[i] = new Card(i);
        }
    }

    private final int index;

    private Card(int index) {
        this.index = index;
    }

    public static Card of(int index) {
        return ALL[index];
    }

    public static Card of(int rank, Suit suit) {
        return ALL[(rank - 2) * 4 + suit.ordinal()];
    }

    public static int rankOf(int index) {
        return index / 4 + 2;
    }

    public static int suitOf(int index) {
        return index % 4;
    }

    public int getIndex() {
        return index;
    }

    /** Ranga 2..14 (14 = as). */
    public int getRank() {
        return rankOf(index);
    }

    public Suit getSuit() {
        return Suit.values()[suitOf(index)];
    }

    public static char rankChar(int rank) {
        return RANK_CHARS.charAt(rank - 2);
    }

    /** Ranga do wyswietlenia na karcie (10 zamiast T). */
    public String getRankLabel() {
        int r = getRank();
        return r == 10 ? "10" : String.valueOf(rankChar(r));
    }

    @Override
    public String toString() {
        return rankChar(getRank()) + getSuit().getSymbol();
    }
}
