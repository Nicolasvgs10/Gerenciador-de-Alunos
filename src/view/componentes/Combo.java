package view.componentes;

import javax.swing.*;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.ComboPopup;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.geom.Path2D;
import java.util.ArrayList;
import java.util.List;

/**
 * JComboBox com visual moderno (seta fina, lista com espaçamento).
 *
 * Diferença importante: os ouvintes registrados com aoMudar(...) só são
 * avisados quando o usuário troca a opção (ou quando a opção escolhida muda
 * depois de recarregar). Assim recarregar a lista não dispara vários eventos.
 */
public class Combo<T> extends JComboBox<T> {

    private boolean carregando = false;
    private final List<ActionListener> ouvintes = new ArrayList<>();
    private Object ultimaSelecao;

    public Combo() {
        setUI(new ComboModernoUI());
        setFont(Tema.NORMAL);
        setBackground(Color.WHITE);
        setForeground(Tema.TEXTO);
        setBorder(new BordaCampo(new Insets(4, 8, 4, 4)));
        setMaximumRowCount(10);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> lista, Object valor, int i, boolean sel, boolean foco) {
                JLabel l = (JLabel) super.getListCellRendererComponent(lista, valor, i, sel, foco);
                l.setBorder(BorderFactory.createEmptyBorder(7, 8, 7, 8));
                l.setFont(Tema.NORMAL);
                if (i == -1) {   // item mostrado na caixa fechada
                    l.setBackground(Color.WHITE);
                    l.setOpaque(false);
                    l.setForeground(isEnabled() ? Tema.TEXTO : Tema.TEXTO_SUAVE);
                } else {
                    l.setOpaque(true);   // o mesmo rótulo desenha a caixa fechada (sem fundo) e as opções
                    l.setBackground(sel ? Tema.PRIMARIA_CLARA : Color.WHITE);
                    l.setForeground(sel ? Tema.PRIMARIA_ESCURA : Tema.TEXTO);
                }
                if (valor == null) l.setText(" ");
                return l;
            }
        });
        addActionListener(e -> avisarSeMudou());
        addPopupMenuListener(new javax.swing.event.PopupMenuListener() {
            @Override public void popupMenuWillBecomeVisible(javax.swing.event.PopupMenuEvent e) { repaint(); }
            @Override public void popupMenuWillBecomeInvisible(javax.swing.event.PopupMenuEvent e) { repaint(); }
            @Override public void popupMenuCanceled(javax.swing.event.PopupMenuEvent e) { }
        });
    }

    /** Registra quem quer saber quando a opção escolhida mudar. */
    public void aoMudar(ActionListener ouvinte) {
        ouvintes.add(ouvinte);
    }

    private void avisarSeMudou() {
        if (carregando) return;
        Object atual = getSelectedItem();
        if (atual == null ? ultimaSelecao == null : atual.equals(ultimaSelecao)) return;
        ultimaSelecao = atual;
        BordaCampo.setErro(this, false);
        ActionEvent ev = new ActionEvent(this, ActionEvent.ACTION_PERFORMED, "mudou");
        for (ActionListener o : new ArrayList<>(ouvintes)) o.actionPerformed(ev);
    }

    /** Troca os itens mantendo a opção escolhida, se ela ainda existir. */
    public void setItens(List<T> itens) {
        Object anterior = getSelectedItem();
        carregando = true;
        removeAllItems();
        for (T item : itens) addItem(item);
        if (anterior != null && itens.contains(anterior)) {
            setSelectedItem(anterior);
        } else if (!itens.isEmpty()) {
            setSelectedIndex(0);
        }
        carregando = false;
        avisarSeMudou();
    }

    /** Para combos de Opcao: id da opção escolhida, ou -1 se nenhuma. */
    public int getIdSelecionado() {
        Object o = getSelectedItem();
        return o instanceof Opcao ? ((Opcao) o).getId() : -1;
    }

    /**
     * Escolhe a opção com este id. Se o id não estiver na lista, o combo fica
     * SEM opção escolhida (getIdSelecionado() = -1), em vez de manter a anterior.
     */
    public void selecionarId(int id) {
        for (int i = 0; i < getItemCount(); i++) {
            Object o = getItemAt(i);
            if (o instanceof Opcao && ((Opcao) o).getId() == id) {
                setSelectedIndex(i);
                return;
            }
        }
        setSelectedIndex(-1);
    }

    /** Para combos de texto: escolhe este texto; se não estiver na lista, fica sem opção escolhida. */
    public void selecionarTexto(String texto) {
        for (int i = 0; i < getItemCount(); i++) {
            if (getItemAt(i).equals(texto)) {
                setSelectedIndex(i);
                return;
            }
        }
        setSelectedIndex(-1);
    }

    /** Mesma altura dos campos de texto. */
    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        return new Dimension(d.width, Math.max(d.height, 40));
    }

    @Override
    protected void paintComponent(Graphics g) {
        BordaCampo.pintarFundo(g, this);
        super.paintComponent(g);
    }

    /** Visual da caixa: sem o botão cinza do Metal, com uma seta fina. */
    private static class ComboModernoUI extends BasicComboBoxUI {
        @Override
        protected JButton createArrowButton() {
            JButton b = new JButton() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = Tema.suave(g);
                    g2.setColor(Tema.TEXTO_SUAVE);
                    g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    int cx = getWidth() / 2, cy = getHeight() / 2;
                    Path2D v = new Path2D.Double();
                    v.moveTo(cx - 5, cy - 2);
                    v.lineTo(cx, cy + 3);
                    v.lineTo(cx + 5, cy - 2);
                    g2.draw(v);
                    g2.dispose();
                }
            };
            b.setBorder(BorderFactory.createEmptyBorder());
            b.setContentAreaFilled(false);
            b.setFocusPainted(false);
            b.setOpaque(false);
            b.setPreferredSize(new Dimension(30, 30));
            return b;
        }

        @Override
        public void paintCurrentValueBackground(Graphics g, Rectangle r, boolean foco) {
            // fundo já pintado pelo Combo (branco arredondado)
        }

        @Override
        protected ComboPopup createPopup() {
            BasicComboPopup popup = new BasicComboPopup(comboBox);
            popup.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Tema.BORDA),
                    BorderFactory.createEmptyBorder(4, 4, 4, 4)));
            popup.setBackground(Color.WHITE);
            return popup;
        }
    }
}
