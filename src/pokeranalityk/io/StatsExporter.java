package pokeranalityk.io;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import pokeranalityk.logic.DecisionResult;
import pokeranalityk.logic.Grade;
import pokeranalityk.logic.SessionStats;
import pokeranalityk.model.Difficulty;

/** Eksport podsumowania sesji i postępów do pliku tekstowego. */
public final class StatsExporter {

    private StatsExporter() {
    }

    public static String defaultFileName() {
        return "statystyki_" + new SimpleDateFormat("yyyyMMdd_HHmm").format(new Date()) + ".txt";
    }

    public static void export(File file, SessionStats s, Difficulty difficulty, ProgressStore progress)
            throws IOException {
        PrintWriter out = new PrintWriter(new OutputStreamWriter(new FileOutputStream(file), "UTF-8"));
        try {
            out.print(buildReport(s, difficulty, progress));
        } finally {
            out.close();
        }
        if (out.checkError()) {
            throw new IOException("Błąd zapisu pliku " + file);
        }
    }

    public static String buildReport(SessionStats s, Difficulty difficulty, ProgressStore progress) {
        StringBuilder sb = new StringBuilder();
        String nl = System.getProperty("line.separator");
        sb.append("POKEROWY ANALITYK – podsumowanie sesji treningowej").append(nl);
        sb.append("Data: ").append(new SimpleDateFormat("yyyy-MM-dd HH:mm").format(new Date())).append(nl);
        sb.append("Poziom trudności: ").append(difficulty.getLabel()).append(nl).append(nl);

        sb.append("== Bieżąca sesja ==").append(nl);
        sb.append(sessionSummary(s, nl));
        sb.append(nl).append("== Historia decyzji ==").append(nl);
        List<DecisionResult> results = s.getResults();
        for (int i = 0; i < results.size(); i++) {
            DecisionResult r = results.get(i);
            sb.append(String.format(Locale.US, "#%-3d %-7s %-12s %-22s EV %+7.1f  najlepsze %+7.1f  czas %4.1f s  +%d pkt",
                    r.getScenario().getHandNumber(), r.getScenario().getStreet().getLabel(),
                    r.getDecision().describe(), r.getGrade().getLabel(), r.getEvChosen(), r.getEvBest(),
                    r.getDecision().getSecondsUsed(), r.getPoints())).append(nl);
        }

        if (progress != null) {
            sb.append(nl).append("== Postępy łącznie ==").append(nl);
            sb.append("Sesje: ").append(progress.getSessions()).append(nl);
            sb.append("Rozdania: ").append(progress.getHands()).append(nl);
            int hands = progress.getHands();
            sb.append(String.format(Locale.US, "Decyzje optymalne: %d (%.1f%%)", progress.getOptimal(),
                    hands == 0 ? 0.0 : 100.0 * progress.getOptimal() / hands)).append(nl);
            sb.append("Dopuszczalne: ").append(progress.getAcceptable()).append(", błędy: ")
                    .append(progress.getMistakes()).append(", przekroczenia czasu: ")
                    .append(progress.getTimeouts()).append(nl);
            sb.append("Punkty łącznie: ").append(progress.getTotalScore()).append(", najlepsza sesja: ")
                    .append(progress.getBestScore()).append(nl);
            double avg = progress.getAvgCorrectTime();
            if (avg > 0) {
                sb.append(String.format(Locale.US, "Średni czas poprawnej decyzji: %.1f s", avg)).append(nl);
            }
        }
        return sb.toString();
    }

    public static String sessionSummary(SessionStats s, String nl) {
        StringBuilder sb = new StringBuilder();
        sb.append("Rozdania: ").append(s.getHands()).append(nl);
        sb.append(String.format(Locale.US, "Decyzje optymalne: %d (%.1f%%)", s.count(Grade.OPTIMAL),
                s.getAccuracy() * 100)).append(nl);
        sb.append("Dopuszczalne: ").append(s.count(Grade.ACCEPTABLE)).append(", błędy: ")
                .append(s.count(Grade.MISTAKE)).append(", przekroczenia czasu: ")
                .append(s.count(Grade.TIMEOUT)).append(nl);
        sb.append("Wynik: ").append(s.getScore()).append(" pkt, najlepsza seria: ").append(s.getBestStreak())
                .append(nl);
        sb.append(String.format(Locale.US, "Utracone EV (suma): %.1f żetonów", s.getEvLost())).append(nl);
        double avg = s.getAvgCorrectTime();
        if (avg > 0) {
            sb.append(String.format(Locale.US, "Średni czas poprawnej decyzji: %.1f s", avg)).append(nl);
        }
        double[] trend = s.getCorrectTimeTrend();
        if (trend[0] > 0 && trend[1] > 0) {
            sb.append(String.format(Locale.US, "Tempo: 1. połowa sesji %.1f s → 2. połowa %.1f s (%s)",
                    trend[0], trend[1], trend[1] < trend[0] ? "postęp" : "bez poprawy")).append(nl);
        }
        return sb.toString();
    }
}
