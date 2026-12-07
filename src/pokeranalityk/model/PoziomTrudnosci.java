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

    /** Zwraca numer poziomu (1–3). */
    public int getPoziom() {
        return poziom;
    }

    /** Zwraca etykietę do wyświetlenia. */
    public String getEtykieta() {
        return etykieta;
    }

    /** Zwraca limit czasu na decyzję w sekundach. */
    public int getLimitCzasuSek() {
        return limitCzasuSek;
    }

    /** Sprawdza, czy na tym poziomie gra pokazuje equity gracza. */
    public boolean czyPokazEquity() {
        return pokazEquity;
    }

    /** Sprawdza, czy na tym poziomie gra pokazuje potrzebne equity (pot odds). */
    public boolean czyPokazPotOdds() {
        return pokazPotOdds;
    }

    /** Zwraca mnożnik punktów dla tego poziomu. */
    public double getMnoznikPunktow() {
        return mnoznikPunktow;
    }

    /** Zwraca opis. */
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
