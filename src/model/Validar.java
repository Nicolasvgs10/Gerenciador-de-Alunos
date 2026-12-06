package model;

/** Validações simples usadas pelas classes do model. */
final class Validar {

    private Validar() { }

    /** Devolve o texto sem espaços nas pontas; erro se estiver vazio. */
    static String texto(String valor, String mensagem, String campo) {
        if (valor == null || valor.trim().isEmpty()) throw new RegraNegocioException(mensagem, campo);
        return valor.trim();
    }

    static void verdade(boolean condicao, String mensagem, String campo) {
        if (!condicao) throw new RegraNegocioException(mensagem, campo);
    }

    /**
     * Texto obrigatório com no máximo "max" letras (o mesmo tamanho da coluna no banco V4).
     * Sem isso, um texto longo passaria no modo memória e daria erro só no MySQL.
     */
    static String texto(String valor, int max, String mensagem, String nomeDoCampo, String campo) {
        String t = texto(valor, mensagem, campo);
        verdade(t.length() <= max, nomeDoCampo + " pode ter no máximo " + max + " letras.", campo);
        return t;
    }

    /**
     * No máximo 2 casas decimais: o banco guarda DECIMAL(5,2) (RNF07).
     * Sem isso, uma nota 3,333 ficaria 3,333 na memória e 3,33 no banco.
     */
    static void duasCasas(double valor, String campo) {
        verdade(Math.abs(valor * 100 - Math.rint(valor * 100)) < 1e-6,
                "Use no máximo 2 casas decimais, ex.: 7,25.", campo);
    }
}
