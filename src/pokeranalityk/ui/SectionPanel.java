package pokeranalityk.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JPanel;

/** Panel boczny z ramką i tytułem (AKCJE, INFORMACJE, CZAS, ...). */
public class SectionPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private final String title;

    public SectionPanel(String title, JComponent content, int height) {
        super(new BorderLayout());
        this.title = title;
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(24, 10, 8, 10));
        add(content, BorderLayout.CENTER);
        if (height > 0) {
            setPreferredSize(new Dimension(160, height));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g.create());
        Theme.paintBox(g2, 0, 0, getWidth(), getHeight());
        g2.setFont(Theme.font(Font.BOLD, 11));
        g2.setColor(Theme.TEXT_DIM);
        g2.drawString(title, 10, 16);
        g2.dispose();
    }
}
