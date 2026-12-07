package pokeranalityk;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import pokeranalityk.ui.MainFrame;

/** Punkt wejścia aplikacji Pokerowy Analityk. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                try {
                    UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
                } catch (Exception ignored) {
                    // zostaje domyślny wygląd
                }
                new MainFrame().setVisible(true);
            }
        });
    }
}
