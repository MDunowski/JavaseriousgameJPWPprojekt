package pokeranalityk.zapis;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Properties;

import pokeranalityk.logika.WynikDecyzji;
import pokeranalityk.logika.Ocena;
import pokeranalityk.logika.StatystykiSesji;

/**
 * Lokalny zapis postępów do pliku properties w katalogu domowym użytkownika
 * (~/.pokerowy-analityk/postep.properties). Zapis następuje po każdej decyzji.
 */
public class ZapisPostepow {

    private static final String ROZDANIA = "rozdania";
    private static final String OPTYMALNA = "optymalne";
    private static final String DOPUSZCZALNA = "dopuszczalne";
    private static final String BLEDY = "bledy";
    private static final String PRZEKROCZENIA = "przekroczenia_czasu";
    private static final String PUNKTY_LACZNIE = "punkty_lacznie";
    private static final String NAJLEPSZY_WYNIK = "najlepszy_wynik_sesji";
    private static final String SESJE = "sesje";
    private static final String SUMA_CZASU = "suma_czasu_poprawnych";
    private static final String LICZBA_POPRAWNYCH = "liczba_poprawnych";
    private static final String STRACONE_EV = "ev_stracone";
    private static final String OSTATNI_SREDNI_CZAS = "sredni_czas_ostatniej_sesji";
    private static final String POPRZEDNI_SREDNI_CZAS = "sredni_czas_poprzedniej_sesji";

    private final File plik;
    private final Properties wlasciwosci = new Properties();

    public ZapisPostepow() {
        this(new File(new File(System.getProperty("user.home"), ".pokerowy-analityk"), "postep.properties"));
    }

    public ZapisPostepow(File plik) {
        this.plik = plik;
        wczytaj();
    }

    public File getPlik() {
        return plik;
    }

    private void wczytaj() {
        if (!plik.exists()) {
            return;
        }
        InputStream in = null;
        try {
            in = new FileInputStream(plik);
            wlasciwosci.load(in);
        } catch (IOException e) {
            System.err.println("Nie udało się wczytać postępów: " + e.getMessage());
        } finally {
            zamknijCicho(in);
        }
    }

    public synchronized void zapisz() {
        OutputStream out = null;
        try {
            File katalog = plik.getParentFile();
            if (katalog != null && !katalog.exists() && !katalog.mkdirs()) {
                throw new IOException("Nie można utworzyć katalogu " + katalog);
            }
            out = new FileOutputStream(plik);
            wlasciwosci.store(out, "Pokerowy Analityk - postepy gracza");
        } catch (IOException e) {
            System.err.println("Nie udało się zapisać postępów: " + e.getMessage());
        } finally {
            zamknijCicho(out);
        }
    }

    public void zapiszDecyzje(WynikDecyzji r) {
        zwieksz(ROZDANIA, 1);
        if (r.getOcena() == Ocena.OPTYMALNA) {
            zwieksz(OPTYMALNA, 1);
            zwiekszDouble(SUMA_CZASU, r.getDecyzja().getCzasSek());
            zwieksz(LICZBA_POPRAWNYCH, 1);
        } else if (r.getOcena() == Ocena.DOPUSZCZALNA) {
            zwieksz(DOPUSZCZALNA, 1);
        } else if (r.getOcena() == Ocena.BLAD) {
            zwieksz(BLEDY, 1);
        } else {
            zwieksz(PRZEKROCZENIA, 1);
        }
        zwieksz(PUNKTY_LACZNIE, r.getPunkty());
        zwiekszDouble(STRACONE_EV, r.getStrataEv());
        zapisz();
    }

    /** Zamknięcie sesji: zapamiętuje najlepszy wynik i średni czas poprawnych decyzji. */
    public void zapiszKoniecSesji(StatystykiSesji s) {
        if (s.getRozdania() == 0) {
            return;
        }
        zwieksz(SESJE, 1);
        if (s.getWynik() > pobierzInt(NAJLEPSZY_WYNIK)) {
            wlasciwosci.setProperty(NAJLEPSZY_WYNIK, String.valueOf(s.getWynik()));
        }
        double srednia = s.getSredniCzasPoprawnych();
        if (srednia > 0) {
            String ostatni = wlasciwosci.getProperty(OSTATNI_SREDNI_CZAS);
            if (ostatni != null) {
                wlasciwosci.setProperty(POPRZEDNI_SREDNI_CZAS, ostatni);
            }
            wlasciwosci.setProperty(OSTATNI_SREDNI_CZAS, String.valueOf(srednia));
        }
        zapisz();
    }

    public int getRozdania() {
        return pobierzInt(ROZDANIA);
    }

    public int getOptymalne() {
        return pobierzInt(OPTYMALNA);
    }

    public int getDopuszczalne() {
        return pobierzInt(DOPUSZCZALNA);
    }

    public int getBledy() {
        return pobierzInt(BLEDY);
    }

    public int getPrzekroczenia() {
        return pobierzInt(PRZEKROCZENIA);
    }

    public int getPunktyLacznie() {
        return pobierzInt(PUNKTY_LACZNIE);
    }

    public int getNajlepszyWynik() {
        return pobierzInt(NAJLEPSZY_WYNIK);
    }

    public int getSesje() {
        return pobierzInt(SESJE);
    }

    public double getStraconeEv() {
        return pobierzDouble(STRACONE_EV, 0);
    }

    /** Średni czas poprawnej decyzji ze wszystkich sesji lub -1. */
    public double getSredniCzasPoprawnych() {
        int n = pobierzInt(LICZBA_POPRAWNYCH);
        return n == 0 ? -1 : pobierzDouble(SUMA_CZASU, 0) / n;
    }

    public double getSredniCzasOstatniejSesji() {
        return pobierzDouble(OSTATNI_SREDNI_CZAS, -1);
    }

    public double getSredniCzasPoprzedniejSesji() {
        return pobierzDouble(POPRZEDNI_SREDNI_CZAS, -1);
    }

    public void wyzeruj() {
        wlasciwosci.clear();
        zapisz();
    }

    private int pobierzInt(String klucz) {
        try {
            return Integer.parseInt(wlasciwosci.getProperty(klucz, "0"));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private double pobierzDouble(String klucz, double domyslna) {
        String v = wlasciwosci.getProperty(klucz);
        if (v == null) {
            return domyslna;
        }
        try {
            return Double.parseDouble(v);
        } catch (NumberFormatException e) {
            return domyslna;
        }
    }

    private void zwieksz(String klucz, int by) {
        wlasciwosci.setProperty(klucz, String.valueOf(pobierzInt(klucz) + by));
    }

    private void zwiekszDouble(String klucz, double by) {
        wlasciwosci.setProperty(klucz, String.valueOf(pobierzDouble(klucz, 0) + by));
    }

    private static void zamknijCicho(java.io.Closeable c) {
        if (c != null) {
            try {
                c.close();
            } catch (IOException pominiety) {
                // nic do zrobienia
            }
        }
    }
}
