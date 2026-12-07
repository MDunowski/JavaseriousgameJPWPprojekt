package pokeranalityk.logic;

import java.util.List;

import pokeranalityk.model.Decision;

/** Wynik oceny decyzji: ocena, EV, punkty i wskazówka edukacyjna. */
public class DecisionResult {

    private final Scenario scenario;
    private final Decision decision;
    private final Grade grade;
    private final double evChosen;
    private final double evBest;
    private final int points;
    private final List<String> hints;
    private final String summary;

    public DecisionResult(Scenario scenario, Decision decision, Grade grade, double evChosen,
                          double evBest, int points, List<String> hints, String summary) {
        this.scenario = scenario;
        this.decision = decision;
        this.grade = grade;
        this.evChosen = evChosen;
        this.evBest = evBest;
        this.points = points;
        this.hints = hints;
        this.summary = summary;
    }

    /** Krótkie, jednozdaniowe wyjaśnienie oceny. */
    public String getSummary() {
        return summary;
    }

    public Scenario getScenario() {
        return scenario;
    }

    public Decision getDecision() {
        return decision;
    }

    public Grade getGrade() {
        return grade;
    }

    public double getEvChosen() {
        return evChosen;
    }

    public double getEvBest() {
        return evBest;
    }

    /** Ile żetonów (średnio) kosztowała decyzja w porównaniu z najlepszą. */
    public double getEvLoss() {
        return Math.max(0, evBest - evChosen);
    }

    public int getPoints() {
        return points;
    }

    public List<String> getHints() {
        return hints;
    }
}
