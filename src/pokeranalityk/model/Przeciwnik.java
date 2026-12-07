package pokeranalityk.model;

import java.util.Random;

/** Przeciwnik przy stole wraz ze statystykami HUD. */
public class Przeciwnik {

    private final String nazwa;
    private final int miejsce;
    private final TypGracza typ;
    private final int vpip;
    private final int pfr;
    private final int trzyBet;
    private final double af;
    private final int wtsd;
    private int zetony;
    private boolean spasowany;

    public Przeciwnik(String nazwa, int miejsce, TypGracza typ, int vpip, int pfr, int trzyBet,
                    double af, int wtsd, int zetony) {
        this.nazwa = nazwa;
        this.miejsce = miejsce;
        this.typ = typ;
        this.vpip = vpip;
        this.pfr = pfr;
        this.trzyBet = trzyBet;
        this.af = af;
        this.wtsd = wtsd;
        this.zetony = zetony;
    }

    public static Przeciwnik losowy(String nazwa, int miejsce, TypGracza typ, Random los) {
        int vpip = typ.losujVpip(los);
        int pfr = typ.losujPfr(los, vpip);
        int zetony = (60 + los.nextInt(141)) * 10;
        return new Przeciwnik(nazwa, miejsce, typ, vpip, pfr, typ.losujTrzyBet(los),
                typ.losujAf(los), typ.losujWtsd(los), zetony);
    }

    public String getNazwa() {
        return nazwa;
    }

    public int getMiejsce() {
        return miejsce;
    }

    public TypGracza getTyp() {
        return typ;
    }

    public int getVpip() {
        return vpip;
    }

    public int getPfr() {
        return pfr;
    }

    public int getTrzyBet() {
        return trzyBet;
    }

    public double getAf() {
        return af;
    }

    public int getWtsd() {
        return wtsd;
    }

    public int getZetony() {
        return zetony;
    }

    public void setZetony(int zetony) {
        this.zetony = zetony;
    }

    public boolean czySpasowany() {
        return spasowany;
    }

    public void setSpasowany(boolean spasowany) {
        this.spasowany = spasowany;
    }
}
