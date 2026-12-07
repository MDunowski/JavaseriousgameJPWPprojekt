package pokeranalityk.logika;

import java.util.Arrays;

import pokeranalityk.model.Karta;
import pokeranalityk.model.Przeciwnik;
import pokeranalityk.model.Ulica;

/**
 * Model zachowania przeciwnika (opponent modeling). Na podstawie statystyk
 * VPIP / PFR / AF buduje zakres rąk, z którymi przeciwnik postawiłby zakład
 * w danej sytuacji, oraz określa, którymi rękami sprawdziłby nasze przebicie.
 */
public final class ModelZakresu {

    private ModelZakresu() {
    }

    /**
     * Zakres rąk, z którymi przeciwnik betuje (postflop) lub podbija (preflop).
     *
     * @param martwe karty wykluczone (karty gracza i karty wspólne)
     */
    public static Zakres zakresZakladu(Przeciwnik v, Ulica ulica, int[] kartyWspolne, int[] martwe) {
        boolean[] uzyte = new boolean[52];
        for (int i = 0; i < martwe.length; i++) {
            uzyte[martwe[i]] = true;
        }
        int max = 1326;
        int[] c1 = new int[max];
        int[] c2 = new int[max];
        double[] w = new double[max];
        double[] s = new double[max];
        int n = 0;
        for (int a = 0; a < 52; a++) {
            if (uzyte[a]) {
                continue;
            }
            for (int b = a + 1; b < 52; b++) {
                if (uzyte[b]) {
                    continue;
                }
                c1[n] = a;
                c2[n] = b;
                n++;
            }
        }

        if (ulica == Ulica.PREFLOP) {
            double pfr = v.getPfr() / 100.0;
            for (int i = 0; i < n; i++) {
                double p = RankingPreflop.percentyl(c1[i], c2[i]);
                w[i] = p <= pfr ? 1.0 : (p <= pfr + 0.03 ? 0.35 : 0.0);
                // siła w obrębie zakresu: 1 = najlepsza ręka, 0 = najsłabsza
                s[i] = Math.max(0, 1.0 - p / Math.max(0.02, pfr + 0.03));
            }
            return new Zakres(c1, c2, w, s, n);
        }

        double[] hs = percentyleSilyReki(c1, c2, n, kartyWspolne);
        double vpip = v.getVpip() / 100.0;
        double prog = ogranicz(0.75 - 0.05 * v.getAf(), 0.42, 0.72);
        double blef = ogranicz(0.035 * v.getAf(), 0.02, 0.30);
        for (int i = 0; i < n; i++) {
            double p = RankingPreflop.percentyl(c1[i], c2[i]);
            double wagaPreflop = p <= vpip ? 1.0 : (p <= vpip + 0.05 ? 0.3 : 0.0);
            double sila = Math.min(1.0, hs[i] + premiaZaProjekt(c1[i], c2[i], kartyWspolne));
            s[i] = sila;
            if (wagaPreflop == 0) {
                w[i] = 0;
                continue;
            }
            double wartosc = 1.0 / (1.0 + Math.exp(-(sila - prog) * 14.0));
            w[i] = wagaPreflop * (wartosc + blef * (1.0 - wartosc));
        }
        return new Zakres(c1, c2, w, s, n);
    }

    /**
     * Jaką część swojego zakresu przeciwnik broni (sprawdza) przed naszym
     * przebiciem. Pasywni i luźni gracze bronią się częściej (rzadko pasują),
     * agresywni mają w zakładach więcej blefów, więc częściej rezygnują.
     *
     * @param mnoznik wielkość przebicia jako wielokrotność jego zakładu
     */
    public static double czescBroniona(Przeciwnik v, Ulica ulica, double mnoznik) {
        if (ulica == Ulica.PREFLOP) {
            // obrona przed 3-betem: luźniejsi gracze bronią szerzej
            double d = 0.40 + (v.getVpip() - 25) / 100.0 - 0.05 * (mnoznik - 2.5);
            return ogranicz(d, 0.15, 0.85);
        }
        double d = 1.0 - 0.09 * v.getAf() + (v.getVpip() - 25) / 200.0 - 0.04 * (mnoznik - 2.0);
        return ogranicz(d, 0.30, 0.92);
    }

    /**
     * Percentyl siły aktualnego układu każdej kombinacji względem wszystkich
     * pozostałych kombinacji (Hand Strength).
     */
    private static double[] percentyleSilyReki(int[] c1, int[] c2, int n, int[] kartyWspolne) {
        int[] wyniki = new int[n];
        int[] karty = new int[2 + kartyWspolne.length];
        System.arraycopy(kartyWspolne, 0, karty, 2, kartyWspolne.length);
        for (int i = 0; i < n; i++) {
            karty[0] = c1[i];
            karty[1] = c2[i];
            wyniki[i] = OcenaUkladu.ocen(karty, karty.length);
        }
        int[] posortowane = wyniki.clone();
        Arrays.sort(posortowane);
        double[] out = new double[n];
        for (int i = 0; i < n; i++) {
            int lo = dolnaGranica(posortowane, wyniki[i]);
            int hi = gornaGranica(posortowane, wyniki[i]);
            out[i] = (lo + (hi - lo) * 0.5) / n;
        }
        return out;
    }

    /** Premia do siły za projekt koloru / strita (tylko flop i turn). */
    static double premiaZaProjekt(int h1, int h2, int[] kartyWspolne) {
        if (kartyWspolne.length == 0 || kartyWspolne.length >= 5) {
            return 0;
        }
        boolean czyFlop = kartyWspolne.length == 3;
        double premia = 0;
        if (maProjektKoloru(h1, h2, kartyWspolne)) {
            premia += czyFlop ? 0.18 : 0.10;
        }
        int zReka = outyDoStrita(h1, h2, kartyWspolne, true);
        int tylkoStol = outyDoStrita(h1, h2, kartyWspolne, false);
        if (zReka > tylkoStol) {
            if (zReka >= 2) {
                premia += czyFlop ? 0.14 : 0.08;
            } else {
                premia += czyFlop ? 0.06 : 0.03;
            }
        }
        return premia;
    }

    /**
     * Sprawdza, czy ręka ma projekt koloru (4 karty w jednym kolorze, w tym karta z ręki).
     * @param h1 pierwsza karta ręki
     * @param h2 druga karta ręki
     * @param kartyWspolne karty wspólne
     * @return true, gdy jest projekt koloru
     */
    static boolean maProjektKoloru(int h1, int h2, int[] kartyWspolne) {
        int[] liczbaKolorow = new int[4];
        for (int i = 0; i < kartyWspolne.length; i++) {
            liczbaKolorow[Karta.kolorZ(kartyWspolne[i])]++;
        }
        int s1 = Karta.kolorZ(h1);
        int s2 = Karta.kolorZ(h2);
        for (int s = 0; s < 4; s++) {
            int suma = liczbaKolorow[s] + (s1 == s ? 1 : 0) + (s2 == s ? 1 : 0);
            if (suma == 4 && (s1 == s || s2 == s)) {
                return true;
            }
        }
        return false;
    }

    /** Liczba różnych rang, które dałyby strita (0 gdy strit już jest). */
    static int outyDoStrita(int h1, int h2, int[] kartyWspolne, boolean zRekaGracza) {
        int maska = 0;
        for (int i = 0; i < kartyWspolne.length; i++) {
            maska |= 1 << Karta.rangaZ(kartyWspolne[i]);
        }
        if (zRekaGracza) {
            maska |= 1 << Karta.rangaZ(h1);
            maska |= 1 << Karta.rangaZ(h2);
        }
        if (OcenaUkladu.najwyzszaKartaStrita(maska) > 0) {
            return 0;
        }
        int outy = 0;
        for (int r = 2; r <= 14; r++) {
            if ((maska & (1 << r)) == 0 && OcenaUkladu.najwyzszaKartaStrita(maska | (1 << r)) > 0) {
                outy++;
            }
        }
        return outy;
    }

    private static int dolnaGranica(int[] a, int klucz) {
        int lo = 0;
        int hi = a.length;
        while (lo < hi) {
            int mid = (lo + hi) >>> 1;
            if (a[mid] < klucz) {
                lo = mid + 1;
            } else {
                hi = mid;
            }
        }
        return lo;
    }

    private static int gornaGranica(int[] a, int klucz) {
        int lo = 0;
        int hi = a.length;
        while (lo < hi) {
            int mid = (lo + hi) >>> 1;
            if (a[mid] <= klucz) {
                lo = mid + 1;
            } else {
                hi = mid;
            }
        }
        return lo;
    }

    /** Ogranicza wartość do przedziału [min, max]. */
    static double ogranicz(double v, double min, double max) {
        return Math.max(min, Math.min(max, v));
    }
}
