package view.componentes;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;

/**
 * Dois blocos que ficam LADO A LADO quando a janela é larga
 * e UM EMBAIXO DO OUTRO quando a janela fica estreita.
 *
 * Exemplo: formulário à esquerda e tabela à direita; numa janela pequena,
 * o formulário sobe e a tabela vai para baixo (a página ganha rolagem).
 *
 * É só um gerenciador de layout (LayoutManager) feito em Java puro.
 */
public class Responsivo extends JPanel {

    private static final int ESPACO = 18;

    private final JComponent lateral;
    private final JComponent principal;
    private final int larguraLateral;
    private final boolean lateralDireita;
    private final int larguraMinima;
    private final int alturaEmpilhado;
    private boolean empilhadoAntes = false;

    /**
     * @param lateral         bloco de largura fixa (ex.: formulário)
     * @param principal       bloco que ocupa o resto (ex.: tabela)
     * @param larguraLateral  largura do bloco lateral quando lado a lado
     * @param lateralDireita  true = bloco lateral à direita
     * @param larguraMinima   abaixo desta largura, empilha
     * @param alturaEmpilhado altura do bloco principal quando empilhado
     */
    public Responsivo(JComponent lateral, JComponent principal, int larguraLateral,
                      boolean lateralDireita, int larguraMinima, int alturaEmpilhado) {
        this.lateral = lateral;
        this.principal = principal;
        this.larguraLateral = larguraLateral;
        this.lateralDireita = lateralDireita;
        this.larguraMinima = larguraMinima;
        this.alturaEmpilhado = alturaEmpilhado;
        setOpaque(false);
        setLayout(new Arranjo());
        add(lateral);
        add(principal);

        // quando o modo muda (lado a lado <-> empilhado), a altura da página muda: refaz o layout
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                boolean agora = isEmpilhado();
                if (agora != empilhadoAntes) {
                    empilhadoAntes = agora;
                    Rolagem.revalidarPagina(Responsivo.this);
                }
            }
        });
    }

    public boolean isEmpilhado() {
        return getWidth() > 0 && getWidth() < larguraMinima;
    }

    private class Arranjo implements LayoutManager {
        @Override public void addLayoutComponent(String nome, Component c) { }
        @Override public void removeLayoutComponent(Component c) { }

        @Override
        public Dimension preferredLayoutSize(Container pai) {
            Insets in = pai.getInsets();
            Dimension pl = lateral.getPreferredSize();
            Dimension pp = principal.getPreferredSize();
            if (isEmpilhado()) {
                return new Dimension(pai.getWidth(),
                        in.top + pl.height + ESPACO + Math.max(alturaEmpilhado, 200) + in.bottom);
            }
            return new Dimension(in.left + larguraLateral + ESPACO + pp.width + in.right,
                    in.top + Math.max(pl.height, pp.height) + in.bottom);
        }

        @Override
        public Dimension minimumLayoutSize(Container pai) {
            return new Dimension(0, 0);
        }

        @Override
        public void layoutContainer(Container pai) {
            Insets in = pai.getInsets();
            int x = in.left, y = in.top;
            int w = pai.getWidth() - in.left - in.right;
            int h = pai.getHeight() - in.top - in.bottom;
            if (isEmpilhado()) {
                int hl = lateral.getPreferredSize().height;
                int hp = Math.max(alturaEmpilhado, h - hl - ESPACO);
                if (lateralDireita) {   // o que fica à direita desce para baixo do principal
                    principal.setBounds(x, y, w, hp);
                    lateral.setBounds(x, y + hp + ESPACO, w, hl);
                } else {                // o que fica à esquerda sobe para cima do principal
                    lateral.setBounds(x, y, w, hl);
                    principal.setBounds(x, y + hl + ESPACO, w, hp);
                }
            } else {
                int wl = Math.min(larguraLateral, w / 2);
                int wp = w - wl - ESPACO;
                if (lateralDireita) {
                    principal.setBounds(x, y, wp, h);
                    lateral.setBounds(x + wp + ESPACO, y, wl, h);
                } else {
                    lateral.setBounds(x, y, wl, h);
                    principal.setBounds(x + wl + ESPACO, y, wp, h);
                }
            }
        }
    }
}
