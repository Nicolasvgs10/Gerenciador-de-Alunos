package view;

import view.componentes.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Atividades (UC009 cadastrar, UC011 tipo, UC014 consultar, UC015 relacionar à turma) + edição.
 * A disciplina escolhida no formulário também filtra a tabela.
 * Dois cliques numa atividade mostram todos os dados dela; "Editar" abre no formulário.
 */
public class AtividadeView extends Pagina {

    /**
     * Tipos de atividade: os mesmos do enum TipoAtividade do diagrama de classes V1.3 e do banco V4
     * (antes a tela listava 7 tipos e só aceitava 4). O Controller recarrega a lista com carregarTipos.
     */
    public static final List<String> TIPOS_PADRAO = Arrays.asList("Prova", "Seminário", "Exercício", "Trabalho");

    private final Combo<Opcao> comboDisciplina = new Combo<>();
    private final Campo campoTitulo = new Campo("Ex.: Prova 1 - Frações");
    private final Combo<String> comboTipo = new Combo<>();
    private final Campo campoValor = new Campo("Ex.: 10");
    private final Campo campoAplicacao = new Campo("dd/mm/aaaa").comMascaraData();
    private final Campo campoPrazo = new Campo("dd/mm/aaaa").comMascaraData();
    private final AreaTexto areaDescricao = new AreaTexto(2, "O que os alunos devem fazer?");
    private final ListaSelecao listaTurmas = new ListaSelecao(84);
    private final EditorCriterios editorCriterios = new EditorCriterios();
    private final Botao btnCriar = new Botao("Criar atividade", Icone.Tipo.MAIS, Botao.Estilo.PRIMARIO);
    private final Cartao cartaoForm = new Cartao("Nova atividade", "Todos os campos são obrigatórios (RN002)");
    private final ModoEdicao modo = new ModoEdicao(cartaoForm, btnCriar, Icone.Tipo.MAIS,
            "Nova atividade", "Todos os campos são obrigatórios (RN002)", "Editar atividade");

    private final DefaultTableModel modelo = Tabela.modeloSomenteLeitura(
            "ID", "Título", "Tipo", "Prazo", "Valor", "Notas", "Situação");
    private final Tabela tabela = new Tabela(modelo);
    private final Cartao cartaoTabela = new Cartao("Atividades", " ");
    private final Botao btnEditar = new Botao("Editar", Icone.Tipo.NOTAS, Botao.Estilo.SECUNDARIO);
    private final Botao btnExcluir = new Botao("Excluir", Icone.Tipo.LIXEIRA, Botao.Estilo.SECUNDARIO);

    public AtividadeView() {
        super("Atividades", "Crie, edite e consulte as atividades de cada disciplina");

        comboTipo.setItens(TIPOS_PADRAO);
        campoAplicacao.setToolTipText("Digite só os números: a barra aparece sozinha");
        campoPrazo.setToolTipText("Digite só os números: a barra aparece sozinha");

        cartaoForm.add(Tema.pilha(11,
                Tema.campo("Disciplina", comboDisciplina),
                Tema.campo("Título", campoTitulo),
                Tema.ladoALado(10, Tema.campo("Tipo", comboTipo), Tema.campo("Valor (pontos)", campoValor)),
                Tema.ladoALado(10, Tema.campo("Aplicação", campoAplicacao), Tema.campo("Prazo de entrega", campoPrazo)),
                Tema.campo("Descrição", areaDescricao),
                Tema.campo("Turmas que farão a atividade", listaTurmas),
                Tema.campo("Critérios de avaliação (opcional)", editorCriterios),
                modo.botoes()), BorderLayout.CENTER);
        modo.aoCancelar(this::limparCampos);
        editorCriterios.acompanhar(campoValor);   // o total dos critérios acompanha o "Valor"

        // o formulário fica no topo da coluna (a página inteira rola quando a janela é baixa)
        JPanel colunaForm = new JPanel(new BorderLayout());
        colunaForm.setOpaque(false);
        colunaForm.add(cartaoForm, BorderLayout.NORTH);

        tabela.esconderColuna(0);
        tabela.setColunaEtiqueta(2);
        tabela.setColunaEtiqueta(6);
        tabela.setLarguras(0, 240, 108, 100, 52, 58, 102);
        tabela.setMensagemVazia("Nenhuma atividade nesta disciplina ainda");
        tabela.setToolTipText("Dê dois cliques para ver todos os dados");
        cartaoTabela.getAcoes().add(btnEditar);
        cartaoTabela.getAcoes().add(btnExcluir);
        cartaoTabela.add(tabela.comRolagem(), BorderLayout.CENTER);

        setConteudo(new Responsivo(colunaForm, cartaoTabela, 380, false, 920, 380));
    }

    private void limparCampos() {
        comboDisciplina.setEnabled(true);   // destrava a disciplina ao sair da edição
        campoTitulo.setText("");
        campoValor.setText("");
        campoAplicacao.setText("");
        campoPrazo.setText("");
        areaDescricao.setTexto("");
        listaTurmas.setMarcados(new ArrayList<>());
        editorCriterios.limpar();
        campoTitulo.requestFocus();
    }

    // ===== O Controller LÊ =====
    public int getIdDisciplina() { return comboDisciplina.getIdSelecionado(); }
    public String getTitulo() { return campoTitulo.getText(); }
    public String getTipo() { return (String) comboTipo.getSelectedItem(); }
    public String getValor() { return campoValor.getText(); }
    public String getAplicacao() { return campoAplicacao.getText(); }
    public String getPrazo() { return campoPrazo.getText(); }
    public String getDescricao() { return areaDescricao.getTexto(); }
    public List<Integer> getTurmasMarcadas() { return listaTurmas.getMarcados(); }

    /** Descrições dos critérios de avaliação. Lista vazia = nota única. */
    public List<String> getCriteriosDescricoes() { return editorCriterios.getDescricoes(); }

    /** Pontos de cada critério, como texto (ex.: "2,5"), na mesma ordem das descrições. */
    public List<String> getCriteriosPontos() { return editorCriterios.getPontos(); }

    public int getIdAtividadeSelecionada() {
        int l = tabela.getSelectedRow();
        return l < 0 ? -1 : (Integer) modelo.getValueAt(tabela.convertRowIndexToModel(l), 0);
    }

    /** Id da atividade que está sendo editada no formulário, ou -1 se for um cadastro novo. */
    public int getIdEmEdicao() { return modo.getId(); }

    // ===== O Controller OUVE =====
    /** Botão do formulário no modo de cadastro. */
    public void addCriarListener(ActionListener o) { modo.addCadastrarListener(o); }

    /** Botão do formulário no modo de edição ("Salvar alterações"). */
    public void addSalvarEdicaoListener(ActionListener o) { modo.addSalvarListener(o); }

    /** Botão "Editar": o Controller busca os dados e chama editarAtividade(...). */
    public void addEditarListener(ActionListener o) { btnEditar.addActionListener(o); }

    public void addExcluirListener(ActionListener o) { btnExcluir.addActionListener(o); }
    public void addDisciplinaAlteradaListener(ActionListener o) { comboDisciplina.aoMudar(o); }

    /** Dois cliques numa linha da tabela (mostrar os detalhes). */
    public void addDetalhesListener(ActionListener o) { tabela.addDuploCliqueListener(o); }

    // ===== O Controller ATUALIZA =====
    public void carregarDisciplinas(List<Opcao> disciplinas) { comboDisciplina.setItens(disciplinas); }
    public void carregarTipos(List<String> tipos) { comboTipo.setItens(tipos); }

    /** Só as turmas relacionadas à disciplina (FA02). */
    public void carregarTurmas(List<Opcao> turmas) {
        listaTurmas.setOpcoes(turmas, "Esta disciplina ainda não tem turmas");
    }

    public void setNomeDisciplina(String nome) {
        cartaoTabela.setTitulo(nome == null ? "Atividades" : "Atividades de " + nome);
    }

    public void limparTabela() { modelo.setRowCount(0); }

    public void adicionarAtividade(int id, String titulo, String tipo, String prazo,
                                   String valor, String notas, String situacao) {
        modelo.addRow(new Object[]{id, titulo, tipo, prazo, valor, notas, situacao});
        cartaoTabela.setSubtitulo(modelo.getRowCount() + " atividade(s)");
    }

    public void setSubtituloTabela(String texto) { cartaoTabela.setSubtitulo(texto); }

    /**
     * UC014 passo 7: mostra todos os dados da atividade numa janela com o visual do sistema.
     * tipo e situacao ("Aberta"/"Encerrada") viram etiquetas coloridas, como na tabela.
     */
    public void mostrarDetalhes(String titulo, String tipo, String situacao, String disciplina,
                                String turmas, String aplicacao, String prazo, String valor,
                                String criterios, int notasLancadas, int totalAlunos, String descricao) {
        JDialog janela = new JDialog(SwingUtilities.getWindowAncestor(this), titulo,
                Dialog.ModalityType.APPLICATION_MODAL);

        // ---- topo: título + etiquetas
        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(Tema.fonte(Font.BOLD, 20));
        lblTitulo.setForeground(Tema.TEXTO);

        JPanel etiquetas = new JPanel();
        etiquetas.setLayout(new BoxLayout(etiquetas, BoxLayout.X_AXIS));
        etiquetas.setOpaque(false);
        etiquetas.add(new Etiqueta(tipo, Tema.corDaEtiqueta(tipo)));
        etiquetas.add(Box.createHorizontalStrut(8));
        etiquetas.add(new Etiqueta(situacao, Tema.corDaEtiqueta(situacao)));

        JPanel topo = Tema.pilha(10, lblTitulo, etiquetas);
        topo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Tema.BORDA),
                BorderFactory.createEmptyBorder(0, 0, 16, 0)));

        // ---- dados em duas colunas
        Color corNotas = notasLancadas == 0 ? Tema.CINZA
                : notasLancadas >= totalAlunos ? Tema.SUCESSO : Tema.AVISO;
        JPanel caixaNotas = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        caixaNotas.setOpaque(false);
        caixaNotas.add(new Etiqueta(notasLancadas + " de " + totalAlunos + " alunos", corNotas));

        JPanel grade = new JPanel(new GridLayout(0, 2, 24, 16));
        grade.setOpaque(false);
        grade.add(Tema.campo("Disciplina", valorDetalhe(disciplina)));
        grade.add(Tema.campo("Turmas", valorDetalhe(turmas)));
        grade.add(Tema.campo("Aplicação", valorDetalhe(aplicacao)));
        grade.add(Tema.campo("Prazo de entrega", valorDetalhe(prazo)));
        grade.add(Tema.campo("Valor", valorDetalhe(valor)));
        grade.add(Tema.campo("Critérios", valorDetalhe(criterios)));
        grade.add(Tema.campo("Notas lançadas", caixaNotas));

        // ---- descrição num bloco cinza claro
        JLabel lblDescricao = new JLabel("<html><div style='width:400px'>"
                + html(descricao).replace("\n", "<br>") + "</div></html>");
        lblDescricao.setFont(Tema.NORMAL);
        lblDescricao.setForeground(Tema.TEXTO);
        JPanel blocoDescricao = new JPanel(new BorderLayout());
        blocoDescricao.setBackground(Tema.FUNDO);
        blocoDescricao.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        blocoDescricao.add(lblDescricao);

        // ---- rodapé
        Botao btnFechar = new Botao("Fechar", Botao.Estilo.PRIMARIO);
        btnFechar.addActionListener(e -> janela.dispose());
        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        rodape.setOpaque(false);
        rodape.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));
        rodape.add(btnFechar);

        JPanel conteudo = new JPanel(new BorderLayout());
        conteudo.setBackground(Tema.CARTAO);
        conteudo.setBorder(BorderFactory.createEmptyBorder(24, 28, 20, 28));
        conteudo.add(Tema.pilha(18, topo, grade, Tema.campo("Descrição", blocoDescricao)), BorderLayout.CENTER);
        conteudo.add(rodape, BorderLayout.SOUTH);

        janela.setContentPane(conteudo);
        janela.getRootPane().setDefaultButton(btnFechar);   // Enter fecha
        janela.getRootPane().registerKeyboardAction(e -> janela.dispose(),   // Esc fecha
                KeyStroke.getKeyStroke("ESCAPE"), JComponent.WHEN_IN_FOCUSED_WINDOW);
        janela.setResizable(false);
        janela.pack();
        janela.setLocationRelativeTo(this);
        janela.setVisible(true);
    }

    /** Valor de um campo dos detalhes (quebra a linha se for comprido). */
    private static JLabel valorDetalhe(String texto) {
        JLabel l = new JLabel("<html><div style='width:180px'>" + html(texto) + "</div></html>");
        l.setFont(Tema.NORMAL);
        l.setForeground(Tema.TEXTO);
        return l;
    }

    /** Evita que um "<" digitado pelo usuário quebre o HTML do JLabel. */
    private static String html(String texto) {
        if (texto == null || texto.isBlank()) return "—";
        return texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    /**
     * Coloca os dados da atividade no formulário, em modo de edição.
     * Troca a disciplina primeiro (o Controller recarrega as turmas dela) e depois marca as turmas.
     * A disciplina fica travada até salvar ou cancelar. Valor que não está na lista (tipo, disciplina)
     * deixa o campo sem escolha, e a validação do back-end avisa ao salvar.
     * Datas no formato "dd/mm/aaaa"; valor como texto (ex.: "10" ou "2,5").
     */
    public void editarAtividade(int id, int idDisciplina, String titulo, String tipo, String valor,
                                String aplicacao, String prazo, String descricao, List<Integer> idsTurmas) {
        comboDisciplina.selecionarId(idDisciplina);
        comboDisciplina.setEnabled(false);   // a atividade pertence a esta disciplina: não muda durante a edição
        campoTitulo.setText(titulo);
        comboTipo.selecionarTexto(tipo);
        campoValor.setText(valor);
        campoAplicacao.setText(aplicacao);
        campoPrazo.setText(prazo);
        areaDescricao.setTexto(descricao);
        listaTurmas.setMarcados(idsTurmas);
        modo.editar(id, titulo);
        campoTitulo.requestFocus();
    }

    /**
     * Mostra os critérios da atividade que está sendo editada.
     * Chamar depois de editarAtividade(...). Listas vazias = nota única.
     */
    public void setCriterios(List<String> descricoes, List<String> pontos) {
        editorCriterios.setCriterios(descricoes, pontos);
    }

    /** Limpa os campos e volta para o modo de cadastro. */
    public void limparFormulario() {
        limparCampos();
        modo.sair();
    }

    @Override
    public void destacarCampo(String campo) {
        JComponent c;
        switch (campo == null ? "" : campo) {
            case "disciplina": c = comboDisciplina; break;
            case "tipo":       c = comboTipo; break;
            case "aplicacao":  c = campoAplicacao; break;
            case "prazo":      c = campoPrazo; break;
            case "valor":      c = campoValor; break;
            case "descricao":  c = areaDescricao; break;
            case "turmas":     c = listaTurmas; break;
            case "criterios":  editorCriterios.marcarErro(); return;
            default:           c = campoTitulo;
        }
        BordaCampo.setErro(c, true);
        c.requestFocus();
    }
}
