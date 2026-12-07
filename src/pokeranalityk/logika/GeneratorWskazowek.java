package pokeranalityk.logika;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import pokeranalityk.model.Akcja;
import pokeranalityk.model.Decyzja;
import pokeranalityk.model.Przeciwnik;
import pokeranalityk.model.TypGracza;
import pokeranalityk.model.Ulica;

/** Buduje wskazówkę edukacyjną wyjaśniającą ocenę decyzji. */
public final class GeneratorWskazowek {

    private GeneratorWskazowek() {
    }

    /**
     * Buduje pełne wyjaśnienie oceny: pot odds, equity, opis przeciwnika, outy i komentarz do decyzji.
     * @param sc scenariusz
     * @param d decyzja gracza
     * @param ocena ocena decyzji
     * @param wybranePrzebicie analiza przebicia gracza lub null
     * @param evWybrane EV decyzji gracza
     * @return lista akapitów wskazówki
     */
    public static List<String> zbuduj(Scenariusz sc, Decyzja d, Ocena ocena, WariantPrzebicia wybranePrzebicie,
                                     double evWybrane) {
        Analiza a = sc.getAnaliza();
        Przeciwnik v = sc.getPrzeciwnik();
        List<String> out = new ArrayList<String>();
        int pula = sc.getPula();
        int zaklad = sc.getZaklad();
        double eq = a.getEquityVsZakres();
        double potrz = a.getPotrzebneEquity();

        // 1. Pot odds
        out.add(String.format(Locale.US,
                "Pot odds: sprawdzasz %d, a wygrać możesz %d (pula %d + bet %d + Twój call %d). "
                + "Wymagane equity = %d / %d = %s.",
                zaklad, pula + 2 * zaklad, pula, zaklad, zaklad, zaklad, pula + 2 * zaklad, proc(potrz)));

        // 2. Equity vs zakres i wpływ statystyk
        double roznica = a.getEquityVsLosowa() - eq;
        StringBuilder tekstEq = new StringBuilder();
        tekstEq.append("Twoja ręka: ").append(a.getNazwaRekiGracza()).append(". Equity vs zakres przeciwnika: ")
                .append(proc(eq)).append(" (vs losowa ręka: ").append(proc(a.getEquityVsLosowa())).append(").");
        if (roznica > 0.08) {
            tekstEq.append(" Statystyki przeciwnika obniżają Twoje equity o ")
                    .append(Math.round(roznica * 100)).append(" pp – jego zakres jest silniejszy od przeciętnego.");
        } else if (roznica < -0.05) {
            tekstEq.append(" Przeciwnik betuje szeroko, więc Twoja ręka jest względem jego zakresu mocniejsza niż wygląda.");
        }
        out.add(tekstEq.toString());

        out.add(uwagaOStatystykach(v, sc.getUlica()));

        // 3. Outy
        if (a.getOutyGracza() > 0) {
            int outy = a.getOutyGracza();
            if (sc.getUlica() == Ulica.FLOP) {
                out.add("Masz około " + outy + " outów do koloru/strita. Reguła 2 i 4: ≈ " + (outy * 2)
                        + "% na jednej karcie, ≈ " + Math.min(outy * 4, 100) + "% do rivera (gdy jesteś all-in).");
            } else {
                out.add("Masz około " + outy + " outów do koloru/strita. Reguła 2: ≈ " + (outy * 2)
                        + "% szans na trafienie na riverze.");
            }
        }

        // 4. Ocena konkretnej decyzji
        out.add(uwagaDoDecyzji(sc, d, ocena, wybranePrzebicie, evWybrane, eq, potrz));
        return out;
    }

    /** Jedno krótkie zdanie „dlaczego” – widoczne od razu po decyzji. */
    public static String zbudujKrotko(Scenariusz sc, Decyzja d, Ocena ocena, WariantPrzebicia przebicie, double evWybrane) {
        Analiza a = sc.getAnaliza();
        String eq = proc0(a.getEquityVsZakres());
        String potrz = proc0(a.getPotrzebneEquity());
        String najlepsze = a.getNajlepszaAkcja();
        double evCall = a.getEvCall();
        WariantPrzebicia najlepszePrzebicie = a.getNajlepszePrzebicie();
        if (d.czyKoniecCzasu()) {
            return "Czas minął – ręka spasowana. Najlepiej było: " + najlepsze + ".";
        }
        if (d.getAkcja() == Akcja.FOLD) {
            if (ocena == Ocena.OPTYMALNA && evCall >= 0) {
                return "Pas jest OK – żadna opcja nic tu nie zarabiała.";
            }
            if (ocena == Ocena.OPTYMALNA) {
                return "Dobry pas – miałeś " + eq + " equity, a potrzeba było " + potrz + ".";
            }
            if (evCall > 0 && (najlepszePrzebicie == null || evCall >= najlepszePrzebicie.getEv())) {
                return "Za szybki pas – miałeś " + eq + " equity, a wystarczyło " + potrz + ". Trzeba było sprawdzić.";
            }
            return "Przeciwnik pasuje tu w " + proc0(najlepszePrzebicie.getSzansaFolda())
                    + " przypadków – przebicie " + najlepszePrzebicie.getEtykieta() + " zarabiało.";
        }
        if (d.getAkcja() == Akcja.CALL) {
            if (ocena == Ocena.OPTYMALNA && evCall >= 0) {
                return "Dobre sprawdzenie – miałeś " + eq + " equity, a wystarczyło " + potrz + ".";
            }
            if (ocena == Ocena.OPTYMALNA) {
                return "Na granicy – " + eq + " equity przy potrzebnych " + potrz + ". Pas byłby minimalnie lepszy.";
            }
            if (evCall < 0) {
                return "Za mało equity – miałeś " + eq + ", a potrzeba " + potrz + ". Lepiej: " + najlepsze + ".";
            }
            return "Sprawdzenie jest na plus, ale " + najlepsze + " zarabia więcej.";
        }
        if (ocena == Ocena.OPTYMALNA) {
            return "Świetnie – przeciwnik pasuje w " + proc0(przebicie.getSzansaFolda())
                    + ", a gdy sprawdzi, nadal masz " + proc0(przebicie.getEquityPoSprawdzeniu()) + " equity.";
        }
        if (evWybrane < 0) {
            return "To przebicie traci – przeciwnik pasuje tylko w " + proc0(przebicie.getSzansaFolda())
                    + ". Lepiej: " + najlepsze + ".";
        }
        return "Przebicie jest na plus, ale " + najlepsze + " daje więcej.";
    }

    /** Formatuje ułamek jako procent bez miejsc po przecinku (0.253 → „25%”). */
    static String proc0(double v) {
        return Math.round(v * 100) + "%";
    }

    private static String uwagaDoDecyzji(Scenariusz sc, Decyzja d, Ocena ocena, WariantPrzebicia przebicie,
                                         double evWybrane, double eq, double potrz) {
        Analiza a = sc.getAnaliza();
        String najlepsze = a.getNajlepszaAkcja();
        double evCall = a.getEvCall();
        if (d.czyKoniecCzasu()) {
            return "Nie zdążyłeś – po upływie czasu ręka jest pasowana. Najlepsza decyzja: " + najlepsze
                    + " (EV " + ev(a.getNajlepszeEv()) + "). Ćwicz szybkie liczenie: bet / (pula + 2 × bet).";
        }
        if (d.getAkcja() == Akcja.FOLD) {
            if (ocena == Ocena.OPTYMALNA && evCall >= 0) {
                return "Pas jest tu akceptowalny: wszystkie opcje mają EV bliskie zera (call "
                        + ev(evCall) + "), więc nie ryzykujesz żetonów bez wyraźnej przewagi.";
            }
            if (ocena == Ocena.OPTYMALNA) {
                return "Pas był słuszny: equity " + proc(eq) + " < wymagane " + proc(potrz)
                        + ", a przebicie nie ma wystarczającego fold equity. Sprawdzenie traciłoby średnio "
                        + licz(-evCall) + " żetonów.";
            }
            if (evCall > 0 && (a.getNajlepszePrzebicie() == null || evCall >= a.getNajlepszePrzebicie().getEv())) {
                return "Pas był błędem: equity " + proc(eq) + " > wymagane " + proc(potrz)
                        + ". Sprawdzenie zarabia średnio " + licz(evCall) + " żetonów na rozdanie.";
            }
            WariantPrzebicia r = a.getNajlepszePrzebicie();
            return "Pas był błędem: przebicie " + r.getEtykieta() + " (do " + r.getPrzebicieDo() + ") zarabia średnio "
                    + licz(r.getEv()) + " żetonów – przeciwnik spasuje w " + proc(r.getSzansaFolda())
                    + " przypadków.";
        }
        if (d.getAkcja() == Akcja.CALL) {
            if (evCall < 0 && ocena == Ocena.OPTYMALNA) {
                return "Decyzja graniczna: EV sprawdzenia jest bliskie zera (" + ev(evCall) + "), bo equity "
                        + proc(eq) + " jest prawie równe wymaganemu " + proc(potrz) + ". Pas byłby minimalnie lepszy.";
            }
            if (evCall < 0) {
                return "Sprawdzenie traci średnio " + licz(-evCall) + " żetonów: equity " + proc(eq)
                        + " jest niższe niż wymagane " + proc(potrz) + ". Najlepiej: " + najlepsze + ".";
            }
            if (ocena == Ocena.OPTYMALNA) {
                return "Dobre sprawdzenie: equity " + proc(eq) + " ≥ wymagane " + proc(potrz) + ", EV = "
                        + proc(eq) + " × " + (sc.getPula() + 2 * sc.getZaklad()) + " − " + sc.getZaklad() + " = "
                        + ev(evCall) + ".";
            }
            return "Sprawdzenie jest na plusie (EV " + ev(evCall) + "), ale " + najlepsze + " daje więcej (EV "
                    + ev(a.getNajlepszeEv()) + ").";
        }
        // RAISE
        StringBuilder sb = new StringBuilder();
        sb.append("Przebicie do ").append(przebicie.getPrzebicieDo()).append(": przeciwnik pasuje w ")
                .append(proc(przebicie.getSzansaFolda())).append(", a gdy sprawdzi, masz ")
                .append(proc(przebicie.getEquityPoSprawdzeniu())).append(" equity. EV = ").append(ev(evWybrane)).append(".");
        if (ocena == Ocena.OPTYMALNA) {
            sb.append(" To najlepsza opcja.");
        } else if (evWybrane < 0) {
            sb.append(" To przebicie traci żetony. Najlepiej: ").append(najlepsze).append(" (EV ")
                    .append(ev(a.getNajlepszeEv())).append(").");
        } else {
            sb.append(" Lepiej: ").append(najlepsze).append(" (EV ").append(ev(a.getNajlepszeEv())).append(").");
        }
        if (sc.getPrzeciwnik().getTyp() == TypGracza.STATION && przebicie.getSzansaFolda() < 0.3) {
            sb.append(" Calling station rzadko pasuje – blefowanie go jest nieopłacalne, przebijaj dla wartości.");
        }
        return sb.toString();
    }

    private static String uwagaOStatystykach(Przeciwnik v, Ulica ulica) {
        StringBuilder sb = new StringBuilder();
        sb.append(v.getNazwa()).append(" – ").append(v.getTyp().getEtykieta()).append(" (VPIP ")
                .append(v.getVpip()).append(" / PFR ").append(v.getPfr()).append(", AF ")
                .append(String.format(Locale.US, "%.1f", v.getAf())).append("). ");
        if (ulica == Ulica.PREFLOP) {
            sb.append("PFR ").append(v.getPfr()).append("% oznacza, że podbija ok. ").append(v.getPfr())
                    .append("% najlepszych rąk – to jego zakres.");
        } else if (v.getAf() < 1.5) {
            sb.append("Niska agresja (AF < 1.5): gdy taki gracz betuje, zwykle ma rękę. Blefów jest mało.");
        } else if (v.getAf() > 3.5) {
            sb.append("Wysoka agresja (AF > 3.5): w jego betach jest dużo blefów i drawów – można sprawdzać szerzej.");
        } else {
            sb.append(v.getTyp().getOpis());
        }
        return sb.toString();
    }

    /** Formatuje ułamek jako procent z jednym miejscem po przecinku (0.253 → „25.3%”). */
    static String proc(double v) {
        return String.format(Locale.US, "%.1f%%", v * 100);
    }

    /** Formatuje liczbę z jednym miejscem po przecinku. */
    static String licz(double v) {
        return String.format(Locale.US, "%.1f", v);
    }

    /** Formatuje EV ze znakiem (+12.5 / -3.0). */
    static String ev(double v) {
        return String.format(Locale.US, "%+.1f", v);
    }
}
