package model;

import java.time.LocalDate;
import java.util.List;

/**
 * Onde os dados do professor são guardados.
 *
 * O Model não sabe se é MySQL ou só memória: ele chama estes métodos e pronto.
 * - {@link #MEMORIA}: não grava nada (os dados somem ao fechar), como era antes.
 * - dao.PersistenciaMySQL: grava no banco "gerencia_alunos" (script V4).
 *
 * Os métodos "inserir..." devolvem o id gerado (AUTO_INCREMENT no banco).
 * Qualquer erro de banco chega como {@link ErroBancoException}.
 */
public interface Persistencia {

    // ----------------------------------------------------------- linhas do banco
    // (dados "crus" que o DAO lê; quem monta os objetos é o próprio Model)

    record LinhaProfessor(int id, String usuario, String senha) { }
    record LinhaTurma(int id, String nome, int ano, String turno) { }
    record LinhaAluno(int id, String nome, String matricula, boolean distorcao, LocalDate dataMatricula, int idTurma) { }
    record LinhaDisciplina(int id, String nome, int cargaHoraria, String regra) { }
    record LinhaTurmaDisciplina(int idTurma, int idDisciplina) { }
    record LinhaAtividade(int id, int idDisciplina, String titulo, String descricao, String tipo,
                          LocalDate aplicacao, LocalDate prazo, double valor) { }
    record LinhaAtividadeTurma(int idAtividade, int idTurma) { }
    record LinhaCriterio(int id, int idAtividade, String descricao, double notaMax) { }
    record LinhaNota(int idAluno, int idCriterio, double valor, LocalDate dataLancamento) { }
    record LinhaObservacao(int id, int idAluno, String descricao, LocalDate data) { }
    record LinhaRelatorio(int id, LocalDate dataGeracao) { }

    /** Tudo o que pertence a um professor. As listas vêm ordenadas por id. */
    record DadosProfessor(List<LinhaTurma> turmas, List<LinhaAluno> alunos, List<LinhaDisciplina> disciplinas,
                          List<LinhaTurmaDisciplina> turmasDisciplinas, List<LinhaAtividade> atividades,
                          List<LinhaAtividadeTurma> atividadesTurmas, List<LinhaCriterio> criterios,
                          List<LinhaNota> notas, List<LinhaObservacao> observacoes,
                          List<LinhaRelatorio> relatorios) { }

    /** Ids gerados ao criar uma atividade: o dela e o de cada critério (na mesma ordem). */
    record IdsAtividade(int idAtividade, List<Integer> idsCriterios) { }

    // ----------------------------------------------------------- professor
    /** true = os dados ficam guardados (banco); false = só memória. */
    boolean isPermanente();

    /** null se o usuário não existe. */
    LinhaProfessor buscarProfessor(String usuario);
    int inserirProfessor(String usuario, String senha);
    void alterarSenha(int idProfessor, String novaSenha);
    DadosProfessor carregar(int idProfessor);

    // ----------------------------------------------------------- turmas
    int inserirTurma(int idProfessor, String nome, int ano, String turno);
    void alterarTurma(int idTurma, String nome, int ano, String turno);
    void excluirTurma(int idTurma);

    // ----------------------------------------------------------- alunos
    int inserirAluno(String nome, String matricula, boolean distorcao, LocalDate dataMatricula, int idTurma);
    void alterarAluno(int idAluno, String nome, String matricula, boolean distorcao, int idTurma);
    void excluirAluno(int idAluno);

    // ----------------------------------------------------------- disciplinas
    int inserirDisciplina(int idProfessor, String nome, int cargaHoraria, String regra);
    void alterarDisciplina(int idDisciplina, String nome, int cargaHoraria, String regra);
    void excluirDisciplina(int idDisciplina);
    void definirTurmasDaDisciplina(int idDisciplina, List<Integer> idsTurmas);

    // ----------------------------------------------------------- atividades
    /** Grava a atividade, as turmas e os critérios numa transação só (RNF06). */
    IdsAtividade inserirAtividade(int idDisciplina, String titulo, String descricao, String tipo,
                                  LocalDate aplicacao, LocalDate prazo, double valor, List<Integer> idsTurmas,
                                  List<String> descricoesCriterios, List<Double> notasMax);
    /**
     * Altera a atividade, as turmas e os critérios numa transação só (RNF06).
     * substituirCriterios = true: apaga os critérios antigos e grava estes (só acontece sem notas).
     * substituirCriterios = false: atualiza nome e nota máxima de cada critério pelo id.
     * Devolve os ids dos critérios, na mesma ordem.
     */
    List<Integer> alterarAtividade(int idAtividade, String titulo, String descricao, String tipo, LocalDate aplicacao,
                                   LocalDate prazo, double valor, List<Integer> idsTurmas, boolean substituirCriterios,
                                   List<Integer> idsCriterios, List<String> descricoesCriterios, List<Double> notasMax);
    void excluirAtividade(int idAtividade);
    int inserirCriterio(int idAtividade, String descricao, double notaMax);

    // ----------------------------------------------------------- notas
    /**
     * Lança, corrige ou apaga as notas do aluno em vários critérios, numa transação só (RNF06).
     * valores.get(i) = null apaga a nota daquele critério.
     */
    void salvarNotas(int idAluno, List<Integer> idsCriterios, List<Double> valores, LocalDate dataLancamento);
    /** Apaga as notas do aluno em todos os critérios da atividade. */
    void apagarNotas(int idAluno, int idAtividade);

    // ----------------------------------------------------------- observações e relatórios
    int inserirObservacao(int idAluno, int idProfessor, String texto, LocalDate data);
    int inserirRelatorio(int idProfessor, LocalDate dataGeracao);

    // =====================================================================
    /** Modo só memória: não grava nada, só gera ids em sequência. */
    Persistencia MEMORIA = new Persistencia() {
        private int proximoId = 1;
        private int id() { return proximoId++; }

        @Override public boolean isPermanente() { return false; }
        @Override public LinhaProfessor buscarProfessor(String usuario) { return null; }
        @Override public int inserirProfessor(String usuario, String senha) { return id(); }
        @Override public void alterarSenha(int idProfessor, String novaSenha) { }
        @Override public DadosProfessor carregar(int idProfessor) {
            return new DadosProfessor(List.of(), List.of(), List.of(), List.of(), List.of(),
                    List.of(), List.of(), List.of(), List.of(), List.of());
        }
        @Override public int inserirTurma(int idProfessor, String nome, int ano, String turno) { return id(); }
        @Override public void alterarTurma(int idTurma, String nome, int ano, String turno) { }
        @Override public void excluirTurma(int idTurma) { }
        @Override public int inserirAluno(String nome, String matricula, boolean distorcao, LocalDate data, int idTurma) { return id(); }
        @Override public void alterarAluno(int idAluno, String nome, String matricula, boolean distorcao, int idTurma) { }
        @Override public void excluirAluno(int idAluno) { }
        @Override public int inserirDisciplina(int idProfessor, String nome, int carga, String regra) { return id(); }
        @Override public void alterarDisciplina(int idDisciplina, String nome, int carga, String regra) { }
        @Override public void excluirDisciplina(int idDisciplina) { }
        @Override public void definirTurmasDaDisciplina(int idDisciplina, List<Integer> idsTurmas) { }
        @Override public IdsAtividade inserirAtividade(int idDisciplina, String titulo, String descricao, String tipo,
                                                       LocalDate aplicacao, LocalDate prazo, double valor,
                                                       List<Integer> idsTurmas, List<String> descricoes,
                                                       List<Double> notasMax) {
            int idAtividade = id();
            List<Integer> ids = new java.util.ArrayList<>();
            for (int i = 0; i < descricoes.size(); i++) ids.add(id());
            return new IdsAtividade(idAtividade, ids);
        }
        @Override public List<Integer> alterarAtividade(int idAtividade, String titulo, String descricao, String tipo,
                                                        LocalDate aplicacao, LocalDate prazo, double valor,
                                                        List<Integer> idsTurmas, boolean substituir,
                                                        List<Integer> idsCriterios, List<String> descricoes,
                                                        List<Double> notasMax) {
            if (!substituir) return idsCriterios;
            List<Integer> ids = new java.util.ArrayList<>();
            for (int i = 0; i < descricoes.size(); i++) ids.add(id());
            return ids;
        }
        @Override public void excluirAtividade(int idAtividade) { }
        @Override public int inserirCriterio(int idAtividade, String descricao, double notaMax) { return id(); }
        @Override public void salvarNotas(int idAluno, List<Integer> idsCriterios, List<Double> valores, LocalDate data) { }
        @Override public void apagarNotas(int idAluno, int idAtividade) { }
        @Override public int inserirObservacao(int idAluno, int idProfessor, String texto, LocalDate data) { return id(); }
        @Override public int inserirRelatorio(int idProfessor, LocalDate dataGeracao) { return id(); }
    };
}
