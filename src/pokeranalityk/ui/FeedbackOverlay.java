package pokeranalityk.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.ActionListener;
import java.util.List;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.JEditorPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

import pokeranalityk.logic.Analysis;
import pokeranalityk.logic.DecisionResult;
import pokeranalityk.logic.RaiseOption;
import pokeranalityk.logic.Scenario;
import pokeranalityk.model.Action;
import pokeranalityk.model.Card;

/** Nakładka na stół z oceną decyzji, tabelą EV i wskazówką edukacyjną. */
public class FeedbackOverlay extends JPanel {

    private static final long serialVersionUID = 1L;

    private final JEditorPane text = new JEditorPane();
    private final PokerButton next = new PokerButton("DALEJ  ▶", Theme.ACCENT, 15, 170, 38);
    private final PokerButton summary = new PokerButton("PODSUMOWANIE", Theme.PANEL_LIGHT, 13, 150, 38);
    private Color accent = Theme.GOOD;

    public FeedbackOverlay() {
        super(new BorderLayout());
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(14, 18, 12, 18));

        text.setContentType("text/html");
        text.setEditable(false);
        text.setOpaque(false);
        text.setFocusable(false);
        text.putClientProperty(JEditorPane.HONOR_DISPLAY_PROPERTIES, Boolean.TRUE);
        JScrollPane scroll = new JScrollPane(text);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        add(scroll, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(summary);
        buttons.add(next);
        add(buttons, BorderLayout.SOUTH);
    }

    public void onNext(ActionListener l) {
        next.addActionListener(l);
    }

    public void onSummary(ActionListener l) {
        summary.addActionListener(l);
    }

    public PokerButton getNextButton() {
        return next;
    }

    public void show(DecisionResult r) {
        accent = HistoryList.color(r.getGrade());
        text.setText(buildHtml(r));
        text.setCaretPosition(0);
        setVisible(true);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g.create());
        g2.setColor(new Color(12, 14, 18, 240));
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
        g2.setColor(accent);
        g2.setStroke(new java.awt.BasicStroke(2f));
        g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 18, 18);
        g2.dispose();
    }

    private String buildHtml(DecisionResult r) {
        Scenario sc = r.getScenario();
        Analysis a = sc.getAnalysis();
        String color = hex(HistoryList.color(r.getGrade()));
        StringBuilder sb = new StringBuilder();
        sb.append("<html><body style='font-family:SansSerif; color:#E6E8EC; font-size:11px; margin:0'>");
        sb.append("<table width='100%' cellspacing='0' cellpadding='0'><tr><td>");
        sb.append("<span style='font-size:17px; color:").append(color).append("'><b>")
                .append(r.getGrade().getSymbol()).append(" ").append(r.getGrade().getLabel()).append("</b></span>");
        sb.append("</td><td align='right'><span style='font-size:15px; color:#F0C450'><b>+")
                .append(r.getPoints()).append(" pkt</b></span></td></tr></table>");

        sb.append("<div style='margin-top:4px'>Rozdanie #").append(sc.getHandNumber()).append(" · ")
                .append(sc.getStreet().getLabel()).append(" · Twoje karty: <b>")
                .append(cards(sc.getHeroCards())).append("</b>");
        if (sc.getBoard().length > 0) {
            sb.append(" · Stół: <b>").append(cards(sc.getBoard())).append("</b>");
        }
        sb.append(" · ").append(sc.getVillain().getName()).append(" miał: <b>")
                .append(cards(sc.getVillainCards())).append("</b></div>");

        sb.append(String.format(Locale.US,
                "<div style='margin-top:3px'>Twój ruch: <b>%s</b> (EV %+.1f, czas %.1f s) &nbsp;·&nbsp; "
                + "Najlepszy: <b style='color:#46C86E'>%s</b> (EV %+.1f)</div>",
                r.getDecision().describe(), r.getEvChosen(), r.getDecision().getSecondsUsed(),
                a.getBestActionLabel(), a.getBestEv()));

        // tabela EV
        sb.append("<table cellspacing='2' cellpadding='3' style='margin-top:6px'><tr>");
        evCell(sb, "FOLD", 0.0, r, null, a.getBestEv());
        evCell(sb, "CALL", a.getEvCall(), r, null, a.getBestEv());
        List<RaiseOption> raises = a.getRaiseOptions();
        for (int i = 0; i < raises.size(); i++) {
            RaiseOption o = raises.get(i);
            evCell(sb, "RAISE " + o.getLabel() + "<br>(" + o.getRaiseTo() + ")", o.getEv(), r, o, a.getBestEv());
        }
        sb.append("</tr></table>");

        sb.append("<ul style='margin-top:4px; margin-left:16px'>");
        List<String> hints = r.getHints();
        for (int i = 0; i < hints.size(); i++) {
            sb.append("<li style='margin-bottom:3px'>").append(escape(hints.get(i))).append("</li>");
        }
        sb.append("</ul>");
        sb.append("<div style='color:#969CA8; font-size:9px'>Model: EV liczone dla tej decyzji, bez dalszych "
                + "zakładów na kolejnych ulicach. Wynik pojedynczego rozdania to wariancja – oceniamy decyzję, nie wynik.</div>");
        sb.append("</body></html>");
        return sb.toString();
    }

    private static void evCell(StringBuilder sb, String label, double ev, DecisionResult r, RaiseOption o,
                               double best) {
        boolean chosen;
        Action act = r.getDecision().getAction();
        if (r.getDecision().isTimedOut()) {
            chosen = label.equals("FOLD");
        } else if (o != null) {
            chosen = act == Action.RAISE && r.getDecision().getRaiseTo() == o.getRaiseTo();
        } else {
            chosen = label.equals(act.getLabel());
        }
        boolean isBest = ev >= best - 0.05;
        String bg = isBest ? "#1E4A2E" : "#22262E";
        String border = chosen ? "#F0C450" : (isBest ? "#46C86E" : "#3A3F47");
        String evColor = ev > 0.05 ? "#46C86E" : (ev < -0.05 ? "#EB4646" : "#E6E8EC");
        sb.append("<td align='center' style='background:").append(bg).append("; border:2px solid ")
                .append(border).append("; padding:3px 6px'>");
        sb.append("<span style='font-size:9px; color:#C0C4CC'>").append(label).append("</span><br>");
        sb.append("<b style='color:").append(evColor).append("'>")
                .append(String.format(Locale.US, "%+.1f", ev)).append("</b>");
        if (o != null) {
            sb.append("<br><span style='font-size:8px; color:#969CA8'>fold ")
                    .append(Math.round(o.getFoldProbability() * 100)).append("%</span>");
        }
        sb.append("</td>");
    }

    private static String cards(int[] cards) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < cards.length; i++) {
            Card c = Card.of(cards[i]);
            if (i > 0) {
                sb.append(' ');
            }
            sb.append("<span style='color:").append(hex(lighten(c.getSuit().getColor()))).append("'>")
                    .append(Card.rankChar(c.getRank())).append(c.getSuit().getSymbol()).append("</span>");
        }
        return sb.toString();
    }

    private static Color lighten(Color c) {
        if (c.getRed() < 60 && c.getGreen() < 60 && c.getBlue() < 60) {
            return new Color(235, 235, 235);
        }
        return new Color(Math.min(255, c.getRed() + 60), Math.min(255, c.getGreen() + 60),
                Math.min(255, c.getBlue() + 60));
    }

    static String hex(Color c) {
        return String.format("#%02X%02X%02X", c.getRed(), c.getGreen(), c.getBlue());
    }

    private static String escape(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
