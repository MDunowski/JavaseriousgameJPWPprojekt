package pokeranalityk.logika;

import java.util.Random;

/**
 * Szacowanie equity (szansy na wygraną) metodą Monte Carlo: losujemy rękę
 * przeciwnika z jego ważonego zakresu oraz brakujące karty wspólne.
 */
public final class KalkulatorEquity {

    private KalkulatorEquity() {
    }

    /**
     * @return equity gracza w przedziale 0..1 (remis liczony jako pół wygranej)
     *         lub -1, gdy zakres jest pusty
     */
    public static double oblicz(int[] gracz, int[] kartyWspolne, Zakres zakres, int iteracje, Random los) {
        int n = zakres.rozmiar();
        double[] skumulowane = new double[n];
        double suma = 0;
        for (int i = 0; i < n; i++) {
            suma += zakres.waga(i);
            skumulowane[i] = suma;
        }
        if (suma <= 0) {
            return -1;
        }

        boolean[] zajete = new boolean[52];
        zajete[gracz[0]] = true;
        zajete[gracz[1]] = true;
        for (int i = 0; i < kartyWspolne.length; i++) {
            zajete[kartyWspolne[i]] = true;
        }
        int brakujace = 5 - kartyWspolne.length;

        int[] kartyGracza = new int[7];
        int[] kartyPrzeciwnika = new int[7];
        kartyGracza[0] = gracz[0];
        kartyGracza[1] = gracz[1];
        for (int i = 0; i < kartyWspolne.length; i++) {
            kartyGracza[2 + i] = kartyWspolne[i];
            kartyPrzeciwnika[2 + i] = kartyWspolne[i];
        }
        int[] talia = new int[52];
        double wygrane = 0;

        for (int it = 0; it < iteracje; it++) {
            int idx = wybierz(skumulowane, (1.0 - los.nextDouble()) * suma);
            int v1 = zakres.karta1(idx);
            int v2 = zakres.karta2(idx);
            kartyPrzeciwnika[0] = v1;
            kartyPrzeciwnika[1] = v2;

            if (brakujace > 0) {
                int rozmiarTalii = 0;
                for (int c = 0; c < 52; c++) {
                    if (!zajete[c] && c != v1 && c != v2) {
                        talia[rozmiarTalii++] = c;
                    }
                }
                for (int k = 0; k < brakujace; k++) {
                    int j = k + los.nextInt(rozmiarTalii - k);
                    int pom = talia[k];
                    talia[k] = talia[j];
                    talia[j] = pom;
                    kartyGracza[2 + kartyWspolne.length + k] = talia[k];
                    kartyPrzeciwnika[2 + kartyWspolne.length + k] = talia[k];
                }
            }
            int h = OcenaUkladu.ocen(kartyGracza, 7);
            int v = OcenaUkladu.ocen(kartyPrzeciwnika, 7);
            if (h > v) {
                wygrane += 1;
            } else if (h == v) {
                wygrane += 0.5;
            }
        }
        return wygrane / iteracje;
    }

    private static int wybierz(double[] skumulowane, double x) {
        int lo = 0;
        int hi = skumulowane.length - 1;
        while (lo < hi) {
            int mid = (lo + hi) >>> 1;
            if (skumulowane[mid] < x) {
                lo = mid + 1;
            } else {
                hi = mid;
            }
        }
        return lo;
    }
}
