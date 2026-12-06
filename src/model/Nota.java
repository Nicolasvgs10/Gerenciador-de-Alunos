package model;

import java.time.LocalDate;

/**
 * Nota de um aluno em um critério.
 * Aluno 1 --- 0..* Nota · Nota 0..* --- 1 CriterioAvaliacao
 */
public class Nota {

    private double valorNota;
    private LocalDate dataLancamento;
    private final Aluno aluno;
    private final CriterioAvaliacao criterio;

    Nota(Aluno aluno, CriterioAvaliacao criterio, double valorNota) {
        this.aluno = aluno;
        this.criterio = criterio;
        setValorNota(valorNota);
    }

    /** Usado ao carregar do banco (a data de lançamento já existe). */
    Nota(Aluno aluno, CriterioAvaliacao criterio, double valorNota, LocalDate dataLancamento) {
        this(aluno, criterio, valorNota);
        if (dataLancamento != null) this.dataLancamento = dataLancamento;
    }

    void setValorNota(double valorNota) {
        double max = criterio.getNotaMax();
        Validar.duasCasas(valorNota, "nota");
        Validar.verdade(valorNota >= 0 && valorNota <= max,
                "Nota inválida. Use um número de 0 a " + Formato.numero(max) + ".", "nota");
        this.valorNota = valorNota;
        this.dataLancamento = LocalDate.now();
    }

    public double getValorNota() { return valorNota; }
    public LocalDate getDataLancamento() { return dataLancamento; }
    public Aluno getAluno() { return aluno; }
    public CriterioAvaliacao getCriterio() { return criterio; }

    @Override
    public String toString() {
        return criterio.getDescricaoCA() + ": " + Formato.numero(valorNota);
    }
}
