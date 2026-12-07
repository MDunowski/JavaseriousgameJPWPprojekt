package pokeranalityk.logic;

import java.util.Random;

/**
 * Szacowanie equity (szansy na wygraną) metodą Monte Carlo: losujemy rękę
 * przeciwnika z jego ważonego zakresu oraz brakujące karty wspólne.
 */
public final class EquityCalculator {

    private EquityCalculator() {
    }

    /**
     * @return equity gracza w przedziale 0..1 (remis liczony jako pół wygranej)
     *         lub -1, gdy zakres jest pusty
     */
    public static double equity(int[] hero, int[] board, Range range, int iterations, Random rnd) {
        int n = range.size();
        double[] cumulative = new double[n];
        double total = 0;
        for (int i = 0; i < n; i++) {
            total += range.weight(i);
            cumulative[i] = total;
        }
        if (total <= 0) {
            return -1;
        }

        boolean[] baseUsed = new boolean[52];
        baseUsed[hero[0]] = true;
        baseUsed[hero[1]] = true;
        for (int i = 0; i < board.length; i++) {
            baseUsed[board[i]] = true;
        }
        int missing = 5 - board.length;

        int[] heroCards = new int[7];
        int[] villainCards = new int[7];
        heroCards[0] = hero[0];
        heroCards[1] = hero[1];
        for (int i = 0; i < board.length; i++) {
            heroCards[2 + i] = board[i];
            villainCards[2 + i] = board[i];
        }
        int[] deck = new int[52];
        double won = 0;

        for (int it = 0; it < iterations; it++) {
            int idx = pick(cumulative, (1.0 - rnd.nextDouble()) * total);
            int v1 = range.card1(idx);
            int v2 = range.card2(idx);
            villainCards[0] = v1;
            villainCards[1] = v2;

            if (missing > 0) {
                int deckSize = 0;
                for (int c = 0; c < 52; c++) {
                    if (!baseUsed[c] && c != v1 && c != v2) {
                        deck[deckSize++] = c;
                    }
                }
                for (int k = 0; k < missing; k++) {
                    int j = k + rnd.nextInt(deckSize - k);
                    int tmp = deck[k];
                    deck[k] = deck[j];
                    deck[j] = tmp;
                    heroCards[2 + board.length + k] = deck[k];
                    villainCards[2 + board.length + k] = deck[k];
                }
            }
            int h = HandEvaluator.evaluate(heroCards, 7);
            int v = HandEvaluator.evaluate(villainCards, 7);
            if (h > v) {
                won += 1;
            } else if (h == v) {
                won += 0.5;
            }
        }
        return won / iterations;
    }

    private static int pick(double[] cumulative, double x) {
        int lo = 0;
        int hi = cumulative.length - 1;
        while (lo < hi) {
            int mid = (lo + hi) >>> 1;
            if (cumulative[mid] < x) {
                lo = mid + 1;
            } else {
                hi = mid;
            }
        }
        return lo;
    }
}
