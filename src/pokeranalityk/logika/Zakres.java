package pokeranalityk.logika;

/**
 * Ważony zakres rąk przeciwnika: lista kombinacji (dwie karty), waga każdej
 * kombinacji i jej względna siła (0..1) na aktualnym stole.
 */
public class Zakres {

    private final int[] karta1;
    private final int[] karta2;
    private final double[] waga;
    private final double[] sila;
    private final int rozmiar;

    /** Tworzy zakres z tablic kombinacji, wag i sił. */
    public Zakres(int[] karta1, int[] karta2, double[] waga, double[] sila, int rozmiar) {
        this.karta1 = karta1;
        this.karta2 = karta2;
        this.waga = waga;
        this.sila = sila;
        this.rozmiar = rozmiar;
    }

    /** Zwraca liczbę kombinacji w zakresie. */
    public int rozmiar() {
        return rozmiar;
    }

    /** Zwraca pierwszą kartę kombinacji o podanym indeksie. */
    public int karta1(int i) {
        return karta1[i];
    }

    /** Zwraca drugą kartę kombinacji o podanym indeksie. */
    public int karta2(int i) {
        return karta2[i];
    }

    /** Zwraca wagę (prawdopodobieństwo względne) kombinacji. */
    public double waga(int i) {
        return waga[i];
    }

    /** Zwraca siłę kombinacji na stole (0–1). */
    public double sila(int i) {
        return sila[i];
    }

    /** Zwraca sumę wag wszystkich kombinacji. */
    public double sumaWag() {
        double suma = 0;
        for (int i = 0; i < rozmiar; i++) {
            suma += waga[i];
        }
        return suma;
    }

    /** Podzakres – kombinacje o sile co najmniej podanej (np. ręce sprawdzające raise). */
    public Zakres zMinimalnaSila(double minSila) {
        double[] w = new double[rozmiar];
        for (int i = 0; i < rozmiar; i++) {
            w[i] = sila[i] >= minSila ? waga[i] : 0;
        }
        return new Zakres(karta1, karta2, w, sila, rozmiar);
    }

    /** Ten sam zakres z równymi wagami (losowa ręka). */
    public Zakres jednolity() {
        double[] w = new double[rozmiar];
        for (int i = 0; i < rozmiar; i++) {
            w[i] = 1;
        }
        return new Zakres(karta1, karta2, w, sila, rozmiar);
    }

    /** Odsetek wagi zakresu (0..1), który ma siłę poniżej progu. */
    public double udzialPonizej(double minSila) {
        double suma = 0;
        double ponizej = 0;
        for (int i = 0; i < rozmiar; i++) {
            suma += waga[i];
            if (sila[i] < minSila) {
                ponizej += waga[i];
            }
        }
        return suma <= 0 ? 0 : ponizej / suma;
    }

    /**
     * Próg siły, powyżej którego leży podany odsetek wagi zakresu – np. 0.7
     * oznacza najsilniejsze 70% rąk, którymi przeciwnik broni się przed przebiciem.
     */
    public double silaDlaNajlepszych(double udzial) {
        Integer[] idx = new Integer[rozmiar];
        for (int i = 0; i < rozmiar; i++) {
            idx[i] = Integer.valueOf(i);
        }
        java.util.Arrays.sort(idx, new java.util.Comparator<Integer>() {
            public int compare(Integer a, Integer b) {
                double sa = sila[a.intValue()];
                double sb = sila[b.intValue()];
                return sa > sb ? -1 : (sa < sb ? 1 : 0);
            }
        });
        double suma = sumaWag();
        double acc = 0;
        for (int k = 0; k < rozmiar; k++) {
            int i = idx[k].intValue();
            acc += waga[i];
            if (acc >= udzial * suma) {
                return sila[i];
            }
        }
        return 0;
    }

    /** Losuje indeks kombinacji proporcjonalnie do wag; zwraca -1 gdy zakres pusty. */
    public int losuj(java.util.Random los, double suma) {
        double x = los.nextDouble() * suma;
        for (int i = 0; i < rozmiar; i++) {
            x -= waga[i];
            if (x <= 0 && waga[i] > 0) {
                return i;
            }
        }
        for (int i = rozmiar - 1; i >= 0; i--) {
            if (waga[i] > 0) {
                return i;
            }
        }
        return -1;
    }
}
