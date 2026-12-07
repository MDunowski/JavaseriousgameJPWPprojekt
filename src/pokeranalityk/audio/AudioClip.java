package pokeranalityk.audio;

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
public class AudioClip {

    public static final String FOLDER = "muzyka";

    private final String fileName;
    private final float gainDb;
    private Clip clip;
    private boolean loading;
    private boolean wantLoop;

    public AudioClip(String fileName, float gainDb) {
        this.fileName = fileName;
        this.gainDb = gainDb;
    }

    /** Wczytuje plik w osobnym wątku, żeby nie blokować interfejsu. */
    public void loadAsync() {
        loading = true;
        Thread t = new Thread(new Runnable() {
            public void run() {
                Clip c = load();
                synchronized (AudioClip.this) {
                    clip = c;
                    loading = false;
                    if (clip != null && wantLoop) {
                        clip.loop(Clip.LOOP_CONTINUOUSLY);
                    }
                }
            }
        }, "audio-" + fileName);
        t.setDaemon(true);
        t.start();
    }

    /** Odtwarzanie w pętli (muzyka w tle). */
    public synchronized void loop() {
        wantLoop = true;
        if (clip != null && !clip.isRunning()) {
            clip.loop(Clip.LOOP_CONTINUOUSLY);
        }
    }

    /** Jednorazowe odtworzenie od początku (efekt dźwiękowy). */
    public synchronized void playOnce() {
        if (clip != null) {
            clip.stop();
            clip.setFramePosition(0);
            clip.start();
        }
    }

    public synchronized void stop() {
        wantLoop = false;
        if (clip != null && clip.isRunning()) {
            clip.stop();
        }
    }

    public synchronized void close() {
        if (clip != null) {
            clip.stop();
            clip.close();
            clip = null;
        }
    }

    private Clip load() {
        try {
            AudioInputStream in = openStream();
            if (in == null) {
                System.err.println("Brak pliku " + FOLDER + "/" + fileName + " – ten dźwięk nie będzie grał.");
                return null;
            }
            // Clip obsługuje pewnie tylko 16-bitowe PCM, więc w razie potrzeby konwertujemy
            AudioFormat src = in.getFormat();
            if (src.getEncoding() != AudioFormat.Encoding.PCM_SIGNED || src.getSampleSizeInBits() != 16) {
                AudioFormat target = new AudioFormat(AudioFormat.Encoding.PCM_SIGNED, src.getSampleRate(), 16,
                        src.getChannels(), src.getChannels() * 2, src.getSampleRate(), false);
                in = AudioSystem.getAudioInputStream(target, in);
            }
            Clip c = AudioSystem.getClip();
            c.open(in);
            in.close();
            if (c.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                FloatControl gain = (FloatControl) c.getControl(FloatControl.Type.MASTER_GAIN);
                gain.setValue(Math.max(gain.getMinimum(), Math.min(gain.getMaximum(), gainDb)));
            }
            return c;
        } catch (Exception e) {
            System.err.println("Nie udało się wczytać " + fileName + ": " + e);
            return null;
        }
    }

    private AudioInputStream openStream() throws Exception {
        String path = FOLDER + "/" + fileName;
        File f = new File(path);
        if (!f.isFile()) {
            File jarDir = jarDirectory();
            f = jarDir == null ? null : new File(jarDir, path);
        }
        if (f != null && f.isFile()) {
            return AudioSystem.getAudioInputStream(f);
        }
        InputStream res = AudioClip.class.getResourceAsStream("/" + path);
        if (res != null) {
            return AudioSystem.getAudioInputStream(new BufferedInputStream(res));
        }
        return null;
    }

    private static File jarDirectory() {
        try {
            File loc = new File(AudioClip.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            return loc.isFile() ? loc.getParentFile() : loc;
        } catch (Exception e) {
            return null;
        }
    }
}
