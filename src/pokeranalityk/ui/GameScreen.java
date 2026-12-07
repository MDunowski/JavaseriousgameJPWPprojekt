package pokeranalityk.ui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JFileChooser;
import javax.swing.JMenu;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JRadioButtonMenuItem;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.Timer;

import pokeranalityk.io.ProgressStore;
import pokeranalityk.io.StatsExporter;
import pokeranalityk.logic.DecisionResult;
import pokeranalityk.logic.GameSession;
import pokeranalityk.logic.Grade;
import pokeranalityk.logic.Scenario;
import pokeranalityk.model.Action;
import pokeranalityk.model.Decision;
import pokeranalityk.model.Difficulty;
import pokeranalityk.model.Opponent;
import pokeranalityk.model.Street;

/**
 * Ekran rozgrywki: stół w środku, panele informacyjne po bokach, pasek
 * decyzji na dole. Steruje przebiegiem: scenariusz → analiza → decyzja w
 * limicie czasu → ocena EV i wskazówka → kolejne rozdanie.
 */
public class GameScreen extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final int SIDE_W = 176;

    private final MainFrame frame;
    private final ProgressStore progress;

    private final TablePanel table = new TablePanel() {
        private static final long serialVersionUID = 1L;

        @Override
        public void doLayout() {
            overlay.setBounds(16, 34, getWidth() - 32, getHeight() - 196);
        }
    };
    private final FeedbackOverlay overlay = new FeedbackOverlay();
    private final BottomBar bottom = new BottomBar();
    private final InfoList actions = new InfoList();
    private final InfoList info = new InfoList();
    private final InfoList villainStats = new InfoList();
    private final TimerDisplay timerDisplay = new TimerDisplay();
    private final HistoryList history = new HistoryList();
    private final JTextArea notes = new JTextArea();

    private final Timer clock;
    private GameSession session;
    private Scenario scenario;
    private boolean waitingForDecision;
    private long segmentStart;
    private double elapsedBefore;

    public GameScreen(MainFrame frame, ProgressStore progress) {
        super(new BorderLayout());
        this.frame = frame;
        this.progress = progress;
        setBackground(Theme.BACKGROUND);

        add(buildLeft(), BorderLayout.WEST);
        add(buildRight(), BorderLayout.EAST);
        add(table, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
        table.add(overlay);
        overlay.setVisible(false);

        clock = new Timer(100, new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                tick();
            }
        });

        wireButtons();
    }

    private JPanel buildLeft() {
        JPanel p = column();
        p.add(new SectionPanel("AKCJE", actions, 196));
        p.add(Box.createVerticalStrut(8));
        p.add(new SectionPanel("INFORMACJE", info, 172));
        p.add(Box.createVerticalStrut(8));

        notes.setLineWrap(true);
        notes.setWrapStyleWord(true);
        notes.setBackground(Theme.PANEL_LIGHT);
        notes.setForeground(Theme.TEXT);
        notes.setCaretColor(Theme.TEXT);
        notes.setFont(Theme.font(Font.PLAIN, 12));
        notes.setBorder(BorderFactory.createEmptyBorder(4, 5, 4, 5));
        JScrollPane sp = new JScrollPane(notes);
        sp.setBorder(BorderFactory.createEmptyBorder());
        p.add(new SectionPanel("NOTATKI", sp, 0));
        return p;
    }

    private JPanel buildRight() {
        JPanel p = column();
        p.add(new SectionPanel("CZAS", timerDisplay, 104));
        p.add(Box.createVerticalStrut(8));
        p.add(new SectionPanel("STATYSTYKI PRZECIWNIKA", villainStats, 168));
        p.add(Box.createVerticalStrut(8));
        p.add(new SectionPanel("HISTORIA", history, 0));
        return p;
    }

    private static JPanel column() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(10, 8, 10, 8));
        p.setPreferredSize(new Dimension(SIDE_W, 600));
        return p;
    }

    private void wireButtons() {
        bottom.call.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                decide(Action.CALL, 0);
            }
        });
        bottom.fold.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                decide(Action.FOLD, 0);
            }
        });
        bottom.raise.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (scenario != null) {
                    decide(Action.RAISE, raiseAmount(bottom.getSelectedMultiplier()));
                }
            }
        });
        bottom.custom.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                askCustomRaise();
            }
        });
        bottom.addPropertyChangeListener("raiseSize", new PropertyChangeListener() {
            public void propertyChange(PropertyChangeEvent evt) {
                updateRaiseLabel();
            }
        });
        bottom.menu.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                showMenu((Component) e.getSource());
            }
        });
        overlay.onNext(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                nextHand();
            }
        });
        overlay.onSummary(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                endSession();
            }
        });
    }

    // ------------------------------------------------------------------ przebieg gry

    public void startSession(Difficulty difficulty) {
        session = new GameSession(difficulty);
        history.clear();
        notes.setText("");
        bottom.setLevelText(difficulty.getLevel() + " – " + difficulty.getLabel());
        bottom.setScoreText("0");
        nextHand();
    }

    public boolean hasActiveSession() {
        return session != null && session.getStats().getHands() > 0;
    }

    private void nextHand() {
        overlay.setVisible(false);
        scenario = session.nextScenario();
        Difficulty d = session.getDifficulty();
        String eqText = d.isShowEquity() ? pct(scenario.getAnalysis().getEquityVsRange()) : "?";
        table.setScenario(scenario, eqText);
        refreshPanels();
        updateRaiseLabel();
        bottom.call.setSubText(String.valueOf(scenario.getBet()));
        bottom.setDecisionEnabled(true);
        waitingForDecision = true;
        elapsedBefore = 0;
        segmentStart = System.nanoTime();
        clock.start();
        tick();
    }

    private void tick() {
        if (session == null) {
            return;
        }
        double limit = session.getDifficulty().getTimeLimitSeconds();
        double remaining = limit - elapsed();
        timerDisplay.update(remaining, limit, waitingForDecision);
        if (waitingForDecision && remaining <= 0) {
            finishDecision(new Decision(Action.FOLD, 0, limit, true));
        }
    }

    private double elapsed() {
        if (!clock.isRunning()) {
            return elapsedBefore;
        }
        return elapsedBefore + (System.nanoTime() - segmentStart) / 1e9;
    }

    /** Wstrzymanie stopera na czas okien dialogowych. */
    private void pauseClock() {
        if (clock.isRunning()) {
            elapsedBefore = elapsed();
            clock.stop();
        }
    }

    private void resumeClock() {
        if (waitingForDecision && !clock.isRunning()) {
            segmentStart = System.nanoTime();
            clock.start();
        }
    }

    private void decide(Action action, int raiseTo) {
        if (!waitingForDecision) {
            return;
        }
        double used = elapsed();
        finishDecision(new Decision(action, raiseTo, used, false));
    }

    private void finishDecision(Decision d) {
        waitingForDecision = false;
        clock.stop();
        elapsedBefore = d.getSecondsUsed();
        bottom.setDecisionEnabled(false);
        DecisionResult r = session.evaluate(d);
        progress.recordDecision(r);
        if (r.getGrade() == Grade.OPTIMAL || r.getGrade() == Grade.ACCEPTABLE) {
            frame.getSound().playRight();
        } else {
            frame.getSound().playWrong();
        }
        history.add(r);
        bottom.setScoreText(String.valueOf(session.getStats().getScore()));
        table.setRevealVillain(true);
        table.setHeroEquityText(pct(scenario.getAnalysis().getEquityVsRange()));
        timerDisplay.update(session.getDifficulty().getTimeLimitSeconds() - d.getSecondsUsed(),
                session.getDifficulty().getTimeLimitSeconds(), false);
        refreshPanels();
        overlay.show(r);
        table.doLayout();
        overlay.getNextButton().requestFocusInWindow();
    }

    private int raiseAmount(double multiplier) {
        int amount = 5 * (int) Math.round(scenario.getBet() * multiplier / 5.0);
        return Math.min(amount, scenario.getHeroStack());
    }

    private void updateRaiseLabel() {
        if (scenario != null) {
            bottom.raise.setSubText("do " + raiseAmount(bottom.getSelectedMultiplier()));
        }
    }

    private void askCustomRaise() {
        if (!waitingForDecision) {
            return;
        }
        pauseClock();
        int min = scenario.getMinRaise();
        int max = scenario.getHeroStack();
        String input = JOptionPane.showInputDialog(this,
                "Podbij do kwoty (" + min + " – " + max + "):", "Własna kwota przebicia",
                JOptionPane.QUESTION_MESSAGE);
        resumeClock();
        if (input == null || !waitingForDecision) {
            return;
        }
        try {
            int amount = Integer.parseInt(input.trim());
            if (amount < min || amount > max) {
                throw new NumberFormatException();
            }
            decide(Action.RAISE, amount);
        } catch (NumberFormatException ex) {
            pauseClock();
            JOptionPane.showMessageDialog(this, "Podaj liczbę całkowitą z przedziału " + min + " – " + max + ".",
                    "Nieprawidłowa kwota", JOptionPane.WARNING_MESSAGE);
            resumeClock();
        }
    }

    // ------------------------------------------------------------------ panele

    private void refreshPanels() {
        Difficulty d = session.getDifficulty();
        Street street = scenario.getStreet();

        actions.clear();
        Street[] streets = Street.values();
        for (int i = 0; i < streets.length; i++) {
            boolean current = streets[i] == street;
            actions.add(streets[i].getLabel(), null,
                    streets[i].ordinal() <= street.ordinal() ? Theme.TEXT : Theme.TEXT_DIM, current);
        }
        List<String> log = scenario.getActionLog();
        for (int i = Math.max(0, log.size() - 4); i < log.size(); i++) {
            actions.add("› " + shorten(log.get(i)), null, Theme.TEXT_DIM, false);
        }

        info.clear();
        info.add("Rozdanie:", "#" + scenario.getHandNumber());
        info.add("Ulica:", street.getLabel());
        info.add("Pula:", String.valueOf(scenario.getPotWithBet()), Theme.GOLD, false);
        info.add("Do sprawdzenia:", String.valueOf(scenario.getBet()));
        info.add("Twoje żetony:", String.valueOf(scenario.getHeroStack()));
        info.add("Graczy:", scenario.getActivePlayers() + " / 6");
        boolean reveal = !waitingForDecision;
        info.add("Pot odds:", d.isShowPotOdds() || reveal ? pct(scenario.getRequiredEquity()) : "?",
                Theme.GOLD, false);
        info.add("Seria:", String.valueOf(session.getStats().getStreak()));

        Opponent v = scenario.getVillain();
        villainStats.clear();
        villainStats.add(v.getName(), null, Theme.ACCENT, false);
        villainStats.add("VPIP:", v.getVpip() + "%");
        villainStats.add("PFR:", v.getPfr() + "%");
        villainStats.add("3-BET:", v.getThreeBet() + "%");
        villainStats.add("AF:", String.valueOf(v.getAf()));
        villainStats.add("WTSD:", v.getWtsd() + "%");
        String type = d == Difficulty.EASY || reveal ? shortType(v) : "?";
        villainStats.add("Typ:", type, Theme.GOLD, false);
    }

    private static String shortType(Opponent v) {
        String label = v.getType().getLabel();
        int p = label.indexOf(" (");
        return p > 0 ? label.substring(0, p) : label;
    }

    private static String shorten(String s) {
        return s.length() > 24 ? s.substring(0, 23) + "…" : s;
    }

    static String pct(double v) {
        return String.format(Locale.US, "%.1f%%", v * 100);
    }

    // ------------------------------------------------------------------ menu

    private void showMenu(Component anchor) {
        JPopupMenu popup = new JPopupMenu();
        JMenu level = new JMenu("Poziom trudności (nowa sesja)");
        Difficulty[] all = Difficulty.values();
        for (int i = 0; i < all.length; i++) {
            final Difficulty d = all[i];
            JRadioButtonMenuItem item = new JRadioButtonMenuItem(d.getLevel() + ". " + d.getLabel() + " – "
                    + d.getTimeLimitSeconds() + " s");
            item.setSelected(session != null && session.getDifficulty() == d);
            item.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    changeDifficulty(d);
                }
            });
            level.add(item);
        }
        popup.add(level);
        popup.add(item("Pobierz statystyki (zapis do pliku)", new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                pauseClock();
                exportStats();
                resumeClock();
            }
        }));
        final javax.swing.JCheckBoxMenuItem soundItem = new javax.swing.JCheckBoxMenuItem("Dźwięk",
                frame.getSound().isEnabled());
        soundItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                frame.getSound().setEnabled(soundItem.isSelected());
            }
        });
        popup.add(soundItem);
        popup.add(item("Jak grać?", new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                pauseClock();
                HelpTexts.showHowToPlay(GameScreen.this);
                resumeClock();
            }
        }));
        popup.addSeparator();
        popup.add(item("Zakończ sesję (podsumowanie)", new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                endSession();
            }
        }));
        popup.add(item("Wyjście z gry", new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                frame.exitApplication();
            }
        }));
        popup.show(anchor, 0, -popup.getPreferredSize().height - 4);
    }

    private static JMenuItem item(String text, ActionListener l) {
        JMenuItem it = new JMenuItem(text);
        it.addActionListener(l);
        return it;
    }

    private void changeDifficulty(Difficulty d) {
        if (session != null && session.getDifficulty() == d) {
            return;
        }
        pauseClock();
        if (hasActiveSession()) {
            int ok = JOptionPane.showConfirmDialog(this,
                    "Zmiana poziomu rozpocznie nową sesję. Bieżąca sesja zostanie zapisana. Kontynuować?",
                    "Poziom trudności", JOptionPane.YES_NO_OPTION);
            if (ok != JOptionPane.YES_OPTION) {
                resumeClock();
                return;
            }
            progress.recordSessionEnd(session.getStats());
        }
        clock.stop();
        frame.setDifficulty(d);
        startSession(d);
    }

    private void exportStats() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Zapisz statystyki");
        chooser.setSelectedFile(new File(StatsExporter.defaultFileName()));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File f = chooser.getSelectedFile();
        try {
            StatsExporter.export(f, session.getStats(), session.getDifficulty(), progress);
            JOptionPane.showMessageDialog(this, "Zapisano statystyki do pliku:\n" + f.getAbsolutePath(),
                    "Statystyki", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Nie udało się zapisać pliku:\n" + ex.getMessage(), "Błąd",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Kończy sesję: zatrzymuje stoper, zapisuje postępy i pokazuje podsumowanie. */
    public void endSession() {
        clock.stop();
        waitingForDecision = false;
        bottom.setDecisionEnabled(false);
        if (session == null) {
            frame.showMenu();
            return;
        }
        progress.recordSessionEnd(session.getStats());
        while (true) {
            String html = HelpTexts.summaryHtml(session.getStats(), session.getDifficulty(), progress);
            int choice = InfoDialog.show(this, "Podsumowanie sesji", html,
                    new String[] {"Zapisz do pliku", "Menu główne", "Nowa sesja"}, 560, 520);
            if (choice == 0) {
                exportStats();
                continue;
            }
            if (choice == 2) {
                startSession(session.getDifficulty());
            } else {
                session = null;
                frame.showMenu();
            }
            return;
        }
    }

    /** Wywoływane przy zamykaniu okna. */
    public void saveOnExit() {
        if (session != null && session.getStats().getHands() > 0) {
            progress.recordSessionEnd(session.getStats());
            session = null;
        }
        clock.stop();
    }
}
