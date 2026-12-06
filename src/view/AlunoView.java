package view;

import view.componentes.*;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

/**
 * Alunos (UC003 cadastrar, UC005 consultar pelo nome ou pela matrícula) + edição.
 * A pesquisa acontece enquanto o usuário digita. Clicar num aluno abre a "ficha"
 * com as médias dele em cada disciplina; "Editar" (ou dois cliques) abre no formulário.
 */
public class AlunoView extends Pagina {

    // formulário
    private final Campo campoNome = new Campo("Nome completo do aluno");
    private final Campo campoMatricula = new Campo("Ex.: 2026014");
    private final Combo<Opcao> comboTurma = new Combo<>();
    private final JCheckBox cbDistorcao = new JCheckBox("Distorção idade-série");
    private final Botao btnCadastrar = new Botao("Matricular aluno", Icone.Tipo.MAIS, Botao.Estilo.PRIMARIO);

    // pesquisa + tabela
    private final Campo campoPesquisa = new Campo("Pesquisar por nome ou matrícula...").comIcone(Icone.Tipo.BUSCA);
    private final Combo<Opcao> comboFiltro = new Combo<>();
    private final DefaultTableModel modelo = Tabela.modeloSomenteLeitura("ID", "Nome", "Turma", "Matrícula", "Distorção");
    private final Tabela tabela = new Tabela(modelo);
    private final Cartao cartaoTabela = new Cartao("Alunos cadastrados", " ");
    private final Timer atrasoPesquisa = new Timer(250, null);

    // ficha do aluno
    private final CardLayout cartasFicha = new CardLayout();
    private final JPanel ficha = new JPanel(cartasFicha);
    private final Avatar avatarFicha = new Avatar("?", 46);
    private final JLabel lblNomeFicha = new JLabel();
    private final JLabel lblInfoFicha = Tema.dica("");
    private final JPanel listaMedias = new JPanel(new GridLayout(0, 1, 0, 6));
    private final Botao btnExcluir = new Botao("Excluir", Icone.Tipo.LIXEIRA, Botao.Estilo.SECUNDARIO);
    private final Botao btnEditar = new Botao("Editar", Icone.Tipo.NOTAS, Botao.Estilo.SECUNDARIO);
    private final Cartao cartaoForm = new Cartao("Novo aluno", "Todo aluno pertence a uma turma");
    private final ModoEdicao modo = new ModoEdicao(cartaoForm, btnCadastrar, Icone.Tipo.MAIS,
            "Novo aluno", "Todo aluno pertence a uma turma", "Editar aluno");

    public AlunoView() {
        super("Alunos", "Matricule, edite e pesquise alunos pelo nome ou pela matrícula");

        // ---------- formulário ----------
        cbDistorcao.setOpaque(false);
        cbDistorcao.setFocusPainted(false);
        cbDistorcao.setIconTextGap(10);
        cbDistorcao.setToolTipText("Marque se o aluno está com idade acima da esperada para a série");
        cartaoForm.add(Tema.pilha(14,
                Tema.campo("Nome do aluno", campoNome),
                Tema.ladoALado(12, Tema.campo("Nº de matrícula", campoMatricula), Tema.campo("Turma", comboTurma)),
                cbDistorcao,
                modo.botoes()), BorderLayout.CENTER);
        modo.aoCancelar(this::limparCampos);

        // ---------- ficha ----------
        lblNomeFicha.setFont(Tema.fonte(Font.BOLD, 17));
        JPanel cabFicha = new JPanel(new BorderLayout(12, 0));
        cabFicha.setOpaque(false);
        cabFicha.add(avatarFicha, BorderLayout.WEST);
        JPanel textosFicha = new JPanel(new GridLayout(2, 1));
        textosFicha.setOpaque(false);
        textosFicha.add(lblNomeFicha);
        textosFicha.add(lblInfoFicha);
        cabFicha.add(textosFicha, BorderLayout.CENTER);

        listaMedias.setBackground(Color.WHITE);
        JScrollPane rolaMedias = Rolagem.criarVertical(listaMedias, Color.WHITE);
        rolaMedias.setPreferredSize(new Dimension(200, 150));

        JPanel dados = new JPanel(new BorderLayout(0, 12));
        dados.setOpaque(false);
        dados.add(cabFicha, BorderLayout.NORTH);
        dados.add(rolaMedias, BorderLayout.CENTER);
        dados.add(Tema.fileira(FlowLayout.RIGHT, btnEditar, btnExcluir), BorderLayout.SOUTH);

        JLabel vazio = Tema.dica("Clique em um aluno na tabela para ver a ficha.");
        vazio.setHorizontalAlignment(SwingConstants.CENTER);
        ficha.setOpaque(false);
        ficha.add(vazio, "vazio");
        ficha.add(dados, "dados");

        Cartao cartaoFicha = new Cartao("Ficha do aluno", "Evolução nas disciplinas");
        btnEditar.setVisible(false);
        btnExcluir.setVisible(false);
        cartaoFicha.add(ficha, BorderLayout.CENTER);

        JPanel esquerda = new JPanel(new BorderLayout(0, 18));
        esquerda.setOpaque(false);
        esquerda.add(cartaoForm, BorderLayout.NORTH);
        esquerda.add(cartaoFicha, BorderLayout.CENTER);

        // ---------- tabela ----------
        comboFiltro.setPreferredSize(new Dimension(190, 40));
        JPanel barraPesquisa = new JPanel(new BorderLayout(10, 0));
        barraPesquisa.setOpaque(false);
        barraPesquisa.add(campoPesquisa, BorderLayout.CENTER);
        barraPesquisa.add(comboFiltro, BorderLayout.EAST);

        tabela.esconderColuna(0);
        tabela.setColunaAvatar(1);
        tabela.setColunaEtiqueta(4);
        tabela.setLarguras(0, 230, 95, 105, 100);
        tabela.setMensagemVazia("Nenhum aluno encontrado");   // UC005 FA01

        JPanel miolo = new JPanel(new BorderLayout(0, 12));
        miolo.setOpaque(false);
        miolo.add(barraPesquisa, BorderLayout.NORTH);
        miolo.add(tabela.comRolagem(), BorderLayout.CENTER);
        cartaoTabela.add(miolo, BorderLayout.CENTER);

        tabela.setToolTipText("Dê dois cliques num aluno para editar");
        tabela.addDuploCliqueListener(e -> btnEditar.doClick());   // dois cliques = editar
        setConteudo(new Responsivo(esquerda, cartaoTabela, 380, false, 900, 460));

        campoNome.addActionListener(e -> btnCadastrar.doClick());
        campoMatricula.addActionListener(e -> btnCadastrar.doClick());
        campoMatricula.setToolTipText("Só números, de 4 a 12 dígitos. Não pode repetir.");
        atrasoPesquisa.setRepeats(false);   // espera o usuário parar de digitar
        campoPesquisa.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { atrasoPesquisa.restart(); }
            @Override public void removeUpdate(DocumentEvent e) { atrasoPesquisa.restart(); }
            @Override public void changedUpdate(DocumentEvent e) { }
        });
    }

    // ===== O Controller LÊ =====
    public String getNomeAluno() { return campoNome.getText(); }
    public String getMatricula() { return campoMatricula.getText(); }
    public int getIdTurma() { return comboTurma.getIdSelecionado(); }
    public boolean isDistorcao() { return cbDistorcao.isSelected(); }
    public String getTextoPesquisa() { return campoPesquisa.getText(); }
    public int getIdTurmaFiltro() { return comboFiltro.getIdSelecionado(); }

    /** Id do aluno que está sendo editado no formulário, ou -1 se for um cadastro novo. */
    public int getIdEmEdicao() { return modo.getId(); }

    public int getIdAlunoSelecionado() {
        int l = tabela.getSelectedRow();
        return l < 0 ? -1 : (Integer) modelo.getValueAt(tabela.convertRowIndexToModel(l), 0);
    }

    // ===== O Controller OUVE =====
    /** Botão do formulário no modo de cadastro. */
    public void addCadastrarListener(ActionListener o) { modo.addCadastrarListener(o); }

    /** Botão do formulário no modo de edição ("Salvar alterações"). */
    public void addSalvarEdicaoListener(ActionListener o) { modo.addSalvarListener(o); }

    /** "Editar" na ficha ou dois cliques num aluno: o Controller chama editarAluno(...). */
    public void addEditarListener(ActionListener o) { btnEditar.addActionListener(o); }
    public void addExcluirListener(ActionListener o) { btnExcluir.addActionListener(o); }

    /** Disparado ao digitar na pesquisa ou trocar o filtro de turma. */
    public void addPesquisaListener(ActionListener o) {
        // o aviso vem da tela (e não do Timer que espera o usuário parar de digitar)
        atrasoPesquisa.addActionListener(e -> o.actionPerformed(new ActionEvent(this, ActionEvent.ACTION_PERFORMED, "pesquisa")));
        comboFiltro.aoMudar(o);
    }

    public void addAlunoSelecionadoListener(ActionListener o) {
        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) o.actionPerformed(new ActionEvent(this, ActionEvent.ACTION_PERFORMED, "selecao"));
        });
    }

    // ===== O Controller ATUALIZA =====

    /** Turmas no formulário e no filtro (o filtro ganha "Todas as turmas"). */
    public void carregarTurmas(List<Opcao> turmas) {
        comboTurma.setItens(turmas);
        List<Opcao> filtro = new ArrayList<>();
        filtro.add(new Opcao(-1, "Todas as turmas"));
        filtro.addAll(turmas);
        comboFiltro.setItens(filtro);
    }

    public void limparTabela() { modelo.setRowCount(0); }

    /** matricula = número de matrícula do aluno. */
    public void adicionarAluno(int id, String nome, String turma, String matricula, boolean distorcao) {
        modelo.addRow(new Object[]{id, nome, turma, matricula, distorcao ? "Sim" : "Não"});
    }

    public void setTotal(int encontrados, int total) {
        cartaoTabela.setSubtitulo(encontrados == total ? total + " aluno(s)" : encontrados + " de " + total + " aluno(s)");
    }

    public void selecionarAluno(int id) {
        for (int i = 0; i < modelo.getRowCount(); i++) {
            if (modelo.getValueAt(i, 0).equals(id)) {
                int l = tabela.convertRowIndexToView(i);
                tabela.setRowSelectionInterval(l, l);
                tabela.scrollRectToVisible(tabela.getCellRect(l, 0, true));
                return;
            }
        }
    }

    /** Mostra a ficha. disciplinas/medias/situacoes têm o mesmo tamanho. */
    public void mostrarFicha(String nome, String info, List<String> disciplinas, List<Double> medias, List<String> situacoes) {
        avatarFicha.setNome(nome);
        lblNomeFicha.setText(nome);
        lblInfoFicha.setText(info);
        listaMedias.removeAll();
        if (disciplinas.isEmpty()) listaMedias.add(Tema.dica("A turma ainda não tem disciplinas."));
        for (int i = 0; i < disciplinas.size(); i++) {
            listaMedias.add(new LinhaMedia(disciplinas.get(i), medias.get(i), situacoes.get(i)));
        }
        listaMedias.revalidate();
        listaMedias.repaint();
        btnEditar.setVisible(true);
        btnExcluir.setVisible(true);
        cartasFicha.show(ficha, "dados");
    }

    public void esconderFicha() {
        btnEditar.setVisible(false);
        btnExcluir.setVisible(false);
        cartasFicha.show(ficha, "vazio");
    }

    /** Uma linha da ficha: disciplina, barrinha da média, número e situação. */
    private static class LinhaMedia extends JComponent {
        private final String disciplina, situacao;
        private final Double media;

        LinhaMedia(String disciplina, Double media, String situacao) {
            this.disciplina = disciplina;
            this.media = media;
            this.situacao = situacao;
            setPreferredSize(new Dimension(200, 40));
            setToolTipText(disciplina + ": " + (media == null ? "sem notas" : Tema.media(media)));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Tema.suave(g);
            int w = getWidth(), h = getHeight();
            g2.setColor(Tema.LINHA_ZEBRA);
            g2.fillRoundRect(0, 0, w, h, 12, 12);

            g2.setFont(Tema.NEGRITO);
            g2.setColor(Tema.TEXTO);
            FontMetrics fm = g2.getFontMetrics();
            int base = (h - fm.getHeight()) / 2 + fm.getAscent();
            // etiqueta da situação, à direita
            g2.setFont(Tema.fonte(Font.BOLD, 11));
            FontMetrics fe = g2.getFontMetrics();
            int we = fe.stringWidth(situacao) + 16, he = 22, xe = w - we - 10;
            Color cor = Tema.corDaEtiqueta(situacao);
            g2.setColor(Tema.comAlfa(cor, 30));
            g2.fillRoundRect(xe, (h - he) / 2, we, he, he, he);
            g2.setColor(Tema.misturar(cor, Color.BLACK, 0.25));
            g2.drawString(situacao, xe + 8, (h - fe.getHeight()) / 2 + fe.getAscent());

            // número e barra
            g2.setFont(Tema.NEGRITO);
            String num = media == null ? "—" : Tema.media(media);
            int xn = xe - 12 - fm.stringWidth(num);
            g2.setColor(media == null ? Tema.TEXTO_SUAVE : Tema.TEXTO);
            g2.drawString(num, xn, base);
            int larg = 60, xb = xn - larg - 10;
            g2.setColor(new Color(229, 231, 240));
            g2.fillRoundRect(xb, h / 2 - 3, larg, 6, 6, 6);
            g2.setColor(Tema.TEXTO);
            String nome = disciplina;
            while (nome.length() > 3 && fm.stringWidth(nome) > xb - 24) nome = nome.substring(0, nome.length() - 2) + "…";
            g2.drawString(nome, 12, base);
            if (media != null) {
                g2.setColor(Tema.corDaMedia(media));
                g2.fillRoundRect(xb, h / 2 - 3, (int) (larg * Math.min(1, media / 10)), 6, 6, 6);
            }
            g2.dispose();
        }
    }

    /** Coloca os dados do aluno no formulário, em modo de edição. */
    public void editarAluno(int id, String nome, String matricula, int idTurma, boolean distorcao) {
        campoNome.setText(nome);
        campoMatricula.setText(matricula);
        comboTurma.selecionarId(idTurma);
        cbDistorcao.setSelected(distorcao);
        modo.editar(id, nome);
        campoNome.requestFocus();
    }

    private void limparCampos() {
        campoNome.setText("");
        campoMatricula.setText("");
        cbDistorcao.setSelected(false);
        campoNome.requestFocus();
    }

    /** Limpa os campos e volta para o modo de cadastro. */
    public void limparFormulario() {
        limparCampos();
        modo.sair();
    }

    @Override
    public void destacarCampo(String campo) {
        JComponent c = "turma".equals(campo) ? comboTurma : "matricula".equals(campo) ? campoMatricula : campoNome;
        BordaCampo.setErro(c, true);
        c.requestFocus();
    }
}
