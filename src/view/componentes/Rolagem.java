package view.componentes;

import javax.swing.*;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;

/** JScrollPane com barra de rolagem fina e arredondada. */
public final class Rolagem {

    private Rolagem() { }

    public static JScrollPane criar(Component conteudo) {
        JScrollPane s = new JScrollPane(conteudo);
        s.setBorder(BorderFactory.createEmptyBorder());
        s.getViewport().setBackground(Color.WHITE);
        s.setOpaque(false);
        s.getVerticalScrollBar().setUI(new BarraModerna());
        s.getHorizontalScrollBar().setUI(new BarraModerna());
        s.getVerticalScrollBar().setPreferredSize(new Dimension(10, 0));
        s.getHorizontalScrollBar().setPreferredSize(new Dimension(0, 10));
        s.getVerticalScrollBar().setUnitIncrement(16);
        return s;
    }

    /** Rolagem só na vertical: o conteúdo acompanha a largura da área visível. */
    public static JScrollPane criarVertical(JComponent conteudo, Color fundo) {
        JPanel envolve = new LarguraDaJanela();
        envolve.setBackground(fundo);
        envolve.add(conteudo, BorderLayout.NORTH);
        JScrollPane s = criar(envolve);
        s.getViewport().setBackground(fundo);
        s.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        return s;
    }

    /**
     * Rolagem da página inteira: numa janela grande o conteúdo ocupa toda a altura
     * (sem barra); numa janela pequena aparece a barra vertical.
     */
    public static JScrollPane criarPagina(JComponent conteudo, Color fundo) {
        JPanel envolve = new LarguraDaJanela();
        envolve.setBackground(fundo);
        envolve.add(conteudo, BorderLayout.CENTER);
        JScrollPane s = criar(envolve);
        s.getViewport().setBackground(fundo);
        s.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        return s;
    }

    private static class LarguraDaJanela extends JPanel implements Scrollable {
        LarguraDaJanela() { super(new BorderLayout()); }
        @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        @Override public int getScrollableUnitIncrement(Rectangle r, int o, int d) { return 16; }
        @Override public int getScrollableBlockIncrement(Rectangle r, int o, int d) { return r.height; }
        @Override public boolean getScrollableTracksViewportWidth() { return true; }
        @Override public boolean getScrollableTracksViewportHeight() {
            return getParent() != null && getParent().getHeight() > getPreferredSize().height;
        }
    }

    /**
     * Refaz o layout de um componente e da rolagem da página onde ele está.
     * Usado pelos layouts responsivos quando mudam de forma (ex.: lado a lado -> empilhado),
     * porque aí a altura da página inteira muda.
     */
    public static void revalidarPagina(JComponent c) {
        SwingUtilities.invokeLater(() -> {
            c.revalidate();
            Container pai = c.getParent();
            while (pai != null && !(pai instanceof JViewport)) pai = pai.getParent();
            if (pai != null) ((JComponent) pai).revalidate();
        });
    }

    /** Barra sem setinhas, só o "polegar" arredondado. */
    public static class BarraModerna extends BasicScrollBarUI {
        @Override
        protected void configureScrollBarColors() {
            thumbColor = new Color(203, 208, 222);
            trackColor = Color.WHITE;
        }

        @Override protected JButton createDecreaseButton(int o) { return botaoVazio(); }
        @Override protected JButton createIncreaseButton(int o) { return botaoVazio(); }

        private JButton botaoVazio() {
            JButton b = new JButton();
            b.setPreferredSize(new Dimension(0, 0));
            b.setMinimumSize(new Dimension(0, 0));
            b.setMaximumSize(new Dimension(0, 0));
            return b;
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
            g.setColor(c.getParent() != null ? c.getParent().getBackground() : Color.WHITE);
            g.fillRect(r.x, r.y, r.width, r.height);
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            if (r.isEmpty()) return;
            Graphics2D g2 = Tema.suave(g);
            g2.setColor(isThumbRollover() ? new Color(165, 172, 190) : thumbColor);
            g2.fillRoundRect(r.x + 2, r.y + 2, r.width - 4, r.height - 4, 8, 8);
            g2.dispose();
        }
    }
}
