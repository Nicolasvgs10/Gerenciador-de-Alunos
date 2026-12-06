package model;

/**
 * Critério de avaliação de uma atividade.
 * Atividade 1 <>-- 1..* CriterioAvaliacao (composição).
 *
 * Toda atividade nasce com um critério "Envio" que vale o valor inteiro dela.
 * O professor pode trocar por vários critérios (ex.: Conteúdo 4 + Organização 3 + Apresentação 3);
 * a soma dos critérios tem que dar o valor da atividade.
 */
public class CriterioAvaliacao {

    /**
     * Critério com que toda atividade nasce (minimundo, doc. de requisitos V1.3):
     * "por padrão, cada atividade terá somente um critério de avaliação, referente ao envio,
     * contendo a nota máxima definida para a atividade".
     */
    public static final String PADRAO = "Envio";

    /** Nome antigo do critério padrão (atividades gravadas antes desta versão). */
    static final String PADRAO_ANTIGO = "Nota";

    private int id;
    private String descricaoCA;
    private double notaMax;
    private final Atividade atividade;

    CriterioAvaliacao(Atividade atividade, String descricaoCA, double notaMax) {
        this.atividade = atividade;
        this.descricaoCA = Validar.texto(descricaoCA, 200, "Informe a descrição do critério.", "O nome do critério", "criterios");
        setNotaMax(notaMax);
    }

    /** Corrigir o nome não mexe nas notas (pode mesmo depois de lançar notas). */
    void setDescricaoCA(String descricaoCA) {
        this.descricaoCA = Validar.texto(descricaoCA, 200, "Informe a descrição do critério.", "O nome do critério", "criterios");
    }

    void setNotaMax(double notaMax) {
        Validar.verdade(notaMax > 0, "A nota máxima do critério deve ser maior que zero.", "valor");
        this.notaMax = notaMax;
    }

    /** O id vem do banco (AUTO_INCREMENT) depois de gravar. */
    void setId(int id) { this.id = id; }

    public int getId() { return id; }
    public String getDescricaoCA() { return descricaoCA; }
    public double getNotaMax() { return notaMax; }
    public Atividade getAtividade() { return atividade; }

    @Override
    public String toString() {
        return descricaoCA + " (máx. " + notaMax + ")";
    }
}
