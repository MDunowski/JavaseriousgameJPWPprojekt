package pokeranalityk.model;

/**
 * Poziom trudności: im wyższy, tym mniej czasu i mniej podpowiedzi na stole.
 */
public enum PoziomTrudnosci {
    LATWY(1, "Łatwy", 30, true, true, 1.0),
    SREDNI(2, "Średni", 20, false, true, 1.5),
    TRUDNY(3, "Trudny", 12, false, false, 2.0);

    private final int poziom;
    private final String etykieta;
    private final int limitCzasuSek;
    private final boolean pokazEquity;
    private final boolean pokazPotOdds;
    private final double mnoznikPunktow;

    PoziomTrudnosci(int poziom, String etykieta, int limitCzasuSek, boolean pokazEquity,
               boolean pokazPotOdds, double mnoznikPunktow) {
        this.poziom = poziom;
        this.etykieta = etykieta;
        this.limitCzasuSek = limitCzasuSek;
        this.pokazEquity = pokazEquity;
        this.pokazPotOdds = pokazPotOdds;
        this.mnoznikPunktow = mnoznikPunktow;
    }

    public int getPoziom() {
        return poziom;
    }

    public String getEtykieta() {
        return etykieta;
    }

    public int getLimitCzasuSek() {
        return limitCzasuSek;
    }

    public boolean czyPokazEquity() {
        return pokazEquity;
    }

    public boolean czyPokazPotOdds() {
        return pokazPotOdds;
    }

    public double getMnoznikPunktow() {
        return mnoznikPunktow;
    }

    public String getOpis() {
        StringBuilder sb = new StringBuilder();
        sb.append(limitCzasuSek).append(" s na decyzję");
        if (pokazEquity) {
            sb.append(", widoczne equity i pot odds");
        } else if (pokazPotOdds) {
            sb.append(", widoczne pot odds, equity musisz oszacować");
        } else {
            sb.append(", bez podpowiedzi – liczysz wszystko sam");
        }
        return sb.toString();
    }
}
