package pokeranalityk.logic;

import java.util.Arrays;
import java.util.Comparator;

import pokeranalityk.model.Card;

/**
 * Ranking 169 klas rąk startowych według wzoru Chena. Dla każdej pary kart
 * wyznacza percentyl – jaki odsetek wszystkich 1326 kombinacji jest od niej
 * silniejszy lub równy. Zakres "top 20%" to ręce z percentylem ≤ 0.20.
 */
public final class PreflopRanking {

    private static final double[] PERCENTILE = new double[52 * 52];

    static {
        // klasa = (wysoka, niska, suited)
        Integer[] classes = new Integer[169];
        final double[] chen = new double[169];
        final int[] combos = new int[169];
        int idx = 0;
        for (int hi = 14; hi >= 2; hi--) {
            for (int lo = hi; lo >= 2; lo--) {
                if (hi == lo) {
                    chen[idx] = chen(hi, lo, false);
                    combos[idx] = 6;
                    classes[idx] = Integer.valueOf(code(hi, lo, false));
                    idx++;
                } else {
                    chen[idx] = chen(hi, lo, true);
                    combos[idx] = 4;
                    classes[idx] = Integer.valueOf(code(hi, lo, true));
                    idx++;
                    chen[idx] = chen(hi, lo, false);
                    combos[idx] = 12;
                    classes[idx] = Integer.valueOf(code(hi, lo, false));
                    idx++;
                }
            }
        }
        final double[] chenByCode = new double[16 * 16 * 2];
        final int[] combosByCode = new int[16 * 16 * 2];
        for (int i = 0; i < 169; i++) {
            chenByCode[classes[i].intValue()] = chen[i];
            combosByCode[classes[i].intValue()] = combos[i];
        }
        Arrays.sort(classes, new Comparator<Integer>() {
            public int compare(Integer a, Integer b) {
                double ca = chenByCode[a.intValue()];
                double cb = chenByCode[b.intValue()];
                if (ca != cb) {
                    return ca > cb ? -1 : 1;
                }
                return b.intValue() - a.intValue();
            }
        });
        double[] percentileByCode = new double[16 * 16 * 2];
        int cumulative = 0;
        for (int i = 0; i < 169; i++) {
            int c = classes[i].intValue();
            cumulative += combosByCode[c];
            percentileByCode[c] = cumulative / 1326.0;
        }
        for (int a = 0; a < 52; a++) {
            for (int b = 0; b < 52; b++) {
                if (a == b) {
                    continue;
                }
                int ra = Card.rankOf(a);
                int rb = Card.rankOf(b);
                boolean suited = Card.suitOf(a) == Card.suitOf(b);
                int c = code(Math.max(ra, rb), Math.min(ra, rb), suited);
                PERCENTILE[a * 52 + b] = percentileByCode[c];
            }
        }
    }

    private PreflopRanking() {
    }

    /** Percentyl ręki: 0.005 dla AA, 1.0 dla najsłabszych. */
    public static double percentile(int c1, int c2) {
        return PERCENTILE[c1 * 52 + c2];
    }

    private static int code(int hi, int lo, boolean suited) {
        return (hi * 16 + lo) * 2 + (suited ? 1 : 0);
    }

    /** Wzór Chena (Bill Chen) – przybliżona siła ręki startowej. */
    static double chen(int hi, int lo, boolean suited) {
        double score;
        switch (hi) {
            case 14:
                score = 10;
                break;
            case 13:
                score = 8;
                break;
            case 12:
                score = 7;
                break;
            case 11:
                score = 6;
                break;
            default:
                score = hi / 2.0;
        }
        if (hi == lo) {
            return Math.max(5, score * 2);
        }
        if (suited) {
            score += 2;
        }
        int gap = hi - lo - 1;
        if (gap == 1) {
            score -= 1;
        } else if (gap == 2) {
            score -= 2;
        } else if (gap == 3) {
            score -= 4;
        } else if (gap >= 4) {
            score -= 5;
        }
        if (gap <= 1 && hi < 12) {
            score += 1;
        }
        return score;
    }
}
