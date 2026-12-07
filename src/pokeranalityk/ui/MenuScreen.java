package pokeranalityk.ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.geom.Point2D;
import java.awt.geom.RoundRectangle2D;

import javax.swing.JPanel;

import pokeranalityk.model.Card;
import pokeranalityk.model.Difficulty;
import pokeranalityk.model.Suit;

/** Menu główne gry. */
public class MenuScreen extends JPanel {

    private static final long serialVersionUID = 1L;

    private final MainFrame frame;
    private final PokerButton levelButton;
    private final PokerButton musicButton;

    public MenuScreen(MainFrame mainFrame) {
        this.frame = mainFrame;
        setLayout(null);
        setBackground(Theme.BACKGROUND);

        int w = 300;
        int h = 50;
        int x = (1024 - w) / 2;
        int y = 330;

        PokerButton start = new PokerButton("ROZPOCZNIJ TRENING", Theme.ACCENT, 18);
        start.setBounds(x, y, w, h);
        start.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                frame.startGame();
            }
        });
        add(start);

        levelButton = new PokerButton("", Theme.PANEL_LIGHT, 15);
        levelButton.setBounds(x, y + 62, w, h);
        levelButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                Difficulty[] all = Difficulty.values();
                Difficulty next = all[(frame.getDifficulty().ordinal() + 1) % all.length];
                frame.setDifficulty(next);
            }
        });
        add(levelButton);

        PokerButton progress = new PokerButton("TWOJE POSTĘPY", Theme.PANEL_LIGHT, 15);
        progress.setBounds(x, y + 124, w, h);
        progress.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                frame.showProgress();
            }
        });
        add(progress);

        PokerButton help = new PokerButton("JAK GRAĆ?", Theme.PANEL_LIGHT, 15);
        help.setBounds(x, y + 186, w, h);
        help.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                HelpTexts.showHowToPlay(MenuScreen.this);
            }
        });
        add(help);

        PokerButton exit = new PokerButton("WYJŚCIE", Theme.PANEL_LIGHT, 15);
        exit.setBounds(x, y + 248, w, h);
        exit.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                frame.exitApplication();
            }
        });
        add(exit);
        musicButton = new PokerButton("", Theme.PANEL_LIGHT, 12);
        musicButton.setBounds(1024 - 160 - 16, 16, 160, 32);
        musicButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                frame.getMusic().setEnabled(!frame.getMusic().isEnabled());
                refreshMusicButton();
            }
        });
        add(musicButton);
        refreshDifficulty();
    }

    private void refreshMusicButton() {
        boolean on = frame.getMusic().isEnabled();
        musicButton.setText(on ? "\u266B  MUZYKA: WŁ" : "\u266B  MUZYKA: WYŁ");
        musicButton.setSelected(on);
    }

    public void refreshDifficulty() {
        Difficulty d = frame.getDifficulty();
        levelButton.setText("POZIOM: " + d.getLabel().toUpperCase() + "  \u25B8");
        refreshMusicButton();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = Theme.smooth(g.create());
        int w = getWidth();
        int h = getHeight();
        // stół w tle
        g2.setPaint(new RadialGradientPaint(new Point2D.Float(w / 2f, h / 2f), w * 0.55f,
                new float[] {0f, 1f}, new Color[] {new Color(24, 70, 52), Theme.BACKGROUND}));
        g2.fillRect(0, 0, w, h);
        g2.setColor(new Color(255, 255, 255, 14));
        g2.setStroke(new java.awt.BasicStroke(3f));
        g2.draw(new RoundRectangle2D.Float(90, 120, w - 180, h - 200, h - 200, h - 200));

        // karty dekoracyjne
        CardPainter.paintCard(g2, Card.of(14, Suit.SPADES), w / 2 - 70, 56, 64, 90);
        CardPainter.paintCard(g2, Card.of(13, Suit.HEARTS), w / 2 + 6, 56, 64, 90);

        g2.setFont(Theme.font(Font.BOLD, 46));
        g2.setColor(Theme.TEXT);
        TablePanel.drawCentered(g2, "POKEROWY ANALITYK", w / 2, 196);
        g2.setFont(Theme.font(Font.PLAIN, 17));
        g2.setColor(Theme.GOLD);
        TablePanel.drawCentered(g2, "Poligon doświadczalny Texas Hold'em", w / 2, 240);
        g2.setFont(Theme.font(Font.PLAIN, 13));
        g2.setColor(Theme.TEXT_DIM);
        TablePanel.drawCentered(g2, "Trenuj szacowanie equity, pot odds i decyzje według EV", w / 2, 268);
        TablePanel.drawCentered(g2, frame.getDifficulty().getDescription(), w / 2, 300);

        g2.setFont(Theme.font(Font.PLAIN, 11));
        g2.setColor(new Color(120, 126, 138));
        TablePanel.drawCentered(g2, "Michał Dunowski, s203152, EiT 2A · Języki programowania wysokiego poziomu",
                w / 2, h - 18);
        g2.dispose();
    }
}
