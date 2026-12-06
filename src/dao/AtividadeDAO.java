package dao;

import model.Persistencia.IdsAtividade;
import model.Persistencia.LinhaAtividade;
import model.Persistencia.LinhaAtividadeTurma;
import model.Persistencia.LinhaCriterio;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Tabelas Atividade, Atividade_Turma e CriterioAvaliacao. */
public class AtividadeDAO extends DaoBase {

    public AtividadeDAO(ConexaoBanco conexao) {
        super(conexao);
    }

    public List<LinhaAtividade> listarDoProfessor(int idProfessor) {
        return listar("SELECT a.idAtividade, a.idDisciplina, a.titulo, a.descricaoAtvd, a.tipoAtvd,"
                        + " a.dataAplicacao, a.prazo, a.valorAtvd"
                        + " FROM Atividade a JOIN Disciplina d ON d.idDisciplina = a.idDisciplina"
                        + " WHERE d.idProfessor = ? ORDER BY a.idAtividade",
                rs -> new LinhaAtividade(rs.getInt("idAtividade"), rs.getInt("idDisciplina"),
                        rs.getString("titulo"), rs.getString("descricaoAtvd"), rs.getString("tipoAtvd"),
                        data(rs, "dataAplicacao"), data(rs, "prazo"), rs.getDouble("valorAtvd")),
                idProfessor);
    }

    public List<LinhaAtividadeTurma> listarTurmasDoProfessor(int idProfessor) {
        return listar("SELECT atu.idAtividade, atu.idTurma FROM Atividade_Turma atu"
                        + " JOIN Atividade a ON a.idAtividade = atu.idAtividade"
                        + " JOIN Disciplina d ON d.idDisciplina = a.idDisciplina"
                        + " WHERE d.idProfessor = ? ORDER BY atu.idAtividade, atu.idTurma",
                rs -> new LinhaAtividadeTurma(rs.getInt("idAtividade"), rs.getInt("idTurma")),
                idProfessor);
    }

    public List<LinhaCriterio> listarCriteriosDoProfessor(int idProfessor) {
        return listar("SELECT c.idCriterio, c.idAtividade, c.descricaoCA, c.notaMax FROM CriterioAvaliacao c"
                        + " JOIN Atividade a ON a.idAtividade = c.idAtividade"
                        + " JOIN Disciplina d ON d.idDisciplina = a.idDisciplina"
                        + " WHERE d.idProfessor = ? ORDER BY c.idCriterio",
                rs -> new LinhaCriterio(rs.getInt("idCriterio"), rs.getInt("idAtividade"),
                        rs.getString("descricaoCA"), rs.getDouble("notaMax")),
                idProfessor);
    }

    /** Grava a atividade, as turmas e os critérios, tudo numa transação (RNF06). */
    public IdsAtividade inserir(int idDisciplina, String titulo, String descricao, String tipo,
                                LocalDate aplicacao, LocalDate prazo, double valor, List<Integer> idsTurmas,
                                List<String> descricoesCriterios, List<Double> notasMax) {
        return transacao(c -> {
            int idAtividade = inserir(c, "INSERT INTO Atividade (titulo, descricaoAtvd, tipoAtvd, dataAplicacao,"
                            + " prazo, valorAtvd, idDisciplina) VALUES (?, ?, ?, ?, ?, ?, ?)",
                    titulo, descricao, tipo, aplicacao, prazo, valor, idDisciplina);
            gravarTurmas(c, idAtividade, idsTurmas);
            List<Integer> ids = gravarCriterios(c, idAtividade, descricoesCriterios, notasMax);
            return new IdsAtividade(idAtividade, ids);
        });
    }

    /**
     * Altera a atividade, as turmas e os critérios, tudo numa transação (RNF06).
     * substituirCriterios: apaga os antigos e grava os novos; senão atualiza cada um pelo id.
     */
    public List<Integer> alterar(int idAtividade, String titulo, String descricao, String tipo, LocalDate aplicacao,
                                 LocalDate prazo, double valor, List<Integer> idsTurmas, boolean substituirCriterios,
                                 List<Integer> idsCriterios, List<String> descricoesCriterios, List<Double> notasMax) {
        return transacao(c -> {
            executar(c, "UPDATE Atividade SET titulo = ?, descricaoAtvd = ?, tipoAtvd = ?, dataAplicacao = ?,"
                            + " prazo = ?, valorAtvd = ? WHERE idAtividade = ?",
                    titulo, descricao, tipo, aplicacao, prazo, valor, idAtividade);
            executar(c, "DELETE FROM Atividade_Turma WHERE idAtividade = ?", idAtividade);
            gravarTurmas(c, idAtividade, idsTurmas);
            if (substituirCriterios) {
                executar(c, "DELETE FROM CriterioAvaliacao WHERE idAtividade = ?", idAtividade);
                return gravarCriterios(c, idAtividade, descricoesCriterios, notasMax);
            }
            for (int i = 0; i < idsCriterios.size(); i++) {
                executar(c, "UPDATE CriterioAvaliacao SET descricaoCA = ?, notaMax = ? WHERE idCriterio = ?",
                        descricoesCriterios.get(i), notasMax.get(i), idsCriterios.get(i));
            }
            return idsCriterios;
        });
    }

    /** Turmas, critérios e notas da atividade saem junto (ON DELETE CASCADE). */
    public void excluir(int idAtividade) {
        executar("DELETE FROM Atividade WHERE idAtividade = ?", idAtividade);
    }

    public int inserirCriterio(int idAtividade, String descricao, double notaMax) {
        return inserir("INSERT INTO CriterioAvaliacao (descricaoCA, notaMax, idAtividade) VALUES (?, ?, ?)",
                descricao, notaMax, idAtividade);
    }

    private static List<Integer> gravarCriterios(Connection c, int idAtividade, List<String> descricoes,
                                                 List<Double> notasMax) throws SQLException {
        List<Integer> ids = new ArrayList<>();
        for (int i = 0; i < descricoes.size(); i++) {
            ids.add(inserir(c, "INSERT INTO CriterioAvaliacao (descricaoCA, notaMax, idAtividade) VALUES (?, ?, ?)",
                    descricoes.get(i), notasMax.get(i), idAtividade));
        }
        return ids;
    }

    private static void gravarTurmas(Connection c, int idAtividade, List<Integer> idsTurmas) throws SQLException {
        for (int idTurma : idsTurmas) {
            executar(c, "INSERT INTO Atividade_Turma (idAtividade, idTurma) VALUES (?, ?)", idAtividade, idTurma);
        }
    }
}
