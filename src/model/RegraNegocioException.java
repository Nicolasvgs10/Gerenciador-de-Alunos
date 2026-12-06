package model;

/**
 * Erro de validação ou de regra de negócio.
 * Leva a mensagem para o usuário e, quando houver, o nome do campo com problema
 * (o Controller usa esse nome em view.destacarCampo(...)).
 */
public class RegraNegocioException extends RuntimeException {

    private final String campo;

    public RegraNegocioException(String mensagem) {
        this(mensagem, null);
    }

    public RegraNegocioException(String mensagem, String campo) {
        super(mensagem);
        this.campo = campo;
    }

    /** Nome do campo com problema, ou null. */
    public String getCampo() {
        return campo;
    }
}
