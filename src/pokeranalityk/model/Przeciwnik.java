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

    /** Tworzy przeciwnika o podanych statystykach. */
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

    /**
     * Tworzy przeciwnika danego typu z losowymi statystykami typowymi dla tego stylu gry.
     * @param nazwa nazwa wyświetlana przy stole
     * @param miejsce numer miejsca przy stole
     * @param typ styl gry
     * @param los generator liczb losowych
     * @return nowy przeciwnik
     */
    public static Przeciwnik losowy(String nazwa, int miejsce, TypGracza typ, Random los) {
        int vpip = typ.losujVpip(los);
        int pfr = typ.losujPfr(los, vpip);
        int zetony = (60 + los.nextInt(141)) * 10;
        return new Przeciwnik(nazwa, miejsce, typ, vpip, pfr, typ.losujTrzyBet(los),
                typ.losujAf(los), typ.losujWtsd(los), zetony);
    }

    /** Zwraca nazwę przeciwnika. */
    public String getNazwa() {
        return nazwa;
    }

    /** Zwraca numer miejsca przy stole. */
    public int getMiejsce() {
        return miejsce;
    }

    /** Zwraca styl gry przeciwnika. */
    public TypGracza getTyp() {
        return typ;
    }

    /** Zwraca VPIP (%). */
    public int getVpip() {
        return vpip;
    }

    /** Zwraca PFR (%). */
    public int getPfr() {
        return pfr;
    }

    /** Zwraca częstość 3-betów (%). */
    public int getTrzyBet() {
        return trzyBet;
    }

    /** Zwraca współczynnik agresji AF. */
    public double getAf() {
        return af;
    }

    /** Zwraca WTSD (%). */
    public int getWtsd() {
        return wtsd;
    }

    /** Zwraca liczbę żetonów. */
    public int getZetony() {
        return zetony;
    }

    /** Ustawia liczbę żetonów. */
    public void setZetony(int zetony) {
        this.zetony = zetony;
    }

    /** Sprawdza, czy przeciwnik spasował. */
    public boolean czySpasowany() {
        return spasowany;
    }

    /** Ustawia, czy przeciwnik spasował. */
    public void setSpasowany(boolean spasowany) {
        this.spasowany = spasowany;
    }
}
