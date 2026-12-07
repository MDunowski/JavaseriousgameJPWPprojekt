package pokeranalityk.gui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;

import javax.swing.JComponent;

/**
 * Pasek porównujący equity gracza z equity wymaganym przez pot odds –
 * najważniejsza lekcja każdego rozdania w jednym obrazku.
 */
public class PasekEquity extends JComponent {

    private static final long serialVersionUID = 1L;

    private double equity;
    private double potrzebne;

    /** Tworzy pasek porównania equity. */
    public PasekEquity() {
        setOpaque(false);
        setPreferredSize(new Dimension(400, 46));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        setAlignmentX(LEFT_ALIGNMENT);
    }

    /**
     * Ustawia wartości do narysowania.
     * @param equity equity gracza (0–1)
     * @param potrzebne equity wymagane przez pot odds (0–1)
     */
    public void ustawWartosci(double equity, double potrzebne) {
        this.equity = equity;
        this.potrzebne = potrzebne;
        repaint();
    }

    /** Rysuje komponent (Java2D). */
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Motyw.wygladz(g.create());
        int w = getWidth() - 2;
        boolean wystarczy = equity >= potrzebne;
        Color wypelnienie = wystarczy ? Motyw.DOBRY : Motyw.ZLY;

        g2.setFont(Motyw.czcionka(Font.BOLD, 13));
        FontMetrics fm = g2.getFontMetrics();
        String lewy = "Twoje equity: " + Math.round(equity * 100) + "%";
        String prawy = "Potrzebne (pot odds): " + Math.round(potrzebne * 100) + "%";
        g2.setColor(wypelnienie);
        g2.drawString(lewy, 0, fm.getAscent());
        g2.setColor(Motyw.TEKST);
        g2.drawString(prawy, w - fm.stringWidth(prawy), fm.getAscent());

        int by = 22;
        int bh = 14;
        g2.setColor(Motyw.PANEL_JASNY);
        g2.fillRoundRect(0, by, w, bh, bh, bh);
        int fw = (int) Math.round(w * Math.max(0, Math.min(1, equity)));
        g2.setColor(wypelnienie);
        g2.fillRoundRect(0, by, Math.max(bh, fw), bh, bh, bh);

        int rx = (int) Math.round(w * Math.max(0, Math.min(1, potrzebne)));
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(3f));
        g2.drawLine(rx, by - 4, rx, by + bh + 4);
        g2.setStroke(new BasicStroke(1f));
        g2.dispose();
    }
}
