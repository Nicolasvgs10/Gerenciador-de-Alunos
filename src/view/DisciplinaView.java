package view;

import view.componentes.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Disciplinas (UC006 cadastrar, UC007 relacionar à turma, UC008 consultar) + editar e excluir.
 * Clicar numa disciplina da tabela libera a caixa "Turmas da disciplina",
 * já com as turmas atuais marcadas.
 */
public class DisciplinaView extends Pagina {

    /** Textos do enum MetodoCalculo (diagrama de classes). getRegra() devolve um destes. */
    public static final String MEDIA_SIMPLES = "Média simples";
    public static final String MEDIA_PONDERADA = "Média ponderada";

    private final Campo campoNome = new Campo("Ex.: Matemática");
    private final Campo campoCarga = new Campo("Ex.: 80");
    // regra da média: escolha única entre duas opções -> JRadioButton + ButtonGroup (Aula 08)
    private final GrupoOpcoes opcoesRegra = new GrupoOpcoes(Arrays.asList(MEDIA_SIMPLES, MEDIA_PONDERADA));
    private final JLabel lblExplicacaoRegra = Tema.dica(" ");
    private List<String> explicacoes;
    private final Botao btnCadastrar = new Botao("Cadastrar disciplina", Icone.Tipo.MAIS, Botao.Estilo.PRIMARIO);
    private final Botao btnEditar = new Botao("Editar", Icone.Tipo.NOTAS, Botao.Estilo.SECUNDARIO);
    private final Botao btnExcluir = new Botao("Excluir", Icone.Tipo.LIXEIRA, Botao.Estilo.SECUNDARIO);
    private final Cartao cartaoForm = new Cartao("Nova disciplina", "A regra define como a média é calculada");
    private final ModoEdicao modo = new ModoEdicao(cartaoForm, btnCadastrar, Icone.Tipo.MAIS,
            "Nova disciplina", "A regra define como a média é calculada", "Editar disciplina");

    private final Cartao cartaoVinculo = new Cartao("Turmas da disciplina", "Selecione uma disciplina na tabela");
    private final ListaSelecao listaTurmas = new ListaSelecao(150);
    private final Botao btnSalvarVinculo = new Botao("Salvar turmas", Icone.Tipo.CHECK, Botao.Estilo.SUCESSO);

    private final DefaultTableModel modelo = Tabela.modeloSomenteLeitura(
            "ID", "Disciplina", "Carga", "Regra de cálculo", "Turmas", "Atividades");
    private final Tabela tabela = new Tabela(modelo);
    private final Cartao cartaoTabela = new Cartao("Disciplinas cadastradas", " ");

    public DisciplinaView() {
        super("Disciplinas", "Cadastre e edite as disciplinas que você leciona e relacione às turmas");

        cartaoForm.add(Tema.pilha(12,
                Tema.campo("Nome da disciplina", campoNome),
                Tema.campo("Carga horária (h)", campoCarga),
                Tema.campo("Regra da média", opcoesRegra),
                lblExplicacaoRegra,
                modo.botoes()), BorderLayout.CENTER);
        modo.aoCancelar(this::limparCampos);
        // explica a regra escolhida (muda na hora em que o usuário troca)
        opcoesRegra.aoMudar(e -> {
            int i = opcoesRegra.getIndiceSelecionado();
            if (explicacoes != null && i >= 0) lblExplicacaoRegra.setText("<html>" + explicacoes.get(i) + "</html>");
        });

        carregarRegras(Arrays.asList(MEDIA_SIMPLES, MEDIA_PONDERADA), Arrays.asList(
                "Todas as atividades têm o mesmo peso.",
                "Atividades que valem mais pesam mais."));

        cartaoVinculo.add(listaTurmas, BorderLayout.CENTER);
        cartaoVinculo.add(Tema.fileira(FlowLayout.LEFT, btnSalvarVinculo), BorderLayout.SOUTH);
        setVinculoAtivo(false);

        JPanel esquerda = new JPanel(new BorderLayout(0, 18));
        esquerda.setOpaque(false);
        esquerda.add(cartaoForm, BorderLayout.NORTH);
        esquerda.add(cartaoVinculo, BorderLayout.CENTER);

        tabela.esconderColuna(0);
        tabela.setColunaEtiqueta(3);
        tabela.setLarguras(0, 170, 70, 150, 180, 90);
        tabela.setMensagemVazia("Nenhuma disciplina cadastrada");
        tabela.setToolTipText("Clique para marcar as turmas; dois cliques para editar");
        tabela.addDuploCliqueListener(e -> btnEditar.doClick());
        cartaoTabela.getAcoes().add(btnEditar);
        cartaoTabela.getAcoes().add(btnExcluir);
        cartaoTabela.add(tabela.comRolagem(), BorderLayout.CENTER);

        setConteudo(new Responsivo(esquerda, cartaoTabela, 380, false, 900, 400));

        campoNome.addActionListener(e -> btnCadastrar.doClick());
        campoCarga.addActionListener(e -> btnCadastrar.doClick());
    }

    // ===== O Controller LÊ =====
    public String getNomeDisciplina() { return campoNome.getText(); }
    public String getCargaHoraria() { return campoCarga.getText(); }
    public String getRegra() { return opcoesRegra.getSelecionado(); }
    public List<Integer> getTurmasMarcadas() { return listaTurmas.getMarcados(); }

    /** Id da disciplina que está sendo editada no formulário, ou -1 se for um cadastro novo. */
    public int getIdEmEdicao() { return modo.getId(); }

    public int getIdDisciplinaSelecionada() {
        int l = tabela.getSelectedRow();
        return l < 0 ? -1 : (Integer) modelo.getValueAt(tabela.convertRowIndexToModel(l), 0);
    }

    // ===== O Controller OUVE =====
    /** Botão do formulário no modo de cadastro. */
    public void addCadastrarListener(ActionListener o) { modo.addCadastrarListener(o); }

    /** Botão do formulário no modo de edição ("Salvar alterações"). */
    public void addSalvarEdicaoListener(ActionListener o) { modo.addSalvarListener(o); }

    /** "Editar" ou dois cliques numa disciplina: o Controller chama editarDisciplina(...). */
    public void addEditarListener(ActionListener o) { btnEditar.addActionListener(o); }

    public void addExcluirListener(ActionListener o) { btnExcluir.addActionListener(o); }
    public void addSalvarTurmasListener(ActionListener o) { btnSalvarVinculo.addActionListener(o); }

    public void addDisciplinaSelecionadaListener(ActionListener o) {
        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) o.actionPerformed(new ActionEvent(this, ActionEvent.ACTION_PERFORMED, "selecao"));
        });
    }

    // ===== O Controller ATUALIZA =====

    public void carregarRegras(List<String> nomes, List<String> explicacoesDasRegras) {
        explicacoes = explicacoesDasRegras;
        opcoesRegra.setOpcoes(nomes);
        if (!nomes.isEmpty()) lblExplicacaoRegra.setText("<html>" + explicacoes.get(0) + "</html>");
    }

    public void carregarTurmas(List<Opcao> turmas) {
        listaTurmas.setOpcoes(turmas, "Cadastre uma turma primeiro");
        setVinculoAtivo(getIdDisciplinaSelecionada() != -1);
    }

    /** Mostra a disciplina escolhida e marca as turmas dela. nome = null desliga a caixa. */
    public void editarTurmasDe(String nome, List<Integer> idsTurmas) {
        if (nome == null) {
            cartaoVinculo.setSubtitulo("Selecione uma disciplina na tabela");
            listaTurmas.setMarcados(new ArrayList<>());
            setVinculoAtivo(false);
            return;
        }
        cartaoVinculo.setSubtitulo("Marque as turmas de " + nome);
        listaTurmas.setMarcados(idsTurmas);
        setVinculoAtivo(true);
    }

    private void setVinculoAtivo(boolean ativo) {
        listaTurmas.setEnabled(ativo);
        btnSalvarVinculo.setEnabled(ativo);
    }

    public void limparTabela() { modelo.setRowCount(0); }

    public void adicionarDisciplina(int id, String nome, int carga, String regra, String turmas, int atividades) {
        modelo.addRow(new Object[]{id, nome, carga + "h", regra, turmas, atividades});
        cartaoTabela.setSubtitulo(modelo.getRowCount() + " disciplina(s)");
    }

    public void selecionarDisciplina(int id) {
        for (int i = 0; i < modelo.getRowCount(); i++) {
            if (modelo.getValueAt(i, 0).equals(id)) {
                int l = tabela.convertRowIndexToView(i);
                tabela.setRowSelectionInterval(l, l);
                return;
            }
        }
    }

    /** Coloca os dados da disciplina no formulário, em modo de edição. regra = MEDIA_SIMPLES ou MEDIA_PONDERADA. */
    public void editarDisciplina(int id, String nome, int cargaHoraria, String regra) {
        campoNome.setText(nome);
        campoCarga.setText(String.valueOf(cargaHoraria));
        opcoesRegra.setSelecionado(regra);
        modo.editar(id, nome);
        campoNome.requestFocus();
    }

    private void limparCampos() {
        campoNome.setText("");
        campoCarga.setText("");
        opcoesRegra.selecionarPrimeira();
        campoNome.requestFocus();
    }

    /** Limpa os campos e volta para o modo de cadastro. */
    public void limparFormulario() {
        limparCampos();
        modo.sair();
    }

    @Override
    public void destacarCampo(String campo) {
        JComponent c = "carga".equals(campo) ? campoCarga : "regra".equals(campo) ? opcoesRegra : campoNome;
        BordaCampo.setErro(c, true);
        c.requestFocus();
    }
}
