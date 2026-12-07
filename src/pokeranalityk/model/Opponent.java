package pokeranalityk.model;

import java.util.Random;

/** Przeciwnik przy stole wraz ze statystykami HUD. */
public class Opponent {

    private final String name;
    private final int seat;
    private final PlayerType type;
    private final int vpip;
    private final int pfr;
    private final int threeBet;
    private final double af;
    private final int wtsd;
    private int stack;
    private boolean folded;

    public Opponent(String name, int seat, PlayerType type, int vpip, int pfr, int threeBet,
                    double af, int wtsd, int stack) {
        this.name = name;
        this.seat = seat;
        this.type = type;
        this.vpip = vpip;
        this.pfr = pfr;
        this.threeBet = threeBet;
        this.af = af;
        this.wtsd = wtsd;
        this.stack = stack;
    }

    public static Opponent random(String name, int seat, PlayerType type, Random rnd) {
        int vpip = type.randomVpip(rnd);
        int pfr = type.randomPfr(rnd, vpip);
        int stack = (60 + rnd.nextInt(141)) * 10;
        return new Opponent(name, seat, type, vpip, pfr, type.randomThreeBet(rnd),
                type.randomAf(rnd), type.randomWtsd(rnd), stack);
    }

    public String getName() {
        return name;
    }

    public int getSeat() {
        return seat;
    }

    public PlayerType getType() {
        return type;
    }

    public int getVpip() {
        return vpip;
    }

    public int getPfr() {
        return pfr;
    }

    public int getThreeBet() {
        return threeBet;
    }

    public double getAf() {
        return af;
    }

    public int getWtsd() {
        return wtsd;
    }

    public int getStack() {
        return stack;
    }

    public void setStack(int stack) {
        this.stack = stack;
    }

    public boolean isFolded() {
        return folded;
    }

    public void setFolded(boolean folded) {
        this.folded = folded;
    }
}
