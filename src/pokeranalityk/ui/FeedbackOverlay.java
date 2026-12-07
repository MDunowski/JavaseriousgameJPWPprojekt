package pokeranalityk.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JEditorPane;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;

import pokeranalityk.logic.Analysis;
import pokeranalityk.logic.DecisionResult;
import pokeranalityk.logic.RaiseOption;
import pokeranalityk.logic.Scenario;
import pokeranalityk.model.Action;
import pokeranalityk.model.Card;

/**
 * Nakładka z oceną decyzji. Domyślnie pokazuje tylko to, co najważniejsze:
 * werdykt, pasek equity vs pot odds, EV opcji i jedno zdanie wyjaśnienia.
 * Pełna analiza jest dostępna pod przyciskiem "Szczegóły".
 */
public class FeedbackOverlay extends JPanel {

    private static final long serialVersionUID = 1L;

    private final JLabel verdict = new JLabel();
    private final JLabel points = new JLabel();
    private final JLabel moves = new JLabel();
    private final EquityBar bar = new EquityBar();
    private final JLabel evRow = new JLabel();
    private final JLabel why = new JLabel();
    private final JLabel villainCards = new JLabel();
    private final JEditorPane details = new JEditorPane();
    private final JScrollPane detailsScroll;
    private final PokerButton next = new PokerButton("DALEJ  ▶", Theme.ACCENT, 15, 160, 38);
    private final PokerButton summary = new PokerButton("ZAKOŃCZ SESJĘ", Theme.PANEL_LIGHT, 12, 140, 38);
    private final PokerButton more = new PokerButton("SZCZEGÓŁY ▾", Theme.PANEL_LIGHT, 12, 130, 38);
    private Color accent = Theme.GOOD;

    public FeedbackOverlay() {
        super(new BorderLayout(0, 8));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(16, 22, 14, 22));

        // nagłówek: werdykt + punkty
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        verdict.setFont(Theme.font(Font.BOLD, 24));
        points.setFont(Theme.font(Font.BOLD, 20));
        points.setForeground(Theme.GOLD);
        header.add(verdict, BorderLayout.WEST);
        header.add(points, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        moves.setFont(Theme.font(Font.PLAIN, 14));
        moves.setForeground(Theme.TEXT);
        why.setFont(Theme.font(Font.PLAIN, 14));
        why.setForeground(Theme.TEXT);
        villainCards.setFont(Theme.font(Font.PLAIN, 12));
        villainCards.setForeground(Theme.TEXT_DIM);
        addRow(body, moves, 12);
        addRow(body, bar, 12);
        addRow(body, evRow, 12);
        addRow(body, why, 8);
        addRow(body, villainCards, 8);

        details.setContentType("text/html");
        details.setEditable(false);
        details.setOpaque(false);
        details.setFocusable(false);
        detailsScroll = new JScrollPane(details);
        detailsScroll.setOpaque(false);
        detailsScroll.getViewport().setOpaque(false);
        detailsScroll.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER));
        detailsScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        detailsScroll.setVisible(false);
        body.add(detailsScroll);
        add(body, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new BorderLayout());
        buttons.setOpaque(false);
        JPanel leftButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        leftButtons.setOpaque(false);
        leftButtons.add(more);
        JPanel rightButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightButtons.setOpaque(false);
        rightButtons.add(summary);
        rightButtons.add(next);
        buttons.add(leftButtons, BorderLayout.WEST);
        buttons.add(rightButtons, BorderLayout.EAST);
        add(buttons, BorderLayout.SOUTH);

        more.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                setDetailsVisible(!detailsScroll.isVisible());
            }
        });
    }

    private static void addRow(JPanel body, javax.swing.JComponent c, int gapAfter) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(c);
        body.add(Box.createVerticalStrut(gapAfter));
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

    public boolean isExpanded() {
        return detailsScroll.isVisible();
    }

    /** Wysokość nakładki bez szczegółów – tyle, ile potrzebuje treść. */
    public int compactHeight(int width) {
        boolean was = detailsScroll.isVisible();
        detailsScroll.setVisible(false);
        int h = getPreferredSize().height;
        detailsScroll.setVisible(was);
        return h;
    }

    private void setDetailsVisible(boolean visible) {
        detailsScroll.setVisible(visible);
        more.setText(visible ? "UKRYJ \u25B4" : "SZCZEGÓŁY \u25BE");
        if (getParent() != null) {
            getParent().doLayout();
            getParent().repaint();
        }
        revalidate();
        repaint();
        scrollDetailsToTop();
    }

    private void scrollDetailsToTop() {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                details.setCaretPosition(0);
                detailsScroll.getVerticalScrollBar().setValue(0);
            }
        });
    }

    public void show(DecisionResult r) {
        Scenario sc = r.getScenario();
        Analysis a = sc.getAnalysis();
        accent = HistoryList.color(r.getGrade());

        verdict.setText(r.getGrade().getSymbol() + "  " + r.getGrade().getLabel());
        verdict.setForeground(accent);
        points.setText("+" + r.getPoints() + " pkt");

        moves.setText("<html>Twój ruch: <b>" + r.getDecision().describe() + "</b>"
                + " &nbsp;&nbsp;·&nbsp;&nbsp; Najlepszy: <b><font color='#46C86E'>" + a.getBestActionLabel()
                + "</font></b></html>");
        bar.setValues(a.getEquityVsRange(), a.getRequiredEquity());
        evRow.setText(evRowHtml(r));
        int width = Math.max(300, getWidth() - 72);
        why.setText("<html><div style='width:" + width + "px'><b>Dlaczego?</b> " + escape(r.getSummary())
                + "</div></html>");
        villainCards.setText("<html>" + sc.getVillain().getName() + " miał: " + cards(sc.getVillainCards())
                + " &nbsp;·&nbsp; Twoja ręka: " + escape(a.getHeroHandName()) + "</html>");
        details.setText(detailsHtml(r));

        setDetailsVisible(false);
        setVisible(true);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g.create());
        g2.setColor(new Color(12, 14, 18, 242));
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
        g2.setColor(accent);
        g2.setStroke(new java.awt.BasicStroke(2f));
        g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 18, 18);
        g2.dispose();
    }

    /** Tabelka EV: FOLD, CALL, najlepszy RAISE i (jeśli inny) wybrany RAISE. */
    private static String evRowHtml(DecisionResult r) {
        Analysis a = r.getScenario().getAnalysis();
        double best = a.getBestEv();
        StringBuilder sb = new StringBuilder("<html><table cellspacing='4' cellpadding='0'><tr>");
        evCell(sb, "FOLD", 0.0, isChosen(r, Action.FOLD, 0), best);
        evCell(sb, "CALL", a.getEvCall(), isChosen(r, Action.CALL, 0), best);
        RaiseOption bestRaise = a.getBestRaise();
        if (bestRaise != null) {
            evCell(sb, "RAISE " + bestRaise.getLabel(), bestRaise.getEv(),
                    isChosen(r, Action.RAISE, bestRaise.getRaiseTo()), best);
        }
        if (r.getDecision().getAction() == Action.RAISE && !r.getDecision().isTimedOut()
                && (bestRaise == null || bestRaise.getRaiseTo() != r.getDecision().getRaiseTo())) {
            evCell(sb, "TWÓJ RAISE", r.getEvChosen(), true, best);
        }
        sb.append("</tr></table></html>");
        return sb.toString();
    }

    private static boolean isChosen(DecisionResult r, Action action, int raiseTo) {
        if (r.getDecision().isTimedOut()) {
            return action == Action.FOLD;
        }
        if (r.getDecision().getAction() != action) {
            return false;
        }
        return action != Action.RAISE || r.getDecision().getRaiseTo() == raiseTo;
    }

    private static void evCell(StringBuilder sb, String label, double ev, boolean chosen, double best) {
        boolean isBest = ev >= best - 0.05;
        String bg = isBest ? "#1E4A2E" : "#22262E";
        String border = chosen ? "#F0C450" : (isBest ? "#46C86E" : "#3A3F47");
        String evColor = ev > 0.05 ? "#46C86E" : (ev < -0.05 ? "#EB4646" : "#E6E8EC");
        sb.append("<td align='center' width='92' bgcolor='").append(bg).append("' style='border:2px solid ")
                .append(border).append("; padding:4px'>");
        sb.append("<font size='2' color='#C0C4CC'>").append(label).append(chosen ? " ★" : "")
                .append("</font><br>");
        sb.append("<font size='4' color='").append(evColor).append("'><b>")
                .append(String.format(Locale.US, "%+.0f", ev)).append("</b></font>");
        sb.append("</td>");
    }

    private static String detailsHtml(DecisionResult r) {
        StringBuilder sb = new StringBuilder();
        sb.append("<html><body style='font-family:SansSerif; color:#E6E8EC; font-size:11px; margin:6px 0 0 0'>");
        sb.append("<ul style='margin-left:16px'>");
        List<String> hints = r.getHints();
        for (int i = 0; i < hints.size(); i++) {
            sb.append("<li style='margin-bottom:4px'>").append(escape(hints.get(i))).append("</li>");
        }
        sb.append("</ul>");
        Analysis a = r.getScenario().getAnalysis();
        List<RaiseOption> raises = a.getRaiseOptions();
        sb.append("<div style='color:#969CA8'>Wszystkie przebicia: ");
        for (int i = 0; i < raises.size(); i++) {
            RaiseOption o = raises.get(i);
            sb.append(i > 0 ? " · " : "").append(o.getLabel()).append(" (do ").append(o.getRaiseTo())
                    .append("): EV ").append(String.format(Locale.US, "%+.0f", o.getEv())).append(", fold ")
                    .append(Math.round(o.getFoldProbability() * 100)).append("%");
        }
        sb.append("</div></body></html>");
        return sb.toString();
    }

    private static String cards(int[] cards) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < cards.length; i++) {
            Card c = Card.of(cards[i]);
            sb.append(i > 0 ? " " : "").append("<b><font color='").append(hex(lighten(c.getSuit().getColor())))
                    .append("'>").append(Card.rankChar(c.getRank())).append(c.getSuit().getSymbol())
                    .append("</font></b>");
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
