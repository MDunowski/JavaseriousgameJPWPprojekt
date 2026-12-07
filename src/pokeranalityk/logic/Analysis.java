package pokeranalityk.logic;

import java.util.List;

/** Matematyczna analiza scenariusza: equity, pot odds i EV każdej decyzji. */
public class Analysis {

    private final double equityVsRange;
    private final double equityVsRandom;
    private final double requiredEquity;
    private final double evCall;
    private final List<RaiseOption> raiseOptions;
    private final String heroHandName;
    private final int heroOuts;

    public Analysis(double equityVsRange, double equityVsRandom, double requiredEquity,
                    double evCall, List<RaiseOption> raiseOptions, String heroHandName,
                    int heroOuts) {
        this.equityVsRange = equityVsRange;
        this.equityVsRandom = equityVsRandom;
        this.requiredEquity = requiredEquity;
        this.evCall = evCall;
        this.raiseOptions = raiseOptions;
        this.heroHandName = heroHandName;
        this.heroOuts = heroOuts;
    }

    public double getEquityVsRange() {
        return equityVsRange;
    }

    public double getEquityVsRandom() {
        return equityVsRandom;
    }

    public double getRequiredEquity() {
        return requiredEquity;
    }

    public double getEvFold() {
        return 0;
    }

    public double getEvCall() {
        return evCall;
    }

    public List<RaiseOption> getRaiseOptions() {
        return raiseOptions;
    }

    public String getHeroHandName() {
        return heroHandName;
    }

    /** Liczba outów do koloru/strita (0 gdy brak projektu). */
    public int getHeroOuts() {
        return heroOuts;
    }

    public RaiseOption getBestRaise() {
        RaiseOption best = null;
        for (int i = 0; i < raiseOptions.size(); i++) {
            RaiseOption o = raiseOptions.get(i);
            if (best == null || o.getEv() > best.getEv()) {
                best = o;
            }
        }
        return best;
    }

    /** Najwyższe EV spośród wszystkich decyzji. */
    public double getBestEv() {
        double best = Math.max(0, evCall);
        RaiseOption r = getBestRaise();
        if (r != null) {
            best = Math.max(best, r.getEv());
        }
        return best;
    }

    public String getBestActionLabel() {
        RaiseOption r = getBestRaise();
        double best = getBestEv();
        if (r != null && r.getEv() >= best && r.getEv() > evCall && r.getEv() > 0) {
            return "RAISE " + r.getLabel() + " (do " + r.getRaiseTo() + ")";
        }
        if (evCall >= best && evCall > 0) {
            return "CALL";
        }
        return "FOLD";
    }
}
