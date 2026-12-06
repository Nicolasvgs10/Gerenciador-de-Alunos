package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Disciplina.
 * Diagrama: cargaHoraria, nomeDisciplina, regraCalculo, consultarDisciplina().
 * Acrescentado para a tela: id.
 *
 * Turma 1..* <>-- 1..* Disciplina (agregação) · Disciplina 1 <>-- 0..* Atividade
 */
public class Disciplina {

    private int id;
    private String nomeDisciplina;
    private int cargaHoraria;
    private MetodoCalculo regraCalculo;

    private final List<Turma> turmas = new ArrayList<>();
    private final List<Atividade> atividades = new ArrayList<>();

    Disciplina(int id, String nome, int cargaHoraria, MetodoCalculo regra) {
        this.id = id;
        alterar(nome, cargaHoraria, regra);
    }

    void alterar(String nome, int cargaHoraria, MetodoCalculo regra) {
        String n = Validar.texto(nome, 45, "Informe o nome da disciplina.", "O nome da disciplina", "nome");
        Validar.verdade(cargaHoraria > 0 && cargaHoraria <= 2000,
                "A carga horária deve ser um número maior que zero.", "carga");
        Validar.verdade(regra != null, "Escolha a regra da média.", "regra");
        this.nomeDisciplina = n;
        this.cargaHoraria = cargaHoraria;
        this.regraCalculo = regra;
    }

    /**
     * Troca as turmas da disciplina (UC008).
     * RN005: turma que tem atividade desta disciplina não pode sair.
     */
    void definirTurmas(List<Turma> novas) {
        for (Atividade at : atividades) {
            for (Turma t : at.getTurmas()) {
                if (!novas.contains(t))
                    throw new RegraNegocioException("Não dá para tirar " + t.getNome()
                            + ": ela tem a atividade \"" + at.getTitulo() + "\".", "turmas");
            }
        }
        for (Turma t : new ArrayList<>(turmas)) {
            if (!novas.contains(t)) {
                turmas.remove(t);
                t.desvincularDisciplina(this);
            }
        }
        for (Turma t : novas) {
            if (!turmas.contains(t)) {
                turmas.add(t);
                t.vincularDisciplina(this);
            }
        }
    }

    void desvincularTodas() {
        for (Turma t : turmas) t.desvincularDisciplina(this);
        turmas.clear();
    }

    void adicionarAtividade(Atividade at) { atividades.add(at); }
    void removerAtividade(Atividade at) { atividades.remove(at); }

    /** Atividades desta disciplina que a turma faz. */
    public List<Atividade> getAtividadesDa(Turma turma) {
        List<Atividade> lista = new ArrayList<>();
        for (Atividade at : atividades) if (at.getTurmas().contains(turma)) lista.add(at);
        return lista;
    }

    /**
     * Média do aluno na disciplina pela regra dela (RN004), de 0 a 10.
     * Só conta as atividades em que ele tem nota. null = nenhuma nota ainda.
     */
    public Double calcularMedia(Aluno aluno) {
        List<double[]> pares = new ArrayList<>();
        for (Atividade at : getAtividadesDa(aluno.getTurma())) {
            Double n = aluno.getNotaNaAtividade(at);
            if (n != null) pares.add(new double[]{n, at.getValorAtvd()});
        }
        return pares.isEmpty() ? null : MetodoCalculo.arredondar(regraCalculo.calcular(pares));
    }

    /** Quantas atividades da turma do aluno já têm nota dele. */
    public int contarAtividadesComNota(Aluno aluno) {
        int qtd = 0;
        for (Atividade at : getAtividadesDa(aluno.getTurma())) {
            if (aluno.getNotaNaAtividade(at) != null) qtd++;
        }
        return qtd;
    }

    public String consultarDisciplina() {
        return nomeDisciplina + " · " + cargaHoraria + "h · " + regraCalculo + " · "
                + atividades.size() + " atividade(s) · turmas: " + getNomesDasTurmas();
    }

    /** "1º Ano A, 1º Ano B" ou "—". */
    public String getNomesDasTurmas() {
        StringBuilder sb = new StringBuilder();
        for (Turma t : turmas) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(t.getNome());
        }
        return sb.length() == 0 ? "—" : sb.toString();
    }

    /** O id vem do banco (AUTO_INCREMENT) depois de gravar. */
    void setId(int id) { this.id = id; }

    public int getId() { return id; }
    public String getNomeDisciplina() { return nomeDisciplina; }
    public int getCargaHoraria() { return cargaHoraria; }
    public MetodoCalculo getRegraCalculo() { return regraCalculo; }
    public List<Turma> getTurmas() { return Collections.unmodifiableList(turmas); }
    public List<Atividade> getAtividades() { return Collections.unmodifiableList(atividades); }

    @Override
    public String toString() {
        return nomeDisciplina;
    }
}
