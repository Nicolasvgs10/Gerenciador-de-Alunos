package view;

import view.componentes.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Relatórios (pedido do professor): por turma, por aluno (boletim) e por disciplina.
 *
 * Esquerda: "Gerar relatório" (tipo + filtros) e o "Resumo" com os números principais.
 * Direita: o relatório em tabela. No boletim e na disciplina aparece uma segunda tabela embaixo.
 *
 * "Salvar arquivo" grava o relatório que está na tela num arquivo .txt (o texto é montado
 * aqui, a partir das tabelas e do resumo; quem grava o arquivo é o Controller).
 *
 * Como as colunas mudam de um relatório para outro (no relatório da turma, uma coluna por
 * disciplina), a tabela é criada de novo a cada relatório.
 */
public class RelatorioView extends Pagina {

    /** Tipos de relatório. getTipo() devolve um destes. */
    public static final String POR_TURMA = "Turma";
    public static final String POR_ALUNO = "Aluno";
    public static final String POR_DISCIPLINA = "Disciplina";

    /** Tipos de linha do Resumo (definem o ícone e a cor). */
    public static final String RESUMO_MEDIA = "MEDIA";
    public static final String RESUMO_APROVADOS = "APROVADOS";
    public static final String RESUMO_RECUPERACAO = "RECUPERACAO";
    public static final String RESUMO_REPROVADOS = "REPROVADOS";
    public static final String RESUMO_PENDENTE = "PENDENTE";

    // ---------- formulário ----------
    // tipo: escolha única entre poucas opções -> JRadioButton + ButtonGroup (Aula 08)
    private final GrupoOpcoes opcoesTipo = new GrupoOpcoes(Arrays.asList(POR_TURMA, POR_ALUNO, POR_DISCIPLINA));
    private final Combo<Opcao> comboTurma = new Combo<>();
    private final Combo<Opcao> comboAluno = new Combo<>();
    private final Combo<Opcao> comboDisciplina = new Combo<>();
    private final Combo<Opcao> comboTurmaDaDisciplina = new Combo<>();
    private final JPanel filtroTurma = Tema.campo("Turma", comboTurma);
    private final JPanel filtroAluno = Tema.campo("Aluno", comboAluno);
    private final JPanel filtroDisciplina = Tema.pilha(12,
            Tema.campo("Disciplina", comboDisciplina), Tema.campo("Turma", comboTurmaDaDisciplina));
    private final JPanel filtros = new JPanel(new BorderLayout());   // mostra só os filtros do tipo escolhido
    private final Botao btnGerar = new Botao("Gerar relatório", Icone.Tipo.RELATORIOS, Botao.Estilo.PRIMARIO);
    private final Botao btnSalvar = new Botao("Salvar arquivo", Icone.Tipo.SALVAR, Botao.Estilo.SECUNDARIO);

    // ---------- resumo ----------
    private final Cartao cartaoResumo = new Cartao("Resumo", " ");
    private final JPanel linhasResumo = new JPanel(new GridLayout(0, 1, 0, 6));
    private final List<String[]> textoResumo = new ArrayList<>();   // {rótulo, valor}, para o arquivo

    // ---------- relatório ----------
    private final Cartao cartaoRelatorio = new Cartao("Relatório", "Escolha o tipo e clique em \"Gerar relatório\"");
    private final Etiqueta etqContagem = new Etiqueta(" ", Tema.PRIMARIA);
    private final JPanel corpo = new JPanel(new BorderLayout(0, 16));
    private DefaultTableModel modelo;
    private Tabela tabela;
    private DefaultTableModel modeloDetalhe;
    private Tabela tabelaDetalhe;
    private final JLabel lblDetalhe = new JLabel(" ");
    private final List<ActionListener> ouvintesBoletim = new ArrayList<>();

    public RelatorioView() {
        super("Relatórios", "Veja o desempenho por turma, por aluno ou por disciplina");

        // ---------- formulário ----------
        // só aparecem os filtros do tipo escolhido
        filtros.setOpaque(false);
        opcoesTipo.aoMudar(e -> mostrarFiltros());
        mostrarFiltros();

        Cartao cartaoForm = new Cartao("Gerar relatório", "Escolha o tipo e o que deseja consultar");
        cartaoForm.add(Tema.pilha(14,
                Tema.campo("Relatório por", opcoesTipo),
                filtros,
                btnGerar,
                btnSalvar), BorderLayout.CENTER);
        btnSalvar.setToolTipText("Salva o relatório da tela num arquivo de texto (.txt)");

        // ---------- resumo ----------
        linhasResumo.setOpaque(false);
        JPanel topoResumo = new JPanel(new BorderLayout());
        topoResumo.setOpaque(false);
        topoResumo.add(linhasResumo, BorderLayout.NORTH);
        cartaoResumo.add(topoResumo, BorderLayout.CENTER);

        JPanel esquerda = new JPanel(new BorderLayout(0, 18));
        esquerda.setOpaque(false);
        esquerda.add(cartaoForm, BorderLayout.NORTH);
        esquerda.add(cartaoResumo, BorderLayout.CENTER);

        // ---------- relatório ----------
        corpo.setOpaque(false);
        lblDetalhe.setFont(Tema.fonte(Font.BOLD, 14));
        lblDetalhe.setForeground(Tema.TEXTO);
        cartaoRelatorio.getAcoes().add(etqContagem);
        etqContagem.setVisible(false);
        cartaoRelatorio.add(corpo, BorderLayout.CENTER);

        setConteudo(new Responsivo(esquerda, cartaoRelatorio, 350, false, 900, 460));
        limparResumo(" ");
        limparRelatorio("Escolha o tipo e clique em \"Gerar relatório\"");
    }

    private void mostrarFiltros() {
        filtros.removeAll();
        switch (getTipo()) {
            case POR_ALUNO: filtros.add(filtroAluno, BorderLayout.CENTER); break;
            case POR_DISCIPLINA: filtros.add(filtroDisciplina, BorderLayout.CENTER); break;
            default: filtros.add(filtroTurma, BorderLayout.CENTER);
        }
        revalidate();
        repaint();
    }

    // =====================================================================
    // Montagem das tabelas
    // =====================================================================

    /** Cria a tabela principal com estas colunas (a coluna 0 é um id escondido). */
    private void novaTabela(String... colunas) {
        modelo = Tabela.modeloSomenteLeitura(colunas);
        tabela = new Tabela(modelo);
        tabela.esconderColuna(0);
        tabelaDetalhe = null;
        corpo.removeAll();
        corpo.add(tabela.comRolagem(), BorderLayout.CENTER);
        corpo.revalidate();
        corpo.repaint();
    }

    /**
     * Segunda tabela, embaixo da principal (notas do boletim, atividades da disciplina).
     * Chamar depois de colocar as linhas da principal: ela fica só com a altura das linhas dela.
     */
    private void novaTabelaDetalhe(String titulo, String... colunas) {
        corpo.removeAll();
        tabela.setPreferredScrollableViewportSize(new Dimension(420, Math.max(2, modelo.getRowCount()) * 42 + 2));
        corpo.add(tabela.comRolagem(), BorderLayout.NORTH);

        modeloDetalhe = Tabela.modeloSomenteLeitura(colunas);
        tabelaDetalhe = new Tabela(modeloDetalhe);
        lblDetalhe.setText(titulo);
        JPanel detalhe = new JPanel(new BorderLayout(0, 8));
        detalhe.setOpaque(false);
        detalhe.add(lblDetalhe, BorderLayout.NORTH);
        detalhe.add(tabelaDetalhe.comRolagem(), BorderLayout.CENTER);
        corpo.add(detalhe, BorderLayout.CENTER);
        corpo.revalidate();
        corpo.repaint();
    }

    private void cabecalho(String titulo, String subtitulo) {
        cartaoRelatorio.setTitulo(titulo);
        cartaoRelatorio.setSubtitulo(subtitulo);
    }

    // =====================================================================
    // O Controller LÊ
    // =====================================================================

    /** POR_TURMA, POR_ALUNO ou POR_DISCIPLINA. */
    public String getTipo() { return opcoesTipo.getSelecionado(); }
    public int getIdTurma() { return comboTurma.getIdSelecionado(); }
    public int getIdAluno() { return comboAluno.getIdSelecionado(); }
    public int getIdDisciplina() { return comboDisciplina.getIdSelecionado(); }
    /** Turma escolhida no relatório por disciplina; -1 = todas as turmas. */
    public int getIdTurmaDaDisciplina() { return comboTurmaDaDisciplina.getIdSelecionado(); }

    /** Disciplina clicada no boletim (-1 se nenhuma). */
    public int getIdDisciplinaDoBoletim() {
        if (tabela == null || !POR_ALUNO.equals(tabela.getName())) return -1;
        int l = tabela.getSelectedRow();
        return l < 0 ? -1 : (Integer) modelo.getValueAt(tabela.convertRowIndexToModel(l), 0);
    }

    // =====================================================================
    // O Controller OUVE
    // =====================================================================

    public void addGerarListener(ActionListener o) { btnGerar.addActionListener(o); }
    public void addSalvarListener(ActionListener o) { btnSalvar.addActionListener(o); }
    public void addTipoAlteradoListener(ActionListener o) { opcoesTipo.aoMudar(o); }
    /** Troca de disciplina no relatório por disciplina (para recarregar as turmas dela). */
    public void addDisciplinaAlteradaListener(ActionListener o) { comboDisciplina.aoMudar(o); }
    /** Clique numa disciplina do boletim (para mostrar as notas dela embaixo). */
    public void addDisciplinaDoBoletimListener(ActionListener o) { ouvintesBoletim.add(o); }

    // =====================================================================
    // O Controller ATUALIZA: filtros
    // =====================================================================

    public void carregarTurmas(List<Opcao> turmas) { comboTurma.setItens(turmas); }
    public void carregarAlunos(List<Opcao> alunos) { comboAluno.setItens(alunos); }
    public void carregarDisciplinas(List<Opcao> disciplinas) { comboDisciplina.setItens(disciplinas); }

    /** Turmas da disciplina, com "Todas as turmas" (id -1) no começo. */
    public void carregarTurmasDaDisciplina(List<Opcao> turmas) {
        List<Opcao> lista = new ArrayList<>();
        lista.add(new Opcao(-1, "Todas as turmas"));
        lista.addAll(turmas);
        comboTurmaDaDisciplina.setItens(lista);
    }

    // =====================================================================
    // O Controller ATUALIZA: resumo
    // =====================================================================

    public void limparResumo(String subtitulo) {
        cartaoResumo.setSubtitulo(subtitulo);
        textoResumo.clear();
        linhasResumo.removeAll();
        linhasResumo.revalidate();
        linhasResumo.repaint();
    }

    /** Uma linha do resumo. tipo = RESUMO_MEDIA, RESUMO_APROVADOS, RESUMO_RECUPERACAO... */
    public void adicionarResumo(String rotulo, String valor, String tipo) {
        linhasResumo.add(new LinhaResumo(rotulo, valor, tipo));
        textoResumo.add(new String[]{rotulo, valor});
        linhasResumo.revalidate();
        linhasResumo.repaint();
    }

    // =====================================================================
    // O Controller ATUALIZA: relatório
    // =====================================================================

    /** Relatório vazio, com uma mensagem no meio. */
    public void limparRelatorio(String mensagem) {
        cabecalho("Relatório", " ");
        etqContagem.setVisible(false);
        novaTabela("ID", "Relatório");
        tabela.setMensagemVazia(mensagem);
    }

    /** "28 aluno(s)", "4 disciplina(s)"... (etiqueta no canto do relatório). */
    public void setContagem(String texto) {
        etqContagem.setTexto(texto, Tema.PRIMARIA);
        etqContagem.setVisible(texto != null && !texto.isBlank());
    }

    // ---------- por turma ----------

    /** Uma coluna para cada disciplina da turma. */
    public void mostrarRelatorioTurma(String titulo, String subtitulo, List<String> disciplinas) {
        cabecalho(titulo, subtitulo);
        List<String> colunas = new ArrayList<>(List.of("ID", "Aluno"));
        colunas.addAll(disciplinas);
        colunas.add("Média geral");
        colunas.add("Situação");
        novaTabela(colunas.toArray(new String[0]));
        tabela.setName(POR_TURMA);
        tabela.setColunaAvatar(1);
        for (int c = 2; c < colunas.size() - 1; c++) tabela.setColunaMedia(c);
        tabela.setColunaEtiqueta(colunas.size() - 1);
        int[] larguras = new int[colunas.size()];
        larguras[1] = 220;
        for (int c = 2; c < colunas.size() - 1; c++) larguras[c] = 100;   // colunas de média não encolhem
        larguras[colunas.size() - 1] = 140;
        tabela.setLarguras(larguras);
        tabela.setMensagemVazia("Esta turma ainda não tem alunos");
    }

    /** medias: uma por disciplina, na mesma ordem de mostrarRelatorioTurma (null = sem nota). */
    public void adicionarAlunoTurma(String nome, List<Double> medias, Double mediaGeral, String situacao) {
        List<Object> linha = new ArrayList<>();
        linha.add(0);
        linha.add(nome);
        linha.addAll(medias);
        linha.add(mediaGeral);
        linha.add(situacao);
        modelo.addRow(linha.toArray());
    }

    // ---------- por aluno (boletim) ----------

    public void mostrarBoletim(String titulo, String subtitulo) {
        cabecalho(titulo, subtitulo);
        novaTabela("ID", "Disciplina", "Com nota", "Média", "Situação");
        tabela.setName(POR_ALUNO);
        tabela.setColunaProgresso(3, 10, false);
        tabela.setColunaEtiqueta(4);
        tabela.setLarguras(0, 220, 120, 150, 150);
        tabela.setMensagemVazia("A turma deste aluno ainda não tem disciplinas");
        tabela.setToolTipText("Clique numa disciplina para ver as notas dela");
        tabela.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            for (ActionListener o : ouvintesBoletim)
                o.actionPerformed(new ActionEvent(this, ActionEvent.ACTION_PERFORMED, "boletim"));
        });
    }

    /** notasLancadas: ex. "3 de 4". media = null se não tem nota. */
    public void adicionarDisciplinaBoletim(int idDisciplina, String disciplina,
                                           String notasLancadas, Double media, String situacao) {
        modelo.addRow(new Object[]{idDisciplina, disciplina, notasLancadas, media, situacao});
    }

    public void selecionarDisciplinaDoBoletim(int idDisciplina) {
        for (int i = 0; i < modelo.getRowCount(); i++) {
            if (modelo.getValueAt(i, 0).equals(idDisciplina)) {
                int l = tabela.convertRowIndexToView(i);
                tabela.setRowSelectionInterval(l, l);
                return;
            }
        }
    }

    /** Tabela de baixo: as notas do aluno na disciplina clicada. */
    public void mostrarNotasDoBoletim(String titulo) {
        novaTabelaDetalhe(titulo, "Atividade", "Data", "Nota", "Critérios");
        tabelaDetalhe.setLarguras(220, 100, 90, 260);
        tabelaDetalhe.setMensagemVazia("Esta disciplina ainda não tem atividades");
    }

    /** nota: ex. "6 de 10" (null se não tem). criterios: ex. "Conteúdo 3 · Organização 2" ("" se for nota única). */
    public void adicionarNotaBoletim(String atividade, String data, String nota, String criterios) {
        modeloDetalhe.addRow(new Object[]{atividade, data, nota, criterios});
    }

    // ---------- por disciplina ----------

    public void mostrarRelatorioDisciplina(String titulo, String subtitulo) {
        cabecalho(titulo, subtitulo);
        novaTabela("ID", "Turma", "Alunos", "Média", "Aprov.", "Recup.", "Reprov.");
        tabela.setName(POR_DISCIPLINA);
        tabela.setColunaProgresso(3, 10, false);
        tabela.setLarguras(0, 170, 75, 130, 80, 80, 80);
        tabela.setMensagemVazia("Esta disciplina ainda não tem turmas");
    }

    public void adicionarTurmaDisciplina(String turma, int alunos, Double media,
                                         int aprovados, int recuperacao, int reprovados) {
        modelo.addRow(new Object[]{0, turma, alunos, media, aprovados, recuperacao, reprovados});
    }

    /** Tabela de baixo: média da turma (ou de todas) em cada atividade, de 0 a 10. */
    public void mostrarAtividadesDaDisciplina(String titulo) {
        novaTabelaDetalhe(titulo, "Atividade", "Valor", "Critérios", "Média (0 a 10)");
        tabelaDetalhe.setColunaProgresso(3, 10, false);
        tabelaDetalhe.setLarguras(220, 70, 240, 130);
        tabelaDetalhe.setMensagemVazia("Esta disciplina ainda não tem atividades");
    }

    public void adicionarAtividadeDisciplina(String atividade, String valor, String criterios, Double media) {
        modeloDetalhe.addRow(new Object[]{atividade, valor, criterios, media});
    }

    // =====================================================================
    // Salvar arquivo
    // =====================================================================

    /**
     * Janela "Salvar como" (JFileChooser). Devolve o arquivo escolhido, já com ".txt",
     * ou null se o usuário cancelou ou não quis substituir um arquivo que já existe.
     */
    public File escolherArquivo(String nomeSugerido) {
        JFileChooser janela = new JFileChooser();
        janela.setDialogTitle("Salvar relatório");
        janela.setFileFilter(new FileNameExtensionFilter("Arquivo de texto (*.txt)", "txt"));
        janela.setSelectedFile(new File(nomeSugerido + ".txt"));
        if (janela.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return null;

        File arquivo = janela.getSelectedFile();
        if (!arquivo.getName().toLowerCase().endsWith(".txt"))
            arquivo = new File(arquivo.getParentFile(), arquivo.getName() + ".txt");
        if (arquivo.exists() && !perguntar("O arquivo \"" + arquivo.getName() + "\" já existe. Substituir?"))
            return null;
        return arquivo;
    }

    /** O relatório que está na tela, em texto: título, resumo e tabelas (colunas alinhadas). */
    public String getTextoDoRelatorio() {
        StringBuilder sb = new StringBuilder();
        sb.append(cartaoRelatorio.getTitulo().toUpperCase()).append('\n');
        sb.append(cartaoRelatorio.getSubtitulo()).append("\n\n");

        sb.append("RESUMO (").append(cartaoResumo.getSubtitulo()).append(")\n");
        for (String[] r : textoResumo) sb.append(String.format("  %-24s %s%n", r[0] + ":", r[1]));
        sb.append('\n');

        sb.append(textoDaTabela(modelo, 1));   // coluna 0 é o id escondido
        if (tabelaDetalhe != null && modeloDetalhe.getRowCount() > 0) {
            sb.append('\n').append(lblDetalhe.getText().toUpperCase()).append('\n');
            sb.append(textoDaTabela(modeloDetalhe, 0));
        }
        return sb.toString();
    }

    /** Uma tabela em texto, cada coluna com a largura do maior valor dela. */
    private static String textoDaTabela(DefaultTableModel m, int primeiraColuna) {
        int colunas = m.getColumnCount();
        String[][] celulas = new String[m.getRowCount() + 1][colunas];
        int[] largura = new int[colunas];
        for (int c = primeiraColuna; c < colunas; c++) celulas[0][c] = m.getColumnName(c);
        for (int l = 0; l < m.getRowCount(); l++)
            for (int c = primeiraColuna; c < colunas; c++) celulas[l + 1][c] = textoDaCelula(m.getValueAt(l, c));
        for (String[] linha : celulas)
            for (int c = primeiraColuna; c < colunas; c++) largura[c] = Math.max(largura[c], linha[c].length());

        StringBuilder sb = new StringBuilder();
        for (int l = 0; l < celulas.length; l++) {
            StringBuilder linha = new StringBuilder();
            for (int c = primeiraColuna; c < colunas; c++)
                linha.append(String.format("%-" + largura[c] + "s", celulas[l][c])).append("   ");
            sb.append(linha.toString().stripTrailing()).append('\n');
            if (l == 0) {   // traço embaixo do cabeçalho
                int total = 0;
                for (int c = primeiraColuna; c < colunas; c++) total += largura[c] + 3;
                sb.append("-".repeat(Math.max(0, total - 3))).append('\n');
            }
        }
        if (m.getRowCount() == 0) sb.append("(nenhum registro)\n");
        return sb.toString();
    }

    /** Médias com 2 casas e vírgula; sem nota vira "—". */
    private static String textoDaCelula(Object valor) {
        if (valor == null) return "—";
        if (valor instanceof Double) return Tema.media((Double) valor);
        String texto = valor.toString();
        return texto.isBlank() ? "—" : texto;
    }

    // =====================================================================

    /** Uma linha do Resumo: ícone colorido, texto e o número em destaque. */
    private static class LinhaResumo extends JPanel {
        private final Color cor;

        LinhaResumo(String rotulo, String valor, String tipo) {
            super(new BorderLayout(12, 0));
            setOpaque(false);
            setBorder(new EmptyBorder(6, 8, 6, 14));
            Icone.Tipo icone;
            switch (tipo) {
                case RESUMO_APROVADOS:   cor = Tema.SUCESSO; icone = Icone.Tipo.CHECK; break;
                case RESUMO_RECUPERACAO: cor = Tema.AVISO;   icone = Icone.Tipo.ALERTA; break;
                case RESUMO_REPROVADOS:  cor = Tema.ERRO;    icone = Icone.Tipo.ALERTA; break;
                case RESUMO_PENDENTE:    cor = Tema.CINZA;   icone = Icone.Tipo.ATIVIDADES; break;
                default:                 cor = Tema.PRIMARIA; icone = Icone.Tipo.MEDIAS;
            }
            JLabel lblIcone = new JLabel(new Icone(icone, 18, cor)) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = Tema.suave(g);
                    g2.setColor(Tema.comAlfa(cor, 30));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            lblIcone.setHorizontalAlignment(SwingConstants.CENTER);
            lblIcone.setPreferredSize(new Dimension(32, 32));
            JLabel lblRotulo = new JLabel(rotulo);
            lblRotulo.setFont(Tema.NORMAL);
            lblRotulo.setForeground(Tema.TEXTO_SUAVE);
            JLabel lblValor = new JLabel(valor);
            lblValor.setFont(Tema.fonte(Font.BOLD, 18));
            lblValor.setForeground(Tema.TEXTO);
            add(lblIcone, BorderLayout.WEST);
            add(lblRotulo, BorderLayout.CENTER);
            add(lblValor, BorderLayout.EAST);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Tema.suave(g);
            g2.setColor(Tema.LINHA_ZEBRA);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
            g2.dispose();
        }
    }
}
