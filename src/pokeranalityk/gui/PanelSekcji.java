package pokeranalityk.gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JPanel;

/** Panel boczny z ramką i tytułem (AKCJE, INFORMACJE, CZAS, ...). */
public class PanelSekcji extends JPanel {

    private static final long serialVersionUID = 1L;

    private final String tytul;

    /**
     * Tworzy panel boczny z ramką i tytułem.
     * @param tytul tytuł sekcji
     * @param zawartosc komponent wewnątrz panelu
     * @param height stała wysokość w pikselach lub 0, by panel wypełnił resztę miejsca
     */
    public PanelSekcji(String tytul, JComponent zawartosc, int height) {
        super(new BorderLayout());
        this.tytul = tytul;
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(24, 10, 8, 10));
        add(zawartosc, BorderLayout.CENTER);
        if (height > 0) {
            setPreferredSize(new Dimension(160, height));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
        }
    }

    /** Rysuje komponent (Java2D). */
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Motyw.wygladz(g.create());
        Motyw.rysujRamke(g2, 0, 0, getWidth(), getHeight());
        g2.setFont(Motyw.czcionka(Font.BOLD, 11));
        g2.setColor(Motyw.TEKST_PRZYGASZONY);
        g2.drawString(tytul, 10, 16);
        g2.dispose();
    }
}
