package view.componentes;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

/**
 * JTextArea já dentro do JScrollPane (Aula 08: "sempre acompanhado de um JScrollPane"),
 * com o mesmo visual dos campos e um texto de exemplo quando está vazio.
 */
public class AreaTexto extends JScrollPane {

    private final JTextArea area;
    private final String placeholder;

    public AreaTexto(int linhas, String placeholder) {
        this.placeholder = placeholder;
        area = new JTextArea(linhas, 20) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty()) {
                    Graphics2D g2 = Tema.suave(g);
                    g2.setColor(new Color(156, 163, 175));
                    g2.setFont(getFont());
                    g2.drawString(AreaTexto.this.placeholder, getInsets().left, getInsets().top + g2.getFontMetrics().getAscent());
                    g2.dispose();
                }
            }
        };
        area.setFont(Tema.NORMAL);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(BorderFactory.createEmptyBorder(2, 2, 2, 2));
        area.setSelectionColor(new Color(199, 210, 254));
        setViewportView(area);
        setBorder(new BordaCampo(new Insets(8, 10, 8, 6)));
        setOpaque(false);
        getViewport().setBackground(Color.WHITE);
        getVerticalScrollBar().setUI(new Rolagem.BarraModerna());
        getVerticalScrollBar().setPreferredSize(new Dimension(8, 0));
        setHorizontalScrollBarPolicy(HORIZONTAL_SCROLLBAR_NEVER);

        area.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { AreaTexto.this.repaint(); }
            @Override public void focusLost(FocusEvent e) { AreaTexto.this.repaint(); }
        });
        area.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { BordaCampo.setErro(AreaTexto.this, false); }
            @Override public void removeUpdate(DocumentEvent e) { }
            @Override public void changedUpdate(DocumentEvent e) { }
        });
    }

    public String getTexto() { return area.getText(); }
    public void setTexto(String t) { area.setText(t); }

    @Override
    public void requestFocus() { area.requestFocus(); }
}
