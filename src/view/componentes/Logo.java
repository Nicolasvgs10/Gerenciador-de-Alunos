package view.componentes;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

/**
 * Logotipo do Gerenciador de Alunos: um selo de cantos arredondados com o capelo de formatura.
 * Desenhado com Java2D, como os outros ícones (sem imagens externas).
 *
 * - Logo.Estilo.CLARO: selo branco com o capelo índigo (para fundos escuros: login e menu).
 * - Logo.Estilo.INDIGO: selo em degradê índigo com o capelo branco (ícone da janela e do atalho).
 *
 * Uso: new JLabel(new Logo(56, Logo.Estilo.CLARO))  ·  janela.setIconImages(Logo.imagensDaJanela())
 */
public class Logo implements Icon {

    public enum Estilo { CLARO, INDIGO }

    private final int tamanho;
    private final Estilo estilo;

    public Logo(int tamanho, Estilo estilo) {
        this.tamanho = tamanho;
        this.estilo = estilo;
    }

    @Override public int getIconWidth()  { return tamanho; }
    @Override public int getIconHeight() { return tamanho; }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = Tema.suave(g);
        g2.translate(x, y);
        double raio = tamanho * 0.42;
        RoundRectangle2D selo = new RoundRectangle2D.Double(0, 0, tamanho, tamanho, raio, raio);
        Color corCapelo;
        if (estilo == Estilo.INDIGO) {
            g2.setPaint(new GradientPaint(0, 0, Tema.PRIMARIA, tamanho, tamanho, Tema.MENU_TOPO));
            corCapelo = Color.WHITE;
        } else {
            g2.setPaint(Color.WHITE);
            corCapelo = Tema.PRIMARIA;
        }
        g2.fill(selo);
        int capelo = (int) Math.round(tamanho * (tamanho <= 24 ? 0.86 : 0.70));
        int cx = (tamanho - capelo) / 2;
        int cy = (tamanho - capelo) / 2 - (int) Math.round(capelo * 0.04);
        new Icone(Icone.Tipo.CHAPEU, capelo, corCapelo).paintIcon(c, g2, cx, cy);
        g2.dispose();
    }

    /** O logo em vários tamanhos, para o ícone da janela e da barra de tarefas. */
    public static List<Image> imagensDaJanela() {
        List<Image> lista = new ArrayList<>();
        for (int s : new int[]{16, 20, 24, 32, 40, 48, 64, 128, 256}) {
            BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = img.createGraphics();
            new Logo(s, Estilo.INDIGO).paintIcon(null, g, 0, 0);
            g.dispose();
            lista.add(img);
        }
        return lista;
    }
}
