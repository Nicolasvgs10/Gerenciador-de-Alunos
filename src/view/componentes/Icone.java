package view.componentes;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;

/**
 * Ícones desenhados com Java2D (sem imagens externas).
 * Cada desenho é feito numa grade de 24x24 e depois ampliado/reduzido.
 *
 * Uso: new JLabel(new Icone(Icone.Tipo.ALUNOS, 20, Color.WHITE))
 */
public class Icone implements Icon {

    public enum Tipo {
        INICIO, TURMAS, ALUNOS, DISCIPLINAS, ATIVIDADES, NOTAS, MEDIAS, DESEMPENHO, RELATORIOS,
        SAIR, BUSCA, MAIS, LIXEIRA, CHAPEU, CHECK, ALERTA, INFO, SALVAR
    }

    private final Tipo tipo;
    private final int tamanho;
    private final Color cor;

    public Icone(Tipo tipo, int tamanho, Color cor) {
        this.tipo = tipo;
        this.tamanho = tamanho;
        this.cor = cor;
    }

    @Override public int getIconWidth()  { return tamanho; }
    @Override public int getIconHeight() { return tamanho; }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = Tema.suave(g);
        g2.translate(x, y);
        g2.scale(tamanho / 24.0, tamanho / 24.0);
        g2.setColor(cor);
        g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        desenhar(g2);
        g2.dispose();
    }

    private void desenhar(Graphics2D g) {
        switch (tipo) {
            case INICIO:
                g.draw(linhas(3, 11, 12, 3.5, 21, 11));
                g.draw(new RoundRectangle2D.Double(5.5, 10, 13, 10.5, 2, 2));
                g.draw(new Line2D.Double(10, 20.5, 10, 15));
                g.draw(new Line2D.Double(14, 20.5, 14, 15));
                g.draw(new Line2D.Double(10, 15, 14, 15));
                break;
            case TURMAS:
                g.draw(new Ellipse2D.Double(5.5, 4.5, 7, 7));
                g.draw(new Arc2D.Double(2.5, 14, 13, 12, 0, 180, Arc2D.OPEN));
                g.draw(new Ellipse2D.Double(14, 5.5, 5.5, 5.5));
                g.draw(new Arc2D.Double(14.5, 14.5, 8, 9, 0, 180, Arc2D.OPEN));
                break;
            case ALUNOS:
                g.draw(new Ellipse2D.Double(8, 3.5, 8, 8));
                g.draw(new Arc2D.Double(4, 14.5, 16, 14, 0, 180, Arc2D.OPEN));
                break;
            case DISCIPLINAS:
                g.draw(new RoundRectangle2D.Double(4.5, 3, 15, 18, 3, 3));
                g.draw(new Line2D.Double(8.5, 3, 8.5, 21));
                g.draw(new Line2D.Double(11.5, 8, 16, 8));
                g.draw(new Line2D.Double(11.5, 12, 16, 12));
                break;
            case ATIVIDADES:
                g.draw(new RoundRectangle2D.Double(5, 4.5, 14, 16.5, 3, 3));
                g.draw(new RoundRectangle2D.Double(9, 2.5, 6, 4, 1.5, 1.5));
                g.draw(linhas(8.5, 13, 10.5, 15, 15.5, 10));
                break;
            case NOTAS:
                g.draw(linhas(15, 4.5, 19.5, 9, 9, 19.5, 4.5, 19.5, 4.5, 15, 15, 4.5));
                g.draw(new Line2D.Double(12.5, 7, 17, 11.5));
                break;
            case MEDIAS:
                g.draw(new Line2D.Double(3.5, 20.5, 20.5, 20.5));
                g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.draw(new Line2D.Double(7, 17, 7, 12));
                g.draw(new Line2D.Double(12, 17, 12, 6));
                g.draw(new Line2D.Double(17, 17, 17, 9.5));
                break;
            case DESEMPENHO:
                g.draw(linhas(3, 17, 9, 11, 13, 15, 21, 7));
                g.draw(linhas(15.5, 7, 21, 7, 21, 12.5));
                break;
            case RELATORIOS:   // folha com a ponta dobrada e um gráfico de barras
                g.draw(linhas(14, 3, 6.5, 3, 5, 4.5, 5, 19.5, 6.5, 21, 17.5, 21, 19, 19.5, 19, 8, 14, 3));
                g.draw(linhas(14, 3, 14, 8, 19, 8));
                g.draw(new Line2D.Double(9, 17.5, 9, 14.5));
                g.draw(new Line2D.Double(12, 17.5, 12, 11.5));
                g.draw(new Line2D.Double(15, 17.5, 15, 13.5));
                break;
            case SALVAR:   // seta para baixo entrando numa bandeja (salvar arquivo)
                g.draw(new Line2D.Double(12, 4, 12, 15));
                g.draw(linhas(7.5, 10.5, 12, 15, 16.5, 10.5));
                g.draw(linhas(4, 15, 4, 20, 20, 20, 20, 15));
                break;
            case SAIR:
                g.draw(linhas(10, 4, 5, 4, 5, 20, 10, 20));
                g.draw(new Line2D.Double(10, 12, 20, 12));
                g.draw(linhas(16, 8, 20, 12, 16, 16));
                break;
            case BUSCA:
                g.draw(new Ellipse2D.Double(4, 4, 13, 13));
                g.draw(new Line2D.Double(15, 15, 20.5, 20.5));
                break;
            case MAIS:
                g.draw(new Line2D.Double(12, 5, 12, 19));
                g.draw(new Line2D.Double(5, 12, 19, 12));
                break;
            case LIXEIRA:
                g.draw(new Line2D.Double(4, 6.5, 20, 6.5));
                g.draw(linhas(9, 6.5, 9, 3.5, 15, 3.5, 15, 6.5));
                g.draw(linhas(6, 6.5, 7, 20.5, 17, 20.5, 18, 6.5));
                g.draw(new Line2D.Double(10.5, 10.5, 10.5, 16.5));
                g.draw(new Line2D.Double(13.5, 10.5, 13.5, 16.5));
                break;
            case CHAPEU:
                Path2D topo = linhas(12, 4, 23, 9, 12, 14, 1, 9);
                topo.closePath();
                g.fill(topo);
                Path2D base = new Path2D.Double();
                base.moveTo(5.5, 11);
                base.lineTo(5.5, 16);
                base.quadTo(12, 21, 18.5, 16);
                base.lineTo(18.5, 11);
                g.draw(base);
                g.draw(new Line2D.Double(21, 10, 21, 16));
                break;
            case CHECK:
                g.setStroke(new BasicStroke(2.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.draw(linhas(5, 12.5, 10, 17.5, 19, 7));
                break;
            case ALERTA:
                g.draw(new Ellipse2D.Double(3, 3, 18, 18));
                g.draw(new Line2D.Double(12, 7.5, 12, 13));
                g.fill(new Ellipse2D.Double(10.8, 15.5, 2.4, 2.4));
                break;
            case INFO:
                g.draw(new Ellipse2D.Double(3, 3, 18, 18));
                g.draw(new Line2D.Double(12, 11, 12, 16.5));
                g.fill(new Ellipse2D.Double(10.8, 6.5, 2.4, 2.4));
                break;
        }
    }

    /** Caminho ligando os pontos (x1,y1, x2,y2, ...). */
    private static Path2D linhas(double... xy) {
        Path2D p = new Path2D.Double();
        p.moveTo(xy[0], xy[1]);
        for (int i = 2; i < xy.length; i += 2) p.lineTo(xy[i], xy[i + 1]);
        return p;
    }
}
