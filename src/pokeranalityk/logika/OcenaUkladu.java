package pokeranalityk.logika;

import pokeranalityk.model.Karta;

/**
 * Ocena siły układu z 5-7 kart. Wynik to liczba całkowita – większa oznacza
 * silniejszy układ. Bity 20-23 to kategoria układu, niższe bity to kickery.
 */
public final class OcenaUkladu {

    public static final int WYSOKA_KARTA = 0;
    public static final int PARA = 1;
    public static final int DWIE_PARY = 2;
    public static final int TROJKA = 3;
    public static final int STRIT = 4;
    public static final int KOLOR = 5;
    public static final int FULL = 6;
    public static final int KARETA = 7;
    public static final int POKER = 8;

    private static final String[] NAZWY_KATEGORII = {
        "Wysoka karta", "Para", "Dwie pary", "Trójka", "Strit",
        "Kolor", "Full", "Kareta", "Poker"
    };

    private OcenaUkladu() {
    }

    /**
     * Zwraca polską nazwę kategorii układu.
     * @param kategoria numer kategorii 0–8
     * @return nazwa, np. „Strit”
     */
    public static String nazwaKategorii(int kategoria) {
        return NAZWY_KATEGORII[kategoria];
    }

    /**
     * Wyciąga kategorię układu z wyniku oceny.
     * @param wynik wynik metody ocen
     * @return kategoria 0–8
     */
    public static int kategoria(int wynik) {
        return wynik >>> 20;
    }

    /** Ocena układu z kart podanych jako indeksy 0..51. */
    public static int ocen(int[] karty, int liczba) {
        int[] liczbaRang = new int[15];
        int[] liczbaKolorow = new int[4];
        int[] maskaKoloru = new int[4];
        int maskaRang = 0;
        for (int i = 0; i < liczba; i++) {
            int r = Karta.rangaZ(karty[i]);
            int s = Karta.kolorZ(karty[i]);
            liczbaRang[r]++;
            liczbaKolorow[s]++;
            maskaKoloru[s] |= 1 << r;
            maskaRang |= 1 << r;
        }

        // Kolor i poker
        for (int s = 0; s < 4; s++) {
            if (liczbaKolorow[s] >= 5) {
                int sfHigh = najwyzszaKartaStrita(maskaKoloru[s]);
                if (sfHigh > 0) {
                    return zloz(POKER, sfHigh, 0, 0, 0, 0);
                }
                int[] najwyzsze = najwyzszeRangi(maskaKoloru[s], 5);
                // kareta/full są silniejsze od koloru – sprawdzamy niżej
                int karetaLubFull = karetaLubFull(liczbaRang);
                if (karetaLubFull > 0) {
                    return karetaLubFull;
                }
                return zloz(KOLOR, najwyzsze[0], najwyzsze[1], najwyzsze[2], najwyzsze[3], najwyzsze[4]);
            }
        }

        int karetaFull = karetaLubFull(liczbaRang);
        if (karetaFull > 0) {
            return karetaFull;
        }

        int stHigh = najwyzszaKartaStrita(maskaRang);
        if (stHigh > 0) {
            return zloz(STRIT, stHigh, 0, 0, 0, 0);
        }

        int trojka = 0;
        int para1 = 0;
        int para2 = 0;
        for (int r = 14; r >= 2; r--) {
            if (liczbaRang[r] == 3 && trojka == 0) {
                trojka = r;
            } else if (liczbaRang[r] == 2) {
                if (para1 == 0) {
                    para1 = r;
                } else if (para2 == 0) {
                    para2 = r;
                }
            }
        }
        if (trojka > 0) {
            int[] k = kickery(liczbaRang, 2, trojka, 0, 0);
            return zloz(TROJKA, trojka, k[0], k[1], 0, 0);
        }
        if (para2 > 0) {
            int[] k = kickery(liczbaRang, 1, para1, para2, 0);
            return zloz(DWIE_PARY, para1, para2, k[0], 0, 0);
        }
        if (para1 > 0) {
            int[] k = kickery(liczbaRang, 3, para1, 0, 0);
            return zloz(PARA, para1, k[0], k[1], k[2], 0);
        }
        int[] najwyzsze = najwyzszeRangi(maskaRang, 5);
        return zloz(WYSOKA_KARTA, najwyzsze[0], najwyzsze[1], najwyzsze[2], najwyzsze[3], najwyzsze[4]);
    }

    private static int karetaLubFull(int[] liczbaRang) {
        int kareta = 0;
        int trojka = 0;
        int para = 0;
        for (int r = 14; r >= 2; r--) {
            if (liczbaRang[r] == 4 && kareta == 0) {
                kareta = r;
            } else if (liczbaRang[r] == 3) {
                if (trojka == 0) {
                    trojka = r;
                } else if (para == 0) {
                    para = r;
                }
            } else if (liczbaRang[r] == 2 && para == 0) {
                para = r;
            }
        }
        if (kareta > 0) {
            int kicker = 0;
            for (int r = 14; r >= 2; r--) {
                if (r != kareta && liczbaRang[r] > 0) {
                    kicker = r;
                    break;
                }
            }
            return zloz(KARETA, kareta, kicker, 0, 0, 0);
        }
        if (trojka > 0 && para > 0) {
            return zloz(FULL, trojka, para, 0, 0, 0);
        }
        return 0;
    }

    /** Najwyższa karta strita w masce rang lub 0. Obsługuje strit od asa (A-5). */
    public static int najwyzszaKartaStrita(int maska) {
        if ((maska & (1 << 14)) != 0) {
            maska |= 1 << 1;
        }
        for (int hi = 14; hi >= 5; hi--) {
            if (((maska >> (hi - 4)) & 0x1F) == 0x1F) {
                return hi;
            }
        }
        return 0;
    }

    private static int[] najwyzszeRangi(int maska, int n) {
        int[] out = new int[5];
        int i = 0;
        for (int r = 14; r >= 2 && i < n; r--) {
            if ((maska & (1 << r)) != 0) {
                out[i++] = r;
            }
        }
        return out;
    }

    private static int[] kickery(int[] liczbaRang, int n, int ex1, int ex2, int ex3) {
        int[] out = new int[3];
        int i = 0;
        for (int r = 14; r >= 2 && i < n; r--) {
            if (r != ex1 && r != ex2 && r != ex3 && liczbaRang[r] > 0) {
                out[i++] = r;
            }
        }
        return out;
    }

    private static int zloz(int kat, int a, int b, int c, int d, int e) {
        return (kat << 20) | (a << 16) | (b << 12) | (c << 8) | (d << 4) | e;
    }
}
