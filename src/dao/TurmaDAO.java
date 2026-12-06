package dao;

import model.Persistencia.LinhaTurma;

import java.util.List;

/** Tabela Turma. */
public class TurmaDAO extends DaoBase {

    public TurmaDAO(ConexaoBanco conexao) {
        super(conexao);
    }

    public List<LinhaTurma> listarDoProfessor(int idProfessor) {
        return listar("SELECT idTurma, nome, anoTurma, turno FROM Turma WHERE idProfessor = ? ORDER BY idTurma",
                rs -> new LinhaTurma(rs.getInt("idTurma"), rs.getString("nome"),
                        rs.getInt("anoTurma"), rs.getString("turno")),
                idProfessor);
    }

    public int inserir(int idProfessor, String nome, int ano, String turno) {
        return inserir("INSERT INTO Turma (nome, anoTurma, turno, idProfessor) VALUES (?, ?, ?, ?)",
                nome, ano, turno, idProfessor);
    }

    public void alterar(int idTurma, String nome, int ano, String turno) {
        executar("UPDATE Turma SET nome = ?, anoTurma = ?, turno = ? WHERE idTurma = ?",
                nome, ano, turno, idTurma);
    }

    /** O vínculo com as disciplinas (Turma_Disciplina) sai junto (ON DELETE CASCADE). */
    public void excluir(int idTurma) {
        executar("DELETE FROM Turma WHERE idTurma = ?", idTurma);
    }
}
