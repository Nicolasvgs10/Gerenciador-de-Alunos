package view;

import view.componentes.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Arrays;
import java.util.List;

/**
 * Turmas (UC002 cadastrar, UC004 consultar com os alunos) + edição.
 * Janela larga: formulário e alunos à esquerda, tabela à direita.
 * Janela estreita: tudo empilhado, com rolagem.
 */
public class TurmaView extends Pagina {

    private final Campo campoNome = new Campo("Ex.: 1º Ano A");
    private final Campo campoAno = new Campo("Ex.: 2026");
    // turno: escolha única entre poucas opções -> JRadioButton + ButtonGroup (Aula 08)
    private final GrupoOpcoes opcoesTurno = new GrupoOpcoes(Arrays.asList("Manhã", "Tarde", "Noite"));
    private final Botao btnCadastrar = new Botao("Cadastrar turma", Icone.Tipo.MAIS, Botao.Estilo.PRIMARIO);
    private final Botao btnEditar = new Botao("Editar", Icone.Tipo.NOTAS, Botao.Estilo.SECUNDARIO);
    private final Botao btnExcluir = new Botao("Excluir", Icone.Tipo.LIXEIRA, Botao.Estilo.SECUNDARIO);
    private final Cartao cartaoForm = new Cartao("Nova turma", "Os alunos são vinculados a uma turma");
    private final ModoEdicao modo = new ModoEdicao(cartaoForm, btnCadastrar, Icone.Tipo.MAIS,
            "Nova turma", "Os alunos são vinculados a uma turma", "Editar turma");

    private final DefaultTableModel modelo = Tabela.modeloSomenteLeitura("ID", "Turma", "Ano", "Turno", "Alunos");
    private final Tabela tabela = new Tabela(modelo);
    private final Cartao cartaoTabela = new Cartao("Turmas cadastradas", " ");

    private final DefaultListModel<String> modeloAlunos = new DefaultListModel<>();
    private final JList<String> listaAlunos = new JList<>(modeloAlunos);
    private final Cartao cartaoAlunos = new Cartao("Alunos da turma", "Clique em uma turma na tabela");

    public TurmaView() {
        super("Turmas", "Cadastre, edite e consulte suas turmas e os alunos de cada uma");

        // ---------- formulário (cadastrar ou editar) ----------
        cartaoForm.add(Tema.pilha(14,
                Tema.campo("Nome da turma", campoNome),
                Tema.campo("Ano", campoAno),
                Tema.campo("Turno", opcoesTurno),
                modo.botoes()), BorderLayout.CENTER);
        modo.aoCancelar(this::limparCampos);

        // ---------- alunos da turma selecionada ----------
        listaAlunos.setCellRenderer(new RenderAluno());
        listaAlunos.setFixedCellHeight(44);
        listaAlunos.setSelectionModel(new DefaultListSelectionModel() {   // lista só para ver
            @Override public void setSelectionInterval(int a, int b) { }
        });
        JScrollPane rolaAlunos = Rolagem.criar(listaAlunos);
        rolaAlunos.setPreferredSize(new Dimension(200, 150));
        cartaoAlunos.add(rolaAlunos, BorderLayout.CENTER);

        JPanel esquerda = new JPanel(new BorderLayout(0, 18));
        esquerda.setOpaque(false);
        esquerda.add(cartaoForm, BorderLayout.NORTH);
        esquerda.add(cartaoAlunos, BorderLayout.CENTER);

        // ---------- tabela ----------
        tabela.esconderColuna(0);
        tabela.setColunaEtiqueta(3);
        tabela.setLarguras(0, 220, 80, 110, 80);
        tabela.setMensagemVazia("Nenhuma turma cadastrada. Comece pelo formulário.");
        tabela.setToolTipText("Dê dois cliques numa turma para editar");
        cartaoTabela.getAcoes().add(btnEditar);
        cartaoTabela.getAcoes().add(btnExcluir);
        cartaoTabela.add(tabela.comRolagem(), BorderLayout.CENTER);

        setConteudo(new Responsivo(esquerda, cartaoTabela, 360, false, 860, 420));

        campoNome.addActionListener(e -> btnCadastrar.doClick());
        campoAno.addActionListener(e -> btnCadastrar.doClick());
        tabela.addDuploCliqueListener(e -> btnEditar.doClick());   // dois cliques = editar
    }

    private void limparCampos() {
        campoNome.setText("");
        campoAno.setText("");
        opcoesTurno.selecionarPrimeira();
        campoNome.requestFocus();
    }

    /** Desenha cada aluno da lista com avatar. */
    private static class RenderAluno extends JPanel implements ListCellRenderer<String> {
        private String nome = "";
        RenderAluno() { setOpaque(true); setBackground(Color.WHITE); }

        @Override
        public Component getListCellRendererComponent(JList<? extends String> l, String v, int i, boolean s, boolean f) {
            nome = v;
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = Tema.suave(g);
            if (nome.startsWith("(")) {
                g2.setColor(Tema.TEXTO_SUAVE);
                g2.setFont(Tema.NORMAL);
                g2.drawString(nome, 6, 26);
            } else {
                Avatar.desenhar(g2, nome, 4, 7, 30);
                g2.setColor(Tema.TEXTO);
                g2.setFont(Tema.NORMAL);
                g2.drawString(nome, 46, 27);
            }
            g2.dispose();
        }
    }

    // ===== O Controller LÊ =====
    public String getNomeTurma() { return campoNome.getText(); }
    public String getAno() { return campoAno.getText(); }
    public String getTurno() { return opcoesTurno.getSelecionado(); }

    public int getIdTurmaSelecionada() {
        int l = tabela.getSelectedRow();
        return l < 0 ? -1 : (Integer) modelo.getValueAt(tabela.convertRowIndexToModel(l), 0);
    }

    /** Id da turma que está sendo editada no formulário, ou -1 se for um cadastro novo. */
    public int getIdEmEdicao() { return modo.getId(); }

    // ===== O Controller OUVE =====
    /** Botão do formulário no modo de cadastro. */
    public void addCadastrarListener(ActionListener o) { modo.addCadastrarListener(o); }

    /** Botão do formulário no modo de edição ("Salvar alterações"). */
    public void addSalvarEdicaoListener(ActionListener o) { modo.addSalvarListener(o); }

    /** "Editar" ou dois cliques numa turma: o Controller busca os dados e chama editarTurma(...). */
    public void addEditarListener(ActionListener o) { btnEditar.addActionListener(o); }

    public void addExcluirListener(ActionListener o) { btnExcluir.addActionListener(o); }

    /** Avisado quando o usuário seleciona uma turma na tabela. */
    public void addTurmaSelecionadaListener(ActionListener o) {
        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) o.actionPerformed(new ActionEvent(this, ActionEvent.ACTION_PERFORMED, "selecao"));
        });
    }

    // ===== O Controller ATUALIZA =====
    public void limparTabela() { modelo.setRowCount(0); }

    public void adicionarTurma(int id, String nome, int ano, String turno, int qtdAlunos) {
        modelo.addRow(new Object[]{id, nome, ano, turno, qtdAlunos});
        cartaoTabela.setSubtitulo(modelo.getRowCount() + " turma(s)");
    }

    public void selecionarTurma(int id) {
        for (int i = 0; i < modelo.getRowCount(); i++) {
            if (modelo.getValueAt(i, 0).equals(id)) {
                int l = tabela.convertRowIndexToView(i);
                tabela.setRowSelectionInterval(l, l);
                return;
            }
        }
    }

    /** Coloca os dados da turma no formulário, em modo de edição. */
    public void editarTurma(int id, String nome, int ano, String turno) {
        campoNome.setText(nome);
        campoAno.setText(String.valueOf(ano));
        opcoesTurno.setSelecionado(turno);
        modo.editar(id, nome);
        campoNome.requestFocus();
    }

    public void mostrarAlunos(String nomeTurma, List<String> nomes) {
        modeloAlunos.clear();
        if (nomeTurma == null) {
            cartaoAlunos.setTitulo("Alunos da turma");
            cartaoAlunos.setSubtitulo("Clique em uma turma na tabela");
            return;
        }
        cartaoAlunos.setTitulo("Alunos do " + nomeTurma);
        cartaoAlunos.setSubtitulo(nomes.size() + " aluno(s) matriculado(s)");
        if (nomes.isEmpty()) modeloAlunos.addElement("(nenhum aluno nesta turma ainda)");
        for (String n : nomes) modeloAlunos.addElement(n);
    }

    /** Limpa os campos e volta para o modo de cadastro. */
    public void limparFormulario() {
        limparCampos();
        modo.sair();
    }

    @Override
    public void destacarCampo(String campo) {
        JComponent c = "ano".equals(campo) ? campoAno : "turno".equals(campo) ? opcoesTurno : campoNome;
        BordaCampo.setErro(c, true);
        c.requestFocus();
    }
}
