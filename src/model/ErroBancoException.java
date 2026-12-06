package model;

/**
 * Erro ao ler ou gravar no banco de dados.
 *
 * É uma RegraNegocioException, então os Controllers já mostram a mensagem na tela
 * do mesmo jeito que mostram os outros erros (sem precisar mudar nada neles).
 */
public class ErroBancoException extends RegraNegocioException {

    public ErroBancoException(String mensagem, Throwable causa) {
        super(mensagem);
        initCause(causa);
    }
}
