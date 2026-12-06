package view.componentes;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Critérios de avaliação de uma atividade (ex.: Conteúdo 4 + Organização 3 + Apresentação 3).
 *
 *   [ Critério            ] [Pontos] [+]
 *   Conteúdo ............ 4 pontos   ✕
 *   Organização ......... 3 pontos   ✕
 *   Total: 7 de 10 pontos            (vermelho enquanto não fechar o valor da atividade)
 *
 * Lista vazia = "nota única": a atividade recebe uma nota só, como antes.
 * O componente só guarda os textos; quem confere a soma de verdade é o back-end.
 */
public class EditorCriterios extends JPanel {

    private final Campo campoDescricao = new Campo("Ex.: Conteúdo");
    private final Campo campoPontos = new Campo("Pontos");
    private final JButton btnAdicionar = new JButton(new Icone(Icone.Tipo.MAIS, 18, Color.WHITE));
    private final JPanel linhas = new JPanel(new GridLayout(0, 1, 0, 4));
    private final JLabel lblTotal = new JLabel(" ");

    private final List<String> descricoes = new ArrayList<>();
    private final List<String> pontos = new ArrayList<>();
    private String valorAtividade = "";

    public EditorCriterios() {
        super(new BorderLayout(0, 8));
        setOpaque(false);

        campoPontos.setPreferredSize(new Dimension(78, campoPontos.getPreferredSize().height));
        campoPontos.setHorizontalAlignment(SwingConstants.CENTER);
        campoPontos.setToolTipText("Quantos pontos este critério vale (aceita vírgula, ex.: 2,5)");

        btnAdicionar.setToolTipText("Adicionar critério");
        btnAdicionar.setBackground(Tema.PRIMARIA);
        btnAdicionar.setFocusPainted(false);
        btnAdicionar.setBorderPainted(false);
        btnAdicionar.setContentAreaFilled(false);
        btnAdicionar.setOpaque(false);
        btnAdicionar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnAdicionar.setPreferredSize(new Dimension(40, 40));
        btnAdicionar.setUI(new javax.swing.plaf.basic.BasicButtonUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                Graphics2D g2 = Tema.suave(g);
                g2.setColor(c.isEnabled() ? Tema.PRIMARIA : Tema.CINZA);
                g2.fillRoundRect(0, 0, c.getWidth(), c.getHeight(), 12, 12);
                g2.dispose();
                super.paint(g, c);
            }
        });

        JPanel direita = new JPanel(new BorderLayout(8, 0));
        direita.setOpaque(false);
        direita.add(campoPontos, BorderLayout.CENTER);
        direita.add(btnAdicionar, BorderLayout.EAST);
        JPanel entrada = new JPanel(new BorderLayout(8, 0));
        entrada.setOpaque(false);
        entrada.add(campoDescricao, BorderLayout.CENTER);
        entrada.add(direita, BorderLayout.EAST);

        linhas.setOpaque(false);
        lblTotal.setFont(Tema.fonte(Font.BOLD, 12));

        add(entrada, BorderLayout.NORTH);
        add(linhas, BorderLayout.CENTER);
        add(lblTotal, BorderLayout.SOUTH);

        btnAdicionar.addActionListener(e -> adicionar());
        campoDescricao.addActionListener(e -> campoPontos.requestFocus());   // ENTER: vai para os pontos
        campoPontos.addActionListener(e -> adicionar());                     // ENTER: adiciona
        atualizar();
    }

    /** Pega o que foi digitado e coloca na lista. */
    private void adicionar() {
        String desc = campoDescricao.getText().trim();
        Double p = lerNumero(campoPontos.getText());
        if (desc.isEmpty()) {
            BordaCampo.setErro(campoDescricao, true);
            campoDescricao.requestFocus();
            return;
        }
        if (p == null || p <= 0) {
            BordaCampo.setErro(campoPontos, true);
            campoPontos.requestFocus();
            campoPontos.selectAll();
            return;
        }
        descricoes.add(desc);
        pontos.add(numero(p));
        campoDescricao.setText("");
        campoPontos.setText("");
        BordaCampo.setErro(this, false);
        atualizar();
        campoDescricao.requestFocus();
    }

    private void remover(int i) {
        descricoes.remove(i);
        pontos.remove(i);
        atualizar();
    }

    /** Redesenha as linhas e o total. */
    private void atualizar() {
        linhas.removeAll();
        for (int i = 0; i < descricoes.size(); i++) linhas.add(new Linha(i, descricoes.get(i), pontos.get(i)));

        double soma = 0;
        for (String p : pontos) soma += lerNumero(p);
        Double valor = lerNumero(valorAtividade);
        String de = valor == null ? "" : " de " + numero(valor);
        if (descricoes.isEmpty()) {
            lblTotal.setText("<html>Sem critérios: a atividade recebe uma nota só"
                    + (valor == null ? "." : ", de 0 a " + numero(valor) + ".") + "</html>");
            lblTotal.setForeground(Tema.TEXTO_SUAVE);
            lblTotal.setIcon(null);
        } else if (valor != null && Math.abs(soma - valor) < 0.001) {
            lblTotal.setText("Total: " + numero(soma) + de + " pontos");
            lblTotal.setForeground(Tema.misturar(Tema.SUCESSO, Color.BLACK, 0.15));
            lblTotal.setIcon(new Icone(Icone.Tipo.CHECK, 14, Tema.SUCESSO));
        } else {
            lblTotal.setText("Total: " + numero(soma) + de + " pontos (tem que fechar o valor da atividade)");
            lblTotal.setForeground(Tema.ERRO);
            lblTotal.setIcon(new Icone(Icone.Tipo.ALERTA, 14, Tema.ERRO));
        }
        revalidate();
        repaint();
    }

    // ===== Usado pela tela =====

    public List<String> getDescricoes() { return new ArrayList<>(descricoes); }

    /** Pontos de cada critério, como texto (ex.: "2,5"). Mesma ordem de getDescricoes(). */
    public List<String> getPontos() { return new ArrayList<>(pontos); }

    public void setCriterios(List<String> novasDescricoes, List<String> novosPontos) {
        descricoes.clear();
        pontos.clear();
        descricoes.addAll(novasDescricoes);
        pontos.addAll(novosPontos);
        atualizar();
    }

    /** Valor da atividade (o texto do campo "Valor"), para mostrar o total certo. */
    public void setValorAtividade(String texto) {
        valorAtividade = texto == null ? "" : texto;
        atualizar();
    }

    /** O campo "Valor" avisa este componente sempre que muda. */
    public void acompanhar(JTextField campoValor) {
        campoValor.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { setValorAtividade(campoValor.getText()); }
            @Override public void removeUpdate(DocumentEvent e) { setValorAtividade(campoValor.getText()); }
            @Override public void changedUpdate(DocumentEvent e) { }
        });
    }

    public void limpar() {
        campoDescricao.setText("");
        campoPontos.setText("");
        setCriterios(new ArrayList<>(), new ArrayList<>());
    }

    @Override
    public void requestFocus() { campoDescricao.requestFocus(); }

    /** Contorno vermelho no campo do critério (erro vindo do back-end). */
    public void marcarErro() {
        BordaCampo.setErro(campoDescricao, true);
        campoDescricao.requestFocus();
    }

    // ===== Números (aceita vírgula) =====

    private static Double lerNumero(String texto) {
        try {
            return Double.parseDouble(texto.trim().replace(',', '.'));
        } catch (RuntimeException e) {
            return null;
        }
    }

    private static String numero(double v) {
        return v == Math.floor(v) ? String.valueOf((long) v) : String.valueOf(v).replace('.', ',');
    }

    /** Uma linha da lista: descrição, pontos e o botão de remover. */
    private class Linha extends JPanel {
        Linha(int indice, String descricao, String pts) {
            super(new BorderLayout(10, 0));
            setOpaque(false);
            setBorder(new EmptyBorder(7, 12, 7, 6));

            JLabel lblDesc = new JLabel(descricao);
            lblDesc.setFont(Tema.NEGRITO);
            JLabel lblPontos = new JLabel(pts + (pts.equals("1") ? " ponto" : " pontos"));
            lblPontos.setFont(Tema.NORMAL);
            lblPontos.setForeground(Tema.TEXTO_SUAVE);

            JButton btnRemover = new JButton(new Icone(Icone.Tipo.LIXEIRA, 16, Tema.TEXTO_SUAVE));
            btnRemover.setToolTipText("Remover " + descricao);
            btnRemover.setContentAreaFilled(false);
            btnRemover.setBorderPainted(false);
            btnRemover.setFocusPainted(false);
            btnRemover.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            btnRemover.setPreferredSize(new Dimension(30, 26));
            btnRemover.addActionListener(e -> remover(indice));

            JPanel direita = new JPanel(new BorderLayout(6, 0));
            direita.setOpaque(false);
            direita.add(lblPontos, BorderLayout.CENTER);
            direita.add(btnRemover, BorderLayout.EAST);
            add(lblDesc, BorderLayout.CENTER);
            add(direita, BorderLayout.EAST);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Tema.suave(g);
            g2.setColor(Tema.LINHA_ZEBRA);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            g2.setColor(Tema.BORDA);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            g2.dispose();
        }
    }
}
