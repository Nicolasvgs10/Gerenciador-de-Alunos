package view.componentes;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.*;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

/**
 * JTextField arredondado, com texto de exemplo (placeholder) quando está vazio,
 * borda colorida no foco e vermelha quando tem erro.
 * O erro some sozinho quando o usuário começa a digitar.
 */
public class Campo extends JTextField {

    private String placeholder;
    private Icon icone;

    public Campo(String placeholder) {
        this.placeholder = placeholder;
        setOpaque(false);
        setFont(Tema.NORMAL);
        setForeground(Tema.TEXTO);
        setSelectionColor(new Color(199, 210, 254));
        setBorder(new BordaCampo());
        addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { repaint(); }
            @Override public void focusLost(FocusEvent e) { repaint(); }
        });
        getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { BordaCampo.setErro(Campo.this, false); }
            @Override public void removeUpdate(DocumentEvent e) { }
            @Override public void changedUpdate(DocumentEvent e) { }
        });
    }

    /** Ícone à esquerda (ex.: lupa no campo de pesquisa). */
    public Campo comIcone(Icone.Tipo tipo) {
        icone = new Icone(tipo, 16, Tema.TEXTO_SUAVE);
        setBorder(new BordaCampo(new Insets(10, 38, 10, 14)));
        return this;
    }

    /** Só deixa digitar números e formata como dd/mm/aaaa automaticamente. */
    public Campo comMascaraData() {
        ((AbstractDocument) getDocument()).setDocumentFilter(new FiltroData());
        return this;
    }

    /**
     * Formata a data enquanto o usuário digita (só números, barras automáticas),
     * mantendo o cursor no mesmo lugar, inclusive ao editar no meio da data.
     */
    private class FiltroData extends DocumentFilter {
        @Override
        public void insertString(FilterBypass fb, int off, String s, AttributeSet a) throws BadLocationException {
            replace(fb, off, 0, s, a);
        }

        @Override
        public void replace(FilterBypass fb, int off, int len, String s, AttributeSet a) throws BadLocationException {
            String atual = fb.getDocument().getText(0, fb.getDocument().getLength());
            String texto = s == null ? "" : s;
            String novo = atual.substring(0, off) + texto + atual.substring(off + len);
            aplicar(fb, novo, off + texto.length(), a);
        }

        @Override
        public void remove(FilterBypass fb, int off, int len) throws BadLocationException {
            String atual = fb.getDocument().getText(0, fb.getDocument().getLength());
            // apagar só a barra (Backspace logo depois dela) apaga o número que vem antes
            if (off > 0 && atual.substring(off, off + len).matches("/+")) {
                off--;
                len++;
            }
            aplicar(fb, atual.substring(0, off) + atual.substring(off + len), off, null);
        }

        /** Reescreve o campo já formatado e devolve o cursor para depois dos mesmos dígitos. */
        private void aplicar(FilterBypass fb, String novo, int cursor, AttributeSet a) throws BadLocationException {
            String digitos = novo.replaceAll("\\D", "");
            if (digitos.length() > 8) {          // data já completa: ignora o dígito a mais
                Toolkit.getDefaultToolkit().beep();
                return;
            }
            int digitosAntesDoCursor = novo.substring(0, Math.min(cursor, novo.length())).replaceAll("\\D", "").length();
            StringBuilder f = new StringBuilder();
            for (int i = 0; i < digitos.length(); i++) {
                if (i == 2 || i == 4) f.append('/');
                f.append(digitos.charAt(i));
            }
            super.replace(fb, 0, fb.getDocument().getLength(), f.toString(), a);
            int pos = 0;
            for (int contados = 0; pos < f.length() && contados < digitosAntesDoCursor; pos++) {
                if (Character.isDigit(f.charAt(pos))) contados++;
            }
            setCaretPosition(pos);
        }
    }

    public void setPlaceholder(String texto) {
        placeholder = texto;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        BordaCampo.pintarFundo(g, this);
        super.paintComponent(g);
        Graphics2D g2 = Tema.suave(g);
        if (icone != null) {
            icone.paintIcon(this, g2, 14, (getHeight() - 16) / 2);
        }
        if (getText().isEmpty() && placeholder != null) {
            g2.setColor(new Color(156, 163, 175));
            g2.setFont(getFont());
            Insets in = getInsets();
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(placeholder, in.left, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
        }
        g2.dispose();
    }
}
