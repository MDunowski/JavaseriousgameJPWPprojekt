package pokeranalityk.logic;

import java.util.ArrayList;
import java.util.List;

/** Statystyki bieżącej sesji treningowej. */
public class SessionStats {

    private final List<DecisionResult> results = new ArrayList<DecisionResult>();
    private int score;
    private int streak;
    private int bestStreak;
    private double evLost;

    public void add(DecisionResult r) {
        results.add(r);
        score += r.getPoints();
        evLost += r.getEvLoss();
        if (r.getGrade().isCorrect()) {
            streak++;
            bestStreak = Math.max(bestStreak, streak);
        } else {
            streak = 0;
        }
    }

    public List<DecisionResult> getResults() {
        return results;
    }

    public int getHands() {
        return results.size();
    }

    public int count(Grade g) {
        int n = 0;
        for (int i = 0; i < results.size(); i++) {
            if (results.get(i).getGrade() == g) {
                n++;
            }
        }
        return n;
    }

    public int getScore() {
        return score;
    }

    public int getStreak() {
        return streak;
    }

    public int getBestStreak() {
        return bestStreak;
    }

    public double getEvLost() {
        return evLost;
    }

    /** Odsetek decyzji optymalnych (0..1). */
    public double getAccuracy() {
        return results.isEmpty() ? 0 : count(Grade.OPTIMAL) / (double) results.size();
    }

    /** Średni czas decyzji poprawnych (s) lub -1. */
    public double getAvgCorrectTime() {
        double sum = 0;
        int n = 0;
        for (int i = 0; i < results.size(); i++) {
            DecisionResult r = results.get(i);
            if (r.getGrade().isCorrect()) {
                sum += r.getDecision().getSecondsUsed();
                n++;
            }
        }
        return n == 0 ? -1 : sum / n;
    }

    /**
     * Średni czas poprawnych decyzji w pierwszej i drugiej połowie sesji –
     * spadek oznacza postęp (szybsze, poprawne decyzje).
     */
    public double[] getCorrectTimeTrend() {
        int half = results.size() / 2;
        return new double[] {avgCorrectTime(0, half), avgCorrectTime(half, results.size())};
    }

    private double avgCorrectTime(int from, int to) {
        double sum = 0;
        int n = 0;
        for (int i = from; i < to; i++) {
            DecisionResult r = results.get(i);
            if (r.getGrade().isCorrect()) {
                sum += r.getDecision().getSecondsUsed();
                n++;
            }
        }
        return n == 0 ? -1 : sum / n;
    }
}
