package pokeranalityk.model;

/** Decyzja podjeta przez gracza wraz z czasem jej podjecia. */
public class Decision {

    private final Action action;
    /** Kwota, do ktorej gracz podbija (tylko dla RAISE). */
    private final int raiseTo;
    private final double secondsUsed;
    private final boolean timedOut;

    public Decision(Action action, int raiseTo, double secondsUsed, boolean timedOut) {
        this.action = action;
        this.raiseTo = raiseTo;
        this.secondsUsed = secondsUsed;
        this.timedOut = timedOut;
    }

    public Action getAction() {
        return action;
    }

    public int getRaiseTo() {
        return raiseTo;
    }

    public double getSecondsUsed() {
        return secondsUsed;
    }

    public boolean isTimedOut() {
        return timedOut;
    }

    public String describe() {
        if (timedOut) {
            return "CZAS (FOLD)";
        }
        if (action == Action.RAISE) {
            return "RAISE " + raiseTo;
        }
        return action.getLabel();
    }
}
