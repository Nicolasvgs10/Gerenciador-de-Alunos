package model;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Relatórios e consultas de médias (UC012, UC013, UC016 e tela Início).
 * UserProfessor 1 <>-- 1..* RelatorioGeral · RelatorioGeral - - > Turma (dependência)
 */
public class RelatorioGeral {

    public static final double MEDIA_APROVACAO = 7.0;
    public static final double MEDIA_RECUPERACAO = 5.0;

    private LocalDate dataGeracao;

    RelatorioGeral() {
        this(LocalDate.now());
    }

    /** Usado ao carregar do banco. */
    RelatorioGeral(LocalDate dataGeracao) {
        this.dataGeracao = dataGeracao == null ? LocalDate.now() : dataGeracao;
    }

    /**
     * Situação a partir da média (0 a 10):
     * "Aprovado" (>= 7), "Recuperação" (de 5 a 7), "Reprovado" (< 5) ou "Sem notas" (null).
     */
    public static String situacao(Double media) {
        if (media == null) return "Sem notas";
        if (media >= MEDIA_APROVACAO) return "Aprovado";
        if (media >= MEDIA_RECUPERACAO) return "Recuperação";
        return "Reprovado";
    }

    /** Números do resumo da turma numa disciplina. */
    public static class Resumo {
        public final Double mediaTurma;   // null = ninguém tem nota
        public final int aprovados, recuperacao, reprovados, semNotas;

        Resumo(Double mediaTurma, int aprovados, int recuperacao, int reprovados, int semNotas) {
            this.mediaTurma = mediaTurma;
            this.aprovados = aprovados;
            this.recuperacao = recuperacao;
            this.reprovados = reprovados;
            this.semNotas = semNotas;
        }
    }

    /** Boletim: média do aluno em cada disciplina da turma dele (null = sem nota). */
    public Map<Disciplina, Double> gerarBoletimAluno(Aluno aluno) {
        Map<Disciplina, Double> boletim = new LinkedHashMap<>();
        for (Disciplina d : aluno.getTurma().getDisciplinas()) boletim.put(d, d.calcularMedia(aluno));
        return boletim;
    }

    /** Média de cada aluno da turma na disciplina (null = sem nota). */
    public Map<Aluno, Double> consultarMedias(Turma turma, Disciplina disciplina) {
        Map<Aluno, Double> medias = new LinkedHashMap<>();
        for (Aluno a : turma.consultarAlunos()) medias.put(a, disciplina.calcularMedia(a));
        return medias;
    }

    /** Resumo da turma na disciplina: média geral e quantos alunos em cada situação. */
    public Resumo gerarResumoTurma(Turma turma, Disciplina disciplina) {
        return resumir(consultarMedias(turma, disciplina).values());
    }

    // ------------------------------------------------------------------
    // Tela Relatórios: por turma, por aluno e por disciplina
    // ------------------------------------------------------------------

    /** Média geral do aluno: média das médias dele em cada disciplina da turma (null = sem notas). */
    public Double mediaGeralDoAluno(Aluno aluno) {
        double soma = 0;
        int qtd = 0;
        for (Double m : gerarBoletimAluno(aluno).values()) {
            if (m != null) { soma += m; qtd++; }
        }
        return qtd == 0 ? null : MetodoCalculo.arredondar(soma / qtd);
    }

    /** Relatório por turma: quantos alunos em cada situação, pela média geral de cada um. */
    public Resumo gerarResumoGeralTurma(Turma turma) {
        List<Double> medias = new java.util.ArrayList<>();
        for (Aluno a : turma.consultarAlunos()) medias.add(mediaGeralDoAluno(a));
        return resumir(medias);
    }

    /** Relatório por disciplina: situação de todos os alunos que têm a disciplina. turma = null para todas. */
    public Resumo gerarResumoDisciplina(Disciplina disciplina, Turma turma) {
        List<Double> medias = new java.util.ArrayList<>();
        for (Turma t : disciplina.getTurmas()) {
            if (turma == null || t == turma) medias.addAll(consultarMedias(t, disciplina).values());
        }
        return resumir(medias);
    }

    /** Aproveitamento médio (0 a 10) na atividade. turma = null para todas as turmas dela (null = sem notas). */
    public Double mediaDaAtividade(Atividade atividade, Turma turma) {
        double soma = 0;
        int qtd = 0;
        for (Aluno a : atividade.getAlunos(turma)) {
            Double n = a.getNotaNaAtividade(atividade);
            if (n != null) { soma += n / atividade.getValorAtvd() * 10; qtd++; }
        }
        return qtd == 0 ? null : MetodoCalculo.arredondar(soma / qtd);
    }

    /** Conta quantas médias caem em cada situação e calcula a média delas. */
    private static Resumo resumir(java.util.Collection<Double> medias) {
        int aprovados = 0, recuperacao = 0, reprovados = 0, semNotas = 0, qtd = 0;
        double soma = 0;
        for (Double m : medias) {
            switch (situacao(m)) {
                case "Aprovado": aprovados++; break;
                case "Recuperação": recuperacao++; break;
                case "Reprovado": reprovados++; break;
                default: semNotas++;
            }
            if (m != null) { soma += m; qtd++; }
        }
        return new Resumo(qtd == 0 ? null : MetodoCalculo.arredondar(soma / qtd), aprovados, recuperacao, reprovados, semNotas);
    }

    /** Aproveitamento médio (0 a 10) da turma em cada atividade da disciplina (null = sem notas). */
    public Map<Atividade, Double> mediasPorAtividade(Turma turma, Disciplina disciplina) {
        Map<Atividade, Double> mapa = new LinkedHashMap<>();
        for (Atividade at : disciplina.getAtividadesDa(turma)) {
            double soma = 0;
            int qtd = 0;
            for (Aluno a : turma.consultarAlunos()) {
                Double n = a.getNotaNaAtividade(at);
                if (n != null) { soma += n / at.getValorAtvd() * 10; qtd++; }
            }
            mapa.put(at, qtd == 0 ? null : MetodoCalculo.arredondar(soma / qtd));
        }
        return mapa;
    }

    /** Média geral da turma em todas as disciplinas dela (gráfico do Início). */
    public Double mediaGeralDaTurma(Turma turma) {
        double soma = 0;
        int qtd = 0;
        List<Disciplina> disciplinas = turma.getDisciplinas();
        for (Disciplina d : disciplinas) {
            for (Aluno a : turma.consultarAlunos()) {
                Double m = d.calcularMedia(a);
                if (m != null) { soma += m; qtd++; }
            }
        }
        return qtd == 0 ? null : MetodoCalculo.arredondar(soma / qtd);
    }

    public LocalDate getDataGeracao() {
        return dataGeracao;
    }
}
