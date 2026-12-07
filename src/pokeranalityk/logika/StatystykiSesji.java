package pokeranalityk.logika;

import java.util.ArrayList;
import java.util.List;

/** Statystyki bieżącej sesji treningowej. */
public class StatystykiSesji {

    private final List<WynikDecyzji> wyniki = new ArrayList<WynikDecyzji>();
    private int wynik;
    private int seria;
    private int najlepszaSeria;
    private double straconeEv;

    /**
     * Dopisuje wynik decyzji i aktualizuje wynik, serię i utracone EV.
     * @param r wynik decyzji
     */
    public void dodaj(WynikDecyzji r) {
        wyniki.add(r);
        wynik += r.getPunkty();
        straconeEv += r.getStrataEv();
        if (r.getOcena().czyPoprawna()) {
            seria++;
            najlepszaSeria = Math.max(najlepszaSeria, seria);
        } else {
            seria = 0;
        }
    }

    /** Zwraca listę wyników decyzji w kolejności. */
    public List<WynikDecyzji> getWyniki() {
        return wyniki;
    }

    /** Zwraca liczbę rozegranych rozdań. */
    public int getRozdania() {
        return wyniki.size();
    }

    /**
     * Zwraca liczbę decyzji z daną oceną.
     * @param g ocena
     * @return liczba decyzji
     */
    public int liczba(Ocena g) {
        int n = 0;
        for (int i = 0; i < wyniki.size(); i++) {
            if (wyniki.get(i).getOcena() == g) {
                n++;
            }
        }
        return n;
    }

    /** Zwraca łączny wynik punktowy. */
    public int getWynik() {
        return wynik;
    }

    /** Zwraca bieżącą serię decyzji optymalnych. */
    public int getSeria() {
        return seria;
    }

    /** Zwraca najdłuższą serię decyzji optymalnych. */
    public int getNajlepszaSeria() {
        return najlepszaSeria;
    }

    /** Zwraca sumę utraconego EV (w żetonach). */
    public double getStraconeEv() {
        return straconeEv;
    }

    /** Odsetek decyzji optymalnych (0..1). */
    public double getSkutecznosc() {
        return wyniki.isEmpty() ? 0 : liczba(Ocena.OPTYMALNA) / (double) wyniki.size();
    }

    /** Średni czas decyzji poprawnych (s) lub -1. */
    public double getSredniCzasPoprawnych() {
        double suma = 0;
        int n = 0;
        for (int i = 0; i < wyniki.size(); i++) {
            WynikDecyzji r = wyniki.get(i);
            if (r.getOcena().czyPoprawna()) {
                suma += r.getDecyzja().getCzasSek();
                n++;
            }
        }
        return n == 0 ? -1 : suma / n;
    }

    /**
     * Średni czas poprawnych decyzji w pierwszej i drugiej połowie sesji –
     * spadek oznacza postęp (szybsze, poprawne decyzje).
     */
    public double[] getTrendCzasu() {
        int polowa = wyniki.size() / 2;
        return new double[] {sredniCzasPoprawnych(0, polowa), sredniCzasPoprawnych(polowa, wyniki.size())};
    }

    private double sredniCzasPoprawnych(int from, int to) {
        double suma = 0;
        int n = 0;
        for (int i = from; i < to; i++) {
            WynikDecyzji r = wyniki.get(i);
            if (r.getOcena().czyPoprawna()) {
                suma += r.getDecyzja().getCzasSek();
                n++;
            }
        }
        return n == 0 ? -1 : suma / n;
    }
}
