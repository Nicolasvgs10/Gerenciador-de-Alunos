package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Turma.
 * Diagrama: anoTurma, turno, addAluno(), consultarAlunos(), consultarTurma().
 * Acrescentados para a tela: id e nome (ex.: "1º Ano A").
 *
 * Turma <>-- Aluno (composição) · Turma <>-- Disciplina (agregação)
 */
public class Turma {

    public static final List<String> TURNOS = List.of("Manhã", "Tarde", "Noite");

    private int id;
    private String nome;
    private int anoTurma;
    private String turno;

    private final List<Aluno> alunos = new ArrayList<>();
    private final List<Disciplina> disciplinas = new ArrayList<>();

    Turma(int id, String nome, int anoTurma, String turno) {
        this.id = id;
        alterar(nome, anoTurma, turno);
    }

    void alterar(String nome, int anoTurma, String turno) {
        String n = Validar.texto(nome, 45, "Informe o nome da turma.", "O nome da turma", "nome");
        Validar.verdade(anoTurma >= 2000 && anoTurma <= 2100, "Informe um ano válido, ex.: 2026.", "ano");
        Validar.verdade(turno != null && TURNOS.contains(turno), "Escolha o turno.", "turno");
        this.nome = n;
        this.anoTurma = anoTurma;
        this.turno = turno;
    }

    /** Coloca o aluno nesta turma (o aluno é criado pelo professor). */
    void addAluno(Aluno aluno) {
        if (!alunos.contains(aluno)) alunos.add(aluno);
    }

    void removerAluno(Aluno aluno) {
        alunos.remove(aluno);
    }

    void vincularDisciplina(Disciplina d) {
        if (!disciplinas.contains(d)) disciplinas.add(d);
    }

    void desvincularDisciplina(Disciplina d) {
        disciplinas.remove(d);
    }

    public List<Aluno> consultarAlunos() {
        return Collections.unmodifiableList(alunos);
    }

    public String consultarTurma() {
        return nome + " (" + anoTurma + ") - " + turno + " · " + alunos.size() + " aluno(s)";
    }

    /** Texto usado nos combos: "1º Ano A (2026)". */
    public String getRotulo() {
        return nome + " (" + anoTurma + ")";
    }

    /** O id vem do banco (AUTO_INCREMENT) depois de gravar. */
    void setId(int id) { this.id = id; }

    public int getId() { return id; }
    public String getNome() { return nome; }
    public int getAnoTurma() { return anoTurma; }
    public String getTurno() { return turno; }
    public List<Disciplina> getDisciplinas() { return Collections.unmodifiableList(disciplinas); }

    @Override
    public String toString() {
        return nome;
    }
}
