package pokeranalityk.logic;

/** Wynik analizy jednego wariantu przebicia. */
public class RaiseOption {

    private final String label;
    private final int raiseTo;
    private final double foldProbability;
    private final double equityWhenCalled;
    private final double ev;

    public RaiseOption(String label, int raiseTo, double foldProbability, double equityWhenCalled,
                       double ev) {
        this.label = label;
        this.raiseTo = raiseTo;
        this.foldProbability = foldProbability;
        this.equityWhenCalled = equityWhenCalled;
        this.ev = ev;
    }

    public String getLabel() {
        return label;
    }

    public int getRaiseTo() {
        return raiseTo;
    }

    /** Prawdopodobieństwo, że przeciwnik spasuje na przebicie. */
    public double getFoldProbability() {
        return foldProbability;
    }

    /** Equity gracza wobec rąk, którymi przeciwnik sprawdza. */
    public double getEquityWhenCalled() {
        return equityWhenCalled;
    }

    public double getEv() {
        return ev;
    }
}
