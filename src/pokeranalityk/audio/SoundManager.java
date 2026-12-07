package pokeranalityk.audio;

/**
 * Dźwięk w grze: muzyka w menu (menu.wav), muzyka podczas rozgrywki
 * (ingame.wav) oraz efekty po ocenie decyzji (right.wav / wrong.wav).
 * Wszystkie pliki leżą w folderze "muzyka". Jeden przełącznik wł./wył.
 */
public class SoundManager {

    private final AudioClip menuMusic = new AudioClip("menu.wav", -12f);
    private final AudioClip gameMusic = new AudioClip("ingame.wav", -16f);
    private final AudioClip right = new AudioClip("right.wav", -4f);
    private final AudioClip wrong = new AudioClip("wrong.wav", -4f);

    private boolean enabled = true;
    /** Muzyka, która powinna teraz grać (null = cisza). */
    private AudioClip current;

    public SoundManager() {
        menuMusic.loadAsync();
        gameMusic.loadAsync();
        right.loadAsync();
        wrong.loadAsync();
    }

    public void playMenuMusic() {
        switchMusic(menuMusic);
    }

    public void playGameMusic() {
        switchMusic(gameMusic);
    }

    public void playRight() {
        if (enabled) {
            right.playOnce();
        }
    }

    public void playWrong() {
        if (enabled) {
            wrong.playOnce();
        }
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
        if (current != null) {
            if (enabled) {
                current.loop();
            } else {
                current.stop();
            }
        }
    }

    public void close() {
        menuMusic.close();
        gameMusic.close();
        right.close();
        wrong.close();
    }

    private void switchMusic(AudioClip next) {
        if (current != null && current != next) {
            current.stop();
        }
        current = next;
        if (enabled) {
            next.loop();
        }
    }
}
