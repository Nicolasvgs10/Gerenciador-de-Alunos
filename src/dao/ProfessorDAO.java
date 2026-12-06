package dao;

import model.Persistencia.LinhaProfessor;

/** Tabela user_Professor. */
public class ProfessorDAO extends DaoBase {

    public ProfessorDAO(ConexaoBanco conexao) {
        super(conexao);
    }

    public LinhaProfessor buscarPorUsuario(String usuario) {
        return buscarUm("SELECT idProfessor, usuario, senhaProfessor FROM user_Professor WHERE usuario = ?",
                rs -> new LinhaProfessor(rs.getInt("idProfessor"), rs.getString("usuario"),
                        rs.getString("senhaProfessor")),
                usuario);
    }

    public int inserir(String usuario, String senha) {
        return inserir("INSERT INTO user_Professor (usuario, senhaProfessor) VALUES (?, ?)", usuario, senha);
    }

    public void alterarSenha(int idProfessor, String novaSenha) {
        executar("UPDATE user_Professor SET senhaProfessor = ? WHERE idProfessor = ?", novaSenha, idProfessor);
    }
}
