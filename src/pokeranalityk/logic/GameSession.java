package pokeranalityk.logic;

import java.util.List;
import java.util.Random;

import pokeranalityk.model.Action;
import pokeranalityk.model.Decision;
import pokeranalityk.model.Difficulty;

/**
 * Logika sesji treningowej niezależna od interfejsu: losuje scenariusze,
 * ocenia decyzje względem EV, przyznaje punkty i zbiera statystyki.
 */
public class GameSession {

    /** Tolerancja oceny jako ułamek puli – różnice EV poniżej tego progu traktujemy jako równe. */
    private static final double TOLERANCE = 0.03;
    private static final int BASE_POINTS = 100;
    private static final int SPEED_BONUS = 50;
    private static final int ACCEPTABLE_POINTS = 40;

    private final Random rnd;
    private final ScenarioGenerator generator;
    private final Difficulty difficulty;
    private final SessionStats stats = new SessionStats();
    private Scenario current;

    public GameSession(Difficulty difficulty) {
        this(difficulty, new Random());
    }

    public GameSession(Difficulty difficulty, Random rnd) {
        this.difficulty = difficulty;
        this.rnd = rnd;
        this.generator = new ScenarioGenerator(rnd);
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public SessionStats getStats() {
        return stats;
    }

    public Scenario getCurrent() {
        return current;
    }

    public Scenario nextScenario() {
        current = generator.generate(stats.getHands() + 1);
        return current;
    }

    public DecisionResult evaluate(Decision d) {
        Scenario sc = current;
        Analysis a = sc.getAnalysis();
        double best = a.getBestEv();
        double tol = Math.max(1.0, TOLERANCE * sc.getPotWithBet());

        RaiseOption chosenRaise = null;
        double evChosen;
        if (d.isTimedOut() || d.getAction() == Action.FOLD) {
            evChosen = 0;
        } else if (d.getAction() == Action.CALL) {
            evChosen = a.getEvCall();
        } else {
            chosenRaise = findRaise(a.getRaiseOptions(), d.getRaiseTo());
            if (chosenRaise == null) {
                chosenRaise = EvAnalyzer.evaluateRaise(sc, "własna", d.getRaiseTo(), 2500, rnd);
            }
            evChosen = chosenRaise.getEv();
            // gracz mógł znaleźć wielkość lepszą od standardowych
            best = Math.max(best, evChosen);
        }

        Grade grade;
        if (d.isTimedOut()) {
            grade = Grade.TIMEOUT;
        } else if (evChosen >= best - tol) {
            grade = Grade.OPTIMAL;
        } else if (evChosen > 0) {
            grade = Grade.ACCEPTABLE;
        } else {
            grade = Grade.MISTAKE;
        }

        int points = 0;
        double limit = difficulty.getTimeLimitSeconds();
        if (grade == Grade.OPTIMAL) {
            double speed = Math.max(0, (limit - d.getSecondsUsed()) / limit);
            points = (int) Math.round((BASE_POINTS + SPEED_BONUS * speed) * difficulty.getScoreMultiplier());
        } else if (grade == Grade.ACCEPTABLE) {
            points = (int) Math.round(ACCEPTABLE_POINTS * difficulty.getScoreMultiplier());
        }

        List<String> hints = HintBuilder.build(sc, d, grade, chosenRaise, evChosen);
        String summary = HintBuilder.buildShort(sc, d, grade, chosenRaise, evChosen);
        DecisionResult result = new DecisionResult(sc, d, grade, evChosen, best, points, hints, summary);
        stats.add(result);
        return result;
    }

    private static RaiseOption findRaise(List<RaiseOption> options, int raiseTo) {
        for (int i = 0; i < options.size(); i++) {
            if (options.get(i).getRaiseTo() == raiseTo) {
                return options.get(i);
            }
        }
        return null;
    }
}
