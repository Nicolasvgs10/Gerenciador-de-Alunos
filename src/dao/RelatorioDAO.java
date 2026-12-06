package dao;

import model.Persistencia.LinhaRelatorio;

import java.time.LocalDate;
import java.util.List;

/** Tabela RelatorioGeral (só guarda a data; as médias são calculadas na hora). */
public class RelatorioDAO extends DaoBase {

    public RelatorioDAO(ConexaoBanco conexao) {
        super(conexao);
    }

    public List<LinhaRelatorio> listarDoProfessor(int idProfessor) {
        return listar("SELECT idRelatorioGeral, dataGeracao FROM RelatorioGeral"
                        + " WHERE idProfessor = ? ORDER BY idRelatorioGeral",
                rs -> new LinhaRelatorio(rs.getInt("idRelatorioGeral"), data(rs, "dataGeracao")),
                idProfessor);
    }

    public int inserir(int idProfessor, LocalDate dataGeracao) {
        return inserir("INSERT INTO RelatorioGeral (dataGeracao, idProfessor) VALUES (?, ?)",
                dataGeracao, idProfessor);
    }
}
