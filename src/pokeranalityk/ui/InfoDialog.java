package pokeranalityk.ui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JEditorPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;

/** Modalne okno w ciemnym motywie z treścią HTML i zestawem przycisków. */
public final class InfoDialog {

    private InfoDialog() {
    }

    /** @return indeks klikniętego przycisku lub -1 po zamknięciu okna */
    public static int show(Component parent, String title, String html, String[] buttons, int width,
                           int height) {
        Window owner = parent == null ? null : SwingUtilities.getWindowAncestor(parent);
        final JDialog dialog = new JDialog(owner, title, java.awt.Dialog.ModalityType.APPLICATION_MODAL);
        final int[] result = {-1};

        JPanel root = new JPanel(new BorderLayout(0, 10));
        root.setBackground(Theme.PANEL);
        root.setBorder(BorderFactory.createEmptyBorder(14, 16, 12, 16));

        JEditorPane text = new JEditorPane();
        text.setContentType("text/html");
        text.setEditable(false);
        text.setBackground(Theme.PANEL);
        text.setText("<html><body style='font-family:SansSerif; color:#E6E8EC; font-size:11px'>" + html
                + "</body></html>");
        text.setCaretPosition(0);
        JScrollPane scroll = new JScrollPane(text);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        scroll.getViewport().setBackground(Theme.PANEL);
        root.add(scroll, BorderLayout.CENTER);

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttonRow.setOpaque(false);
        for (int i = 0; i < buttons.length; i++) {
            final int idx = i;
            PokerButton b = new PokerButton(buttons[i], i == buttons.length - 1 ? Theme.ACCENT : Theme.PANEL_LIGHT,
                    13);
            b.setPreferredSize(new Dimension(Math.max(120, buttons[i].length() * 9 + 30), 36));
            b.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    result[0] = idx;
                    dialog.dispose();
                }
            });
            buttonRow.add(b);
        }
        root.add(buttonRow, BorderLayout.SOUTH);

        dialog.setContentPane(root);
        dialog.setSize(width, height);
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(owner);
        dialog.setVisible(true);
        return result[0];
    }
}
