package pokeranalityk.logic;

import java.util.Arrays;

import pokeranalityk.model.Card;
import pokeranalityk.model.Opponent;
import pokeranalityk.model.Street;

/**
 * Model zachowania przeciwnika (opponent modeling). Na podstawie statystyk
 * VPIP / PFR / AF buduje zakres rąk, z którymi przeciwnik postawiłby zakład
 * w danej sytuacji, oraz określa, którymi rękami sprawdziłby nasze przebicie.
 */
public final class RangeModel {

    private RangeModel() {
    }

    /**
     * Zakres rąk, z którymi przeciwnik betuje (postflop) lub podbija (preflop).
     *
     * @param dead karty wykluczone (karty gracza i karty wspólne)
     */
    public static Range bettingRange(Opponent v, Street street, int[] board, int[] dead) {
        boolean[] used = new boolean[52];
        for (int i = 0; i < dead.length; i++) {
            used[dead[i]] = true;
        }
        int max = 1326;
        int[] c1 = new int[max];
        int[] c2 = new int[max];
        double[] w = new double[max];
        double[] s = new double[max];
        int n = 0;
        for (int a = 0; a < 52; a++) {
            if (used[a]) {
                continue;
            }
            for (int b = a + 1; b < 52; b++) {
                if (used[b]) {
                    continue;
                }
                c1[n] = a;
                c2[n] = b;
                n++;
            }
        }

        if (street == Street.PREFLOP) {
            double pfr = v.getPfr() / 100.0;
            for (int i = 0; i < n; i++) {
                double p = PreflopRanking.percentile(c1[i], c2[i]);
                w[i] = p <= pfr ? 1.0 : (p <= pfr + 0.03 ? 0.35 : 0.0);
                // siła w obrębie zakresu: 1 = najlepsza ręka, 0 = najsłabsza
                s[i] = Math.max(0, 1.0 - p / Math.max(0.02, pfr + 0.03));
            }
            return new Range(c1, c2, w, s, n);
        }

        double[] hs = handStrengthPercentiles(c1, c2, n, board);
        double vpip = v.getVpip() / 100.0;
        double threshold = clamp(0.75 - 0.05 * v.getAf(), 0.42, 0.72);
        double bluff = clamp(0.035 * v.getAf(), 0.02, 0.30);
        for (int i = 0; i < n; i++) {
            double p = PreflopRanking.percentile(c1[i], c2[i]);
            double pre = p <= vpip ? 1.0 : (p <= vpip + 0.05 ? 0.3 : 0.0);
            double strength = Math.min(1.0, hs[i] + drawBonus(c1[i], c2[i], board));
            s[i] = strength;
            if (pre == 0) {
                w[i] = 0;
                continue;
            }
            double value = 1.0 / (1.0 + Math.exp(-(strength - threshold) * 14.0));
            w[i] = pre * (value + bluff * (1.0 - value));
        }
        return new Range(c1, c2, w, s, n);
    }

    /**
     * Jaką część swojego zakresu przeciwnik broni (sprawdza) przed naszym
     * przebiciem. Pasywni i luźni gracze bronią się częściej (rzadko pasują),
     * agresywni mają w zakładach więcej blefów, więc częściej rezygnują.
     *
     * @param multiplier wielkość przebicia jako wielokrotność jego zakładu
     */
    public static double defendFraction(Opponent v, Street street, double multiplier) {
        if (street == Street.PREFLOP) {
            // obrona przed 3-betem: luźniejsi gracze bronią szerzej
            double d = 0.40 + (v.getVpip() - 25) / 100.0 - 0.05 * (multiplier - 2.5);
            return clamp(d, 0.15, 0.85);
        }
        double d = 1.0 - 0.09 * v.getAf() + (v.getVpip() - 25) / 200.0 - 0.04 * (multiplier - 2.0);
        return clamp(d, 0.30, 0.92);
    }

    /**
     * Percentyl siły aktualnego układu każdej kombinacji względem wszystkich
     * pozostałych kombinacji (Hand Strength).
     */
    private static double[] handStrengthPercentiles(int[] c1, int[] c2, int n, int[] board) {
        int[] scores = new int[n];
        int[] cards = new int[2 + board.length];
        System.arraycopy(board, 0, cards, 2, board.length);
        for (int i = 0; i < n; i++) {
            cards[0] = c1[i];
            cards[1] = c2[i];
            scores[i] = HandEvaluator.evaluate(cards, cards.length);
        }
        int[] sorted = scores.clone();
        Arrays.sort(sorted);
        double[] out = new double[n];
        for (int i = 0; i < n; i++) {
            int lo = lowerBound(sorted, scores[i]);
            int hi = upperBound(sorted, scores[i]);
            out[i] = (lo + (hi - lo) * 0.5) / n;
        }
        return out;
    }

    /** Premia do siły za projekt koloru / strita (tylko flop i turn). */
    static double drawBonus(int h1, int h2, int[] board) {
        if (board.length == 0 || board.length >= 5) {
            return 0;
        }
        boolean flop = board.length == 3;
        double bonus = 0;
        if (hasFlushDraw(h1, h2, board)) {
            bonus += flop ? 0.18 : 0.10;
        }
        int withHand = straightOuts(h1, h2, board, true);
        int boardOnly = straightOuts(h1, h2, board, false);
        if (withHand > boardOnly) {
            if (withHand >= 2) {
                bonus += flop ? 0.14 : 0.08;
            } else {
                bonus += flop ? 0.06 : 0.03;
            }
        }
        return bonus;
    }

    static boolean hasFlushDraw(int h1, int h2, int[] board) {
        int[] suitCount = new int[4];
        for (int i = 0; i < board.length; i++) {
            suitCount[Card.suitOf(board[i])]++;
        }
        int s1 = Card.suitOf(h1);
        int s2 = Card.suitOf(h2);
        for (int s = 0; s < 4; s++) {
            int total = suitCount[s] + (s1 == s ? 1 : 0) + (s2 == s ? 1 : 0);
            if (total == 4 && (s1 == s || s2 == s)) {
                return true;
            }
        }
        return false;
    }

    /** Liczba różnych rang, które dałyby strita (0 gdy strit już jest). */
    static int straightOuts(int h1, int h2, int[] board, boolean includeHand) {
        int mask = 0;
        for (int i = 0; i < board.length; i++) {
            mask |= 1 << Card.rankOf(board[i]);
        }
        if (includeHand) {
            mask |= 1 << Card.rankOf(h1);
            mask |= 1 << Card.rankOf(h2);
        }
        if (HandEvaluator.straightHigh(mask) > 0) {
            return 0;
        }
        int outs = 0;
        for (int r = 2; r <= 14; r++) {
            if ((mask & (1 << r)) == 0 && HandEvaluator.straightHigh(mask | (1 << r)) > 0) {
                outs++;
            }
        }
        return outs;
    }

    private static int lowerBound(int[] a, int key) {
        int lo = 0;
        int hi = a.length;
        while (lo < hi) {
            int mid = (lo + hi) >>> 1;
            if (a[mid] < key) {
                lo = mid + 1;
            } else {
                hi = mid;
            }
        }
        return lo;
    }

    private static int upperBound(int[] a, int key) {
        int lo = 0;
        int hi = a.length;
        while (lo < hi) {
            int mid = (lo + hi) >>> 1;
            if (a[mid] <= key) {
                lo = mid + 1;
            } else {
                hi = mid;
            }
        }
        return lo;
    }

    static double clamp(double v, double min, double max) {
        return Math.max(min, Math.min(max, v));
    }
}
