package view.componentes;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;

/**
 * Grade que escolhe sozinha quantas colunas cabem na largura disponível.
 * Ex.: os 4 cartões de números ficam 4 por linha numa janela grande,
 * 2 por linha numa média e 1 por linha numa bem estreita.
 *
 * Gerenciador de layout em Java puro (parecido com o GridLayout da aula,
 * mas com o número de colunas calculado pela largura).
 */
public class GradeResponsiva extends JPanel {

    private final int larguraMinimaColuna;
    private final int espaco;
    private int colunasAntes = -1;

    /** @param larguraMinimaColuna cada coluna precisa de pelo menos esta largura */
    public GradeResponsiva(int larguraMinimaColuna, int espaco, JComponent... itens) {
        this.larguraMinimaColuna = larguraMinimaColuna;
        this.espaco = espaco;
        setOpaque(false);
        setLayout(new Arranjo());
        for (JComponent c : itens) add(c);

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                int agora = colunas(getWidth());
                if (agora != colunasAntes) {
                    colunasAntes = agora;
                    Rolagem.revalidarPagina(GradeResponsiva.this);
                }
            }
        });
    }

    private int colunas(int largura) {
        int n = getComponentCount();
        if (n == 0) return 1;
        if (largura <= 0) return n;
        int cabem = (largura + espaco) / (larguraMinimaColuna + espaco);
        int cols = Math.max(1, Math.min(n, cabem));
        // evita um item sozinho na última linha: 4 itens em 3 colunas viram 2 + 2
        if (cols > 1 && n % cols != 0 && n % (cols - 1) == 0) cols--;
        return cols;
    }

    private int alturaLinha() {
        int h = 0;
        for (Component c : getComponents()) h = Math.max(h, c.getPreferredSize().height);
        return h;
    }

    private class Arranjo implements LayoutManager {
        @Override public void addLayoutComponent(String nome, Component c) { }
        @Override public void removeLayoutComponent(Component c) { }

        @Override
        public Dimension preferredLayoutSize(Container pai) {
            int n = getComponentCount();
            int cols = colunas(pai.getWidth());
            int linhas = (n + cols - 1) / cols;
            int largura = pai.getWidth() > 0 ? pai.getWidth() : cols * larguraMinimaColuna + (cols - 1) * espaco;
            return new Dimension(largura, linhas * alturaLinha() + Math.max(0, linhas - 1) * espaco);
        }

        @Override
        public Dimension minimumLayoutSize(Container pai) {
            return new Dimension(0, 0);
        }

        @Override
        public void layoutContainer(Container pai) {
            int n = getComponentCount();
            if (n == 0) return;
            Insets in = pai.getInsets();
            int w = pai.getWidth() - in.left - in.right;
            int cols = colunas(w);
            int linhas = (n + cols - 1) / cols;
            int cw = (w - (cols - 1) * espaco) / cols;
            // se a grade recebeu mais altura que o necessário (ex.: gráficos), divide entre as linhas
            int hDisponivel = pai.getHeight() - in.top - in.bottom - (linhas - 1) * espaco;
            int ch = Math.max(alturaLinha(), hDisponivel / linhas);
            for (int i = 0; i < n; i++) {
                int col = i % cols, lin = i / cols;
                getComponent(i).setBounds(in.left + col * (cw + espaco), in.top + lin * (ch + espaco), cw, ch);
            }
        }
    }
}
