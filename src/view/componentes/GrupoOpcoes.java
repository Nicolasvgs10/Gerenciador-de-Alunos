package view.componentes;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

/**
 * Escolha ÚNICA entre poucas opções (Aula 08): JRadioButton dentro de um ButtonGroup.
 *
 *   "JRadioButton: só uma entre poucas opções (precisa de ButtonGroup)"
 *   "ButtonGroup é um objeto lógico: só garante a exclusividade.
 *    Quem vai ao painel é cada JRadioButton."
 *
 * Tem o mesmo visual dos outros campos (caixa branca arredondada, borda roxa
 * no foco e vermelha no erro). Ex.: Turno (Manhã / Tarde / Noite).
 */
public class GrupoOpcoes extends JPanel {

    private final ButtonGroup grupo = new ButtonGroup();
    private final List<JRadioButton> botoes = new ArrayList<>();
    private final List<ActionListener> ouvintes = new ArrayList<>();

    public GrupoOpcoes(List<String> opcoes) {
        super(new FlowLayout(FlowLayout.LEFT, 14, 0));
        setOpaque(false);
        setBorder(new BordaCampo(new Insets(9, 2, 9, 10)));
        setOpcoes(opcoes);
    }

    /** Recria os botões (o primeiro já vem marcado). */
    public void setOpcoes(List<String> opcoes) {
        for (JRadioButton b : botoes) grupo.remove(b);
        botoes.clear();
        removeAll();
        for (String texto : opcoes) {
            JRadioButton rb = new JRadioButton(texto);
            rb.setIcon(new IconeRadio());
            rb.setOpaque(false);
            rb.setFocusPainted(false);
            rb.setRolloverEnabled(true);
            rb.setFont(Tema.NORMAL);
            rb.setForeground(Tema.TEXTO);
            rb.setIconTextGap(8);
            rb.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 3));   // folga para o texto não cortar
            rb.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            rb.addActionListener(e -> {
                BordaCampo.setErro(this, false);
                avisar();
            });
            grupo.add(rb);      // o grupo garante que só um fica marcado
            botoes.add(rb);
            add(rb);            // quem vai ao painel é cada JRadioButton
        }
        if (!botoes.isEmpty()) botoes.get(0).setSelected(true);
        revalidate();
        repaint();
    }

    /** Texto da opção marcada (ou null se nenhuma). */
    public String getSelecionado() {
        for (JRadioButton b : botoes) if (b.isSelected()) return b.getText();
        return null;
    }

    /** Índice da opção marcada (ou -1). */
    public int getIndiceSelecionado() {
        for (int i = 0; i < botoes.size(); i++) if (botoes.get(i).isSelected()) return i;
        return -1;
    }

    /**
     * Marca a opção com este texto e avisa os ouvintes. Se o texto não for uma das
     * opções, nenhuma fica marcada (getSelecionado() = null), em vez de manter a anterior.
     */
    public void setSelecionado(String texto) {
        for (JRadioButton b : botoes) {
            if (b.getText().equals(texto)) {
                b.setSelected(true);
                avisar();
                return;
            }
        }
        grupo.clearSelection();
        avisar();
    }

    /** Volta para a primeira opção. */
    public void selecionarPrimeira() {
        if (!botoes.isEmpty()) {
            botoes.get(0).setSelected(true);
            avisar();
        }
    }

    /** Avisado quando a opção marcada muda. */
    public void aoMudar(ActionListener ouvinte) { ouvintes.add(ouvinte); }

    private void avisar() {
        ActionEvent ev = new ActionEvent(this, ActionEvent.ACTION_PERFORMED, "mudou");
        for (ActionListener o : new ArrayList<>(ouvintes)) o.actionPerformed(ev);
    }

    @Override
    public void requestFocus() {
        int i = getIndiceSelecionado();
        if (i >= 0) botoes.get(i).requestFocus();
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
}
