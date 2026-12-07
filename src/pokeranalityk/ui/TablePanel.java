package pokeranalityk.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RadialGradientPaint;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Point2D;
import java.awt.geom.RoundRectangle2D;
import java.util.List;

import javax.swing.JPanel;

import pokeranalityk.logic.Scenario;
import pokeranalityk.model.Card;
import pokeranalityk.model.Opponent;

/**
 * Stół pokerowy: owalny filc, sześć miejsc, karty wspólne, pula i zakład
 * przeciwnika. Nad stołem może być wyświetlona nakładka z oceną decyzji.
 */
public class TablePanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private static final int CARD_W = 52;
    private static final int CARD_H = 74;
    private static final int SEAT_W = 132;
    private static final int SEAT_H = 46;

    private Scenario scenario;
    private boolean revealVillain;
    private String heroEquityText = "?";
    private String message = "";

    public TablePanel() {
        setLayout(null);
        setBackground(Theme.BACKGROUND);
        setOpaque(true);
    }

    public void setScenario(Scenario scenario, String heroEquityText) {
        this.scenario = scenario;
        this.heroEquityText = heroEquityText;
        this.revealVillain = false;
        repaint();
    }

    public void setRevealVillain(boolean reveal) {
        this.revealVillain = reveal;
        repaint();
    }

    public void setHeroEquityText(String text) {
        this.heroEquityText = text;
        repaint();
    }

    /** Komunikat w środku stołu, gdy nie ma scenariusza (np. ładowanie). */
    public void setMessage(String message) {
        this.message = message;
        repaint();
    }

    private int cx() {
        return getWidth() / 2;
    }

    private int cy() {
        return getHeight() / 2 - 8;
    }

    /** Środek miejsca przy stole (1-6, 3 = gracz). */
    Point seatCenter(int seat) {
        int cx = cx();
        int cy = cy();
        int dx = 262;
        switch (seat) {
            case 1:
                return new Point(cx + dx, cy - 118);
            case 2:
                return new Point(cx + dx, cy + 118);
            case 3:
                return new Point(cx, cy + 252);
            case 4:
                return new Point(cx - dx, cy + 118);
            case 5:
                return new Point(cx - dx, cy - 118);
            default:
                return new Point(cx, cy - 250);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = Theme.smooth(g.create());
        paintTable(g2);
        if (scenario == null) {
            g2.setColor(Theme.TEXT);
            g2.setFont(Theme.font(Font.BOLD, 18));
            drawCentered(g2, message, cx(), cy());
        } else {
            paintBoard(g2);
            List<Opponent> opponents = scenario.getOpponents();
            for (int i = 0; i < opponents.size(); i++) {
                paintOpponent(g2, opponents.get(i));
            }
            paintHero(g2);
            paintDealerButton(g2);
        }
        g2.dispose();
    }

    private void paintTable(Graphics2D g2) {
        int w = 600;
        int h = 420;
        int x = cx() - w / 2;
        int y = cy() - h / 2;
        // poświata pod stołem
        g2.setPaint(new RadialGradientPaint(new Point2D.Float(cx(), cy()), w * 0.62f,
                new float[] {0f, 1f}, new Color[] {new Color(40, 60, 55, 120), new Color(0, 0, 0, 0)}));
        g2.fillRect(0, 0, getWidth(), getHeight());
        // banda
        RoundRectangle2D rail = new RoundRectangle2D.Float(x - 22, y - 22, w + 44, h + 44, h + 44, h + 44);
        g2.setPaint(new GradientPaint(0, y - 22, Theme.RAIL_EDGE, 0, y + h + 22, Theme.RAIL));
        g2.fill(rail);
        g2.setColor(new Color(0, 0, 0, 160));
        g2.setStroke(new BasicStroke(2f));
        g2.draw(rail);
        // filc
        RoundRectangle2D felt = new RoundRectangle2D.Float(x, y, w, h, h, h);
        g2.setPaint(new RadialGradientPaint(new Point2D.Float(cx(), cy() - 30), w * 0.55f,
                new float[] {0f, 1f}, new Color[] {Theme.FELT_CENTER, Theme.FELT_EDGE}));
        g2.fill(felt);
        g2.setColor(new Color(255, 255, 255, 30));
        g2.setStroke(new BasicStroke(2f));
        g2.draw(new RoundRectangle2D.Float(x + 14, y + 14, w - 28, h - 28, h - 28, h - 28));
        // logo na filcu
        g2.setFont(Theme.font(Font.BOLD, 15));
        g2.setColor(new Color(255, 255, 255, 28));
        drawCentered(g2, "POKEROWY ANALITYK", cx(), cy() + 104);
    }

    private void paintBoard(Graphics2D g2) {
        int[] board = scenario.getBoard();
        int gap = 8;
        int total = 5 * CARD_W + 4 * gap;
        int x0 = cx() - total / 2;
        int y0 = cy() - CARD_H / 2 + 6;
        for (int i = 0; i < 5; i++) {
            int x = x0 + i * (CARD_W + gap);
            if (i < board.length) {
                CardPainter.paintCard(g2, Card.of(board[i]), x, y0, CARD_W, CARD_H);
            } else {
                CardPainter.paintSlot(g2, x, y0, CARD_W, CARD_H);
            }
        }
        // pula
        String pot = "Pula: " + scenario.getPotWithBet();
        g2.setFont(Theme.font(Font.BOLD, 15));
        FontMetrics fm = g2.getFontMetrics();
        int pw = fm.stringWidth(pot) + 26;
        int py = y0 - 40;
        g2.setColor(new Color(0, 0, 0, 120));
        g2.fillRoundRect(cx() - pw / 2, py, pw, 26, 26, 26);
        g2.setColor(Theme.GOLD);
        drawCentered(g2, pot, cx(), py + 13);
        g2.setFont(Theme.font(Font.PLAIN, 11));
        g2.setColor(new Color(255, 255, 255, 150));
        drawCentered(g2, scenario.getStreet().getLabel(), cx(), y0 + CARD_H + 16);
    }

    private void paintOpponent(Graphics2D g2, Opponent o) {
        Point c = seatCenter(o.getSeat());
        boolean folded = o.isFolded();
        boolean villain = o == scenario.getVillain();

        // karty nad boksem
        int cw = 36;
        int ch = 50;
        int cardsY = c.y - SEAT_H / 2 - ch + 12;
        if (!folded) {
            if (revealVillain && villain) {
                int[] vc = scenario.getVillainCards();
                CardPainter.paintCard(g2, Card.of(vc[0]), c.x - cw - 2, cardsY - 8, cw + 4, ch + 8);
                CardPainter.paintCard(g2, Card.of(vc[1]), c.x + 2, cardsY - 8, cw + 4, ch + 8);
            } else {
                CardPainter.paintBack(g2, c.x - cw + 2, cardsY, cw, ch);
                CardPainter.paintBack(g2, c.x - 2, cardsY, cw, ch);
            }
        }

        paintSeatBox(g2, c, o.getName(), folded ? "PAS" : String.valueOf(o.getStack()), folded,
                villain ? Theme.ACCENT : null);

        if (folded) {
            return; // spasowani gracze bez HUD-u – mniej szumu na stole
        }
        // HUD ze statystykami
        int hy = c.y + SEAT_H / 2 + 2;
        int hw = 118;
        int hh = 44;
        g2.setColor(new Color(0, 0, 0, folded ? 90 : 150));
        g2.fillRoundRect(c.x - hw / 2, hy, hw, hh, 8, 8);
        g2.setFont(Theme.font(Font.PLAIN, 11));
        Color hudColor = folded ? Theme.TEXT_DIM : Theme.TEXT;
        drawHudLine(g2, "VPIP:", o.getVpip() + "%", c.x - hw / 2 + 8, hy + 13, hw - 16, hudColor);
        drawHudLine(g2, "PFR:", o.getPfr() + "%", c.x - hw / 2 + 8, hy + 26, hw - 16, hudColor);
        drawHudLine(g2, "AF:", String.valueOf(o.getAf()), c.x - hw / 2 + 8, hy + 39, hw - 16, hudColor);

        if (villain) {
            paintBet(g2, c, scenario.getBet());
        }
    }

    private void paintHero(Graphics2D g2) {
        Point c = seatCenter(Scenario.HERO_SEAT);
        int[] hc = scenario.getHeroCards();
        int w = 54;
        int h = 76;
        int y = c.y - SEAT_H / 2 - h + 18;
        CardPainter.paintCard(g2, Card.of(hc[0]), c.x - w - 1, y, w, h);
        CardPainter.paintCard(g2, Card.of(hc[1]), c.x + 1, y, w, h);
        paintSeatBox(g2, c, "TY (GRACZ 3)", String.valueOf(scenario.getHeroStack()), false, Theme.GOLD);

        // equity obok boksu gracza
        int bx = c.x + SEAT_W / 2 + 8;
        int by = c.y - 20;
        g2.setColor(new Color(0, 0, 0, 150));
        g2.fillRoundRect(bx, by, 96, 40, 8, 8);
        g2.setFont(Theme.font(Font.PLAIN, 11));
        g2.setColor(Theme.TEXT_DIM);
        g2.drawString("Equity:", bx + 8, by + 15);
        g2.setFont(Theme.font(Font.BOLD, 15));
        g2.setColor(Theme.GOLD);
        g2.drawString(heroEquityText, bx + 8, by + 33);
    }

    private void paintSeatBox(Graphics2D g2, Point c, String name, String stack, boolean folded,
                              Color highlight) {
        int x = c.x - SEAT_W / 2;
        int y = c.y - SEAT_H / 2;
        g2.setColor(folded ? new Color(20, 22, 27, 150) : Theme.SEAT);
        g2.fillRoundRect(x, y, SEAT_W, SEAT_H, SEAT_H, SEAT_H);
        g2.setStroke(new BasicStroke(highlight != null ? 2f : 1.2f));
        g2.setColor(highlight != null ? highlight : Theme.BORDER);
        g2.drawRoundRect(x, y, SEAT_W, SEAT_H, SEAT_H, SEAT_H);
        // awatar
        int a = SEAT_H - 10;
        g2.setColor(folded ? new Color(60, 60, 66) : new Color(80, 86, 100));
        g2.fill(new Ellipse2D.Float(x + 5, y + 5, a, a));
        g2.setColor(folded ? Theme.TEXT_DIM : Theme.TEXT);
        g2.setFont(Theme.font(Font.BOLD, 13));
        String initial = name.startsWith("TY") ? "TY" : name.substring(name.length() - 1);
        drawCentered(g2, initial, x + 5 + a / 2, y + 5 + a / 2);

        int tx = x + a + 12;
        g2.setFont(Theme.font(Font.BOLD, 12));
        g2.setColor(folded ? Theme.TEXT_DIM : Theme.TEXT);
        g2.drawString(name, tx, y + 19);
        g2.setFont(Theme.font(Font.BOLD, 13));
        g2.setColor(folded ? Theme.TEXT_DIM : Theme.GOLD);
        g2.drawString(stack, tx, y + 36);
    }

    private void paintBet(Graphics2D g2, Point seat, int amount) {
        // żetony między miejscem a środkiem stołu
        double t = 0.42;
        int bx = (int) (seat.x + (cx() - seat.x) * t);
        int by = (int) (seat.y + (cy() - seat.y) * t) + 8;
        if (seat.y < cy() - 200) {
            by = seat.y + 72;
        }
        for (int i = 0; i < 3; i++) {
            paintChip(g2, bx - 22, by - 4 - i * 4, i == 2 ? Theme.ACCENT : new Color(40, 90, 200));
        }
        g2.setFont(Theme.font(Font.BOLD, 13));
        String s = String.valueOf(amount);
        FontMetrics fm = g2.getFontMetrics();
        int w = fm.stringWidth(s) + 14;
        g2.setColor(new Color(0, 0, 0, 170));
        g2.fillRoundRect(bx - 4, by - 10, w, 20, 20, 20);
        g2.setColor(Color.WHITE);
        g2.drawString(s, bx + 3, by + 5);
    }

    private void paintChip(Graphics2D g2, int x, int y, Color c) {
        g2.setColor(c.darker());
        g2.fillOval(x, y + 2, 18, 10);
        g2.setColor(c);
        g2.fillOval(x, y, 18, 10);
        g2.setColor(new Color(255, 255, 255, 180));
        g2.setStroke(new BasicStroke(1.2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 1f,
                new float[] {3f, 3f}, 0f));
        g2.drawOval(x + 2, y + 1, 14, 8);
        g2.setStroke(new BasicStroke(1f));
    }

    private void paintDealerButton(Graphics2D g2) {
        Point s = seatCenter(scenario.getDealerSeat());
        int x;
        int y;
        if (scenario.getDealerSeat() == Scenario.HERO_SEAT) {
            x = s.x - SEAT_W / 2 - 26;
            y = s.y - 12;
        } else if (s.x < cx() - 50) {
            x = s.x + SEAT_W / 2 + 4;
            y = s.y - 30;
        } else if (s.x > cx() + 50) {
            x = s.x - SEAT_W / 2 - 26;
            y = s.y - 30;
        } else {
            x = s.x + SEAT_W / 2 + 6;
            y = s.y - 12;
        }
        g2.setColor(new Color(245, 245, 245));
        g2.fillOval(x, y, 22, 22);
        g2.setColor(new Color(60, 60, 60));
        g2.drawOval(x, y, 22, 22);
        g2.setFont(Theme.font(Font.BOLD, 12));
        drawCentered(g2, "D", x + 11, y + 11);
    }

    private static void drawHudLine(Graphics2D g2, String label, String value, int x, int y, int w,
                                    Color color) {
        FontMetrics fm = g2.getFontMetrics();
        g2.setColor(Theme.TEXT_DIM);
        g2.drawString(label, x, y);
        g2.setColor(color);
        g2.drawString(value, x + w - fm.stringWidth(value), y);
    }

    static void drawCentered(Graphics2D g2, String s, int x, int y) {
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(s, x - fm.stringWidth(s) / 2, y - fm.getHeight() / 2 + fm.getAscent());
    }
}
