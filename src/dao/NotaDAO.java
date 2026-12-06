package dao;

import model.Persistencia.LinhaNota;

import java.time.LocalDate;
import java.util.List;

/** Tabela nota. */
public class NotaDAO extends DaoBase {

    public NotaDAO(ConexaoBanco conexao) {
        super(conexao);
    }

    /** Notas dos alunos das turmas do professor. */
    public List<LinhaNota> listarDoProfessor(int idProfessor) {
        return listar("SELECT n.idAluno, n.idCriterio, n.valorNota, n.dataLancamento FROM nota n"
                        + " JOIN Aluno a ON a.idAluno = n.idAluno"
                        + " JOIN Turma t ON t.idTurma = a.idTurma"
                        + " WHERE t.idProfessor = ? ORDER BY n.idNota",
                rs -> new LinhaNota(rs.getInt("idAluno"), rs.getInt("idCriterio"),
                        rs.getDouble("valorNota"), data(rs, "dataLancamento")),
                idProfessor);
    }

    /**
     * Lança, corrige ou apaga as notas do aluno em vários critérios, numa transação (RNF06).
     * valor null = apaga a nota daquele critério.
     */
    public void salvarVarias(int idAluno, List<Integer> idsCriterios, List<Double> valores, LocalDate dataLancamento) {
        transacao(c -> {
            for (int i = 0; i < idsCriterios.size(); i++) {
                if (valores.get(i) == null) {
                    executar(c, "DELETE FROM nota WHERE idAluno = ? AND idCriterio = ?", idAluno, idsCriterios.get(i));
                } else {
                    executar(c, "INSERT INTO nota (valorNota, dataLancamento, idAluno, idCriterio) VALUES (?, ?, ?, ?)"
                                    + " ON DUPLICATE KEY UPDATE valorNota = VALUES(valorNota),"
                                    + " dataLancamento = VALUES(dataLancamento)",
                            valores.get(i), dataLancamento, idAluno, idsCriterios.get(i));
                }
            }
            return null;
        });
    }

    /** Apaga as notas do aluno em todos os critérios da atividade. */
    public void apagar(int idAluno, int idAtividade) {
        executar("DELETE n FROM nota n JOIN CriterioAvaliacao c ON c.idCriterio = n.idCriterio"
                + " WHERE n.idAluno = ? AND c.idAtividade = ?", idAluno, idAtividade);
    }
}
