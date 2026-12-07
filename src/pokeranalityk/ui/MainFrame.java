package pokeranalityk.ui;

import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.WindowConstants;

import pokeranalityk.audio.SoundManager;
import pokeranalityk.io.ProgressStore;
import pokeranalityk.model.Difficulty;

/** Główne okno aplikacji o stałym obszarze roboczym 1024 × 768. */
public class MainFrame extends JFrame {

    private static final long serialVersionUID = 1L;
    public static final int WIDTH = 1024;
    public static final int HEIGHT = 768;

    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);
    private final ProgressStore progress = new ProgressStore();
    private final SoundManager sound = new SoundManager();
    private Difficulty difficulty = Difficulty.EASY;
    private final MenuScreen menuScreen;
    private final GameScreen gameScreen;

    public MainFrame() {
        super("Pokerowy Analityk – poligon Texas Hold'em");
        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                exitApplication();
            }
        });

        menuScreen = new MenuScreen(this);
        gameScreen = new GameScreen(this, progress);
        root.add(menuScreen, "menu");
        root.add(gameScreen, "game");
        root.setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setContentPane(root);
        setResizable(false);
        pack();
        setLocationRelativeTo(null);

        sound.playMenuMusic();
    }

    public SoundManager getSound() {
        return sound;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(Difficulty difficulty) {
        this.difficulty = difficulty;
        menuScreen.refreshDifficulty();
    }

    public void startGame() {
        sound.playGameMusic();
        cards.show(root, "game");
        gameScreen.startSession(difficulty);
    }

    public void showMenu() {
        menuScreen.refreshDifficulty();
        cards.show(root, "menu");
        sound.playMenuMusic();
    }

    public void showProgress() {
        int choice = InfoDialog.show(menuScreen, "Twoje postępy", HelpTexts.progressHtml(progress),
                new String[] {"Wyzeruj postępy", "Zamknij"}, 520, 480);
        if (choice == 0) {
            int ok = javax.swing.JOptionPane.showConfirmDialog(this, "Na pewno usunąć wszystkie zapisane postępy?",
                    "Wyzeruj postępy", javax.swing.JOptionPane.YES_NO_OPTION);
            if (ok == javax.swing.JOptionPane.YES_OPTION) {
                progress.reset();
            }
        }
    }

    public void exitApplication() {
        gameScreen.saveOnExit();
        sound.close();
        dispose();
        System.exit(0);
    }
}
