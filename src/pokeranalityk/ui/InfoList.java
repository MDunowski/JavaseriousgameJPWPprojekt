package pokeranalityk.ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JComponent;

/**
 * Prosta lista wierszy "etykieta: wartość" rysowana ręcznie. Wiersz może być
 * wyróżniony kolorem (np. aktualna ulica).
 */
public class InfoList extends JComponent {

    private static final long serialVersionUID = 1L;

    private final List<String[]> rows = new ArrayList<String[]>();
    private final List<Color> colors = new ArrayList<Color>();
    private final List<Boolean> highlights = new ArrayList<Boolean>();
    private int rowHeight = 17;

    public InfoList() {
        setOpaque(false);
    }

    public void setRowHeight(int rowHeight) {
        this.rowHeight = rowHeight;
    }

    public void clear() {
        rows.clear();
        colors.clear();
        highlights.clear();
        repaint();
    }

    public void add(String label, String value) {
        add(label, value, Theme.TEXT, false);
    }

    public void add(String label, String value, Color color, boolean highlight) {
        rows.add(new String[] {label, value});
        colors.add(color);
        highlights.add(Boolean.valueOf(highlight));
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g.create());
        int y = 0;
        int w = getWidth();
        for (int i = 0; i < rows.size(); i++) {
            String[] r = rows.get(i);
            boolean hl = highlights.get(i).booleanValue();
            if (hl) {
                g2.setColor(Theme.PANEL_LIGHT);
                g2.fillRoundRect(0, y + 1, w, rowHeight - 1, 6, 6);
                g2.setColor(Theme.ACCENT);
                g2.fillRect(0, y + 3, 3, rowHeight - 5);
            }
            int baseline = y + rowHeight - 5;
            g2.setFont(Theme.font(hl ? Font.BOLD : Font.PLAIN, 12));
            if (r[1] == null) {
                g2.setColor(colors.get(i));
                g2.drawString(r[0], 7, baseline);
            } else {
                g2.setColor(Theme.TEXT_DIM);
                g2.drawString(r[0], 4, baseline);
                g2.setFont(Theme.font(Font.BOLD, 12));
                g2.setColor(colors.get(i));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(r[1], w - fm.stringWidth(r[1]) - 2, baseline);
            }
            y += rowHeight;
            if (y > getHeight()) {
                break;
            }
        }
        g2.dispose();
    }
}
