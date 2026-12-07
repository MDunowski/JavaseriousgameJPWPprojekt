package pokeranalityk.logic;

import java.util.ArrayList;
import java.util.List;

import pokeranalityk.model.Opponent;
import pokeranalityk.model.Street;

/**
 * Losowy scenariusz rozdania: karty gracza, karty wspólne, pula, zagranie
 * przeciwnika oraz (ukryte do końca decyzji) wyniki analizy matematycznej.
 */
public class Scenario {

    public static final int HERO_SEAT = 3;

    private final int handNumber;
    private final Street street;
    private final int[] heroCards;
    private final int[] board;
    /** Pula przed zakładem przeciwnika. */
    private final int pot;
    /** Zakład przeciwnika (kwota do sprawdzenia). */
    private final int bet;
    private final int heroStack;
    private final Opponent villain;
    private final List<Opponent> opponents;
    private final int[] villainCards;
    private final int dealerSeat;
    private final List<String> actionLog = new ArrayList<String>();
    private Range villainRange;
    private Analysis analysis;

    public Scenario(int handNumber, Street street, int[] heroCards, int[] board, int pot, int bet,
                    int heroStack, Opponent villain, List<Opponent> opponents, int[] villainCards,
                    int dealerSeat) {
        this.handNumber = handNumber;
        this.street = street;
        this.heroCards = heroCards;
        this.board = board;
        this.pot = pot;
        this.bet = bet;
        this.heroStack = heroStack;
        this.villain = villain;
        this.opponents = opponents;
        this.villainCards = villainCards;
        this.dealerSeat = dealerSeat;
    }

    public int getHandNumber() {
        return handNumber;
    }

    public Street getStreet() {
        return street;
    }

    public int[] getHeroCards() {
        return heroCards;
    }

    public int[] getBoard() {
        return board;
    }

    public int getPot() {
        return pot;
    }

    public int getBet() {
        return bet;
    }

    /** Pula widoczna na stole razem z zakładem przeciwnika. */
    public int getPotWithBet() {
        return pot + bet;
    }

    public int getHeroStack() {
        return heroStack;
    }

    public Opponent getVillain() {
        return villain;
    }

    public List<Opponent> getOpponents() {
        return opponents;
    }

    public int[] getVillainCards() {
        return villainCards;
    }

    public int getDealerSeat() {
        return dealerSeat;
    }

    public List<String> getActionLog() {
        return actionLog;
    }

    public int getActivePlayers() {
        int active = 1;
        for (int i = 0; i < opponents.size(); i++) {
            if (!opponents.get(i).isFolded()) {
                active++;
            }
        }
        return active;
    }

    /** Minimalna kwota przebicia (do 2x zakładu) ograniczona stackiem. */
    public int getMinRaise() {
        return Math.min(heroStack, bet * 2);
    }

    /** Wymagane equity do opłacalnego sprawdzenia: call / (pula po sprawdzeniu). */
    public double getRequiredEquity() {
        return bet / (double) (pot + 2 * bet);
    }

    public Range getVillainRange() {
        return villainRange;
    }

    void setVillainRange(Range villainRange) {
        this.villainRange = villainRange;
    }

    public Analysis getAnalysis() {
        return analysis;
    }

    void setAnalysis(Analysis analysis) {
        this.analysis = analysis;
    }
}
