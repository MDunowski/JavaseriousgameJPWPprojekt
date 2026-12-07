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
 * Muzyka w tle menu głównego (plik WAV odtwarzany w pętli).
 *
 * Plik jest szukany w kolejności:
 * 1) muzyka/menu.wav w katalogu roboczym (np. w folderze projektu),
 * 2) muzyka/menu.wav obok pliku JAR,
 * 3) zasób /muzyka/menu.wav w classpath.
 * Brak pliku nie jest błędem – gra działa wtedy po cichu.
 */
public class MusicPlayer {

    public static final String FILE_NAME = "muzyka/menu.wav";
    private static final float DEFAULT_GAIN_DB = -12f;

    private Clip clip;
    private boolean enabled = true;
    private boolean wantPlaying;
    private boolean loading;

    /** Wczytuje plik w osobnym wątku, żeby nie blokować interfejsu. */
    public void loadAsync() {
        loading = true;
        Thread t = new Thread(new Runnable() {
            public void run() {
                Clip c = load();
                synchronized (MusicPlayer.this) {
                    clip = c;
                    loading = false;
                    if (clip != null && wantPlaying && enabled) {
                        startLoop();
                    }
                }
            }
        }, "music-loader");
        t.setDaemon(true);
        t.start();
    }

    public synchronized void play() {
        wantPlaying = true;
        if (clip != null && enabled && !clip.isRunning()) {
            startLoop();
        }
    }

    public synchronized void stop() {
        wantPlaying = false;
        if (clip != null && clip.isRunning()) {
            clip.stop();
        }
    }

    public synchronized boolean isEnabled() {
        return enabled;
    }

    /** Włącza/wyłącza muzykę (przycisk w menu). */
    public synchronized void setEnabled(boolean enabled) {
        this.enabled = enabled;
        if (!enabled && clip != null && clip.isRunning()) {
            clip.stop();
        } else if (enabled && wantPlaying) {
            play();
        }
    }

    /** Czy plik z muzyką został znaleziony (lub jeszcze się wczytuje). */
    public synchronized boolean isAvailable() {
        return clip != null || loading;
    }

    public synchronized void close() {
        if (clip != null) {
            clip.stop();
            clip.close();
            clip = null;
        }
    }

    private void startLoop() {
        clip.loop(Clip.LOOP_CONTINUOUSLY);
    }

    private static Clip load() {
        try {
            AudioInputStream in = openStream();
            if (in == null) {
                System.err.println("Brak pliku muzyki (" + FILE_NAME + ") – menu bez muzyki.");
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
                gain.setValue(Math.max(gain.getMinimum(), DEFAULT_GAIN_DB));
            }
            return c;
        } catch (Exception e) {
            System.err.println("Nie udało się wczytać muzyki: " + e);
            return null;
        }
    }

    private static AudioInputStream openStream() throws Exception {
        File f = new File(FILE_NAME);
        if (!f.isFile()) {
            File jarDir = jarDirectory();
            f = jarDir == null ? null : new File(jarDir, FILE_NAME);
        }
        if (f != null && f.isFile()) {
            return AudioSystem.getAudioInputStream(f);
        }
        InputStream res = MusicPlayer.class.getResourceAsStream("/" + FILE_NAME);
        if (res != null) {
            return AudioSystem.getAudioInputStream(new BufferedInputStream(res));
        }
        return null;
    }

    private static File jarDirectory() {
        try {
            File loc = new File(MusicPlayer.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            return loc.isFile() ? loc.getParentFile() : loc;
        } catch (Exception e) {
            return null;
        }
    }
}
