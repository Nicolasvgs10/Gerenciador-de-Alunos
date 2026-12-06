package view.componentes;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

/** JPasswordField com o mesmo visual do Campo. */
public class CampoSenha extends JPasswordField {

    private final String placeholder;
    private final char ocultar;

    public CampoSenha(String placeholder) {
        this.placeholder = placeholder;
        this.ocultar = '•';
        setEchoChar(ocultar);
        setOpaque(false);
        setFont(Tema.NORMAL);
        setBorder(new BordaCampo());
        addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { repaint(); }
            @Override public void focusLost(FocusEvent e) { repaint(); }
        });
        getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { BordaCampo.setErro(CampoSenha.this, false); }
            @Override public void removeUpdate(DocumentEvent e) { }
            @Override public void changedUpdate(DocumentEvent e) { }
        });
    }

    /** Mostra ou esconde as letras da senha. */
    public void setMostrar(boolean mostrar) {
        setEchoChar(mostrar ? (char) 0 : ocultar);
    }

    @Override
    protected void paintComponent(Graphics g) {
        BordaCampo.pintarFundo(g, this);
        super.paintComponent(g);
        if (getPassword().length == 0) {
            Graphics2D g2 = Tema.suave(g);
            g2.setColor(new Color(156, 163, 175));
            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(placeholder, getInsets().left, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }
    }
}
