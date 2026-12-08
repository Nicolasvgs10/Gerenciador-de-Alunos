package view;

import view.componentes.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.List;

/**
 * Desempenho (UC016 + "hub de análises" do minimundo).
 * Esquerda: gráfico da média da turma em cada atividade.
 * Direita: registrar observações sobre a turma ou um aluno + histórico.
 */
public class DesempenhoView extends Pagina {

    private final Combo<Opcao> comboTurma = new Combo<>();
    private final Combo<Opcao> comboDisciplina = new Combo<>();
    private final GraficoBarras grafico = new GraficoBarras();
    private final Cartao cartaoGrafico = new Cartao("Média da turma por atividade", " ");

    private final Combo<Opcao> comboAluno = new Combo<>();
    private final AreaTexto areaObs = new AreaTexto(3, "Dificuldades, melhorias, participação...");
    private final Botao btnRegistrar = new Botao("Registrar observação", Icone.Tipo.MAIS, Botao.Estilo.PRIMARIO);
    private final DefaultTableModel modelo = Tabela.modeloSomenteLeitura("Data", "Sobre", "Observação");
    private final Tabela tabela = new Tabela(modelo);

    public DesempenhoView() {
        super("Desempenho", "Acompanhe a evolução da turma e registre observações");

        Cartao filtros = new Cartao();
        filtros.add(new GradeResponsiva(240, 14, Tema.campo("Turma", comboTurma), Tema.campo("Disciplina (gráfico)", comboDisciplina)),
                BorderLayout.CENTER);

        grafico.setMensagemVazia("Nenhuma nota lançada nesta disciplina");
        cartaoGrafico.add(grafico, BorderLayout.CENTER);

        tabela.setColunaEtiqueta(1);
        tabela.setRowHeight(40);
        tabela.setPreferredScrollableViewportSize(new Dimension(300, 120));
        tabela.setLarguras(100, 140, 260);
        tabela.setMensagemVazia("Nenhuma observação registrada");
        tabela.setToolTipText("Dois cliques para ver a observação completa");
        tabela.addDuploCliqueListener(e -> mostrarObservacaoSelecionada());

        Cartao cartaoObs = new Cartao("Observações", "Ficam guardadas no histórico da turma");
        JPanel form = Tema.pilha(10, Tema.campo("Aluno", comboAluno), Tema.campo("Observação", areaObs), btnRegistrar);
        JPanel conteudoObs = new JPanel(new BorderLayout(0, 14));
        conteudoObs.setOpaque(false);
        conteudoObs.add(form, BorderLayout.NORTH);
        conteudoObs.add(tabela.comRolagem(), BorderLayout.CENTER);
        cartaoObs.add(conteudoObs, BorderLayout.CENTER);

        // janela larga: gráfico + observações à direita; estreita: observações descem
        JPanel baixo = new Responsivo(cartaoObs, cartaoGrafico, 460, true, 980, 340);

        JPanel corpo = new JPanel(new BorderLayout(0, 18));
        corpo.setOpaque(false);
        corpo.add(filtros, BorderLayout.NORTH);
        corpo.add(baixo, BorderLayout.CENTER);
        setConteudo(corpo);
    }

    // ===== O Controller LÊ =====
    public int getIdTurma() { return comboTurma.getIdSelecionado(); }
    public int getIdDisciplina() { return comboDisciplina.getIdSelecionado(); }
    /** Aluno da observação (-1 se a turma não tem alunos). */
    public int getIdAluno() { return comboAluno.getIdSelecionado(); }
    public String getObservacao() { return areaObs.getTexto(); }

    // ===== O Controller OUVE =====
    public void addTurmaAlteradaListener(ActionListener o) { comboTurma.aoMudar(o); }
    public void addDisciplinaAlteradaListener(ActionListener o) { comboDisciplina.aoMudar(o); }
    public void addRegistrarListener(ActionListener o) { btnRegistrar.addActionListener(o); }

    // ===== O Controller ATUALIZA =====
    public void carregarTurmas(List<Opcao> l) { comboTurma.setItens(l); }
    public void carregarDisciplinas(List<Opcao> l) { comboDisciplina.setItens(l); }

    /**
     * Alunos da turma. A observação é sempre de um aluno (diagrama de classes e modelo ER:
     * Aluno 1 ◆ 0..* Observacao); o histórico da turma é a soma das observações dos alunos dela.
     */
    public void carregarAlunos(List<Opcao> alunos) {
        comboAluno.setItens(alunos);
    }

    public void setGrafico(List<String> atividades, List<Double> medias, String resumo) {
        grafico.setDados(atividades, medias);
        cartaoGrafico.setSubtitulo(resumo);
    }

    public void limparHistorico() { modelo.setRowCount(0); }

    public void adicionarObservacao(String data, String sobre, String texto) {
        modelo.addRow(new Object[]{data, sobre, texto});
    }

    /**
     * Dois cliques numa observação: mostra o texto completo (na tabela ele aparece cortado).
     * Só exibe o que já está na linha da tabela, então não passa pelo Controller.
     */
    private void mostrarObservacaoSelecionada() {
        int l = tabela.getSelectedRow();
        if (l < 0) return;
        int linha = tabela.convertRowIndexToModel(l);
        String data = String.valueOf(modelo.getValueAt(linha, 0));
        String aluno = String.valueOf(modelo.getValueAt(linha, 1));
        String texto = String.valueOf(modelo.getValueAt(linha, 2));

        mostrarJanela("Observação",
                linhaEtiquetas(new Etiqueta(aluno, Tema.corDaEtiqueta(aluno)),
                               Tema.dica("Registrada em " + data)),
                blocoTexto(texto, 400));
    }

    public void limparObservacao() {
        areaObs.setTexto("");
        if (comboAluno.getItemCount() > 0) comboAluno.setSelectedIndex(0);   // antes de carregarAlunos o combo está vazio
    }

    @Override
    public void destacarCampo(String campo) {
        JComponent c = "aluno".equals(campo) ? comboAluno : "turma".equals(campo) ? comboTurma : areaObs;
        BordaCampo.setErro(c, true);
        c.requestFocus();
    }
}
