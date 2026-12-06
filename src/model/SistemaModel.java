package model;

import java.util.ArrayList;
import java.util.List;

/**
 * Ponto de entrada do back-end: guarda os professores e quem está logado.
 * Os Controllers fazem tudo pelo professor logado: model.getProfessorLogado().cadastrarTurmas(...).
 *
 * Onde os dados ficam depende da {@link Persistencia} recebida:
 * - new SistemaModel()                      → só memória (somem ao fechar), como antes;
 * - new SistemaModel(new PersistenciaMySQL(...)) → banco MySQL. No login, os dados do
 *   professor são carregados do banco; cada alteração é gravada na hora.
 */
public class SistemaModel {

    private final Persistencia banco;
    private final List<UserProfessor> professores = new ArrayList<>();
    private UserProfessor professorLogado;

    public SistemaModel() {
        this(Persistencia.MEMORIA);
    }

    public SistemaModel(Persistencia banco) {
        this.banco = banco == null ? Persistencia.MEMORIA : banco;
    }

    /** true se os dados ficam gravados no banco. */
    public boolean isUsandoBanco() {
        return banco.isPermanente();
    }

    /** true se já existe um professor com esse usuário (na memória ou no banco). */
    public boolean existeProfessor(String usuario) {
        String u = usuario == null ? "" : usuario.trim();
        for (UserProfessor p : professores) if (p.getUsuario().equalsIgnoreCase(u)) return true;
        return banco.buscarProfessor(u) != null;
    }

    public UserProfessor cadastrarProfessor(String usuario, String senha) {
        if (existeProfessor(usuario))
            throw new RegraNegocioException("Esse usuário já existe.", "usuario");
        UserProfessor p = new UserProfessor(0, usuario, senha, banco);   // valida usuário e senha
        p.criarNoBanco();
        professores.add(p);
        return p;
    }

    /**
     * Faz o login. Lança RegraNegocioException com o campo "usuario" ou "senha"
     * (os mesmos nomes que a LoginView usa em mostrarErro).
     */
    public UserProfessor entrar(String usuario, String senha) {
        if (usuario == null || usuario.trim().isEmpty())
            throw new RegraNegocioException("Informe o usuário.", "usuario");
        if (senha == null || senha.isEmpty())
            throw new RegraNegocioException("Informe a senha.", "senha");
        String u = usuario.trim();

        if (banco.isPermanente()) {
            Persistencia.LinhaProfessor linha = banco.buscarProfessor(u);
            if (linha == null) throw new RegraNegocioException("Usuário não encontrado.", "usuario");
            if (!linha.senha().equals(senha)) throw new RegraNegocioException("Senha incorreta.", "senha");
            UserProfessor p = new UserProfessor(linha.id(), linha.usuario(), linha.senha(), banco);
            p.carregarDoBanco();                       // sempre com os dados mais recentes
            professores.removeIf(x -> x.getUsuario().equals(p.getUsuario()));
            professores.add(p);
            professorLogado = p;
            return p;
        }

        for (UserProfessor p : professores) {
            if (p.getUsuario().equals(u)) {
                if (!p.autenticar(u, senha))
                    throw new RegraNegocioException("Senha incorreta.", "senha");
                professorLogado = p;
                return p;
            }
        }
        throw new RegraNegocioException("Usuário não encontrado.", "usuario");
    }

    public void sair() {
        professorLogado = null;
    }

    public UserProfessor getProfessorLogado() {
        if (professorLogado == null) throw new IllegalStateException("Nenhum professor logado.");
        return professorLogado;
    }
}
