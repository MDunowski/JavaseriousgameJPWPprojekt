package pokeranalityk.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics2D;

import pokeranalityk.model.Card;

/** Rysowanie kart (awers w talii czterokolorowej oraz rewers). */
public final class CardPainter {

    private static final Color FACE = new Color(250, 250, 248);
    private static final Color BACK_1 = new Color(170, 28, 40);
    private static final Color BACK_2 = new Color(110, 14, 24);

    private CardPainter() {
    }

    public static void paintCard(Graphics2D g2, Card card, int x, int y, int w, int h) {
        int arc = Math.max(6, w / 6);
        g2.setColor(new Color(0, 0, 0, 90));
        g2.fillRoundRect(x + 2, y + 3, w, h, arc, arc);
        g2.setColor(FACE);
        g2.fillRoundRect(x, y, w, h, arc, arc);
        g2.setColor(new Color(180, 180, 180));
        g2.setStroke(new BasicStroke(1f));
        g2.drawRoundRect(x, y, w, h, arc, arc);

        Color c = card.getSuit().getColor();
        g2.setColor(c);
        Font rankFont = Theme.font(Font.BOLD, h * 0.40f);
        g2.setFont(rankFont);
        FontMetrics fm = g2.getFontMetrics();
        String rank = card.getRankLabel();
        g2.drawString(rank, x + (w - fm.stringWidth(rank)) / 2, y + fm.getAscent() - h / 50);

        Font suitFont = Theme.font(Font.PLAIN, h * 0.42f);
        g2.setFont(suitFont);
        FontMetrics fs = g2.getFontMetrics();
        String suit = card.getSuit().getSymbol();
        g2.drawString(suit, x + (w - fs.stringWidth(suit)) / 2, y + h - fs.getDescent() - h / 14);
    }

    public static void paintBack(Graphics2D g2, int x, int y, int w, int h) {
        int arc = Math.max(6, w / 6);
        g2.setColor(new Color(0, 0, 0, 90));
        g2.fillRoundRect(x + 2, y + 3, w, h, arc, arc);
        g2.setPaint(new GradientPaint(x, y, BACK_1, x + w, y + h, BACK_2));
        g2.fillRoundRect(x, y, w, h, arc, arc);
        g2.setColor(new Color(255, 255, 255, 170));
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawRoundRect(x + 3, y + 3, w - 6, h - 6, arc - 2, arc - 2);
        java.awt.Shape oldClip = g2.getClip();
        g2.clipRect(x + 5, y + 5, w - 9, h - 9);
        g2.setColor(new Color(255, 255, 255, 45));
        for (int i = -h; i < w + h; i += 7) {
            g2.drawLine(x + i, y, x + i - h, y + h);
            g2.drawLine(x + i - h, y, x + i, y + h);
        }
        g2.setClip(oldClip);
    }

    /** Pusta ramka miejsca na kartę (np. turn/river jeszcze nieodkryte). */
    public static void paintSlot(Graphics2D g2, int x, int y, int w, int h) {
        int arc = Math.max(6, w / 6);
        g2.setColor(new Color(255, 255, 255, 25));
        g2.fillRoundRect(x, y, w, h, arc, arc);
        g2.setColor(new Color(255, 255, 255, 60));
        g2.setStroke(new BasicStroke(1.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f,
                new float[] {4f, 4f}, 0f));
        g2.drawRoundRect(x, y, w, h, arc, arc);
    }
}
