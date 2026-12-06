package view.componentes;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Path2D;

/** Caixinha arredondada do JCheckBox: branca desmarcada, roxa com ✓ marcada. */
public class IconeCheck implements Icon {

    private static final int T = 18;

    @Override public int getIconWidth()  { return T; }
    @Override public int getIconHeight() { return T; }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        AbstractButton b = (AbstractButton) c;
        boolean marcado = b.isSelected();
        boolean hover = b.getModel().isRollover();
        Graphics2D g2 = Tema.suave(g);
        if (marcado) {
            g2.setColor(b.isEnabled() ? Tema.PRIMARIA : Tema.CINZA);
            g2.fillRoundRect(x, y, T, T, 7, 7);
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            Path2D v = new Path2D.Double();
            v.moveTo(x + 4.5, y + 9.5);
            v.lineTo(x + 7.8, y + 12.6);
            v.lineTo(x + 13.5, y + 5.8);
            g2.draw(v);
        } else {
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(x, y, T, T, 7, 7);
            g2.setColor(hover ? Tema.PRIMARIA : new Color(203, 208, 220));
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawRoundRect(x + 1, y + 1, T - 2, T - 2, 6, 6);
        }
        g2.dispose();
    }
}
