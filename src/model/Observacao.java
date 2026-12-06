package model;

import java.time.LocalDate;

/**
 * Observação do professor sobre um aluno (UC016).
 * Diagrama: dataObs, descricaoObs, registrarObs().
 *
 * Aluno 1 <>-- 0..* Observacao (composição) · UserProfessor 1 --> 0..* Observacao
 */
public class Observacao {

    private LocalDate dataObs;
    private final String descricaoObs;
    private final Aluno aluno;
    private final UserProfessor professor;

    Observacao(UserProfessor professor, Aluno aluno, String descricao) {
        Validar.verdade(aluno != null, "Selecione o aluno da observação.", "aluno");
        String texto = Validar.texto(descricao, "Escreva a observação.", "observacao");
        Validar.verdade(texto.length() >= 5, "Escreva a observação (pelo menos 5 letras).", "observacao");
        this.professor = professor;
        this.aluno = aluno;
        this.descricaoObs = texto;
    }

    /** Registra: põe a data de hoje e guarda no aluno e no professor. */
    void registrarObs() {
        dataObs = LocalDate.now();
        aluno.adicionarObservacao(this);
        professor.guardarObservacao(this);
    }

    /** Usado ao carregar do banco: mesma coisa que registrarObs(), mas com a data gravada. */
    void registrarCarregada(LocalDate data) {
        registrarObs();
        if (data != null) dataObs = data;
    }

    public LocalDate getDataObs() { return dataObs; }
    public String getDescricaoObs() { return descricaoObs; }
    public Aluno getAluno() { return aluno; }
    public UserProfessor getProfessor() { return professor; }

    @Override
    public String toString() {
        return Formato.data(dataObs) + " - " + aluno.getNomeAluno() + ": " + descricaoObs;
    }
}
