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
        InfoDialog.show(parent, "Jak grać?", howToPlayHtml(), new String[] {"Rozumiem"}, 640, 600);
    }

    static String howToPlayHtml() {
        return "<h2 style='color:#F0C450'>Pokerowy Analityk – poligon Texas Hold'em</h2>"
                + "<p>W każdym rozdaniu przeciwnik stawia zakład, a Ty masz ograniczony czas na decyzję "
                + "<b>CALL</b>, <b>FOLD</b> albo <b>RAISE</b>. Gra ocenia decyzję według wartości oczekiwanej "
                + "(<b>EV</b>) i od razu wyjaśnia, co było najlepsze i dlaczego.</p>"
                + "<h3 style='color:#F0C450'>1. Pot odds – ile equity potrzebujesz</h3>"
                + "<p><b>Wymagane equity = bet / (pula + 2 × bet)</b>, gdzie <i>pula</i> to pula przed zakładem "
                + "przeciwnika. Przykład: pula 100, bet 50 → 50 / 200 = <b>25%</b>.</p>"
                + "<h3 style='color:#F0C450'>2. Equity – jak często wygrywasz</h3>"
                + "<p>Equity to szansa, że Twoja ręka wygra z <b>zakresem</b> rąk przeciwnika "
                + "(nie z jedną konkretną ręką). Na poziomie Łatwym gra pokazuje equity, na wyższych "
                + "musisz je oszacować sam. Przy projektach pomaga <b>reguła 2 i 4</b>: outy × 2 ≈ % na "
                + "jednej karcie, outy × 4 ≈ % na dwóch kartach.</p>"
                + "<h3 style='color:#F0C450'>3. EV – wartość oczekiwana</h3>"
                + "<p>EV(call) = equity × (pula + 2 × bet) − bet<br>"
                + "EV(raise) = P(fold) × (pula + bet) + (1 − P(fold)) × (equity × (pula + 2 × raise) − raise)<br>"
                + "EV(fold) = 0. Najlepsza decyzja ma najwyższe EV.</p>"
                + "<h3 style='color:#F0C450'>4. Statystyki przeciwnika (HUD)</h3>"
                + "<ul><li><b>VPIP</b> – jak często dobrowolnie wchodzi do puli (szerokość zakresu).</li>"
                + "<li><b>PFR</b> – jak często podbija przed flopem.</li>"
                + "<li><b>AF</b> – agresja postflop. Niski AF: bet = zwykle silna ręka. Wysoki AF: dużo blefów.</li>"
                + "<li><b>3-BET</b>, <b>WTSD</b> – częstotliwość 3-betów i dochodzenia do showdownu.</li></ul>"
                + "<p>Tight i pasywny przeciwnik ma w zakładzie silny zakres, więc Twoje equity spada. "
                + "Agresywny ma w zakresie blefy, więc możesz sprawdzać szerzej. Ignorowanie statystyk to najczęstszy błąd!</p>"
                + "<h3 style='color:#F0C450'>5. Punktacja i poziomy</h3>"
                + "<ul><li>Decyzja optymalna: 100 pkt + do 50 pkt premii za szybkość.</li>"
                + "<li>Dopuszczalna (EV dodatnie, ale nie najlepsze): 40 pkt.</li>"
                + "<li>Błąd lub koniec czasu: 0 pkt (po upływie czasu ręka jest pasowana).</li>"
                + "<li>Mnożnik poziomu: Łatwy ×1, Średni ×1.5, Trudny ×2.</li></ul>"
                + "<p style='color:#969CA8'>Uproszczenie modelu: liczymy EV tylko dla bieżącej decyzji, bez "
                + "zakładów na kolejnych ulicach. Na raise przeciwnik tylko pasuje lub sprawdza.</p>";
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
