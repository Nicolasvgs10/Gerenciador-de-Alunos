package dao;

import model.Persistencia.LinhaAluno;

import java.time.LocalDate;
import java.util.List;

/** Tabela Aluno. */
public class AlunoDAO extends DaoBase {

    public AlunoDAO(ConexaoBanco conexao) {
        super(conexao);
    }

    /** Alunos de todas as turmas do professor. */
    public List<LinhaAluno> listarDoProfessor(int idProfessor) {
        return listar("SELECT a.idAluno, a.nomeAluno, a.matricula, a.distorcaoIdade, a.dataMatricula, a.idTurma"
                        + " FROM Aluno a JOIN Turma t ON t.idTurma = a.idTurma"
                        + " WHERE t.idProfessor = ? ORDER BY a.idAluno",
                rs -> new LinhaAluno(rs.getInt("idAluno"), rs.getString("nomeAluno"), rs.getString("matricula"),
                        rs.getBoolean("distorcaoIdade"), data(rs, "dataMatricula"), rs.getInt("idTurma")),
                idProfessor);
    }

    public int inserir(String nome, String matricula, boolean distorcao, LocalDate dataMatricula, int idTurma) {
        return inserir("INSERT INTO Aluno (matricula, nomeAluno, dataMatricula, distorcaoIdade, idTurma)"
                        + " VALUES (?, ?, ?, ?, ?)",
                matricula, nome, dataMatricula, distorcao, idTurma);
    }

    public void alterar(int idAluno, String nome, String matricula, boolean distorcao, int idTurma) {
        executar("UPDATE Aluno SET matricula = ?, nomeAluno = ?, distorcaoIdade = ?, idTurma = ? WHERE idAluno = ?",
                matricula, nome, distorcao, idTurma, idAluno);
    }

    /** Notas e observações do aluno saem junto (ON DELETE CASCADE). */
    public void excluir(int idAluno) {
        executar("DELETE FROM Aluno WHERE idAluno = ?", idAluno);
    }
}
