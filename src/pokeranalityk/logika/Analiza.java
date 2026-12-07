package pokeranalityk.logika;

import java.util.List;

/** Matematyczna analiza scenariusza: equity, pot odds i EV każdej decyzji. */
public class Analiza {

    private final double equityVsZakres;
    private final double equityVsLosowa;
    private final double potrzebneEquity;
    private final double evCall;
    private final List<WariantPrzebicia> opcjePrzebicia;
    private final String nazwaRekiGracza;
    private final int outyGracza;

    /** Tworzy wynik analizy rozdania. */
    public Analiza(double equityVsZakres, double equityVsLosowa, double potrzebneEquity,
                    double evCall, List<WariantPrzebicia> opcjePrzebicia, String nazwaRekiGracza,
                    int outyGracza) {
        this.equityVsZakres = equityVsZakres;
        this.equityVsLosowa = equityVsLosowa;
        this.potrzebneEquity = potrzebneEquity;
        this.evCall = evCall;
        this.opcjePrzebicia = opcjePrzebicia;
        this.nazwaRekiGracza = nazwaRekiGracza;
        this.outyGracza = outyGracza;
    }

    /** Zwraca equity gracza wobec zakresu przeciwnika. */
    public double getEquityVsZakres() {
        return equityVsZakres;
    }

    /** Zwraca equity gracza wobec losowej ręki. */
    public double getEquityVsLosowa() {
        return equityVsLosowa;
    }

    /** Zwraca equity wymagane do opłacalnego sprawdzenia: zakład / (pula + 2 × zakład). */
    public double getPotrzebneEquity() {
        return potrzebneEquity;
    }

    /** Zwraca EV pasu (zawsze 0). */
    public double getEvPas() {
        return 0;
    }

    /** Zwraca EV sprawdzenia (CALL). */
    public double getEvCall() {
        return evCall;
    }

    /** Zwraca analizę standardowych wariantów przebicia. */
    public List<WariantPrzebicia> getOpcjePrzebicia() {
        return opcjePrzebicia;
    }

    /** Zwraca nazwę układu gracza, np. „Top para”. */
    public String getNazwaRekiGracza() {
        return nazwaRekiGracza;
    }

    /** Liczba outów do koloru/strita (0 gdy brak projektu). */
    public int getOutyGracza() {
        return outyGracza;
    }

    /** Zwraca wariant przebicia o najwyższym EV lub null. */
    public WariantPrzebicia getNajlepszePrzebicie() {
        WariantPrzebicia najlepsze = null;
        for (int i = 0; i < opcjePrzebicia.size(); i++) {
            WariantPrzebicia o = opcjePrzebicia.get(i);
            if (najlepsze == null || o.getEv() > najlepsze.getEv()) {
                najlepsze = o;
            }
        }
        return najlepsze;
    }

    /** Najwyższe EV spośród wszystkich decyzji. */
    public double getNajlepszeEv() {
        double najlepsze = Math.max(0, evCall);
        WariantPrzebicia r = getNajlepszePrzebicie();
        if (r != null) {
            najlepsze = Math.max(najlepsze, r.getEv());
        }
        return najlepsze;
    }

    /** Zwraca opis najlepszej decyzji, np. „RAISE 2x (do 120)”. */
    public String getNajlepszaAkcja() {
        WariantPrzebicia r = getNajlepszePrzebicie();
        double najlepsze = getNajlepszeEv();
        if (r != null && r.getEv() >= najlepsze && r.getEv() > evCall && r.getEv() > 0) {
            return "RAISE " + r.getEtykieta() + " (do " + r.getPrzebicieDo() + ")";
        }
        if (evCall >= najlepsze && evCall > 0) {
            return "CALL";
        }
        return "FOLD";
    }
}
