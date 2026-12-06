package view.componentes;

import javax.swing.*;
import java.awt.*;

/** Bolinha colorida com as iniciais do nome (como em apps de mensagens). */
public class Avatar extends JComponent {

    private String nome;
    private final int tamanho;

    public Avatar(String nome, int tamanho) {
        this.nome = nome;
        this.tamanho = tamanho;
        setPreferredSize(new Dimension(tamanho, tamanho));
    }

    public void setNome(String nome) {
        this.nome = nome;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Tema.suave(g);
        desenhar(g2, nome, 0, 0, tamanho);
        g2.dispose();
    }

    public static void desenhar(Graphics2D g2, String nome, int x, int y, int t) {
        Color cor = Tema.corDoAvatar(nome);
        g2.setColor(Tema.comAlfa(cor, 38));
        g2.fillOval(x, y, t, t);
        g2.setColor(Tema.misturar(cor, Color.BLACK, 0.15));
        g2.setFont(Tema.fonte(Font.BOLD, Math.max(10, t * 2 / 5)));
        String ini = Tema.iniciais(nome);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(ini, x + (t - fm.stringWidth(ini)) / 2, y + (t - fm.getHeight()) / 2 + fm.getAscent());
    }
}
