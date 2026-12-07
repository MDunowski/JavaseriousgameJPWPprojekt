package pokeranalityk.model;

/**
 * Poziom trudności: im wyższy, tym mniej czasu i mniej podpowiedzi na stole.
 */
public enum Difficulty {
    EASY(1, "Łatwy", 30, true, true, 1.0),
    MEDIUM(2, "Średni", 20, false, true, 1.5),
    HARD(3, "Trudny", 12, false, false, 2.0);

    private final int level;
    private final String label;
    private final int timeLimitSeconds;
    private final boolean showEquity;
    private final boolean showPotOdds;
    private final double scoreMultiplier;

    Difficulty(int level, String label, int timeLimitSeconds, boolean showEquity,
               boolean showPotOdds, double scoreMultiplier) {
        this.level = level;
        this.label = label;
        this.timeLimitSeconds = timeLimitSeconds;
        this.showEquity = showEquity;
        this.showPotOdds = showPotOdds;
        this.scoreMultiplier = scoreMultiplier;
    }

    public int getLevel() {
        return level;
    }

    public String getLabel() {
        return label;
    }

    public int getTimeLimitSeconds() {
        return timeLimitSeconds;
    }

    public boolean isShowEquity() {
        return showEquity;
    }

    public boolean isShowPotOdds() {
        return showPotOdds;
    }

    public double getScoreMultiplier() {
        return scoreMultiplier;
    }

    public String getDescription() {
        StringBuilder sb = new StringBuilder();
        sb.append(timeLimitSeconds).append(" s na decyzję");
        if (showEquity) {
            sb.append(", widoczne equity i pot odds");
        } else if (showPotOdds) {
            sb.append(", widoczne pot odds, equity musisz oszacować");
        } else {
            sb.append(", bez podpowiedzi – liczysz wszystko sam");
        }
        return sb.toString();
    }
}
