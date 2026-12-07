package pokeranalityk.gui;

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
public final class OknoInformacji {

    private OknoInformacji() {
    }

    /** @return indeks klikniętego przycisku lub -1 po zamknięciu okna */
    public static int pokaz(Component rodzic, String tytul, String html, String[] przyciski, int width,
                           int height) {
        Window wlasciciel = rodzic == null ? null : SwingUtilities.getWindowAncestor(rodzic);
        final JDialog okno = new JDialog(wlasciciel, tytul, java.awt.Dialog.ModalityType.APPLICATION_MODAL);
        final int[] rezultat = {-1};

        JPanel korzen = new JPanel(new BorderLayout(0, 10));
        korzen.setBackground(Motyw.PANEL);
        korzen.setBorder(BorderFactory.createEmptyBorder(14, 16, 12, 16));

        JEditorPane tekst = new JEditorPane();
        tekst.setContentType("text/html");
        tekst.setEditable(false);
        tekst.setBackground(Motyw.PANEL);
        tekst.setText("<html><body style='font-family:SansSerif; color:#E6E8EC; font-size:11px'>" + html
                + "</body></html>");
        tekst.setCaretPosition(0);
        JScrollPane przewijanie = new JScrollPane(tekst);
        przewijanie.setBorder(BorderFactory.createLineBorder(Motyw.RAMKA));
        przewijanie.getViewport().setBackground(Motyw.PANEL);
        korzen.add(przewijanie, BorderLayout.CENTER);

        JPanel wierszPrzyciskow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        wierszPrzyciskow.setOpaque(false);
        for (int i = 0; i < przyciski.length; i++) {
            final int idx = i;
            PrzyciskPokerowy b = new PrzyciskPokerowy(przyciski[i], i == przyciski.length - 1 ? Motyw.AKCENT : Motyw.PANEL_JASNY,
                    13);
            b.setPreferredSize(new Dimension(Math.max(120, przyciski[i].length() * 9 + 30), 36));
            b.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    rezultat[0] = idx;
                    okno.dispose();
                }
            });
            wierszPrzyciskow.add(b);
        }
        korzen.add(wierszPrzyciskow, BorderLayout.SOUTH);

        okno.setContentPane(korzen);
        okno.setSize(width, height);
        okno.setResizable(false);
        okno.setLocationRelativeTo(wlasciciel);
        okno.setVisible(true);
        return rezultat[0];
    }
}
