package view.componentes;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

/**
 * Gráfico de barras de 0 a 10, desenhado com Java2D.
 *   - as barras "crescem" com uma animação quando os dados mudam
 *   - passar o mouse destaca a barra e mostra o valor
 *   - linha tracejada na média mínima de aprovação (7)
 */
public class GraficoBarras extends JComponent {

    private final List<String> rotulos = new ArrayList<>();
    private final List<Double> valores = new ArrayList<>();
    private double progresso = 1;   // 0..1 para a animação
    private int hover = -1;
    private Timer animacao;
    private String mensagemVazia = "Sem notas para exibir";
    private final double linhaReferencia = 7.0;

    public GraficoBarras() {
        setPreferredSize(new Dimension(400, 260));
        ToolTipManager.sharedInstance().registerComponent(this);
        addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int i = barraEm(e.getX());
                if (i != hover) { hover = i; repaint(); }
            }
        });
        addMouseListener(new MouseAdapter() {
            @Override public void mouseExited(MouseEvent e) { hover = -1; repaint(); }
        });
    }

    public void setMensagemVazia(String msg) { mensagemVazia = msg; repaint(); }

    /** Troca os dados e anima as barras. Valores null = sem nota (não desenha barra). */
    public void setDados(List<String> novosRotulos, List<Double> novosValores) {
        rotulos.clear();
        valores.clear();
        rotulos.addAll(novosRotulos);
        valores.addAll(novosValores);
        if (animacao != null) animacao.stop();
        final long inicio = System.currentTimeMillis();
        progresso = 0;
        animacao = new Timer(15, e -> {
            double t = Math.min(1, (System.currentTimeMillis() - inicio) / 700.0);
            progresso = 1 - Math.pow(1 - t, 3);   // começa rápido e desacelera
            repaint();
            if (t >= 1) ((Timer) e.getSource()).stop();
        });
        animacao.start();
    }

    // áreas do gráfico
    private int esq() { return 44; }
    private int dir() { return getWidth() - 12; }
    private int topo() { return 22; }
    private int base() { return getHeight() - 42; }

    private int barraEm(int x) {
        if (rotulos.isEmpty()) return -1;
        double slot = (dir() - esq()) / (double) rotulos.size();
        int i = (int) ((x - esq()) / slot);
        return i >= 0 && i < rotulos.size() ? i : -1;
    }

    @Override
    public String getToolTipText(MouseEvent e) {
        int i = barraEm(e.getX());
        if (i < 0) return null;
        Double v = valores.get(i);
        return rotulos.get(i) + ": " + (v == null ? "sem notas" : Tema.media(v));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Tema.suave(g);
        int esq = esq(), dir = dir(), topo = topo(), base = base();
        double alturaUtil = base - topo;

        // grade horizontal: 0, 2.5, 5, 7.5, 10
        g2.setFont(Tema.PEQUENA);
        for (int i = 0; i <= 4; i++) {
            double v = i * 2.5;
            int y = (int) (base - alturaUtil * v / 10);
            g2.setColor(new Color(236, 238, 245));
            g2.drawLine(esq, y, dir, y);
            g2.setColor(Tema.TEXTO_SUAVE);
            String s = v == Math.floor(v) ? String.valueOf((int) v) : String.valueOf(v).replace('.', ',');
            g2.drawString(s, esq - 10 - g2.getFontMetrics().stringWidth(s), y + 4);
        }

        boolean temDados = false;
        for (Double v : valores) if (v != null) temDados = true;
        if (!temDados) {
            g2.setColor(Tema.TEXTO_SUAVE);
            g2.setFont(Tema.NORMAL);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(mensagemVazia, (esq + dir - fm.stringWidth(mensagemVazia)) / 2, (topo + base) / 2);
            g2.dispose();
            return;
        }

        // linha de referência (média de aprovação)
        int yRef = (int) (base - alturaUtil * linhaReferencia / 10);
        g2.setColor(Tema.comAlfa(Tema.SUCESSO, 150));
        g2.setStroke(new BasicStroke(1.4f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10, new float[]{6, 5}, 0));
        g2.drawLine(esq, yRef, dir, yRef);
        g2.setStroke(new BasicStroke(1f));
        g2.setFont(Tema.fonte(Font.BOLD, 11));
        g2.drawString("Média 7", dir - 52, yRef - 6);

        double slot = (dir - esq) / (double) rotulos.size();
        int larg = (int) Math.min(64, slot * 0.56);
        for (int i = 0; i < rotulos.size(); i++) {
            int x = (int) (esq + slot * i + (slot - larg) / 2);
            Double v = valores.get(i);
            if (v != null) {
                int h = (int) (alturaUtil * Math.min(10, v) / 10 * progresso);
                Color cor = Tema.corDaMedia(v);
                if (i == hover) cor = Tema.misturar(cor, Color.BLACK, 0.12);
                GradientPaint grad = new GradientPaint(0, base - h, cor, 0, base, Tema.misturar(cor, Color.WHITE, 0.25));
                g2.setPaint(grad);
                g2.fillRoundRect(x, base - h, larg, h + 8, 12, 12);
                g2.setColor(Color.WHITE);
                g2.fillRect(x, base, larg, 9);   // corta o arredondado de baixo
                // valor em cima da barra
                g2.setColor(Tema.TEXTO);
                g2.setFont(Tema.NEGRITO);
                String s = Tema.media(v * progresso);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(s, x + (larg - fm.stringWidth(s)) / 2, base - h - 7);
            }
            // rótulo embaixo (cortado se for grande)
            g2.setFont(i == hover ? Tema.ROTULO : Tema.PEQUENA);
            g2.setColor(i == hover ? Tema.TEXTO : Tema.TEXTO_SUAVE);
            String r = rotulos.get(i);
            FontMetrics fm = g2.getFontMetrics();
            while (r.length() > 3 && fm.stringWidth(r) > slot - 6) r = r.substring(0, r.length() - 2) + "…";
            if (fm.stringWidth(r) > slot - 6 && r.length() > 3) r = r.substring(0, 3) + "…";
            g2.drawString(r, (int) (esq + slot * i + (slot - fm.stringWidth(r)) / 2), base + 22);
        }
        g2.dispose();
    }
}
