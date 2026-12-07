package pokeranalityk.logika;

import java.util.Arrays;
import java.util.Comparator;

import pokeranalityk.model.Karta;

/**
 * Ranking 169 klas rąk startowych według wzoru Chena. Dla każdej pary kart
 * wyznacza percentyl – jaki odsetek wszystkich 1326 kombinacji jest od niej
 * silniejszy lub równy. Zakres "top 20%" to ręce z percentylem ≤ 0.20.
 */
public final class RankingPreflop {

    private static final double[] PERCENTYL = new double[52 * 52];

    static {
        // klasa = (wysoka, niska, suited)
        Integer[] klasy = new Integer[169];
        final double[] chen = new double[169];
        final int[] kombinacje = new int[169];
        int idx = 0;
        for (int hi = 14; hi >= 2; hi--) {
            for (int lo = hi; lo >= 2; lo--) {
                if (hi == lo) {
                    chen[idx] = chen(hi, lo, false);
                    kombinacje[idx] = 6;
                    klasy[idx] = Integer.valueOf(kod(hi, lo, false));
                    idx++;
                } else {
                    chen[idx] = chen(hi, lo, true);
                    kombinacje[idx] = 4;
                    klasy[idx] = Integer.valueOf(kod(hi, lo, true));
                    idx++;
                    chen[idx] = chen(hi, lo, false);
                    kombinacje[idx] = 12;
                    klasy[idx] = Integer.valueOf(kod(hi, lo, false));
                    idx++;
                }
            }
        }
        final double[] chenWgKodu = new double[16 * 16 * 2];
        final int[] kombinacjeWgKodu = new int[16 * 16 * 2];
        for (int i = 0; i < 169; i++) {
            chenWgKodu[klasy[i].intValue()] = chen[i];
            kombinacjeWgKodu[klasy[i].intValue()] = kombinacje[i];
        }
        Arrays.sort(klasy, new Comparator<Integer>() {
            public int compare(Integer a, Integer b) {
                double ca = chenWgKodu[a.intValue()];
                double cb = chenWgKodu[b.intValue()];
                if (ca != cb) {
                    return ca > cb ? -1 : 1;
                }
                return b.intValue() - a.intValue();
            }
        });
        double[] percentylWgKodu = new double[16 * 16 * 2];
        int skumulowane = 0;
        for (int i = 0; i < 169; i++) {
            int c = klasy[i].intValue();
            skumulowane += kombinacjeWgKodu[c];
            percentylWgKodu[c] = skumulowane / 1326.0;
        }
        for (int a = 0; a < 52; a++) {
            for (int b = 0; b < 52; b++) {
                if (a == b) {
                    continue;
                }
                int ra = Karta.rangaZ(a);
                int rb = Karta.rangaZ(b);
                boolean jednokolorowe = Karta.kolorZ(a) == Karta.kolorZ(b);
                int c = kod(Math.max(ra, rb), Math.min(ra, rb), jednokolorowe);
                PERCENTYL[a * 52 + b] = percentylWgKodu[c];
            }
        }
    }

    private RankingPreflop() {
    }

    /** Percentyl ręki: 0.005 dla AA, 1.0 dla najsłabszych. */
    public static double percentyl(int c1, int c2) {
        return PERCENTYL[c1 * 52 + c2];
    }

    private static int kod(int hi, int lo, boolean jednokolorowe) {
        return (hi * 16 + lo) * 2 + (jednokolorowe ? 1 : 0);
    }

    /** Wzór Chena (Bill Chen) – przybliżona siła ręki startowej. */
    static double chen(int hi, int lo, boolean jednokolorowe) {
        double wynik;
        switch (hi) {
            case 14:
                wynik = 10;
                break;
            case 13:
                wynik = 8;
                break;
            case 12:
                wynik = 7;
                break;
            case 11:
                wynik = 6;
                break;
            default:
                wynik = hi / 2.0;
        }
        if (hi == lo) {
            return Math.max(5, wynik * 2);
        }
        if (jednokolorowe) {
            wynik += 2;
        }
        int odstep = hi - lo - 1;
        if (odstep == 1) {
            wynik -= 1;
        } else if (odstep == 2) {
            wynik -= 2;
        } else if (odstep == 3) {
            wynik -= 4;
        } else if (odstep >= 4) {
            wynik -= 5;
        }
        if (odstep <= 1 && hi < 12) {
            wynik += 1;
        }
        return wynik;
    }
}
