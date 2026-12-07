package pokeranalityk.logic;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import pokeranalityk.model.Action;
import pokeranalityk.model.Decision;
import pokeranalityk.model.Opponent;
import pokeranalityk.model.PlayerType;
import pokeranalityk.model.Street;

/** Buduje wskazówkę edukacyjną wyjaśniającą ocenę decyzji. */
public final class HintBuilder {

    private HintBuilder() {
    }

    public static List<String> build(Scenario sc, Decision d, Grade grade, RaiseOption chosenRaise,
                                     double evChosen) {
        Analysis a = sc.getAnalysis();
        Opponent v = sc.getVillain();
        List<String> out = new ArrayList<String>();
        int pot = sc.getPot();
        int bet = sc.getBet();
        double eq = a.getEquityVsRange();
        double req = a.getRequiredEquity();

        // 1. Pot odds
        out.add(String.format(Locale.US,
                "Pot odds: sprawdzasz %d, a wygrać możesz %d (pula %d + bet %d + Twój call %d). "
                + "Wymagane equity = %d / %d = %s.",
                bet, pot + 2 * bet, pot, bet, bet, bet, pot + 2 * bet, pct(req)));

        // 2. Equity vs zakres i wpływ statystyk
        double diff = a.getEquityVsRandom() - eq;
        StringBuilder eqText = new StringBuilder();
        eqText.append("Twoja ręka: ").append(a.getHeroHandName()).append(". Equity vs zakres przeciwnika: ")
                .append(pct(eq)).append(" (vs losowa ręka: ").append(pct(a.getEquityVsRandom())).append(").");
        if (diff > 0.08) {
            eqText.append(" Statystyki przeciwnika obniżają Twoje equity o ")
                    .append(Math.round(diff * 100)).append(" pp – jego zakres jest silniejszy od przeciętnego.");
        } else if (diff < -0.05) {
            eqText.append(" Przeciwnik betuje szeroko, więc Twoja ręka jest względem jego zakresu mocniejsza niż wygląda.");
        }
        out.add(eqText.toString());

        out.add(statsRemark(v, sc.getStreet()));

        // 3. Outy
        if (a.getHeroOuts() > 0) {
            int outs = a.getHeroOuts();
            if (sc.getStreet() == Street.FLOP) {
                out.add("Masz około " + outs + " outów do koloru/strita. Reguła 2 i 4: ≈ " + (outs * 2)
                        + "% na jednej karcie, ≈ " + Math.min(outs * 4, 100) + "% do rivera (gdy jesteś all-in).");
            } else {
                out.add("Masz około " + outs + " outów do koloru/strita. Reguła 2: ≈ " + (outs * 2)
                        + "% szans na trafienie na riverze.");
            }
        }

        // 4. Ocena konkretnej decyzji
        out.add(decisionRemark(sc, d, grade, chosenRaise, evChosen, eq, req));
        return out;
    }

    /** Jedno krótkie zdanie „dlaczego” – widoczne od razu po decyzji. */
    public static String buildShort(Scenario sc, Decision d, Grade grade, RaiseOption raise, double evChosen) {
        Analysis a = sc.getAnalysis();
        String eq = pct0(a.getEquityVsRange());
        String req = pct0(a.getRequiredEquity());
        String best = a.getBestActionLabel();
        double evCall = a.getEvCall();
        RaiseOption bestRaise = a.getBestRaise();
        if (d.isTimedOut()) {
            return "Czas minął – ręka spasowana. Najlepiej było: " + best + ".";
        }
        if (d.getAction() == Action.FOLD) {
            if (grade == Grade.OPTIMAL && evCall >= 0) {
                return "Pas jest OK – żadna opcja nic tu nie zarabiała.";
            }
            if (grade == Grade.OPTIMAL) {
                return "Dobry pas – miałeś " + eq + " equity, a potrzeba było " + req + ".";
            }
            if (evCall > 0 && (bestRaise == null || evCall >= bestRaise.getEv())) {
                return "Za szybki pas – miałeś " + eq + " equity, a wystarczyło " + req + ". Trzeba było sprawdzić.";
            }
            return "Przeciwnik pasuje tu w " + pct0(bestRaise.getFoldProbability())
                    + " przypadków – przebicie " + bestRaise.getLabel() + " zarabiało.";
        }
        if (d.getAction() == Action.CALL) {
            if (grade == Grade.OPTIMAL && evCall >= 0) {
                return "Dobre sprawdzenie – miałeś " + eq + " equity, a wystarczyło " + req + ".";
            }
            if (grade == Grade.OPTIMAL) {
                return "Na granicy – " + eq + " equity przy potrzebnych " + req + ". Pas byłby minimalnie lepszy.";
            }
            if (evCall < 0) {
                return "Za mało equity – miałeś " + eq + ", a potrzeba " + req + ". Lepiej: " + best + ".";
            }
            return "Sprawdzenie jest na plus, ale " + best + " zarabia więcej.";
        }
        if (grade == Grade.OPTIMAL) {
            return "Świetnie – przeciwnik pasuje w " + pct0(raise.getFoldProbability())
                    + ", a gdy sprawdzi, nadal masz " + pct0(raise.getEquityWhenCalled()) + " equity.";
        }
        if (evChosen < 0) {
            return "To przebicie traci – przeciwnik pasuje tylko w " + pct0(raise.getFoldProbability())
                    + ". Lepiej: " + best + ".";
        }
        return "Przebicie jest na plus, ale " + best + " daje więcej.";
    }

    static String pct0(double v) {
        return Math.round(v * 100) + "%";
    }

    private static String decisionRemark(Scenario sc, Decision d, Grade grade, RaiseOption raise,
                                         double evChosen, double eq, double req) {
        Analysis a = sc.getAnalysis();
        String best = a.getBestActionLabel();
        double evCall = a.getEvCall();
        if (d.isTimedOut()) {
            return "Nie zdążyłeś – po upływie czasu ręka jest pasowana. Najlepsza decyzja: " + best
                    + " (EV " + ev(a.getBestEv()) + "). Ćwicz szybkie liczenie: bet / (pula + 2 × bet).";
        }
        if (d.getAction() == Action.FOLD) {
            if (grade == Grade.OPTIMAL && evCall >= 0) {
                return "Pas jest tu akceptowalny: wszystkie opcje mają EV bliskie zera (call "
                        + ev(evCall) + "), więc nie ryzykujesz żetonów bez wyraźnej przewagi.";
            }
            if (grade == Grade.OPTIMAL) {
                return "Pas był słuszny: equity " + pct(eq) + " < wymagane " + pct(req)
                        + ", a przebicie nie ma wystarczającego fold equity. Sprawdzenie traciłoby średnio "
                        + num(-evCall) + " żetonów.";
            }
            if (evCall > 0 && (a.getBestRaise() == null || evCall >= a.getBestRaise().getEv())) {
                return "Pas był błędem: equity " + pct(eq) + " > wymagane " + pct(req)
                        + ". Sprawdzenie zarabia średnio " + num(evCall) + " żetonów na rozdanie.";
            }
            RaiseOption r = a.getBestRaise();
            return "Pas był błędem: przebicie " + r.getLabel() + " (do " + r.getRaiseTo() + ") zarabia średnio "
                    + num(r.getEv()) + " żetonów – przeciwnik spasuje w " + pct(r.getFoldProbability())
                    + " przypadków.";
        }
        if (d.getAction() == Action.CALL) {
            if (evCall < 0 && grade == Grade.OPTIMAL) {
                return "Decyzja graniczna: EV sprawdzenia jest bliskie zera (" + ev(evCall) + "), bo equity "
                        + pct(eq) + " jest prawie równe wymaganemu " + pct(req) + ". Pas byłby minimalnie lepszy.";
            }
            if (evCall < 0) {
                return "Sprawdzenie traci średnio " + num(-evCall) + " żetonów: equity " + pct(eq)
                        + " jest niższe niż wymagane " + pct(req) + ". Najlepiej: " + best + ".";
            }
            if (grade == Grade.OPTIMAL) {
                return "Dobre sprawdzenie: equity " + pct(eq) + " ≥ wymagane " + pct(req) + ", EV = "
                        + pct(eq) + " × " + (sc.getPot() + 2 * sc.getBet()) + " − " + sc.getBet() + " = "
                        + ev(evCall) + ".";
            }
            return "Sprawdzenie jest na plusie (EV " + ev(evCall) + "), ale " + best + " daje więcej (EV "
                    + ev(a.getBestEv()) + ").";
        }
        // RAISE
        StringBuilder sb = new StringBuilder();
        sb.append("Przebicie do ").append(raise.getRaiseTo()).append(": przeciwnik pasuje w ")
                .append(pct(raise.getFoldProbability())).append(", a gdy sprawdzi, masz ")
                .append(pct(raise.getEquityWhenCalled())).append(" equity. EV = ").append(ev(evChosen)).append(".");
        if (grade == Grade.OPTIMAL) {
            sb.append(" To najlepsza opcja.");
        } else if (evChosen < 0) {
            sb.append(" To przebicie traci żetony. Najlepiej: ").append(best).append(" (EV ")
                    .append(ev(a.getBestEv())).append(").");
        } else {
            sb.append(" Lepiej: ").append(best).append(" (EV ").append(ev(a.getBestEv())).append(").");
        }
        if (sc.getVillain().getType() == PlayerType.STATION && raise.getFoldProbability() < 0.3) {
            sb.append(" Calling station rzadko pasuje – blefowanie go jest nieopłacalne, przebijaj dla wartości.");
        }
        return sb.toString();
    }

    private static String statsRemark(Opponent v, Street street) {
        StringBuilder sb = new StringBuilder();
        sb.append(v.getName()).append(" – ").append(v.getType().getLabel()).append(" (VPIP ")
                .append(v.getVpip()).append(" / PFR ").append(v.getPfr()).append(", AF ")
                .append(String.format(Locale.US, "%.1f", v.getAf())).append("). ");
        if (street == Street.PREFLOP) {
            sb.append("PFR ").append(v.getPfr()).append("% oznacza, że podbija ok. ").append(v.getPfr())
                    .append("% najlepszych rąk – to jego zakres.");
        } else if (v.getAf() < 1.5) {
            sb.append("Niska agresja (AF < 1.5): gdy taki gracz betuje, zwykle ma rękę. Blefów jest mało.");
        } else if (v.getAf() > 3.5) {
            sb.append("Wysoka agresja (AF > 3.5): w jego betach jest dużo blefów i drawów – można sprawdzać szerzej.");
        } else {
            sb.append(v.getType().getDescription());
        }
        return sb.toString();
    }

    static String pct(double v) {
        return String.format(Locale.US, "%.1f%%", v * 100);
    }

    static String num(double v) {
        return String.format(Locale.US, "%.1f", v);
    }

    static String ev(double v) {
        return String.format(Locale.US, "%+.1f", v);
    }
}
