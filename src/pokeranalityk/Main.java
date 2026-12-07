package pokeranalityk;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import pokeranalityk.gui.OknoGlowne;

/** Punkt wejścia aplikacji Pokerowy Analityk. */
public final class Main {

    private Main() {
    }

    /**
     * Uruchamia aplikację: tworzy i pokazuje główne okno gry w wątku Swing.
     * @param args argumenty wiersza poleceń (nieużywane)
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                try {
                    UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
                } catch (Exception pominiety) {
                    // zostaje domyślny wygląd
                }
                new OknoGlowne().setVisible(true);
            }
        });
    }
}
