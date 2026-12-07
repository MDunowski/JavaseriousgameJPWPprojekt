package pokeranalityk.io;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Properties;

import pokeranalityk.logic.DecisionResult;
import pokeranalityk.logic.Grade;
import pokeranalityk.logic.SessionStats;

/**
 * Lokalny zapis postępów do pliku properties w katalogu domowym użytkownika
 * (~/.pokerowy-analityk/postep.properties). Zapis następuje po każdej decyzji.
 */
public class ProgressStore {

    private static final String HANDS = "rozdania";
    private static final String OPTIMAL = "optymalne";
    private static final String ACCEPTABLE = "dopuszczalne";
    private static final String MISTAKES = "bledy";
    private static final String TIMEOUTS = "przekroczenia_czasu";
    private static final String TOTAL_SCORE = "punkty_lacznie";
    private static final String BEST_SCORE = "najlepszy_wynik_sesji";
    private static final String SESSIONS = "sesje";
    private static final String CORRECT_TIME_SUM = "suma_czasu_poprawnych";
    private static final String CORRECT_COUNT = "liczba_poprawnych";
    private static final String EV_LOST = "ev_stracone";
    private static final String LAST_AVG_TIME = "sredni_czas_ostatniej_sesji";
    private static final String PREV_AVG_TIME = "sredni_czas_poprzedniej_sesji";

    private final File file;
    private final Properties props = new Properties();

    public ProgressStore() {
        this(new File(new File(System.getProperty("user.home"), ".pokerowy-analityk"), "postep.properties"));
    }

    public ProgressStore(File file) {
        this.file = file;
        load();
    }

    public File getFile() {
        return file;
    }

    private void load() {
        if (!file.exists()) {
            return;
        }
        InputStream in = null;
        try {
            in = new FileInputStream(file);
            props.load(in);
        } catch (IOException e) {
            System.err.println("Nie udało się wczytać postępów: " + e.getMessage());
        } finally {
            close(in);
        }
    }

    public synchronized void save() {
        OutputStream out = null;
        try {
            File dir = file.getParentFile();
            if (dir != null && !dir.exists() && !dir.mkdirs()) {
                throw new IOException("Nie można utworzyć katalogu " + dir);
            }
            out = new FileOutputStream(file);
            props.store(out, "Pokerowy Analityk - postepy gracza");
        } catch (IOException e) {
            System.err.println("Nie udało się zapisać postępów: " + e.getMessage());
        } finally {
            close(out);
        }
    }

    public void recordDecision(DecisionResult r) {
        inc(HANDS, 1);
        if (r.getGrade() == Grade.OPTIMAL) {
            inc(OPTIMAL, 1);
            incDouble(CORRECT_TIME_SUM, r.getDecision().getSecondsUsed());
            inc(CORRECT_COUNT, 1);
        } else if (r.getGrade() == Grade.ACCEPTABLE) {
            inc(ACCEPTABLE, 1);
        } else if (r.getGrade() == Grade.MISTAKE) {
            inc(MISTAKES, 1);
        } else {
            inc(TIMEOUTS, 1);
        }
        inc(TOTAL_SCORE, r.getPoints());
        incDouble(EV_LOST, r.getEvLoss());
        save();
    }

    /** Zamknięcie sesji: zapamiętuje najlepszy wynik i średni czas poprawnych decyzji. */
    public void recordSessionEnd(SessionStats s) {
        if (s.getHands() == 0) {
            return;
        }
        inc(SESSIONS, 1);
        if (s.getScore() > getInt(BEST_SCORE)) {
            props.setProperty(BEST_SCORE, String.valueOf(s.getScore()));
        }
        double avg = s.getAvgCorrectTime();
        if (avg > 0) {
            String last = props.getProperty(LAST_AVG_TIME);
            if (last != null) {
                props.setProperty(PREV_AVG_TIME, last);
            }
            props.setProperty(LAST_AVG_TIME, String.valueOf(avg));
        }
        save();
    }

    public int getHands() {
        return getInt(HANDS);
    }

    public int getOptimal() {
        return getInt(OPTIMAL);
    }

    public int getAcceptable() {
        return getInt(ACCEPTABLE);
    }

    public int getMistakes() {
        return getInt(MISTAKES);
    }

    public int getTimeouts() {
        return getInt(TIMEOUTS);
    }

    public int getTotalScore() {
        return getInt(TOTAL_SCORE);
    }

    public int getBestScore() {
        return getInt(BEST_SCORE);
    }

    public int getSessions() {
        return getInt(SESSIONS);
    }

    public double getEvLost() {
        return getDouble(EV_LOST, 0);
    }

    /** Średni czas poprawnej decyzji ze wszystkich sesji lub -1. */
    public double getAvgCorrectTime() {
        int n = getInt(CORRECT_COUNT);
        return n == 0 ? -1 : getDouble(CORRECT_TIME_SUM, 0) / n;
    }

    public double getLastSessionAvgTime() {
        return getDouble(LAST_AVG_TIME, -1);
    }

    public double getPreviousSessionAvgTime() {
        return getDouble(PREV_AVG_TIME, -1);
    }

    public void reset() {
        props.clear();
        save();
    }

    private int getInt(String key) {
        try {
            return Integer.parseInt(props.getProperty(key, "0"));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private double getDouble(String key, double def) {
        String v = props.getProperty(key);
        if (v == null) {
            return def;
        }
        try {
            return Double.parseDouble(v);
        } catch (NumberFormatException e) {
            return def;
        }
    }

    private void inc(String key, int by) {
        props.setProperty(key, String.valueOf(getInt(key) + by));
    }

    private void incDouble(String key, double by) {
        props.setProperty(key, String.valueOf(getDouble(key, 0) + by));
    }

    private static void close(java.io.Closeable c) {
        if (c != null) {
            try {
                c.close();
            } catch (IOException ignored) {
                // nic do zrobienia
            }
        }
    }
}
