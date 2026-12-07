package pokeranalityk.logic;

/**
 * Ważony zakres rąk przeciwnika: lista kombinacji (dwie karty), waga każdej
 * kombinacji i jej względna siła (0..1) na aktualnym stole.
 */
public class Range {

    private final int[] card1;
    private final int[] card2;
    private final double[] weight;
    private final double[] strength;
    private final int size;

    public Range(int[] card1, int[] card2, double[] weight, double[] strength, int size) {
        this.card1 = card1;
        this.card2 = card2;
        this.weight = weight;
        this.strength = strength;
        this.size = size;
    }

    public int size() {
        return size;
    }

    public int card1(int i) {
        return card1[i];
    }

    public int card2(int i) {
        return card2[i];
    }

    public double weight(int i) {
        return weight[i];
    }

    public double strength(int i) {
        return strength[i];
    }

    public double totalWeight() {
        double sum = 0;
        for (int i = 0; i < size; i++) {
            sum += weight[i];
        }
        return sum;
    }

    /** Podzakres – kombinacje o sile co najmniej podanej (np. ręce sprawdzające raise). */
    public Range withMinStrength(double minStrength) {
        double[] w = new double[size];
        for (int i = 0; i < size; i++) {
            w[i] = strength[i] >= minStrength ? weight[i] : 0;
        }
        return new Range(card1, card2, w, strength, size);
    }

    /** Ten sam zakres z równymi wagami (losowa ręka). */
    public Range uniform() {
        double[] w = new double[size];
        for (int i = 0; i < size; i++) {
            w[i] = 1;
        }
        return new Range(card1, card2, w, strength, size);
    }

    /** Odsetek wagi zakresu (0..1), który ma siłę poniżej progu. */
    public double fractionBelow(double minStrength) {
        double total = 0;
        double below = 0;
        for (int i = 0; i < size; i++) {
            total += weight[i];
            if (strength[i] < minStrength) {
                below += weight[i];
            }
        }
        return total <= 0 ? 0 : below / total;
    }

    /**
     * Próg siły, powyżej którego leży podany odsetek wagi zakresu – np. 0.7
     * oznacza najsilniejsze 70% rąk, którymi przeciwnik broni się przed przebiciem.
     */
    public double strengthForTopFraction(double fraction) {
        Integer[] idx = new Integer[size];
        for (int i = 0; i < size; i++) {
            idx[i] = Integer.valueOf(i);
        }
        java.util.Arrays.sort(idx, new java.util.Comparator<Integer>() {
            public int compare(Integer a, Integer b) {
                double sa = strength[a.intValue()];
                double sb = strength[b.intValue()];
                return sa > sb ? -1 : (sa < sb ? 1 : 0);
            }
        });
        double total = totalWeight();
        double acc = 0;
        for (int k = 0; k < size; k++) {
            int i = idx[k].intValue();
            acc += weight[i];
            if (acc >= fraction * total) {
                return strength[i];
            }
        }
        return 0;
    }

    /** Losuje indeks kombinacji proporcjonalnie do wag; zwraca -1 gdy zakres pusty. */
    public int sample(java.util.Random rnd, double total) {
        double x = rnd.nextDouble() * total;
        for (int i = 0; i < size; i++) {
            x -= weight[i];
            if (x <= 0 && weight[i] > 0) {
                return i;
            }
        }
        for (int i = size - 1; i >= 0; i--) {
            if (weight[i] > 0) {
                return i;
            }
        }
        return -1;
    }
}
