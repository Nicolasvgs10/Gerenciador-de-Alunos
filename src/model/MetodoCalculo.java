package model;

import java.util.List;

/**
 * Regra da média de uma disciplina (RN004). Resultado sempre de 0 a 10.
 * Cada item da lista é um par {notaObtida, valorDaAtividade}.
 */
public enum MetodoCalculo {

    MEDIA_SIMPLES("Média simples", "todas as atividades têm o mesmo peso.") {
        @Override
        public double calcular(List<double[]> notas) {
            double soma = 0;
            for (double[] n : notas) soma += n[0] / n[1] * 10;
            return soma / notas.size();
        }
    },

    MEDIA_PONDERADA("Média ponderada", "atividades que valem mais pesam mais.") {
        @Override
        public double calcular(List<double[]> notas) {
            double obtido = 0, possivel = 0;
            for (double[] n : notas) {
                obtido += n[0];
                possivel += n[1];
            }
            return obtido / possivel * 10;
        }
    };

    private final String descricao;
    private final String explicacao;

    MetodoCalculo(String descricao, String explicacao) {
        this.descricao = descricao;
        this.explicacao = explicacao;
    }

    /** Calcula a média. A lista não pode estar vazia (quem chama trata o "sem notas"). */
    public abstract double calcular(List<double[]> notas);

    /**
     * RNF07: as médias têm 2 casas decimais. Arredondar aqui (e não só na tela) garante que a
     * situação (Aprovado/Recuperação/Reprovado) seja decidida com o mesmo número que aparece.
     * Ex.: 6,996 vira 7,00 e é "Aprovado".
     */
    public static double arredondar(double media) {
        return Math.round(media * 100) / 100.0;
    }

    // Nomes do diagrama
    public static double mediaSimples(List<double[]> notas) { return MEDIA_SIMPLES.calcular(notas); }
    public static double mediaPonderada(List<double[]> notas) { return MEDIA_PONDERADA.calcular(notas); }

    public String getDescricao() { return descricao; }
    public String getExplicacao() { return explicacao; }

    /** "Média simples" -> MEDIA_SIMPLES. */
    public static MetodoCalculo deTexto(String texto) {
        for (MetodoCalculo m : values()) {
            if (m.descricao.equalsIgnoreCase(texto == null ? "" : texto.trim())) return m;
        }
        throw new RegraNegocioException("Escolha a regra da média.", "regra");
    }

    @Override
    public String toString() {
        return descricao;
    }
}
