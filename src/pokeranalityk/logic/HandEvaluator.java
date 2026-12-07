package pokeranalityk.logic;

import pokeranalityk.model.Card;

/**
 * Ocena siły układu z 5-7 kart. Wynik to liczba całkowita – większa oznacza
 * silniejszy układ. Bity 20-23 to kategoria układu, niższe bity to kickery.
 */
public final class HandEvaluator {

    public static final int HIGH_CARD = 0;
    public static final int PAIR = 1;
    public static final int TWO_PAIR = 2;
    public static final int TRIPS = 3;
    public static final int STRAIGHT = 4;
    public static final int FLUSH = 5;
    public static final int FULL_HOUSE = 6;
    public static final int QUADS = 7;
    public static final int STRAIGHT_FLUSH = 8;

    private static final String[] CATEGORY_NAMES = {
        "Wysoka karta", "Para", "Dwie pary", "Trójka", "Strit",
        "Kolor", "Full", "Kareta", "Poker"
    };

    private HandEvaluator() {
    }

    public static String categoryName(int category) {
        return CATEGORY_NAMES[category];
    }

    public static int category(int score) {
        return score >>> 20;
    }

    /** Ocena układu z kart podanych jako indeksy 0..51. */
    public static int evaluate(int[] cards, int count) {
        int[] rankCount = new int[15];
        int[] suitCount = new int[4];
        int[] suitMask = new int[4];
        int rankMask = 0;
        for (int i = 0; i < count; i++) {
            int r = Card.rankOf(cards[i]);
            int s = Card.suitOf(cards[i]);
            rankCount[r]++;
            suitCount[s]++;
            suitMask[s] |= 1 << r;
            rankMask |= 1 << r;
        }

        // Kolor i poker
        for (int s = 0; s < 4; s++) {
            if (suitCount[s] >= 5) {
                int sfHigh = straightHigh(suitMask[s]);
                if (sfHigh > 0) {
                    return make(STRAIGHT_FLUSH, sfHigh, 0, 0, 0, 0);
                }
                int[] top = topRanks(suitMask[s], 5);
                // kareta/full są silniejsze od koloru – sprawdzamy niżej
                int quadsOrFull = quadsOrFull(rankCount);
                if (quadsOrFull > 0) {
                    return quadsOrFull;
                }
                return make(FLUSH, top[0], top[1], top[2], top[3], top[4]);
            }
        }

        int qf = quadsOrFull(rankCount);
        if (qf > 0) {
            return qf;
        }

        int stHigh = straightHigh(rankMask);
        if (stHigh > 0) {
            return make(STRAIGHT, stHigh, 0, 0, 0, 0);
        }

        int trips = 0;
        int pair1 = 0;
        int pair2 = 0;
        for (int r = 14; r >= 2; r--) {
            if (rankCount[r] == 3 && trips == 0) {
                trips = r;
            } else if (rankCount[r] == 2) {
                if (pair1 == 0) {
                    pair1 = r;
                } else if (pair2 == 0) {
                    pair2 = r;
                }
            }
        }
        if (trips > 0) {
            int[] k = kickers(rankCount, 2, trips, 0, 0);
            return make(TRIPS, trips, k[0], k[1], 0, 0);
        }
        if (pair2 > 0) {
            int[] k = kickers(rankCount, 1, pair1, pair2, 0);
            return make(TWO_PAIR, pair1, pair2, k[0], 0, 0);
        }
        if (pair1 > 0) {
            int[] k = kickers(rankCount, 3, pair1, 0, 0);
            return make(PAIR, pair1, k[0], k[1], k[2], 0);
        }
        int[] top = topRanks(rankMask, 5);
        return make(HIGH_CARD, top[0], top[1], top[2], top[3], top[4]);
    }

    private static int quadsOrFull(int[] rankCount) {
        int quads = 0;
        int trips = 0;
        int pair = 0;
        for (int r = 14; r >= 2; r--) {
            if (rankCount[r] == 4 && quads == 0) {
                quads = r;
            } else if (rankCount[r] == 3) {
                if (trips == 0) {
                    trips = r;
                } else if (pair == 0) {
                    pair = r;
                }
            } else if (rankCount[r] == 2 && pair == 0) {
                pair = r;
            }
        }
        if (quads > 0) {
            int kicker = 0;
            for (int r = 14; r >= 2; r--) {
                if (r != quads && rankCount[r] > 0) {
                    kicker = r;
                    break;
                }
            }
            return make(QUADS, quads, kicker, 0, 0, 0);
        }
        if (trips > 0 && pair > 0) {
            return make(FULL_HOUSE, trips, pair, 0, 0, 0);
        }
        return 0;
    }

    /** Najwyższa karta strita w masce rang lub 0. Obsługuje strit od asa (A-5). */
    public static int straightHigh(int mask) {
        if ((mask & (1 << 14)) != 0) {
            mask |= 1 << 1;
        }
        for (int hi = 14; hi >= 5; hi--) {
            if (((mask >> (hi - 4)) & 0x1F) == 0x1F) {
                return hi;
            }
        }
        return 0;
    }

    private static int[] topRanks(int mask, int n) {
        int[] out = new int[5];
        int i = 0;
        for (int r = 14; r >= 2 && i < n; r--) {
            if ((mask & (1 << r)) != 0) {
                out[i++] = r;
            }
        }
        return out;
    }

    private static int[] kickers(int[] rankCount, int n, int ex1, int ex2, int ex3) {
        int[] out = new int[3];
        int i = 0;
        for (int r = 14; r >= 2 && i < n; r--) {
            if (r != ex1 && r != ex2 && r != ex3 && rankCount[r] > 0) {
                out[i++] = r;
            }
        }
        return out;
    }

    private static int make(int cat, int a, int b, int c, int d, int e) {
        return (cat << 20) | (a << 16) | (b << 12) | (c << 8) | (d << 4) | e;
    }
}
