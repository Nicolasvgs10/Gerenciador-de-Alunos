package view.componentes;

import javax.swing.*;
import java.awt.*;

/** Bolinha do JRadioButton: anel cinza desmarcado, anel roxo com miolo marcado. */
public class IconeRadio implements Icon {

    private static final int T = 18;

    @Override public int getIconWidth()  { return T; }
    @Override public int getIconHeight() { return T; }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        AbstractButton b = (AbstractButton) c;
        boolean marcado = b.isSelected();
        boolean hover = b.getModel().isRollover();
        Color cor = b.isEnabled() ? Tema.PRIMARIA : Tema.CINZA;
        Graphics2D g2 = Tema.suave(g);
        g2.setColor(Color.WHITE);
        g2.fillOval(x, y, T, T);
        g2.setStroke(new BasicStroke(marcado ? 2f : 1.5f));
        g2.setColor(marcado || hover ? cor : new Color(203, 208, 220));
        g2.drawOval(x + 1, y + 1, T - 2, T - 2);
        if (marcado) {
            g2.setColor(cor);
            g2.fillOval(x + 5, y + 5, T - 10, T - 10);
        }
        g2.dispose();
    }
}
