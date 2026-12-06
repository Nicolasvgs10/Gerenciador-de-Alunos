package view;

import view.componentes.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/**
 * Tela inicial (dashboard): números gerais, gráfico de média por turma
 * e as atividades com prazo mais próximo.
 */
public class DashboardView extends Pagina {

    private final CartaoEstatistica cTurmas = new CartaoEstatistica("Turmas", Icone.Tipo.TURMAS, Tema.PRIMARIA);
    private final CartaoEstatistica cAlunos = new CartaoEstatistica("Alunos", Icone.Tipo.ALUNOS, Tema.SUCESSO);
    private final CartaoEstatistica cDisciplinas = new CartaoEstatistica("Disciplinas", Icone.Tipo.DISCIPLINAS, Tema.ROXO);
    private final CartaoEstatistica cAtividades = new CartaoEstatistica("Atividades", Icone.Tipo.ATIVIDADES, Tema.LARANJA);

    private final GraficoBarras grafico = new GraficoBarras();
    private final DefaultTableModel modeloPrazos =
            Tabela.modeloSomenteLeitura("Atividade", "Disciplina", "Prazo", "Faltam");
    private final Tabela tabelaPrazos = new Tabela(modeloPrazos);

    public DashboardView() {
        super("Olá!", "");
        String hoje = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM 'de' yyyy", Locale.forLanguageTag("pt-BR")));
        setSubtitulo(Character.toUpperCase(hoje.charAt(0)) + hoje.substring(1) + "  •  veja um resumo das suas turmas");

        cTurmas.setComando(Navegacao.TURMAS);
        cAlunos.setComando(Navegacao.ALUNOS);
        cDisciplinas.setComando(Navegacao.DISCIPLINAS);
        cAtividades.setComando(Navegacao.ATIVIDADES);
        // 4 por linha numa janela grande, 2 numa média, 1 numa estreita
        JPanel numeros = new GradeResponsiva(210, 18, cTurmas, cAlunos, cDisciplinas, cAtividades);

        Cartao cGrafico = new Cartao("Média geral por turma", "Média de todas as disciplinas de cada turma");
        cGrafico.add(grafico, BorderLayout.CENTER);
        grafico.setMensagemVazia("Ainda não há notas lançadas");

        tabelaPrazos.setColunaEtiqueta(3);
        tabelaPrazos.setLarguras(230, 150, 100, 96);
        tabelaPrazos.setMensagemVazia("Nenhuma atividade com prazo em aberto");
        Cartao cPrazos = new Cartao("Próximos prazos", "Atividades que ainda estão abertas");
        cPrazos.add(tabelaPrazos.comRolagem(), BorderLayout.CENTER);

        JPanel baixo = new GradeResponsiva(420, 18, cGrafico, cPrazos);   // lado a lado ou um embaixo do outro

        JPanel corpo = new JPanel(new BorderLayout(0, 18));
        corpo.setOpaque(false);
        corpo.add(numeros, BorderLayout.NORTH);
        corpo.add(baixo, BorderLayout.CENTER);
        setConteudo(corpo);
    }

    // ===== Controller =====

    public void setNomeProfessor(String nome) {
        String primeiro = nome.trim().split("\\s+")[0];   // \\s+ = um ou mais espaços, tabs etc.
        setTitulo(primeiro.isEmpty() ? "Olá!" : "Olá, " + primeiro + "!");
    }

    /** Clique nos cartões de números (o comando é o nome da tela). */
    public void addAtalhoListener(ActionListener ouvinte) {
        cTurmas.addActionListener(ouvinte);
        cAlunos.addActionListener(ouvinte);
        cDisciplinas.addActionListener(ouvinte);
        cAtividades.addActionListener(ouvinte);
    }

    public void setTotais(int turmas, int alunos, int disciplinas, int atividades) {
        cTurmas.setValor(turmas);
        cAlunos.setValor(alunos);
        cDisciplinas.setValor(disciplinas);
        cAtividades.setValor(atividades);
    }

    public void setDetalhes(String turmas, String alunos, String disciplinas, String atividades) {
        cTurmas.setDetalhe(turmas);
        cAlunos.setDetalhe(alunos);
        cDisciplinas.setDetalhe(disciplinas);
        cAtividades.setDetalhe(atividades);
    }

    public void setMediasPorTurma(List<String> turmas, List<Double> medias) {
        grafico.setDados(turmas, medias);
    }

    public void limparPrazos() { modeloPrazos.setRowCount(0); }

    public void adicionarPrazo(String atividade, String disciplina, String prazo, String faltam) {
        modeloPrazos.addRow(new Object[]{atividade, disciplina, prazo, faltam});
    }
}
