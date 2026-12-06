package view.componentes;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

/**
 * Lista de JCheckBox (Aula 08: "várias podem ficar marcadas ao mesmo tempo"),
 * criada a partir de uma lista de Opcao. Usada para escolher turmas.
 */
public class ListaSelecao extends JScrollPane {

    private final JPanel linhas = new JPanel(new GridLayout(0, 1, 0, 2));
    private final List<JCheckBox> caixas = new ArrayList<>();
    private final List<Opcao> opcoes = new ArrayList<>();

    public ListaSelecao(int altura) {
        linhas.setBackground(Color.WHITE);
        linhas.setBorder(new EmptyBorder(4, 4, 4, 4));
        JPanel topo = new JPanel(new BorderLayout());
        topo.setBackground(Color.WHITE);
        topo.add(linhas, BorderLayout.NORTH);
        setViewportView(topo);
        setBorder(new BordaCampo(new Insets(4, 4, 4, 4)));
        setOpaque(false);
        getViewport().setBackground(Color.WHITE);
        getVerticalScrollBar().setUI(new Rolagem.BarraModerna());
        getVerticalScrollBar().setPreferredSize(new Dimension(8, 0));
        setPreferredSize(new Dimension(200, altura));
        setOpcoes(new ArrayList<>(), "Nada para mostrar");
    }

    /** Recria as caixas. Se a lista vier vazia, mostra a mensagem. */
    public void setOpcoes(List<Opcao> novas, String mensagemVazia) {
        opcoes.clear();
        opcoes.addAll(novas);
        caixas.clear();
        linhas.removeAll();
        if (novas.isEmpty()) {
            JLabel vazio = Tema.dica(mensagemVazia);
            vazio.setBorder(new EmptyBorder(8, 8, 8, 8));
            linhas.add(vazio);
        }
        for (Opcao o : novas) {
            JCheckBox cb = new JCheckBox(o.getTexto());
            cb.setOpaque(true);
            cb.setBackground(Color.WHITE);
            cb.setFont(Tema.NORMAL);
            cb.setIconTextGap(10);
            cb.setFocusPainted(false);
            cb.setRolloverEnabled(true);
            cb.setBorder(new EmptyBorder(6, 8, 6, 8));
            cb.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            cb.addActionListener(e -> BordaCampo.setErro(this, false));
            cb.addMouseListener(new MouseAdapter() {   // fundo lilás ao passar o mouse
                @Override public void mouseEntered(MouseEvent e) { cb.setBackground(Tema.LINHA_HOVER); }
                @Override public void mouseExited(MouseEvent e) { cb.setBackground(Color.WHITE); }
            });
            caixas.add(cb);
            linhas.add(cb);
        }
        linhas.revalidate();
        linhas.repaint();
    }

    /** Ids das opções marcadas. */
    public List<Integer> getMarcados() {
        List<Integer> ids = new ArrayList<>();
        for (int i = 0; i < caixas.size(); i++) {
            if (caixas.get(i).isSelected()) ids.add(opcoes.get(i).getId());
        }
        return ids;
    }

    public void setMarcados(List<Integer> ids) {
        for (int i = 0; i < caixas.size(); i++) {
            caixas.get(i).setSelected(ids.contains(opcoes.get(i).getId()));
        }
    }

    @Override
    public void setEnabled(boolean ativo) {
        super.setEnabled(ativo);
        for (JCheckBox cb : caixas) cb.setEnabled(ativo);
    }
}
