package pokeranalityk.logic;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import pokeranalityk.model.Opponent;
import pokeranalityk.model.PlayerType;
import pokeranalityk.model.Street;

/**
 * Generator losowych scenariuszy rozdań. Spośród kilku wylosowanych sytuacji
 * częściej wybiera te "na granicy" (equity blisko wymaganego), bo na nich
 * najlepiej uczy się liczenia pot odds.
 */
public class ScenarioGenerator {

    private static final int[] OPPONENT_SEATS = {1, 2, 4, 5, 6};
    private static final double[] BET_FRACTIONS = {0.33, 0.5, 0.66, 0.75, 1.0, 1.25};
    private static final int CANDIDATES = 5;
    private static final double PICK_CLOSE_PROBABILITY = 0.65;
    public static final int SMALL_BLIND = 10;
    public static final int BIG_BLIND = 20;

    private final Random rnd;

    public ScenarioGenerator(Random rnd) {
        this.rnd = rnd;
    }

    public Scenario generate(int handNumber) {
        Scenario best = null;
        double bestCloseness = Double.MAX_VALUE;
        Scenario first = null;
        for (int i = 0; i < CANDIDATES; i++) {
            Scenario sc = randomScenario(handNumber);
            if (first == null) {
                first = sc;
            }
            double eq = EvAnalyzer.quickEquity(sc, rnd);
            double closeness = Math.abs(eq - sc.getRequiredEquity());
            if (closeness < bestCloseness) {
                bestCloseness = closeness;
                best = sc;
            }
        }
        Scenario chosen = rnd.nextDouble() < PICK_CLOSE_PROBABILITY ? best : first;
        chosen.setAnalysis(EvAnalyzer.analyze(chosen, rnd));
        return chosen;
    }

    private Scenario randomScenario(int handNumber) {
        while (true) {
            Scenario sc = tryRandomScenario(handNumber);
            if (sc != null) {
                return sc;
            }
        }
    }

    private Scenario tryRandomScenario(int handNumber) {
        PlayerType[] types = PlayerType.values();
        List<Opponent> opponents = new ArrayList<Opponent>();
        for (int i = 0; i < OPPONENT_SEATS.length; i++) {
            int seat = OPPONENT_SEATS[i];
            PlayerType type = types[rnd.nextInt(types.length)];
            opponents.add(Opponent.random("GRACZ " + seat, seat, type, rnd));
        }
        Opponent villain = opponents.get(rnd.nextInt(opponents.size()));
        for (int i = 0; i < opponents.size(); i++) {
            Opponent o = opponents.get(i);
            o.setFolded(o != villain);
        }

        Street street = randomStreet();
        int[] deck = shuffledDeck();
        int[] hero = {deck[0], deck[1]};
        int[] board = new int[street.getBoardCards()];
        for (int i = 0; i < board.length; i++) {
            board[i] = deck[2 + i];
        }

        int pot;
        int bet;
        List<String> log = new ArrayList<String>();
        if (street == Street.PREFLOP) {
            pot = SMALL_BLIND + BIG_BLIND;
            bet = BIG_BLIND * 2 + 5 * (2 + rnd.nextInt(5)); // 50..70
            log.add("Blindy " + SMALL_BLIND + "/" + BIG_BLIND);
            log.add("G" + villain.getSeat() + " RAISE " + bet);
            log.add("Pozostali: FOLD");
        } else {
            pot = 10 * (6 + rnd.nextInt(35)); // 60..400
            double frac = BET_FRACTIONS[rnd.nextInt(BET_FRACTIONS.length)];
            bet = Math.max(BIG_BLIND, 5 * (int) Math.round(pot * frac / 5.0));
            String who = "G" + villain.getSeat();
            log.add(villain.getPfr() * 2 >= villain.getVpip() ? "PREFLOP: " + who + " RAISE" : "PREFLOP: " + who + " LIMP");
            log.add("PREFLOP: Ty CALL");
            if (street.ordinal() > Street.FLOP.ordinal()) {
                log.add("FLOP: CHECK, CHECK");
            }
            if (street.ordinal() > Street.TURN.ordinal()) {
                log.add("TURN: CHECK, CHECK");
            }
            log.add(street.getLabel() + ": " + who + " BET " + bet);
        }
        int heroStack = Math.max(10 * (60 + rnd.nextInt(141)), bet * 5);
        if (villain.getStack() < bet * 4) {
            villain.setStack(bet * 4 + 10 * rnd.nextInt(50));
        }

        int[] dead = new int[2 + board.length];
        dead[0] = hero[0];
        dead[1] = hero[1];
        System.arraycopy(board, 0, dead, 2, board.length);
        Range range = RangeModel.bettingRange(villain, street, board, dead);
        double total = range.totalWeight();
        if (total < 3.0) {
            return null;
        }
        int idx = range.sample(rnd, total);
        int[] villainCards = {range.card1(idx), range.card2(idx)};

        int dealer = street == Street.PREFLOP ? Scenario.HERO_SEAT : 1 + rnd.nextInt(6);
        Scenario sc = new Scenario(handNumber, street, hero, board, pot, bet, heroStack, villain,
                opponents, villainCards, dealer);
        sc.getActionLog().addAll(log);
        sc.setVillainRange(range);
        return sc;
    }

    private Street randomStreet() {
        double x = rnd.nextDouble();
        if (x < 0.15) {
            return Street.PREFLOP;
        } else if (x < 0.50) {
            return Street.FLOP;
        } else if (x < 0.75) {
            return Street.TURN;
        }
        return Street.RIVER;
    }

    private int[] shuffledDeck() {
        int[] deck = new int[52];
        for (int i = 0; i < 52; i++) {
            deck[i] = i;
        }
        for (int i = 51; i > 0; i--) {
            int j = rnd.nextInt(i + 1);
            int t = deck[i];
            deck[i] = deck[j];
            deck[j] = t;
        }
        return deck;
    }
}
