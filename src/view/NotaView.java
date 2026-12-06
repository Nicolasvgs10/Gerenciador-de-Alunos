package view;

import view.componentes.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import java.util.ArrayList;

/**
 * Lançamento de notas (UC010), seguindo o diagrama de atividades:
 * "selecionar atividade" -> "selecionar aluno e informar a nota" -> [válida] atualizar nota.
 *
 * Como usar:
 *   1. escolha a disciplina e a atividade lá em cima;
 *   2. clique em um aluno na tabela;
 *   3. digite a nota no painel da direita e aperte ENTER (ou "Salvar nota").
 *      O sistema salva e já seleciona o próximo aluno.
 */
public class NotaView extends Pagina {

    private final Combo<Opcao> comboDisciplina = new Combo<>();
    private final Combo<Opcao> comboAtividade = new Combo<>();
    private final Combo<Opcao> comboTurma = new Combo<>();

    // tabela (só para ver e escolher o aluno)
    private final DefaultTableModel modelo = Tabela.modeloSomenteLeitura("ID", "Aluno", "Turma", "Nota", "Aproveitamento");
    private final Tabela tabela = new Tabela(modelo);
    private final Cartao cartaoTabela = new Cartao("Alunos", " ");
    private final Etiqueta etqLancadas = new Etiqueta("0 de 0 com nota", Tema.CINZA);

    // painel de lançamento
    private final CardLayout cartasPainel = new CardLayout();
    private final JPanel painel = new JPanel(cartasPainel);
    private final Avatar avatar = new Avatar("?", 64);
    private final JLabel lblNome = new JLabel(" ", SwingConstants.CENTER);
    private final JLabel lblTurma = Tema.dica(" ");
    private final Campo campoNota = new Campo("0");
    private final JLabel lblLimite = Tema.dica(" ");

    // critérios de avaliação: um campo para cada critério (quando a atividade tem mais de um)
    private final CardLayout cartasNota = new CardLayout();
    private final JPanel areaNota = new JPanel(cartasNota);
    private final JPanel painelCriterios = new JPanel(new GridLayout(0, 1, 0, 8));
    private final List<Campo> camposCriterio = new ArrayList<>();
    private final List<String> maximosCriterio = new ArrayList<>();
    private final JLabel lblTotal = new JLabel(" ", SwingConstants.CENTER);
    private final JLabel lblEnter = Tema.dica(" ");
    private boolean comCriterios = false;
    private final Botao btnSalvar = new Botao("Salvar nota", Icone.Tipo.CHECK, Botao.Estilo.PRIMARIO);
    private final Botao btnApagar = new Botao("Deixar sem nota", Botao.Estilo.SECUNDARIO);
    private final JLabel lblVazio = Tema.dica(" ");

    public NotaView() {
        super("Lançamento de notas", "Escolha a atividade, clique no aluno e digite a nota");

        // ---------- passo 1: filtros ----------
        Cartao filtros = new Cartao();
        filtros.add(new GradeResponsiva(200, 14,
                Tema.campo("1. Disciplina", comboDisciplina),
                Tema.campo("2. Atividade", comboAtividade),
                Tema.campo("Turma (opcional)", comboTurma)), BorderLayout.CENTER);

        // ---------- passo 2: tabela ----------
        tabela.esconderColuna(0);
        tabela.setColunaAvatar(1);
        tabela.setColunaProgresso(4, 10, true);
        tabela.setLarguras(0, 240, 100, 115, 200);
        tabela.setMensagemVazia("Escolha uma atividade lá em cima");
        tabela.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        cartaoTabela.getAcoes().add(etqLancadas);
        cartaoTabela.add(tabela.comRolagem(), BorderLayout.CENTER);
        JLabel dica = Tema.dica("3. Clique em um aluno para lançar ou alterar a nota dele.");
        dica.setIcon(new Icone(Icone.Tipo.INFO, 15, Tema.TEXTO_SUAVE));
        dica.setIconTextGap(8);
        cartaoTabela.add(dica, BorderLayout.SOUTH);

        // ---------- passo 3: painel de lançamento ----------
        lblNome.setFont(Tema.fonte(Font.BOLD, 18));
        lblNome.setForeground(Tema.TEXTO);
        lblTurma.setHorizontalAlignment(SwingConstants.CENTER);
        lblLimite.setHorizontalAlignment(SwingConstants.CENTER);
        campoNota.setFont(Tema.fonte(Font.BOLD, 28));
        campoNota.setHorizontalAlignment(SwingConstants.CENTER);
        campoNota.setBorder(new BordaCampo(new Insets(12, 14, 12, 14)));
        campoNota.setToolTipText("Aceita vírgula, ex.: 7,5");

        JPanel avatarCentro = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        avatarCentro.setOpaque(false);
        avatarCentro.add(avatar);

        // nota única: um campo grande. Com critérios: um campo por critério + o total.
        painelCriterios.setOpaque(false);
        lblTotal.setFont(Tema.fonte(Font.BOLD, 15));
        lblTotal.setForeground(Tema.TEXTO);
        areaNota.setOpaque(false);
        areaNota.add(Tema.pilha(8, Tema.rotulo("Nota"), campoNota, lblLimite), "unica");
        areaNota.add(Tema.pilha(10, Tema.rotulo("Notas por critério"), painelCriterios, lblTotal), "criterios");

        JPanel aluno = Tema.pilha(8,
                avatarCentro, lblNome, lblTurma,
                (JComponent) Box.createVerticalStrut(6),
                areaNota,
                (JComponent) Box.createVerticalStrut(6),
                btnSalvar, btnApagar);
        JLabel enter = lblEnter;
        textoEnter(false);
        enter.setHorizontalAlignment(SwingConstants.CENTER);
        JPanel comAluno = new JPanel(new BorderLayout());
        comAluno.setOpaque(false);
        comAluno.add(aluno, BorderLayout.NORTH);
        comAluno.add(enter, BorderLayout.SOUTH);

        JPanel semAluno = new JPanel(new GridBagLayout());
        semAluno.setOpaque(false);
        lblVazio.setHorizontalAlignment(SwingConstants.CENTER);
        lblVazio.setIcon(new Icone(Icone.Tipo.ALUNOS, 40, new Color(196, 201, 214)));
        lblVazio.setHorizontalTextPosition(SwingConstants.CENTER);
        lblVazio.setVerticalTextPosition(SwingConstants.BOTTOM);
        lblVazio.setIconTextGap(14);
        semAluno.add(lblVazio);

        painel.setOpaque(false);
        painel.add(semAluno, "vazio");
        painel.add(comAluno, "aluno");
        Cartao cartaoLancar = new Cartao("Lançar nota", "Aluno selecionado na tabela");
        cartaoLancar.add(painel, BorderLayout.CENTER);
        esconderAluno("Clique em um aluno na tabela");

        // janela larga: tabela + painel à direita; estreita: o painel desce para baixo da tabela
        JPanel baixo = new Responsivo(cartaoLancar, cartaoTabela, 320, true, 860, 400);

        JPanel corpo = new JPanel(new BorderLayout(0, 18));
        corpo.setOpaque(false);
        corpo.add(filtros, BorderLayout.NORTH);
        corpo.add(baixo, BorderLayout.CENTER);
        setConteudo(corpo);

        campoNota.addActionListener(e -> btnSalvar.doClick());   // ENTER = salvar
    }

    // ===== O Controller LÊ =====
    public int getIdDisciplina() { return comboDisciplina.getIdSelecionado(); }
    public int getIdAtividade() { return comboAtividade.getIdSelecionado(); }
    public int getIdTurma() { return comboTurma.getIdSelecionado(); }

    /**
     * O que foi digitado em cada critério, na ordem dos critérios.
     * Atividade de nota única: lista com um item (o campo "Nota").
     */
    public List<String> getNotasDigitadas() {
        List<String> lista = new ArrayList<>();
        if (!comCriterios) {
            lista.add(campoNota.getText());
        } else {
            for (Campo c : camposCriterio) lista.add(c.getText());
        }
        return lista;
    }

    public int getIdAlunoSelecionado() {
        int l = tabela.getSelectedRow();
        return l < 0 ? -1 : (Integer) modelo.getValueAt(tabela.convertRowIndexToModel(l), 0);
    }

    // ===== O Controller OUVE =====
    public void addDisciplinaAlteradaListener(ActionListener o) { comboDisciplina.aoMudar(o); }
    public void addAtividadeAlteradaListener(ActionListener o) { comboAtividade.aoMudar(o); }
    public void addTurmaAlteradaListener(ActionListener o) { comboTurma.aoMudar(o); }
    public void addSalvarNotaListener(ActionListener o) { btnSalvar.addActionListener(o); }
    public void addApagarNotaListener(ActionListener o) { btnApagar.addActionListener(o); }

    public void addAlunoSelecionadoListener(ActionListener o) {
        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) o.actionPerformed(new ActionEvent(this, ActionEvent.ACTION_PERFORMED, "selecao"));
        });
    }

    // ===== O Controller ATUALIZA =====
    public void carregarDisciplinas(List<Opcao> l) { comboDisciplina.setItens(l); }

    /** Abre a tela já na atividade (usado depois de criar uma atividade: UC009, passo 11). */
    public void selecionarAtividade(int idDisciplina, int idAtividade) {
        comboDisciplina.selecionarId(idDisciplina);   // o Controller recarrega as atividades
        comboAtividade.selecionarId(idAtividade);
    }
    public void carregarAtividades(List<Opcao> l) { comboAtividade.setItens(l); }

    /** Turmas da atividade, com "Todas as turmas" no começo. */
    public void carregarTurmas(List<Opcao> turmas) {
        List<Opcao> lista = new ArrayList<>();
        lista.add(new Opcao(-1, "Todas as turmas"));
        lista.addAll(turmas);
        comboTurma.setItens(lista);
    }

    public void setTituloTabela(String titulo, String subtitulo) {
        cartaoTabela.setTitulo(titulo);
        cartaoTabela.setSubtitulo(subtitulo);
    }

    public void setContador(int comNota, int total) {
        Color cor = total == 0 ? Tema.CINZA : comNota == total ? Tema.SUCESSO : Tema.AVISO;
        etqLancadas.setTexto(comNota + " de " + total + " com nota", cor);
    }

    public void setMensagemVazia(String msg) { tabela.setMensagemVazia(msg); }

    public void limparTabela() { modelo.setRowCount(0); }

    /** nota = null quando o aluno ainda não tem nota (aparece "—"). */
    public void adicionarAluno(int id, String nome, String turma, String nota, Double aproveitamento) {
        modelo.addRow(new Object[]{id, nome, turma, nota, aproveitamento});
    }

    /** Atualiza a linha do aluno depois de salvar. */
    public void atualizarLinha(int idAluno, String nota, Double aproveitamento) {
        for (int i = 0; i < modelo.getRowCount(); i++) {
            if (modelo.getValueAt(i, 0).equals(idAluno)) {
                modelo.setValueAt(nota, i, 3);
                modelo.setValueAt(aproveitamento, i, 4);
                return;
            }
        }
    }

    /**
     * Mostra o aluno com um campo para cada critério de avaliação.
     * criterios, maximos e notasAtuais têm o mesmo tamanho (nota atual = null se ainda não tem).
     * Com um critério só, a tela fica igual à de nota única.
     * notaAtual = soma dos critérios (ou null).
     */
    public void mostrarAluno(String nome, String turma, String notaAtual, String valorMaximo,
                             List<String> criterios, List<String> maximos, List<String> notasAtuais) {
        if (criterios.size() <= 1) {
            mostrarAluno(nome, turma, notaAtual, valorMaximo);
            return;
        }
        comCriterios = true;
        painelCriterios.removeAll();
        camposCriterio.clear();
        maximosCriterio.clear();
        maximosCriterio.addAll(maximos);
        for (int i = 0; i < criterios.size(); i++) {
            Campo campo = new Campo("0 a " + maximos.get(i));
            campo.setFont(Tema.fonte(Font.BOLD, 18));
            campo.setHorizontalAlignment(SwingConstants.CENTER);
            campo.setPreferredSize(new Dimension(86, 44));
            campo.setText(notasAtuais.get(i) == null ? "" : notasAtuais.get(i));
            campo.setToolTipText("Aceita vírgula, ex.: 2,5");
            final int proximo = i + 1;
            campo.addActionListener(e -> {   // ENTER: próximo critério; no último, salva
                if (proximo < camposCriterio.size()) {
                    camposCriterio.get(proximo).requestFocus();
                    camposCriterio.get(proximo).selectAll();
                } else {
                    btnSalvar.doClick();
                }
            });
            campo.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
                @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { atualizarTotal(valorMaximo); }
                @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { atualizarTotal(valorMaximo); }
                @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { }
            });
            camposCriterio.add(campo);

            JLabel lblCrit = new JLabel(criterios.get(i));
            lblCrit.setFont(Tema.NEGRITO);
            lblCrit.setForeground(Tema.TEXTO);
            JPanel textos = new JPanel(new GridLayout(2, 1));
            textos.setOpaque(false);
            textos.add(lblCrit);
            textos.add(Tema.dica("de 0 a " + maximos.get(i)));
            JPanel linha = new JPanel(new BorderLayout(10, 0));
            linha.setOpaque(false);
            linha.add(textos, BorderLayout.CENTER);
            linha.add(campo, BorderLayout.EAST);
            painelCriterios.add(linha);
        }
        atualizarTotal(valorMaximo);
        avatar.setNome(nome);
        lblNome.setText(nome);
        lblTurma.setText(turma + (notaAtual == null ? "  •  ainda sem nota" : "  •  nota atual: " + notaAtual));
        btnApagar.setEnabled(notaAtual != null);
        textoEnter(true);
        cartasNota.show(areaNota, "criterios");
        cartasPainel.show(painel, "aluno");
        painelCriterios.revalidate();
        SwingUtilities.invokeLater(() -> {
            camposCriterio.get(0).requestFocusInWindow();
            camposCriterio.get(0).selectAll();
        });
    }

    /** "Total: 7,5 de 10" somando o que está digitado nos critérios (só para mostrar). */
    private void atualizarTotal(String valorMaximo) {
        double soma = 0;
        boolean todos = true;
        for (Campo c : camposCriterio) {
            try {
                soma += Double.parseDouble(c.getText().trim().replace(',', '.'));
            } catch (NumberFormatException e) {
                todos = false;
            }
        }
        String total = soma == Math.floor(soma) ? String.valueOf((long) soma) : String.valueOf(soma).replace('.', ',');
        lblTotal.setText("<html><div style='text-align:center'>Total: " + total + " de " + valorMaximo
                + (todos ? "" : "<br><span style='font-size:9px;font-weight:normal'>critério em branco fica sem nota</span>")
                + "</div></html>");
        lblTotal.setForeground(todos ? Tema.TEXTO : Tema.TEXTO_SUAVE);
    }

    private void textoEnter(boolean criterios) {
        lblEnter.setText(criterios
                ? "<html><div style='text-align:center'><b>ENTER</b> passa para o próximo critério;<br>no último, salva e vai para o próximo aluno.</div></html>"
                : "<html><div style='text-align:center'>Aperte <b>ENTER</b> para salvar<br>e ir para o próximo aluno.</div></html>");
    }

    /** Mostra o aluno no painel da direita, pronto para digitar (atividade de nota única). */
    public void mostrarAluno(String nome, String turma, String notaAtual, String valorMaximo) {
        comCriterios = false;
        textoEnter(false);
        cartasNota.show(areaNota, "unica");
        avatar.setNome(nome);
        lblNome.setText(nome);
        lblTurma.setText(turma + (notaAtual == null ? "  •  ainda sem nota" : "  •  nota atual: " + notaAtual));
        lblLimite.setText("de 0 a " + valorMaximo + " pontos");
        campoNota.setPlaceholder("0 a " + valorMaximo);
        campoNota.setText(notaAtual == null ? "" : notaAtual);
        BordaCampo.setErro(campoNota, false);
        btnApagar.setEnabled(notaAtual != null);
        cartasPainel.show(painel, "aluno");
        SwingUtilities.invokeLater(() -> {   // cursor já no campo, com o texto selecionado
            campoNota.requestFocusInWindow();
            campoNota.selectAll();
        });
    }

    public void esconderAluno(String mensagem) {
        lblVazio.setText("<html><div style='text-align:center;width:200px'>" + mensagem + "</div></html>");
        cartasPainel.show(painel, "vazio");
    }

    /** Seleciona o próximo aluno da tabela. Devolve false se já era o último. */
    public boolean selecionarProximo() {
        int l = tabela.getSelectedRow();
        if (l < 0 || l + 1 >= tabela.getRowCount()) return false;
        tabela.setRowSelectionInterval(l + 1, l + 1);
        tabela.scrollRectToVisible(tabela.getCellRect(l + 1, 0, true));
        return true;
    }

    public void selecionarAluno(int idAluno) {
        for (int i = 0; i < modelo.getRowCount(); i++) {
            if (modelo.getValueAt(i, 0).equals(idAluno)) {
                int l = tabela.convertRowIndexToView(i);
                tabela.setRowSelectionInterval(l, l);
                return;
            }
        }
    }

    /** "nota" = campo de nota única; "criterio0", "criterio1"... = campo daquele critério. */
    @Override
    public void destacarCampo(String campo) {
        Campo c = campoNota;
        if (comCriterios && !camposCriterio.isEmpty()) {
            int i = 0;
            if (campo != null && campo.startsWith("criterio")) {
                try { i = Integer.parseInt(campo.substring(8)); } catch (NumberFormatException e) { i = 0; }
            }
            c = camposCriterio.get(Math.max(0, Math.min(i, camposCriterio.size() - 1)));
        }
        BordaCampo.setErro(c, true);
        c.requestFocus();
        c.selectAll();
    }
}
