package model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Aluno.
 * Diagrama: nomeAluno, distorcaoIdade, dataMatricula, consultarEvolucao().
 * Acrescentados para a tela: id e matrícula.
 *
 * Aluno 1 <>-- 0..* Observacao · Aluno 1 --- 0..* Nota
 */
public class Aluno {

    private int id;
    private String nomeAluno;
    private String matricula;
    private boolean distorcaoIdade;
    private final LocalDate dataMatricula;

    private Turma turma;
    private final List<Observacao> observacoes = new ArrayList<>();
    private final List<Nota> notas = new ArrayList<>();

    /** Aluno novo (cadastro): confere todos os campos. */
    Aluno(int id, String nomeAluno, String matricula, boolean distorcaoIdade, Turma turma) {
        this.id = id;
        this.dataMatricula = LocalDate.now();
        alterar(nomeAluno, matricula, distorcaoIdade);
        mudarTurma(turma);
    }

    /**
     * Usado ao carregar do banco (a data de matrícula já existe).
     * Não confere o formato da matrícula: um aluno gravado antes dessa regra não pode travar o login.
     */
    Aluno(int id, String nomeAluno, String matricula, boolean distorcaoIdade, LocalDate dataMatricula, Turma turma) {
        this.id = id;
        this.dataMatricula = dataMatricula == null ? LocalDate.now() : dataMatricula;
        this.nomeAluno = Validar.texto(nomeAluno, "Informe o nome do aluno.", "nome");
        this.matricula = Validar.texto(matricula, "Informe a matrícula.", "matricula");
        this.distorcaoIdade = distorcaoIdade;
        mudarTurma(turma);
    }

    void alterar(String nomeAluno, String matricula, boolean distorcaoIdade) {
        String nome = Validar.texto(nomeAluno, 200, "Informe o nome do aluno.", "O nome do aluno", "nome");
        String mat = Validar.texto(matricula, "Informe a matrícula.", "matricula");
        // a tela promete "só números, de 4 a 12 dígitos" (dica do campo); o banco aceita até 20
        Validar.verdade(mat.matches("\\d{4,12}"), "A matrícula deve ter só números, de 4 a 12 dígitos.", "matricula");
        this.nomeAluno = nome;
        this.matricula = mat;
        this.distorcaoIdade = distorcaoIdade;
    }

    /** Transfere o aluno de turma. As notas continuam guardadas. */
    void mudarTurma(Turma nova) {
        Validar.verdade(nova != null, "Selecione a turma do aluno.", "turma");
        if (turma != null) turma.removerAluno(this);
        turma = nova;
        nova.addAluno(this);
    }

    /** Notas do aluno em ordem de lançamento (UC016: evolução). */
    public List<Nota> consultarEvolucao() {
        List<Nota> lista = new ArrayList<>(notas);
        lista.sort(Comparator.comparing(Nota::getDataLancamento));
        return lista;
    }

    /**
     * Nota do aluno na atividade: a soma dos critérios, SÓ quando todos os critérios têm nota.
     * Enquanto falta algum critério, devolve null (a atividade ainda não entra na média).
     */
    public Double getNotaNaAtividade(Atividade atividade) {
        for (CriterioAvaliacao c : atividade.getCriterios()) if (buscarNota(c) == null) return null;
        return getSomaDasNotas(atividade);
    }

    /** Soma das notas que já foram lançadas na atividade (mesmo faltando critério), ou null se nenhuma. */
    public Double getSomaDasNotas(Atividade atividade) {
        double soma = 0;
        boolean achou = false;
        for (Nota n : notas) {
            if (n.getCriterio().getAtividade() == atividade) {
                soma += n.getValorNota();
                achou = true;
            }
        }
        return achou ? soma : null;
    }

    /** true se já tem nota em algum critério da atividade (completa ou não). */
    public boolean temAlgumaNotaNa(Atividade atividade) {
        return getSomaDasNotas(atividade) != null;
    }

    /** true se tem nota em alguns critérios da atividade, mas não em todos. */
    public boolean isNotaParcial(Atividade atividade) {
        return temAlgumaNotaNa(atividade) && getNotaNaAtividade(atividade) == null;
    }

    /** Nota do aluno em um critério, ou null se ainda não tem. */
    public Double getNotaNoCriterio(CriterioAvaliacao criterio) {
        Nota n = buscarNota(criterio);
        return n == null ? null : n.getValorNota();
    }

    Nota buscarNota(CriterioAvaliacao criterio) {
        for (Nota n : notas) if (n.getCriterio() == criterio) return n;
        return null;
    }

    void adicionarNota(Nota nota) { notas.add(nota); }
    void removerNota(Nota nota) { notas.remove(nota); }
    void removerNotasDa(Atividade atividade) { notas.removeIf(n -> n.getCriterio().getAtividade() == atividade); }
    void adicionarObservacao(Observacao o) { observacoes.add(0, o); }

    /** O id vem do banco (AUTO_INCREMENT) depois de gravar. */
    void setId(int id) { this.id = id; }

    public int getId() { return id; }
    public String getNomeAluno() { return nomeAluno; }
    public String getMatricula() { return matricula; }
    public boolean isDistorcaoIdade() { return distorcaoIdade; }
    public LocalDate getDataMatricula() { return dataMatricula; }
    public Turma getTurma() { return turma; }
    public List<Observacao> getObservacoes() { return Collections.unmodifiableList(observacoes); }
    public List<Nota> getNotas() { return Collections.unmodifiableList(notas); }

    @Override
    public String toString() {
        return nomeAluno;
    }
}
