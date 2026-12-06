package dao;

import model.Persistencia.LinhaDisciplina;
import model.Persistencia.LinhaTurmaDisciplina;

import java.util.List;

/** Tabelas Disciplina e Turma_Disciplina. */
public class DisciplinaDAO extends DaoBase {

    public DisciplinaDAO(ConexaoBanco conexao) {
        super(conexao);
    }

    public List<LinhaDisciplina> listarDoProfessor(int idProfessor) {
        return listar("SELECT idDisciplina, nomeDisciplina, cargaHoraria, regraCalculo FROM Disciplina"
                        + " WHERE idProfessor = ? ORDER BY idDisciplina",
                rs -> new LinhaDisciplina(rs.getInt("idDisciplina"), rs.getString("nomeDisciplina"),
                        rs.getInt("cargaHoraria"), rs.getString("regraCalculo")),
                idProfessor);
    }

    public List<LinhaTurmaDisciplina> listarTurmasDoProfessor(int idProfessor) {
        return listar("SELECT td.idTurma, td.idDisciplina FROM Turma_Disciplina td"
                        + " JOIN Disciplina d ON d.idDisciplina = td.idDisciplina"
                        + " WHERE d.idProfessor = ? ORDER BY td.idDisciplina, td.idTurma",
                rs -> new LinhaTurmaDisciplina(rs.getInt("idTurma"), rs.getInt("idDisciplina")),
                idProfessor);
    }

    public int inserir(int idProfessor, String nome, int cargaHoraria, String regra) {
        return inserir("INSERT INTO Disciplina (nomeDisciplina, cargaHoraria, regraCalculo, idProfessor)"
                        + " VALUES (?, ?, ?, ?)",
                nome, cargaHoraria, regra, idProfessor);
    }

    public void alterar(int idDisciplina, String nome, int cargaHoraria, String regra) {
        executar("UPDATE Disciplina SET nomeDisciplina = ?, cargaHoraria = ?, regraCalculo = ? WHERE idDisciplina = ?",
                nome, cargaHoraria, regra, idDisciplina);
    }

    /** O vínculo com as turmas sai junto (ON DELETE CASCADE). */
    public void excluir(int idDisciplina) {
        executar("DELETE FROM Disciplina WHERE idDisciplina = ?", idDisciplina);
    }

    /** Troca as turmas da disciplina (apaga as antigas e grava as novas, tudo numa transação). */
    public void definirTurmas(int idDisciplina, List<Integer> idsTurmas) {
        transacao(c -> {
            executar(c, "DELETE FROM Turma_Disciplina WHERE idDisciplina = ?", idDisciplina);
            for (int idTurma : idsTurmas) {
                executar(c, "INSERT INTO Turma_Disciplina (idTurma, idDisciplina) VALUES (?, ?)",
                        idTurma, idDisciplina);
            }
            return null;
        });
    }
}
