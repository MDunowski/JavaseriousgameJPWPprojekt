package pokeranalityk.model;

import java.util.Random;

/**
 * Archetyp przeciwnika. Statystyki (VPIP, PFR, 3-BET, AF, WTSD) są losowane
 * z przedziałów typowych dla danego stylu gry i wpływają na jego zakres rąk.
 */
public enum TypGracza {
    NIT("Nit (bardzo tight)",
            "Gra bardzo mało rąk. Gdy betuje lub podbija, prawie zawsze ma silną rękę.",
            12, 16, 9, 13, 2, 4, 1.2, 2.0, 21, 25),
    TAG("TAG (tight-aggressive)",
            "Solidny regular: gra wyselekcjonowane ręce, ale agresywnie. Blefuje z umiarem.",
            19, 25, 15, 21, 5, 9, 2.4, 3.4, 25, 29),
    LAG("LAG (loose-aggressive)",
            "Gra dużo rąk i często naciska. Jego bety zawierają sporo blefów i drawów.",
            29, 38, 23, 31, 9, 13, 3.4, 4.8, 27, 31),
    STATION("Calling station",
            "Gra bardzo dużo rąk, ale pasywnie. Rzadko betuje bez ręki i rzadko pasuje.",
            45, 62, 5, 12, 1, 4, 0.6, 1.2, 33, 42),
    MANIAC("Maniak",
            "Gra niemal każdą rękę i bardzo agresywnie. Dużo blefów, ale też częste sprawdzenia.",
            55, 72, 38, 52, 14, 22, 5.0, 7.0, 30, 36);

    private final String etykieta;
    private final String opis;
    private final int vpipMin;
    private final int vpipMax;
    private final int pfrMin;
    private final int pfrMax;
    private final int trzyBetMin;
    private final int trzyBetMax;
    private final double afMin;
    private final double afMax;
    private final int wtsdMin;
    private final int wtsdMax;

    TypGracza(String etykieta, String opis, int vpipMin, int vpipMax, int pfrMin, int pfrMax,
               int trzyBetMin, int trzyBetMax, double afMin, double afMax, int wtsdMin, int wtsdMax) {
        this.etykieta = etykieta;
        this.opis = opis;
        this.vpipMin = vpipMin;
        this.vpipMax = vpipMax;
        this.pfrMin = pfrMin;
        this.pfrMax = pfrMax;
        this.trzyBetMin = trzyBetMin;
        this.trzyBetMax = trzyBetMax;
        this.afMin = afMin;
        this.afMax = afMax;
        this.wtsdMin = wtsdMin;
        this.wtsdMax = wtsdMax;
    }

    /** Zwraca etykietę do wyświetlenia. */
    public String getEtykieta() {
        return etykieta;
    }

    /** Zwraca opis. */
    public String getOpis() {
        return opis;
    }

    /** Losuje VPIP z przedziału typowego dla tego stylu gry. */
    public int losujVpip(Random los) {
        return zPrzedzialu(los, vpipMin, vpipMax);
    }

    /** Losuje PFR (nie większe niż VPIP). */
    public int losujPfr(Random los, int vpip) {
        return Math.min(vpip, zPrzedzialu(los, pfrMin, pfrMax));
    }

    /** Losuje częstość 3-betów. */
    public int losujTrzyBet(Random los) {
        return zPrzedzialu(los, trzyBetMin, trzyBetMax);
    }

    /** Losuje współczynnik agresji AF. */
    public double losujAf(Random los) {
        double v = afMin + los.nextDouble() * (afMax - afMin);
        return Math.round(v * 10.0) / 10.0;
    }

    /** Losuje WTSD (jak często dochodzi do showdownu). */
    public int losujWtsd(Random los) {
        return zPrzedzialu(los, wtsdMin, wtsdMax);
    }

    private static int zPrzedzialu(Random los, int min, int max) {
        return min + los.nextInt(max - min + 1);
    }
}
