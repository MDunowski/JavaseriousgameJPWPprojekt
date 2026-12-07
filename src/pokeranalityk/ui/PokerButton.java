package pokeranalityk.ui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.JButton;

/** Przycisk rysowany ręcznie: zaokrąglony, z gradientem i podświetleniem pod kursorem. */
public class PokerButton extends JButton {

    private static final long serialVersionUID = 1L;

    private Color base;
    private boolean hover;
    private boolean selected;
    private String subText;

    public PokerButton(String text, Color base, float fontSize) {
        super(text);
        this.base = base;
        setFont(Theme.font(java.awt.Font.BOLD, fontSize));
        setForeground(Theme.TEXT);
        setFocusPainted(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hover = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hover = false;
                repaint();
            }
        });
    }

    public PokerButton(String text, Color base, float fontSize, int w, int h) {
        this(text, base, fontSize);
        Dimension d = new Dimension(w, h);
        setPreferredSize(d);
        setMinimumSize(d);
        setMaximumSize(d);
    }

    public void setBaseColor(Color base) {
        this.base = base;
        repaint();
    }

    @Override
    public void setSelected(boolean selected) {
        this.selected = selected;
        repaint();
    }

    @Override
    public boolean isSelected() {
        return selected;
    }

    /** Drugi, mniejszy wiersz tekstu (np. kwota przy CALL). */
    public void setSubText(String subText) {
        this.subText = subText;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g.create());
        int w = getWidth();
        int h = getHeight();
        Color c = base;
        if (!isEnabled()) {
            c = new Color(55, 58, 66);
        } else if (getModel().isPressed()) {
            c = c.darker();
        } else if (hover || selected) {
            c = c.brighter();
        }
        g2.setPaint(new GradientPaint(0, 0, c.brighter(), 0, h, c.darker()));
        int arc = Math.min(14, h / 2);
        g2.fillRoundRect(0, 0, w - 1, h - 1, arc, arc);
        g2.setColor(selected ? Theme.GOLD : Theme.withAlpha(Color.WHITE, isEnabled() ? 70 : 25));
        g2.drawRoundRect(0, 0, w - 1, h - 1, arc, arc);
        if (selected) {
            g2.drawRoundRect(1, 1, w - 3, h - 3, arc, arc);
        }

        g2.setColor(isEnabled() ? getForeground() : Theme.TEXT_DIM);
        g2.setFont(getFont());
        FontMetrics fm = g2.getFontMetrics();
        String text = getText();
        if (subText == null) {
            int tx = (w - fm.stringWidth(text)) / 2;
            int ty = (h - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(text, tx, ty);
        } else {
            java.awt.Font small = getFont().deriveFont(java.awt.Font.PLAIN, getFont().getSize2D() * 0.62f);
            FontMetrics fs = g2.getFontMetrics(small);
            int total = fm.getHeight() + fs.getHeight() - 4;
            int ty = (h - total) / 2 + fm.getAscent();
            g2.drawString(text, (w - fm.stringWidth(text)) / 2, ty);
            g2.setFont(small);
            g2.drawString(subText, (w - fs.stringWidth(subText)) / 2, ty + fs.getHeight() - 2);
        }
        g2.dispose();
    }
}
