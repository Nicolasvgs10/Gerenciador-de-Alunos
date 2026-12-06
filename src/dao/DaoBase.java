package dao;

import model.ErroBancoException;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * O que todos os DAOs têm em comum: executar SQL com parâmetros (PreparedStatement),
 * ler listas, pegar o id gerado e fazer transações.
 *
 * Todo SQLException vira ErroBancoException com uma mensagem em português.
 */
abstract class DaoBase {

    protected final ConexaoBanco conexao;

    protected DaoBase(ConexaoBanco conexao) {
        this.conexao = conexao;
    }

    /** Converte uma linha do ResultSet em um objeto. */
    @FunctionalInterface
    protected interface Leitor<T> {
        T ler(ResultSet rs) throws SQLException;
    }

    /** Trabalho feito dentro de uma transação. */
    @FunctionalInterface
    protected interface Trabalho<T> {
        T fazer(Connection c) throws SQLException;
    }

    // ------------------------------------------------------------------ consultas

    protected <T> List<T> listar(String sql, Leitor<T> leitor, Object... params) {
        try (Connection c = conexao.abrir();
             PreparedStatement ps = preparar(c, sql, false, params);
             ResultSet rs = ps.executeQuery()) {
            List<T> lista = new ArrayList<>();
            while (rs.next()) lista.add(leitor.ler(rs));
            return lista;
        } catch (SQLException e) {
            throw traduzir(e);
        }
    }

    protected <T> T buscarUm(String sql, Leitor<T> leitor, Object... params) {
        List<T> lista = listar(sql, leitor, params);
        return lista.isEmpty() ? null : lista.get(0);
    }

    // ------------------------------------------------------------------ alterações

    /** INSERT, UPDATE ou DELETE fora de transação. */
    protected void executar(String sql, Object... params) {
        transacao(c -> { executar(c, sql, params); return null; });
    }

    /** INSERT que devolve o id gerado (AUTO_INCREMENT). */
    protected int inserir(String sql, Object... params) {
        return transacao(c -> inserir(c, sql, params));
    }

    protected static int executar(Connection c, String sql, Object... params) throws SQLException {
        try (PreparedStatement ps = preparar(c, sql, false, params)) {
            return ps.executeUpdate();
        }
    }

    protected static int inserir(Connection c, String sql, Object... params) throws SQLException {
        try (PreparedStatement ps = preparar(c, sql, true, params)) {
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (!rs.next()) throw new SQLException("O banco não devolveu o id gerado.");
                return rs.getInt(1);
            }
        }
    }

    /** Executa tudo ou nada: se algo falhar, desfaz (rollback). */
    protected <T> T transacao(Trabalho<T> trabalho) {
        try (Connection c = conexao.abrir()) {
            c.setAutoCommit(false);
            try {
                T resultado = trabalho.fazer(c);
                c.commit();
                return resultado;
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw traduzir(e);
        }
    }

    // ------------------------------------------------------------------ auxiliares

    private static PreparedStatement preparar(Connection c, String sql, boolean gerarId, Object... params)
            throws SQLException {
        PreparedStatement ps = gerarId
                ? c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)
                : c.prepareStatement(sql);
        for (int i = 0; i < params.length; i++) {
            Object v = params[i];
            if (v instanceof LocalDate d) ps.setDate(i + 1, Date.valueOf(d));
            else if (v instanceof Boolean b) ps.setBoolean(i + 1, b);
            else ps.setObject(i + 1, v);
        }
        return ps;
    }

    protected static LocalDate data(ResultSet rs, String coluna) throws SQLException {
        Date d = rs.getDate(coluna);
        return d == null ? null : d.toLocalDate();
    }

    /** Mensagem em português para os erros mais comuns do MySQL. */
    static ErroBancoException traduzir(SQLException e) {
        String estado = e.getSQLState() == null ? "" : e.getSQLState();
        String msg;
        switch (e.getErrorCode()) {
            case 1062 -> msg = "Esse registro já existe no banco (valor repetido).";
            case 1451 -> msg = "Não dá para excluir: existem outros registros ligados a este.";
            case 1452 -> msg = "Registro ligado a algo que não existe mais no banco.";
            case 3819 -> msg = "O banco recusou um valor fora das regras (CHECK).";
            case 1045 -> msg = "Usuário ou senha do MySQL incorretos (veja o banco.properties).";
            case 1049 -> msg = "O banco gerencia_alunos não existe. Rode o script gerenciaEDesempenhoDeAlunosV4.sql.";
            case 1146 -> msg = "Falta uma tabela no banco. Rode o script gerenciaEDesempenhoDeAlunosV4.sql.";
            default -> {
                if (e.getMessage() != null && e.getMessage().contains("No suitable driver"))
                    msg = "Driver do MySQL não encontrado. Coloque o mysql-connector-j.jar na pasta lib.";
                else if (estado.startsWith("08"))
                    msg = "Não foi possível conectar ao MySQL. Ele está ligado?";
                else
                    msg = "Erro no banco de dados: " + e.getMessage();
            }
        }
        return new ErroBancoException(msg, e);
    }
}
