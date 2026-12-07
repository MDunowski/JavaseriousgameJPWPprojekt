package pokeranalityk.dzwiek;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.InputStream;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;

/**
 * Pojedynczy plik WAV wczytany do pamięci: muzyka odtwarzana w pętli albo
 * krótki efekt dźwiękowy. Plik jest szukany w folderze "muzyka" w katalogu
 * roboczym, obok pliku JAR lub w classpath. Brak pliku albo karty dźwiękowej
 * nie jest błędem – dźwięk po prostu nie gra.
 */
public class KlipDzwiekowy {

    public static final String FOLDER = "muzyka";

    private final String nazwaPliku;
    private final float wzmocnienieDb;
    private Clip klip;
    private boolean wczytywanie;
    private boolean grajWPetli;

    /**
     * Tworzy klip dla pliku z folderu „muzyka”.
     * @param nazwaPliku nazwa pliku WAV, np. menu.wav
     * @param wzmocnienieDb głośność w decybelach (wartość ujemna = ciszej)
     */
    public KlipDzwiekowy(String nazwaPliku, float wzmocnienieDb) {
        this.nazwaPliku = nazwaPliku;
        this.wzmocnienieDb = wzmocnienieDb;
    }

    /** Wczytuje plik w osobnym wątku, żeby nie blokować interfejsu. */
    public void wczytajWTle() {
        wczytywanie = true;
        Thread t = new Thread(new Runnable() {
            public void run() {
                Clip c = wczytaj();
                synchronized (KlipDzwiekowy.this) {
                    klip = c;
                    wczytywanie = false;
                    if (klip != null && grajWPetli) {
                        klip.loop(Clip.LOOP_CONTINUOUSLY);
                    }
                }
            }
        }, "audio-" + nazwaPliku);
        t.setDaemon(true);
        t.start();
    }

    /** Odtwarzanie w pętli (muzyka w tle). */
    public synchronized void zapetlaj() {
        grajWPetli = true;
        if (klip != null && !klip.isRunning()) {
            klip.loop(Clip.LOOP_CONTINUOUSLY);
        }
    }

    /** Jednorazowe odtworzenie od początku (efekt dźwiękowy). */
    public synchronized void zagrajRaz() {
        if (klip != null) {
            klip.stop();
            klip.setFramePosition(0);
            klip.start();
        }
    }

    /** Zatrzymuje odtwarzanie i wyłącza odtwarzanie w pętli. */
    public synchronized void zatrzymaj() {
        grajWPetli = false;
        if (klip != null && klip.isRunning()) {
            klip.stop();
        }
    }

    /** Zatrzymuje dźwięk i zwalnia zasoby karty dźwiękowej. */
    public synchronized void zamknij() {
        if (klip != null) {
            klip.stop();
            klip.close();
            klip = null;
        }
    }

    private Clip wczytaj() {
        try {
            AudioInputStream in = otworzStrumien();
            if (in == null) {
                System.err.println("Brak pliku " + FOLDER + "/" + nazwaPliku + " – ten dźwięk nie będzie grał. "
                        + opisWyszukiwania());
                return null;
            }
            // Clip obsługuje pewnie tylko 16-bitowe PCM, więc w razie potrzeby konwertujemy
            AudioFormat src = in.getFormat();
            if (src.getEncoding() != AudioFormat.Encoding.PCM_SIGNED || src.getSampleSizeInBits() != 16) {
                AudioFormat cel = new AudioFormat(AudioFormat.Encoding.PCM_SIGNED, src.getSampleRate(), 16,
                        src.getChannels(), src.getChannels() * 2, src.getSampleRate(), false);
                in = AudioSystem.getAudioInputStream(cel, in);
            }
            Clip c = AudioSystem.getClip();
            c.open(in);
            in.close();
            if (c.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                FloatControl wzmocnienie = (FloatControl) c.getControl(FloatControl.Type.MASTER_GAIN);
                wzmocnienie.setValue(Math.max(wzmocnienie.getMinimum(), Math.min(wzmocnienie.getMaximum(), wzmocnienieDb)));
            }
            return c;
        } catch (Exception e) {
            System.err.println("Nie udało się wczytać " + nazwaPliku + ": " + e);
            return null;
        }
    }

    private AudioInputStream otworzStrumien() throws Exception {
        File f = znajdzPlik(nazwaPliku);
        if (f != null) {
            return AudioSystem.getAudioInputStream(f);
        }
        InputStream zasob = KlipDzwiekowy.class.getResourceAsStream("/" + FOLDER + "/" + nazwaPliku);
        if (zasob != null) {
            return AudioSystem.getAudioInputStream(new BufferedInputStream(zasob));
        }
        return null;
    }

    /**
     * Szuka folderu "muzyka" w katalogu roboczym oraz w katalogach nad
     * miejscem, z którego uruchomiono program (np. out/production w IntelliJ
     * albo folder z plikiem JAR). Nazwa pliku bez rozróżniania wielkości liter,
     * akceptowane też "menu.wav.wav" (gdy Windows ukrywa rozszerzenia).
     */
    static File znajdzPlik(String nazwa) {
        java.util.List<File> katalogi = folderyMuzyki();
        for (int i = 0; i < katalogi.size(); i++) {
            File[] pliki = katalogi.get(i).listFiles();
            if (pliki == null) {
                continue;
            }
            for (int k = 0; k < pliki.length; k++) {
                String n = pliki[k].getName().toLowerCase(java.util.Locale.ROOT);
                if (pliki[k].isFile() && (n.equals(nazwa) || n.equals(nazwa + ".wav"))) {
                    return pliki[k];
                }
            }
        }
        return null;
    }

    /** Istniejące foldery "muzyka", w których szukamy plików. */
    static java.util.List<File> folderyMuzyki() {
        java.util.List<File> out = new java.util.ArrayList<File>();
        dodajKandydatow(out, new File(System.getProperty("user.dir")));
        dodajKandydatow(out, katalogJar());
        return out;
    }

    private static void dodajKandydatow(java.util.List<File> out, File poczatek) {
        File katalog = poczatek == null ? null : poczatek.getAbsoluteFile();
        for (int glebokosc = 0; katalog != null && glebokosc < 5; glebokosc++) {
            File m = new File(katalog, FOLDER);
            if (m.isDirectory() && !out.contains(m)) {
                out.add(m);
            }
            katalog = katalog.getParentFile();
        }
    }

    /** Opis do konsoli: gdzie szukano i co tam jest – pomaga znaleźć zły plik. */
    private String opisWyszukiwania() {
        java.util.List<File> katalogi = folderyMuzyki();
        if (katalogi.isEmpty()) {
            return "Nie znaleziono folderu \"" + FOLDER + "\" (szukano od: "
                    + new File(System.getProperty("user.dir")).getAbsolutePath() + ").";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < katalogi.size(); i++) {
            sb.append("Folder: ").append(katalogi.get(i).getAbsolutePath()).append(", pliki: ");
            String[] nazwy = katalogi.get(i).list();
            sb.append(nazwy == null ? "[]" : java.util.Arrays.toString(nazwy));
        }
        return sb.toString();
    }

    private static File katalogJar() {
        try {
            File lokalizacja = new File(KlipDzwiekowy.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            return lokalizacja.isFile() ? lokalizacja.getParentFile() : lokalizacja;
        } catch (Exception e) {
            return null;
        }
    }
}
