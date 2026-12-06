package model;

/**
 * Tipos de atividade (exatamente os do diagrama).
 */
public enum TipoAtividade {
    PROVA("Prova"),
    SEMINARIO("Seminário"),
    EXERCICIO("Exercício"),
    TRABALHO("Trabalho");

    private final String descricao;

    TipoAtividade(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    /** "Prova" -> PROVA. Lança RegraNegocioException se o texto não for um tipo válido. */
    public static TipoAtividade deTexto(String texto) {
        for (TipoAtividade t : values()) {
            if (t.descricao.equalsIgnoreCase(texto == null ? "" : texto.trim())) return t;
        }
        throw new RegraNegocioException("Selecione o tipo da atividade.", "tipo");
    }

    @Override
    public String toString() {
        return descricao;
    }
}
