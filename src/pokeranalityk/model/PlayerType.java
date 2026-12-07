package pokeranalityk.model;

import java.util.Random;

/**
 * Archetyp przeciwnika. Statystyki (VPIP, PFR, 3-BET, AF, WTSD) są losowane
 * z przedziałów typowych dla danego stylu gry i wpływają na jego zakres rąk.
 */
public enum PlayerType {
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

    private final String label;
    private final String description;
    private final int vpipMin;
    private final int vpipMax;
    private final int pfrMin;
    private final int pfrMax;
    private final int threeBetMin;
    private final int threeBetMax;
    private final double afMin;
    private final double afMax;
    private final int wtsdMin;
    private final int wtsdMax;

    PlayerType(String label, String description, int vpipMin, int vpipMax, int pfrMin, int pfrMax,
               int threeBetMin, int threeBetMax, double afMin, double afMax, int wtsdMin, int wtsdMax) {
        this.label = label;
        this.description = description;
        this.vpipMin = vpipMin;
        this.vpipMax = vpipMax;
        this.pfrMin = pfrMin;
        this.pfrMax = pfrMax;
        this.threeBetMin = threeBetMin;
        this.threeBetMax = threeBetMax;
        this.afMin = afMin;
        this.afMax = afMax;
        this.wtsdMin = wtsdMin;
        this.wtsdMax = wtsdMax;
    }

    public String getLabel() {
        return label;
    }

    public String getDescription() {
        return description;
    }

    public int randomVpip(Random rnd) {
        return between(rnd, vpipMin, vpipMax);
    }

    public int randomPfr(Random rnd, int vpip) {
        return Math.min(vpip, between(rnd, pfrMin, pfrMax));
    }

    public int randomThreeBet(Random rnd) {
        return between(rnd, threeBetMin, threeBetMax);
    }

    public double randomAf(Random rnd) {
        double v = afMin + rnd.nextDouble() * (afMax - afMin);
        return Math.round(v * 10.0) / 10.0;
    }

    public int randomWtsd(Random rnd) {
        return between(rnd, wtsdMin, wtsdMax);
    }

    private static int between(Random rnd, int min, int max) {
        return min + rnd.nextInt(max - min + 1);
    }
}
