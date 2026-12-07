package pokeranalityk.model;

/** Etap rozdania. */
public enum Street {
    PREFLOP("PREFLOP", 0),
    FLOP("FLOP", 3),
    TURN("TURN", 4),
    RIVER("RIVER", 5);

    private final String label;
    private final int boardCards;

    Street(String label, int boardCards) {
        this.label = label;
        this.boardCards = boardCards;
    }

    public String getLabel() {
        return label;
    }

    public int getBoardCards() {
        return boardCards;
    }
}
