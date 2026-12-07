package pokeranalityk.logic;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import pokeranalityk.model.Card;
import pokeranalityk.model.Opponent;
import pokeranalityk.model.Street;

/**
 * Liczy wartość oczekiwaną (EV) decyzji gracza. Model upraszczający: po
 * decyzji gracza nie ma już dalszych zakładów (equity realizowane w całości),
 * przeciwnik na przebicie tylko pasuje albo sprawdza.
 *
 * <pre>
 * EV(fold)  = 0
 * EV(call)  = equity * (pula + 2 * bet) - bet
 * EV(raise) = P(fold) * (pula + bet)
 *           + (1 - P(fold)) * (equity_vs_call * (pula + 2 * raise) - raise)
 * </pre>
 */
public final class EvAnalyzer {

    public static final double[] RAISE_MULTIPLIERS = {2.0, 2.5, 3.0, 4.0};
    public static final String[] RAISE_LABELS = {"2x", "2.5x", "3x", "4x"};

    private static final int MAIN_ITERATIONS = 6000;
    private static final int RAISE_ITERATIONS = 2500;

    private EvAnalyzer() {
    }

    public static Analysis analyze(Scenario sc, Random rnd) {
        return analyze(sc, rnd, MAIN_ITERATIONS, RAISE_ITERATIONS);
    }

    /** Szybka analiza (mniej iteracji) – do wybierania ciekawych scenariuszy. */
    public static double quickEquity(Scenario sc, Random rnd) {
        return EquityCalculator.equity(sc.getHeroCards(), sc.getBoard(), sc.getVillainRange(), 800, rnd);
    }

    static Analysis analyze(Scenario sc, Random rnd, int mainIt, int raiseIt) {
        int[] hero = sc.getHeroCards();
        int[] board = sc.getBoard();
        Range range = sc.getVillainRange();

        double eq = EquityCalculator.equity(hero, board, range, mainIt, rnd);
        double eqRandom = EquityCalculator.equity(hero, board, range.uniform(), mainIt / 2, rnd);
        int pot = sc.getPot();
        int bet = sc.getBet();
        double evCall = eq * (pot + 2.0 * bet) - bet;

        List<RaiseOption> raises = new ArrayList<RaiseOption>();
        int lastAmount = -1;
        for (int i = 0; i < RAISE_MULTIPLIERS.length; i++) {
            int amount = 5 * (int) Math.round(bet * RAISE_MULTIPLIERS[i] / 5.0);
            amount = Math.min(amount, sc.getHeroStack());
            if (amount <= bet || amount == lastAmount) {
                continue;
            }
            lastAmount = amount;
            String label = amount == sc.getHeroStack() ? "ALL-IN" : RAISE_LABELS[i];
            raises.add(evaluateRaise(sc, label, amount, raiseIt, rnd));
        }

        String handName = sc.getStreet() == Street.PREFLOP ? preflopName(hero) : madeHandName(hero, board);
        int outs = countDrawOuts(hero, board);
        return new Analysis(eq, eqRandom, sc.getRequiredEquity(), evCall, raises, handName, outs);
    }

    /** Analiza dowolnej kwoty przebicia (np. własnej kwoty wpisanej przez gracza). */
    public static RaiseOption evaluateRaise(Scenario sc, String label, int raiseTo, int iterations,
                                            Random rnd) {
        Opponent v = sc.getVillain();
        Range range = sc.getVillainRange();
        double mult = raiseTo / (double) sc.getBet();
        double defend = RangeModel.defendFraction(v, sc.getStreet(), mult);
        double threshold = range.strengthForTopFraction(defend);
        double foldP = range.fractionBelow(threshold);
        Range callRange = range.withMinStrength(threshold);
        double eqCalled = EquityCalculator.equity(sc.getHeroCards(), sc.getBoard(), callRange,
                iterations, rnd);
        if (eqCalled < 0) {
            eqCalled = 0;
            foldP = 1.0;
        }
        int pot = sc.getPot();
        int bet = sc.getBet();
        double ev = foldP * (pot + bet) + (1 - foldP) * (eqCalled * (pot + 2.0 * raiseTo) - raiseTo);
        return new RaiseOption(label, raiseTo, foldP, eqCalled, ev);
    }

    /** Liczba kart, które dają kolor lub strita (tylko flop/turn, gdy układu jeszcze nie ma). */
    static int countDrawOuts(int[] hero, int[] board) {
        if (board.length < 3 || board.length >= 5) {
            return 0;
        }
        int[] cards = new int[2 + board.length + 1];
        cards[0] = hero[0];
        cards[1] = hero[1];
        System.arraycopy(board, 0, cards, 2, board.length);
        int current = HandEvaluator.category(HandEvaluator.evaluate(cards, cards.length - 1));
        if (current >= HandEvaluator.STRAIGHT) {
            return 0;
        }
        boolean[] used = new boolean[52];
        for (int i = 0; i < cards.length - 1; i++) {
            used[cards[i]] = true;
        }
        int[] boardPlus = new int[board.length + 1];
        System.arraycopy(board, 0, boardPlus, 0, board.length);
        int outs = 0;
        for (int c = 0; c < 52; c++) {
            if (used[c]) {
                continue;
            }
            cards[cards.length - 1] = c;
            int cat = HandEvaluator.category(HandEvaluator.evaluate(cards, cards.length));
            if (cat == HandEvaluator.STRAIGHT || cat == HandEvaluator.FLUSH
                    || cat == HandEvaluator.STRAIGHT_FLUSH) {
                // nie liczymy outa, jeśli strit/kolor powstaje na samym stole
                boardPlus[board.length] = c;
                int boardCat = boardPlus.length >= 5
                        ? HandEvaluator.category(HandEvaluator.evaluate(boardPlus, boardPlus.length)) : 0;
                if (boardCat != cat) {
                    outs++;
                }
            }
        }
        return outs;
    }

    static String madeHandName(int[] hero, int[] board) {
        int[] cards = new int[2 + board.length];
        cards[0] = hero[0];
        cards[1] = hero[1];
        System.arraycopy(board, 0, cards, 2, board.length);
        int score = HandEvaluator.evaluate(cards, cards.length);
        int cat = HandEvaluator.category(score);
        String name = HandEvaluator.categoryName(cat);
        if (cat == HandEvaluator.PAIR) {
            int pairRank = (score >> 16) & 0xF;
            int topBoard = 0;
            for (int i = 0; i < board.length; i++) {
                topBoard = Math.max(topBoard, Card.rankOf(board[i]));
            }
            boolean heroHasIt = Card.rankOf(hero[0]) == pairRank || Card.rankOf(hero[1]) == pairRank;
            if (!heroHasIt) {
                name = "Para na stole";
            } else if (Card.rankOf(hero[0]) == Card.rankOf(hero[1])) {
                name = pairRank > topBoard ? "Overpara" : "Para w ręce (pocket pair)";
            } else if (pairRank == topBoard) {
                name = "Top para";
            } else {
                name = "Środkowa/niska para";
            }
        }
        return name;
    }

    static String preflopName(int[] hero) {
        int r1 = Card.rankOf(hero[0]);
        int r2 = Card.rankOf(hero[1]);
        int hi = Math.max(r1, r2);
        int lo = Math.min(r1, r2);
        StringBuilder sb = new StringBuilder();
        sb.append(Card.rankChar(hi)).append(Card.rankChar(lo));
        if (hi != lo) {
            sb.append(Card.suitOf(hero[0]) == Card.suitOf(hero[1]) ? "s" : "o");
        }
        double pct = PreflopRanking.percentile(hero[0], hero[1]);
        sb.append(" (top ").append(Math.max(1, Math.round(pct * 100))).append("% rąk)");
        return sb.toString();
    }
}
