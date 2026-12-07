package pokeranalityk.gui;

import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.WindowConstants;

import pokeranalityk.dzwiek.MenedzerDzwieku;
import pokeranalityk.zapis.ZapisPostepow;
import pokeranalityk.model.PoziomTrudnosci;

/** Główne okno aplikacji o stałym obszarze roboczym 1024 × 768. */
public class OknoGlowne extends JFrame {

    private static final long serialVersionUID = 1L;
    public static final int SZEROKOSC = 1024;
    public static final int WYSOKOSC = 768;

    private final CardLayout karty = new CardLayout();
    private final JPanel korzen = new JPanel(karty);
    private final ZapisPostepow postepy = new ZapisPostepow();
    private final MenedzerDzwieku dzwiek = new MenedzerDzwieku();
    private PoziomTrudnosci poziomTrudnosci = PoziomTrudnosci.LATWY;
    private final EkranMenu ekranMenu;
    private final EkranGry ekranGry;

    public OknoGlowne() {
        super("Pokerowy Analityk – poligon Texas Hold'em");
        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                zamknijAplikacje();
            }
        });

        ekranMenu = new EkranMenu(this);
        ekranGry = new EkranGry(this, postepy);
        korzen.add(ekranMenu, "menu");
        korzen.add(ekranGry, "game");
        korzen.setPreferredSize(new Dimension(SZEROKOSC, WYSOKOSC));
        setContentPane(korzen);
        setResizable(false);
        pack();
        setLocationRelativeTo(null);

        dzwiek.grajMuzykeMenu();
    }

    public MenedzerDzwieku getDzwiek() {
        return dzwiek;
    }

    public PoziomTrudnosci getPoziomTrudnosci() {
        return poziomTrudnosci;
    }

    public void setPoziomTrudnosci(PoziomTrudnosci poziomTrudnosci) {
        this.poziomTrudnosci = poziomTrudnosci;
        ekranMenu.odswiezPoziom();
    }

    public void rozpocznijGre() {
        dzwiek.grajMuzykeGry();
        karty.show(korzen, "game");
        ekranGry.rozpocznijSesje(poziomTrudnosci);
    }

    public void pokazMenu() {
        ekranMenu.odswiezPoziom();
        karty.show(korzen, "menu");
        dzwiek.grajMuzykeMenu();
    }

    public void pokazPostepy() {
        int wybor = OknoInformacji.pokaz(ekranMenu, "Twoje postępy", TekstyPomocy.htmlPostepow(postepy),
                new String[] {"Wyzeruj postępy", "Zamknij"}, 520, 480);
        if (wybor == 0) {
            int ok = javax.swing.JOptionPane.showConfirmDialog(this, "Na pewno usunąć wszystkie zapisane postępy?",
                    "Wyzeruj postępy", javax.swing.JOptionPane.YES_NO_OPTION);
            if (ok == javax.swing.JOptionPane.YES_OPTION) {
                postepy.wyzeruj();
            }
        }
    }

    public void zamknijAplikacje() {
        ekranGry.zapiszPrzyWyjsciu();
        dzwiek.zamknij();
        dispose();
        System.exit(0);
    }
}
