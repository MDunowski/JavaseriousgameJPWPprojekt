package pokeranalityk.logika;

/** Wynik analizy jednego wariantu przebicia. */
public class WariantPrzebicia {

    private final String etykieta;
    private final int przebicieDo;
    private final double szansaFolda;
    private final double equityPoSprawdzeniu;
    private final double ev;

    public WariantPrzebicia(String etykieta, int przebicieDo, double szansaFolda, double equityPoSprawdzeniu,
                       double ev) {
        this.etykieta = etykieta;
        this.przebicieDo = przebicieDo;
        this.szansaFolda = szansaFolda;
        this.equityPoSprawdzeniu = equityPoSprawdzeniu;
        this.ev = ev;
    }

    public String getEtykieta() {
        return etykieta;
    }

    public int getPrzebicieDo() {
        return przebicieDo;
    }

    /** Prawdopodobieństwo, że przeciwnik spasuje na przebicie. */
    public double getSzansaFolda() {
        return szansaFolda;
    }

    /** Equity gracza wobec rąk, którymi przeciwnik sprawdza. */
    public double getEquityPoSprawdzeniu() {
        return equityPoSprawdzeniu;
    }

    public double getEv() {
        return ev;
    }
}
