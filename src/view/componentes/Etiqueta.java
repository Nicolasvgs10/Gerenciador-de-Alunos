package view.componentes;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** "Pílula" colorida com texto, ex.: [● 4/4 com nota]. */
public class Etiqueta extends JLabel {

    private Color cor;

    public Etiqueta(String texto, Color cor) {
        super(texto);
        this.cor = cor;
        setFont(Tema.fonte(Font.BOLD, 12));
        setBorder(new EmptyBorder(6, 22, 6, 12));
        atualizarCorTexto();
    }

    public void setTexto(String texto, Color novaCor) {
        setText(texto);
        cor = novaCor;
        atualizarCorTexto();
        repaint();
    }

    private void atualizarCorTexto() {
        setForeground(Tema.misturar(cor, Color.BLACK, 0.25));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Tema.suave(g);
        int h = getHeight();
        g2.setColor(Tema.comAlfa(cor, 30));
        g2.fillRoundRect(0, 0, getWidth(), h, h, h);
        g2.setColor(cor);
        g2.fillOval(10, h / 2 - 3, 6, 6);
        g2.dispose();
        super.paintComponent(g);
    }
}
