package pokeranalityk.gui;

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
public class PrzyciskPokerowy extends JButton {

    private static final long serialVersionUID = 1L;

    private Color kolorBazowy;
    private boolean najechany;
    private boolean zaznaczony;
    private String podpis;

    /**
     * Tworzy przycisk o podanym kolorze i rozmiarze czcionki.
     * @param tekst napis
     * @param kolorBazowy kolor tła
     * @param rozmiarCzcionki rozmiar czcionki
     */
    public PrzyciskPokerowy(String tekst, Color kolorBazowy, float rozmiarCzcionki) {
        super(tekst);
        this.kolorBazowy = kolorBazowy;
        setFont(Motyw.czcionka(java.awt.Font.BOLD, rozmiarCzcionki));
        setForeground(Motyw.TEKST);
        setFocusPainted(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                najechany = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                najechany = false;
                repaint();
            }
        });
    }

    /**
     * Tworzy przycisk o stałym rozmiarze.
     * @param tekst napis
     * @param kolorBazowy kolor tła
     * @param rozmiarCzcionki rozmiar czcionki
     * @param w szerokość w pikselach
     * @param h wysokość w pikselach
     */
    public PrzyciskPokerowy(String tekst, Color kolorBazowy, float rozmiarCzcionki, int w, int h) {
        this(tekst, kolorBazowy, rozmiarCzcionki);
        Dimension d = new Dimension(w, h);
        setPreferredSize(d);
        setMinimumSize(d);
        setMaximumSize(d);
    }

    /** Ustawia kolor tła przycisku. */
    public void setKolorBazowy(Color kolorBazowy) {
        this.kolorBazowy = kolorBazowy;
        repaint();
    }

    /** Zaznacza lub odznacza przycisk. */
    @Override
    public void setSelected(boolean zaznaczony) {
        this.zaznaczony = zaznaczony;
        repaint();
    }

    /** Sprawdza, czy przycisk jest zaznaczony (złota ramka). */
    @Override
    public boolean isSelected() {
        return zaznaczony;
    }

    /** Drugi, mniejszy wiersz tekstu (np. kwota przy CALL). */
    public void setPodpis(String podpis) {
        this.podpis = podpis;
        repaint();
    }

    /** Rysuje komponent (Java2D). */
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Motyw.wygladz(g.create());
        int w = getWidth();
        int h = getHeight();
        Color c = kolorBazowy;
        if (!isEnabled()) {
            c = new Color(55, 58, 66);
        } else if (getModel().isPressed()) {
            c = c.darker();
        } else if (najechany || zaznaczony) {
            c = c.brighter();
        }
        g2.setPaint(new GradientPaint(0, 0, c.brighter(), 0, h, c.darker()));
        int arc = Math.min(14, h / 2);
        g2.fillRoundRect(0, 0, w - 1, h - 1, arc, arc);
        g2.setColor(zaznaczony ? Motyw.ZLOTY : Motyw.zPrzezroczystoscia(Color.WHITE, isEnabled() ? 70 : 25));
        g2.drawRoundRect(0, 0, w - 1, h - 1, arc, arc);
        if (zaznaczony) {
            g2.drawRoundRect(1, 1, w - 3, h - 3, arc, arc);
        }

        g2.setColor(isEnabled() ? getForeground() : Motyw.TEKST_PRZYGASZONY);
        g2.setFont(getFont());
        FontMetrics fm = g2.getFontMetrics();
        String tekst = getText();
        if (podpis == null) {
            int tx = (w - fm.stringWidth(tekst)) / 2;
            int ty = (h - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(tekst, tx, ty);
        } else {
            java.awt.Font mala = getFont().deriveFont(java.awt.Font.PLAIN, getFont().getSize2D() * 0.62f);
            FontMetrics fs = g2.getFontMetrics(mala);
            int suma = fm.getHeight() + fs.getHeight() - 4;
            int ty = (h - suma) / 2 + fm.getAscent();
            g2.drawString(tekst, (w - fm.stringWidth(tekst)) / 2, ty);
            g2.setFont(mala);
            g2.drawString(podpis, (w - fs.stringWidth(podpis)) / 2, ty + fs.getHeight() - 2);
        }
        g2.dispose();
    }
}
