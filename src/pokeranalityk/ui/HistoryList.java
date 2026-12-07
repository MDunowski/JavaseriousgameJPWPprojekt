package pokeranalityk.ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JComponent;

import pokeranalityk.logic.DecisionResult;
import pokeranalityk.logic.Grade;

/** Historia ostatnich decyzji (najnowsze na górze). */
public class HistoryList extends JComponent {

    private static final long serialVersionUID = 1L;
    private static final int ROW = 30;

    private final List<DecisionResult> items = new ArrayList<DecisionResult>();

    public HistoryList() {
        setOpaque(false);
    }

    public void add(DecisionResult r) {
        items.add(0, r);
        repaint();
    }

    public void clear() {
        items.clear();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g.create());
        int w = getWidth();
        if (items.isEmpty()) {
            g2.setColor(Theme.TEXT_DIM);
            g2.setFont(Theme.font(Font.ITALIC, 11));
            g2.drawString("Brak decyzji", 4, 14);
        }
        int y = 0;
        for (int i = 0; i < items.size() && y + ROW <= getHeight(); i++) {
            DecisionResult r = items.get(i);
            Color c = color(r.getGrade());
            g2.setColor(Theme.PANEL_LIGHT);
            g2.fillRoundRect(0, y, w, ROW - 3, 6, 6);
            g2.setColor(c);
            g2.fillRect(0, y + 2, 3, ROW - 7);

            g2.setFont(Theme.font(Font.BOLD, 11));
            g2.setColor(Theme.TEXT);
            String head = "#" + r.getScenario().getHandNumber() + " " + r.getScenario().getStreet().getLabel();
            g2.drawString(head, 7, y + 12);
            String pts = "+" + r.getPoints();
            FontMetrics fm = g2.getFontMetrics();
            g2.setColor(c);
            g2.drawString(pts, w - fm.stringWidth(pts) - 4, y + 12);

            g2.setFont(Theme.font(Font.PLAIN, 10));
            g2.setColor(Theme.TEXT_DIM);
            String line = r.getGrade().getSymbol() + " " + r.getDecision().describe()
                    + String.format(java.util.Locale.US, "  EV %+.0f", r.getEvChosen());
            g2.drawString(line, 7, y + 24);
            y += ROW;
        }
        g2.dispose();
    }

    static Color color(Grade g) {
        switch (g) {
            case OPTIMAL:
                return Theme.GOOD;
            case ACCEPTABLE:
                return Theme.OK;
            default:
                return Theme.BAD;
        }
    }
}
