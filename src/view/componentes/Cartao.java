package view.componentes;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Painel branco com cantos arredondados e uma sombra suave.
 * É o "cartão" que agrupa formulários, tabelas e gráficos.
 *
 * Com título: new Cartao("Turmas cadastradas", "3 turmas")
 * Os componentes vão em add(componente, BorderLayout.CENTER).
 * Botões no canto do título: getAcoes().add(botao).
 */
public class Cartao extends JPanel {

    protected static final int SOMBRA = 6;
    private static final int RAIO = 18;

    private JLabel lblTitulo;
    private JLabel lblSubtitulo;
    private JPanel acoes;
    private Color destaque;   // contorno colorido (usado no hover)

    /** Cartão sem título. */
    public Cartao() {
        super(new BorderLayout(0, 14));
        setOpaque(false);
        setBorder(new EmptyBorder(SOMBRA + 16, SOMBRA + 20, SOMBRA + 20, SOMBRA + 20));
    }

    /** Cartão com título e subtítulo opcional (pode ser null). */
    public Cartao(String titulo, String subtitulo) {
        this();
        lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(Tema.TITULO_CARTAO);
        lblTitulo.setForeground(Tema.TEXTO);

        lblSubtitulo = Tema.dica(subtitulo == null ? " " : subtitulo);

        JPanel textos = new JPanel(new GridLayout(0, 1, 0, 2));
        textos.setOpaque(false);
        textos.add(lblTitulo);
        textos.add(lblSubtitulo);

        acoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        acoes.setOpaque(false);

        JPanel cabecalho = new JPanel(new BorderLayout(12, 0));
        cabecalho.setOpaque(false);
        cabecalho.add(textos, BorderLayout.CENTER);
        cabecalho.add(acoes, BorderLayout.EAST);
        add(cabecalho, BorderLayout.NORTH);
    }

    public void setTitulo(String titulo) { if (lblTitulo != null) lblTitulo.setText(titulo); }
    public void setSubtitulo(String texto) { if (lblSubtitulo != null) lblSubtitulo.setText(texto); }
    public String getTitulo() { return lblTitulo == null ? "" : lblTitulo.getText(); }
    public String getSubtitulo() { return lblSubtitulo == null ? "" : lblSubtitulo.getText(); }

    /** Área à direita do título para botões e filtros. */
    public JPanel getAcoes() { return acoes; }

    public void setDestaque(Color cor) {
        destaque = cor;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Tema.suave(g);
        int w = getWidth(), h = getHeight();
        // sombra: vários retângulos transparentes, um maior que o outro
        for (int i = 0; i < SOMBRA; i++) {
            g2.setColor(new Color(30, 41, 90, 5 + i * 2));
            g2.fillRoundRect(i, i + 2, w - i * 2, h - i * 2 - 1, RAIO + SOMBRA - i, RAIO + SOMBRA - i);
        }
        g2.setColor(Tema.CARTAO);
        g2.fillRoundRect(SOMBRA, SOMBRA, w - SOMBRA * 2, h - SOMBRA * 2, RAIO, RAIO);
        g2.setColor(destaque != null ? destaque : Tema.comAlfa(Tema.BORDA, 160));
        g2.setStroke(new BasicStroke(destaque != null ? 2f : 1f));
        g2.drawRoundRect(SOMBRA, SOMBRA, w - SOMBRA * 2 - 1, h - SOMBRA * 2 - 1, RAIO, RAIO);
        g2.dispose();
    }
}
