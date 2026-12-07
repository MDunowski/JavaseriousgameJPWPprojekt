package pokeranalityk.gui;

import java.awt.Component;
import java.util.Locale;

import pokeranalityk.zapis.ZapisPostepow;
import pokeranalityk.logika.Ocena;
import pokeranalityk.logika.StatystykiSesji;
import pokeranalityk.model.PoziomTrudnosci;

/** Teksty pomocy, podsumowania sesji i postępów. */
public final class TekstyPomocy {

    private TekstyPomocy() {
    }

    /**
     * Pokazuje okno z instrukcją „Jak grać?”.
     * @param rodzic komponent, nad którym pojawi się okno
     */
    public static void pokazInstrukcje(Component rodzic) {
        OknoInformacji.pokaz(rodzic, "Jak grać?", htmlInstrukcji(), new String[] {"Rozumiem"}, 600, 600);
    }

    /**
     * Zwraca treść instrukcji w HTML.
     * @return HTML instrukcji
     */
    static String htmlInstrukcji() {
        return "<h2 style='color:#F0C450'>Jak grać?</h2>"
                + "<p>Przeciwnik stawia zakład. Masz chwilę, żeby wybrać <b>CALL</b>, <b>FOLD</b> albo "
                + "<b>RAISE</b>. Gra powie Ci, czy to była dobra decyzja i dlaczego.</p>"
                + "<h3 style='color:#F0C450'>Najważniejsza zasada</h3>"
                + "<p><b>CALL opłaca się, gdy Twoje equity &gt; potrzebne equity.</b></p>"
                + "<ul><li><b>Equity</b> – jak często Twoja ręka wygra z rękami przeciwnika.</li>"
                + "<li><b>Potrzebne equity</b> (pot odds) = do sprawdzenia / (pula + do sprawdzenia).<br>"
                + "Przykład: pula 150, sprawdzasz 50 → 50 / 200 = <b>25%</b>.</li></ul>"
                + "<h3 style='color:#F0C450'>Patrz na przeciwnika</h3>"
                + "<ul><li><b>VPIP</b> – jak często gra rękę. Niski = gra tylko mocne karty.</li>"
                + "<li><b>PFR</b> – jak często podbija przed flopem.</li>"
                + "<li><b>AF</b> – agresja. Niski AF: gdy betuje, ma rękę. Wysoki AF: często blefuje.</li></ul>"
                + "<p>Najedź myszką na panel przeciwnika, żeby zobaczyć podpowiedź.</p>"
                + "<h3 style='color:#F0C450'>RAISE</h3>"
                + "<p>Przebicie zarabia, gdy przeciwnik często pasuje albo gdy masz bardzo mocną rękę. "
                + "Na calling station nie blefuj – on prawie nigdy nie pasuje.</p>"
                + "<h3 style='color:#F0C450'>Punkty</h3>"
                + "<p>Najlepsza decyzja: 100 pkt + premia za szybkość. Dobra, ale nie najlepsza: 40 pkt. "
                + "Wyższy poziom = mniej podpowiedzi, mniej czasu i więcej punktów.</p>"
                + "<p style='color:#969CA8'>Gra liczy EV tylko bieżącej decyzji (bez dalszych zakładów). "
                + "Oceniamy decyzję, a nie to, czy akurat wygrałbyś rozdanie.</p>";
    }

    /**
     * Zwraca podsumowanie zakończonej sesji w HTML.
     * @param s statystyki sesji
     * @param d poziom trudności
     * @param p zapisane postępy
     * @return HTML podsumowania
     */
    static String htmlPodsumowania(StatystykiSesji s, PoziomTrudnosci d, ZapisPostepow p) {
        StringBuilder sb = new StringBuilder();
        sb.append("<h2 style='color:#F0C450'>Podsumowanie sesji</h2>");
        sb.append("<p>Poziom: <b>").append(d.getEtykieta()).append("</b></p>");
        sb.append("<table cellpadding='3'>");
        wiersz(sb, "Rozdania", String.valueOf(s.getRozdania()));
        wiersz(sb, "Wynik", "<b style='color:#F0C450'>" + s.getWynik() + " pkt</b>");
        wiersz(sb, "Decyzje optymalne", "<span style='color:#46C86E'>" + s.liczba(Ocena.OPTYMALNA) + "</span> ("
                + String.format(Locale.US, "%.0f%%", s.getSkutecznosc() * 100) + ")");
        wiersz(sb, "Dopuszczalne", "<span style='color:#F0BE3C'>" + s.liczba(Ocena.DOPUSZCZALNA) + "</span>");
        wiersz(sb, "Błędy", "<span style='color:#EB4646'>" + s.liczba(Ocena.BLAD) + "</span>");
        wiersz(sb, "Przekroczenia czasu", String.valueOf(s.liczba(Ocena.KONIEC_CZASU)));
        wiersz(sb, "Najlepsza seria", String.valueOf(s.getNajlepszaSeria()));
        wiersz(sb, "Utracone EV", String.format(Locale.US, "%.1f żetonów", s.getStraconeEv()));
        double srednia = s.getSredniCzasPoprawnych();
        wiersz(sb, "Średni czas poprawnej decyzji", srednia > 0 ? String.format(Locale.US, "%.1f s", srednia) : "–");
        sb.append("</table>");

        sb.append("<h3 style='color:#F0C450'>Postęp</h3><p>");
        double[] trend = s.getTrendCzasu();
        if (trend[0] > 0 && trend[1] > 0) {
            boolean lepiej = trend[1] < trend[0];
            sb.append(String.format(Locale.US, "Tempo poprawnych decyzji w sesji: %.1f s → %.1f s ", trend[0], trend[1]));
            sb.append(lepiej ? "<b style='color:#46C86E'>(szybciej – postęp!)</b>" : "<b>(bez poprawy)</b>");
            sb.append("<br>");
        }
        double poprzedni = p.getSredniCzasPoprzedniejSesji();
        double ostatni = p.getSredniCzasOstatniejSesji();
        if (poprzedni > 0 && ostatni > 0) {
            sb.append(String.format(Locale.US, "Względem poprzedniej sesji: %.1f s → %.1f s ", poprzedni, ostatni));
            sb.append(ostatni < poprzedni ? "<b style='color:#46C86E'>(poprawa)</b>" : "<b>(wolniej)</b>");
            sb.append("<br>");
        }
        sb.append("Łącznie rozegrano ").append(p.getRozdania()).append(" rozdań w ").append(p.getSesje())
                .append(" sesjach. Najlepsza sesja: ").append(p.getNajlepszyWynik()).append(" pkt.</p>");
        sb.append("<p style='color:#969CA8'>Postępy są zapisywane w pliku: ")
                .append(p.getPlik().getAbsolutePath()).append("</p>");
        return sb.toString();
    }

    /**
     * Zwraca zestawienie wszystkich zapisanych postępów w HTML.
     * @param p zapisane postępy
     * @return HTML postępów
     */
    static String htmlPostepow(ZapisPostepow p) {
        StringBuilder sb = new StringBuilder();
        sb.append("<h2 style='color:#F0C450'>Twoje postępy</h2>");
        if (p.getRozdania() == 0) {
            sb.append("<p>Nie rozegrałeś jeszcze żadnego rozdania. Rozpocznij trening!</p>");
            return sb.toString();
        }
        sb.append("<table cellpadding='3'>");
        wiersz(sb, "Sesje", String.valueOf(p.getSesje()));
        wiersz(sb, "Rozdania", String.valueOf(p.getRozdania()));
        wiersz(sb, "Decyzje optymalne", p.getOptymalne() + String.format(Locale.US, " (%.0f%%)",
                100.0 * p.getOptymalne() / p.getRozdania()));
        wiersz(sb, "Dopuszczalne", String.valueOf(p.getDopuszczalne()));
        wiersz(sb, "Błędy", String.valueOf(p.getBledy()));
        wiersz(sb, "Przekroczenia czasu", String.valueOf(p.getPrzekroczenia()));
        wiersz(sb, "Punkty łącznie", String.valueOf(p.getPunktyLacznie()));
        wiersz(sb, "Najlepsza sesja", p.getNajlepszyWynik() + " pkt");
        wiersz(sb, "Utracone EV łącznie", String.format(Locale.US, "%.1f żetonów", p.getStraconeEv()));
        double srednia = p.getSredniCzasPoprawnych();
        wiersz(sb, "Średni czas poprawnej decyzji", srednia > 0 ? String.format(Locale.US, "%.1f s", srednia) : "–");
        sb.append("</table>");
        sb.append("<p style='color:#969CA8'>Plik: ").append(p.getPlik().getAbsolutePath()).append("</p>");
        return sb.toString();
    }

    private static void wiersz(StringBuilder sb, String etykieta, String wartosc) {
        sb.append("<tr><td style='color:#969CA8'>").append(etykieta).append(":</td><td>").append(wartosc)
                .append("</td></tr>");
    }
}
