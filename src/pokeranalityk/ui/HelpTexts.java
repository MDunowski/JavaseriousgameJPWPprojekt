package pokeranalityk.ui;

import java.awt.Component;
import java.util.Locale;

import pokeranalityk.io.ProgressStore;
import pokeranalityk.logic.Grade;
import pokeranalityk.logic.SessionStats;
import pokeranalityk.model.Difficulty;

/** Teksty pomocy, podsumowania sesji i postępów. */
public final class HelpTexts {

    private HelpTexts() {
    }

    public static void showHowToPlay(Component parent) {
        InfoDialog.show(parent, "Jak grać?", howToPlayHtml(), new String[] {"Rozumiem"}, 600, 600);
    }

    static String howToPlayHtml() {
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

    static String summaryHtml(SessionStats s, Difficulty d, ProgressStore p) {
        StringBuilder sb = new StringBuilder();
        sb.append("<h2 style='color:#F0C450'>Podsumowanie sesji</h2>");
        sb.append("<p>Poziom: <b>").append(d.getLabel()).append("</b></p>");
        sb.append("<table cellpadding='3'>");
        row(sb, "Rozdania", String.valueOf(s.getHands()));
        row(sb, "Wynik", "<b style='color:#F0C450'>" + s.getScore() + " pkt</b>");
        row(sb, "Decyzje optymalne", "<span style='color:#46C86E'>" + s.count(Grade.OPTIMAL) + "</span> ("
                + String.format(Locale.US, "%.0f%%", s.getAccuracy() * 100) + ")");
        row(sb, "Dopuszczalne", "<span style='color:#F0BE3C'>" + s.count(Grade.ACCEPTABLE) + "</span>");
        row(sb, "Błędy", "<span style='color:#EB4646'>" + s.count(Grade.MISTAKE) + "</span>");
        row(sb, "Przekroczenia czasu", String.valueOf(s.count(Grade.TIMEOUT)));
        row(sb, "Najlepsza seria", String.valueOf(s.getBestStreak()));
        row(sb, "Utracone EV", String.format(Locale.US, "%.1f żetonów", s.getEvLost()));
        double avg = s.getAvgCorrectTime();
        row(sb, "Średni czas poprawnej decyzji", avg > 0 ? String.format(Locale.US, "%.1f s", avg) : "–");
        sb.append("</table>");

        sb.append("<h3 style='color:#F0C450'>Postęp</h3><p>");
        double[] trend = s.getCorrectTimeTrend();
        if (trend[0] > 0 && trend[1] > 0) {
            boolean better = trend[1] < trend[0];
            sb.append(String.format(Locale.US, "Tempo poprawnych decyzji w sesji: %.1f s → %.1f s ", trend[0], trend[1]));
            sb.append(better ? "<b style='color:#46C86E'>(szybciej – postęp!)</b>" : "<b>(bez poprawy)</b>");
            sb.append("<br>");
        }
        double prev = p.getPreviousSessionAvgTime();
        double last = p.getLastSessionAvgTime();
        if (prev > 0 && last > 0) {
            sb.append(String.format(Locale.US, "Względem poprzedniej sesji: %.1f s → %.1f s ", prev, last));
            sb.append(last < prev ? "<b style='color:#46C86E'>(poprawa)</b>" : "<b>(wolniej)</b>");
            sb.append("<br>");
        }
        sb.append("Łącznie rozegrano ").append(p.getHands()).append(" rozdań w ").append(p.getSessions())
                .append(" sesjach. Najlepsza sesja: ").append(p.getBestScore()).append(" pkt.</p>");
        sb.append("<p style='color:#969CA8'>Postępy są zapisywane w pliku: ")
                .append(p.getFile().getAbsolutePath()).append("</p>");
        return sb.toString();
    }

    static String progressHtml(ProgressStore p) {
        StringBuilder sb = new StringBuilder();
        sb.append("<h2 style='color:#F0C450'>Twoje postępy</h2>");
        if (p.getHands() == 0) {
            sb.append("<p>Nie rozegrałeś jeszcze żadnego rozdania. Rozpocznij trening!</p>");
            return sb.toString();
        }
        sb.append("<table cellpadding='3'>");
        row(sb, "Sesje", String.valueOf(p.getSessions()));
        row(sb, "Rozdania", String.valueOf(p.getHands()));
        row(sb, "Decyzje optymalne", p.getOptimal() + String.format(Locale.US, " (%.0f%%)",
                100.0 * p.getOptimal() / p.getHands()));
        row(sb, "Dopuszczalne", String.valueOf(p.getAcceptable()));
        row(sb, "Błędy", String.valueOf(p.getMistakes()));
        row(sb, "Przekroczenia czasu", String.valueOf(p.getTimeouts()));
        row(sb, "Punkty łącznie", String.valueOf(p.getTotalScore()));
        row(sb, "Najlepsza sesja", p.getBestScore() + " pkt");
        row(sb, "Utracone EV łącznie", String.format(Locale.US, "%.1f żetonów", p.getEvLost()));
        double avg = p.getAvgCorrectTime();
        row(sb, "Średni czas poprawnej decyzji", avg > 0 ? String.format(Locale.US, "%.1f s", avg) : "–");
        sb.append("</table>");
        sb.append("<p style='color:#969CA8'>Plik: ").append(p.getFile().getAbsolutePath()).append("</p>");
        return sb.toString();
    }

    private static void row(StringBuilder sb, String label, String value) {
        sb.append("<tr><td style='color:#969CA8'>").append(label).append(":</td><td>").append(value)
                .append("</td></tr>");
    }
}
