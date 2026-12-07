package pokeranalityk.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;

import javax.swing.JComponent;

/** Duży zegar odliczający czas na decyzję z paskiem postępu. */
public class TimerDisplay extends JComponent {

    private static final long serialVersionUID = 1L;

    private double remaining;
    private double limit = 1;
    private boolean running;

    public TimerDisplay() {
        setOpaque(false);
    }

    public void update(double remaining, double limit, boolean running) {
        this.remaining = Math.max(0, remaining);
        this.limit = limit;
        this.running = running;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g.create());
        int w = getWidth();
        int h = getHeight();
        g2.setColor(new Color(8, 9, 12));
        g2.fillRoundRect(0, 0, w, h - 10, 10, 10);
        g2.setColor(Theme.BORDER);
        g2.drawRoundRect(0, 0, w - 1, h - 11, 10, 10);

        int secs = (int) Math.ceil(remaining);
        String text = String.format("%02d:%02d", secs / 60, secs % 60);
        Color c = Theme.TEXT;
        if (running && remaining <= 5) {
            c = Theme.BAD;
        } else if (!running) {
            c = Theme.TEXT_DIM;
        }
        g2.setColor(c);
        g2.setFont(Theme.font(Font.BOLD, 30));
        TablePanel.drawCentered(g2, text, w / 2, (h - 10) / 2);

        double frac = limit <= 0 ? 0 : remaining / limit;
        g2.setColor(Theme.PANEL_LIGHT);
        g2.setStroke(new BasicStroke(1f));
        g2.fillRoundRect(0, h - 6, w, 6, 6, 6);
        g2.setColor(frac > 0.33 ? Theme.GOOD : (frac > 0.15 ? Theme.OK : Theme.BAD));
        g2.fillRoundRect(0, h - 6, (int) (w * frac), 6, 6, 6);
        g2.dispose();
    }
}
