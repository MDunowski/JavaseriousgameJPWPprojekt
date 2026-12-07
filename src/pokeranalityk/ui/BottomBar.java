package pokeranalityk.ui;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GradientPaint;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JPanel;

/**
 * Dolny pasek nawigacyjny (zgodnie z wymaganiem: menu w dolnej części ekranu):
 * poziom i wynik, przyciski decyzji CALL / FOLD / RAISE, wielkość przebicia,
 * przycisk MENU oraz logo.
 */
public class BottomBar extends JPanel {

    private static final long serialVersionUID = 1L;
    public static final int HEIGHT = 100;
    public static final double[] SIZES = {2.0, 2.5, 3.0, 4.0};
    private static final String[] SIZE_LABELS = {"2x", "2.5x", "3x", "4x"};

    final PokerButton call = new PokerButton("CALL", new java.awt.Color(40, 110, 200), 20);
    final PokerButton fold = new PokerButton("FOLD", new java.awt.Color(90, 96, 108), 20);
    final PokerButton raise = new PokerButton("RAISE", Theme.ACCENT, 20);
    final PokerButton[] sizeButtons = new PokerButton[SIZES.length];
    final PokerButton custom = new PokerButton("Własna kwota", Theme.PANEL_LIGHT, 11);
    final PokerButton menu = new PokerButton("MENU", Theme.PANEL_LIGHT, 14);

    private String levelText = "";
    private String scoreText = "0";
    private int selectedSize = 1;

    public BottomBar() {
        setLayout(null);
        setPreferredSize(new Dimension(1024, HEIGHT));
        setOpaque(true);

        call.setBounds(196, 14, 140, 62);
        fold.setBounds(348, 14, 140, 62);
        raise.setBounds(500, 14, 140, 62);
        add(call);
        add(fold);
        add(raise);

        for (int i = 0; i < SIZES.length; i++) {
            final int idx = i;
            PokerButton b = new PokerButton(SIZE_LABELS[i], Theme.PANEL_LIGHT, 12);
            b.setBounds(652 + i * 46, 14, 42, 28);
            b.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    selectSize(idx);
                }
            });
            sizeButtons[i] = b;
            add(b);
        }
        custom.setBounds(652, 48, 180, 28);
        add(custom);

        menu.setBounds(852, 12, 160, 36);
        add(menu);
        selectSize(1);
    }

    public void selectSize(int idx) {
        selectedSize = idx;
        for (int i = 0; i < sizeButtons.length; i++) {
            sizeButtons[i].setSelected(i == idx);
        }
        firePropertyChange("raiseSize", -1, idx);
    }

    public double getSelectedMultiplier() {
        return SIZES[selectedSize];
    }

    public void setDecisionEnabled(boolean enabled) {
        call.setEnabled(enabled);
        fold.setEnabled(enabled);
        raise.setEnabled(enabled);
        custom.setEnabled(enabled);
        for (int i = 0; i < sizeButtons.length; i++) {
            sizeButtons[i].setEnabled(enabled);
        }
    }

    public void setLevelText(String levelText) {
        this.levelText = levelText;
        repaint();
    }

    public void setScoreText(String scoreText) {
        this.scoreText = scoreText;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g.create());
        g2.setPaint(new GradientPaint(0, 0, new java.awt.Color(28, 31, 38), 0, getHeight(), Theme.BACKGROUND));
        g2.fillRect(0, 0, getWidth(), getHeight());
        g2.setColor(Theme.BORDER);
        g2.drawLine(0, 0, getWidth(), 0);

        paintInfoBox(g2, 12, 12, 168, 34, "POZIOM:", levelText);
        paintInfoBox(g2, 12, 54, 168, 34, "WYNIK:", scoreText);

        // logo
        int lx = 852;
        int ly = 54;
        Theme.paintBox(g2, lx, ly, 160, 34);
        g2.setFont(Theme.font(Font.BOLD, 16));
        g2.setColor(Theme.ACCENT);
        g2.drawString("♠", lx + 12, ly + 23);
        g2.setColor(Theme.TEXT);
        g2.setFont(Theme.font(Font.BOLD, 11));
        g2.drawString("POKEROWY", lx + 32, ly + 15);
        g2.setColor(Theme.GOLD);
        g2.drawString("ANALITYK", lx + 32, ly + 28);
        g2.dispose();
    }

    private static void paintInfoBox(Graphics2D g2, int x, int y, int w, int h, String label, String value) {
        Theme.paintBox(g2, x, y, w, h);
        g2.setFont(Theme.font(Font.PLAIN, 12));
        g2.setColor(Theme.TEXT_DIM);
        g2.drawString(label, x + 10, y + 22);
        g2.setFont(Theme.font(Font.BOLD, 14));
        g2.setColor(Theme.TEXT);
        g2.drawString(value, x + 74, y + 22);
    }
}
