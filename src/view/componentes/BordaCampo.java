package view.componentes;

import javax.swing.*;
import javax.swing.border.AbstractBorder;
import java.awt.*;

/**
 * Borda arredondada dos campos de texto e combos.
 *   - cinza: normal
 *   - roxa:  campo com o cursor (foco)
 *   - vermelha: campo com erro (FA01 "destacar o campo pendente")
 */
public class BordaCampo extends AbstractBorder {

    private static final String ERRO = "campo.erro";
    private final Insets margem;

    public BordaCampo() {
        this(new Insets(10, 14, 10, 14));
    }

    public BordaCampo(Insets margem) {
        this.margem = margem;
    }

    /** Liga/desliga o vermelho de erro em qualquer componente com esta borda. */
    public static void setErro(JComponent c, boolean erro) {
        c.putClientProperty(ERRO, erro);
        c.repaint();
    }

    public static boolean temErro(JComponent c) {
        return Boolean.TRUE.equals(c.getClientProperty(ERRO));
    }

    /** Pinta o fundo branco arredondado (os campos chamam isto no paintComponent). */
    public static void pintarFundo(Graphics g, JComponent c) {
        Graphics2D g2 = Tema.suave(g);
        g2.setColor(c.isEnabled() ? Color.WHITE : new Color(243, 244, 246));
        g2.fillRoundRect(0, 0, c.getWidth(), c.getHeight(), 12, 12);
        g2.dispose();
    }

    private static boolean focado(Component c) {
        if (c.hasFocus()) return true;
        if (c instanceof JScrollPane) {
            Component v = ((JScrollPane) c).getViewport().getView();
            return v != null && v.hasFocus();
        }
        if (c instanceof JComboBox) {
            return ((JComboBox<?>) c).isPopupVisible() || c.isFocusOwner();
        }
        return false;
    }

    @Override
    public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
        Graphics2D g2 = Tema.suave(g);
        boolean erro = c instanceof JComponent && temErro((JComponent) c);
        boolean foco = focado(c);
        if (erro || foco) {   // "anel" suave em volta
            g2.setColor(Tema.comAlfa(erro ? Tema.ERRO : Tema.PRIMARIA, 40));
            g2.setStroke(new BasicStroke(4f));
            g2.drawRoundRect(x + 1, y + 1, w - 3, h - 3, 12, 12);
        }
        g2.setStroke(new BasicStroke(1.3f));
        g2.setColor(erro ? Tema.ERRO : foco ? Tema.PRIMARIA : new Color(209, 213, 223));
        g2.drawRoundRect(x + 1, y + 1, w - 3, h - 3, 11, 11);
        g2.dispose();
    }

    @Override
    public Insets getBorderInsets(Component c) {
        return new Insets(margem.top, margem.left, margem.bottom, margem.right);
    }
}
