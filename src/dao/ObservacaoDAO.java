package dao;

import model.Persistencia.LinhaObservacao;

import java.time.LocalDate;
import java.util.List;

/** Tabela ObservacaoAluno. */
public class ObservacaoDAO extends DaoBase {

    public ObservacaoDAO(ConexaoBanco conexao) {
        super(conexao);
    }

    /** Observações registradas pelo professor, da mais antiga para a mais nova. */
    public List<LinhaObservacao> listarDoProfessor(int idProfessor) {
        return listar("SELECT idObs, idAluno, descricaoObs, dataObs FROM ObservacaoAluno"
                        + " WHERE idProfessor = ? ORDER BY idObs",
                rs -> new LinhaObservacao(rs.getInt("idObs"), rs.getInt("idAluno"),
                        rs.getString("descricaoObs"), data(rs, "dataObs")),
                idProfessor);
    }

    public int inserir(int idAluno, int idProfessor, String texto, LocalDate data) {
        return inserir("INSERT INTO ObservacaoAluno (descricaoObs, dataObs, idAluno, idProfessor) VALUES (?, ?, ?, ?)",
                texto, data, idAluno, idProfessor);
    }
}
