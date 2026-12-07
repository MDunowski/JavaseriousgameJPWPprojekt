package pokeranalityk.ui;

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
public class EquityBar extends JComponent {

    private static final long serialVersionUID = 1L;

    private double equity;
    private double required;

    public EquityBar() {
        setOpaque(false);
        setPreferredSize(new Dimension(400, 46));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        setAlignmentX(LEFT_ALIGNMENT);
    }

    public void setValues(double equity, double required) {
        this.equity = equity;
        this.required = required;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g.create());
        int w = getWidth() - 2;
        boolean enough = equity >= required;
        Color fill = enough ? Theme.GOOD : Theme.BAD;

        g2.setFont(Theme.font(Font.BOLD, 13));
        FontMetrics fm = g2.getFontMetrics();
        String left = "Twoje equity: " + Math.round(equity * 100) + "%";
        String right = "Potrzebne (pot odds): " + Math.round(required * 100) + "%";
        g2.setColor(fill);
        g2.drawString(left, 0, fm.getAscent());
        g2.setColor(Theme.TEXT);
        g2.drawString(right, w - fm.stringWidth(right), fm.getAscent());

        int by = 22;
        int bh = 14;
        g2.setColor(Theme.PANEL_LIGHT);
        g2.fillRoundRect(0, by, w, bh, bh, bh);
        int fw = (int) Math.round(w * Math.max(0, Math.min(1, equity)));
        g2.setColor(fill);
        g2.fillRoundRect(0, by, Math.max(bh, fw), bh, bh, bh);

        int rx = (int) Math.round(w * Math.max(0, Math.min(1, required)));
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(3f));
        g2.drawLine(rx, by - 4, rx, by + bh + 4);
        g2.setStroke(new BasicStroke(1f));
        g2.dispose();
    }
}
