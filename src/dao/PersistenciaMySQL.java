package dao;

import model.Persistencia;

import java.time.LocalDate;
import java.util.List;

/**
 * Persistência no MySQL: o Model chama esta classe, e ela repassa para o DAO de cada tabela.
 *
 * Uso (no Main):
 *   Persistencia banco = new PersistenciaMySQL(ConexaoBanco.doArquivo());
 *   SistemaModel model = new SistemaModel(banco);
 */
public class PersistenciaMySQL implements Persistencia {

    private final ConexaoBanco conexao;
    private final ProfessorDAO professores;
    private final TurmaDAO turmas;
    private final AlunoDAO alunos;
    private final DisciplinaDAO disciplinas;
    private final AtividadeDAO atividades;
    private final NotaDAO notas;
    private final ObservacaoDAO observacoes;
    private final RelatorioDAO relatorios;

    public PersistenciaMySQL(ConexaoBanco conexao) {
        this.conexao = conexao;
        this.professores = new ProfessorDAO(conexao);
        this.turmas = new TurmaDAO(conexao);
        this.alunos = new AlunoDAO(conexao);
        this.disciplinas = new DisciplinaDAO(conexao);
        this.atividades = new AtividadeDAO(conexao);
        this.notas = new NotaDAO(conexao);
        this.observacoes = new ObservacaoDAO(conexao);
        this.relatorios = new RelatorioDAO(conexao);
    }

    /** Testa a conexão (lança ErroBancoException com a explicação se não conectar). */
    public void testarConexao() {
        conexao.testar();
    }

    @Override public boolean isPermanente() { return true; }

    // ----------------------------------------------------------- professor
    @Override public LinhaProfessor buscarProfessor(String usuario) { return professores.buscarPorUsuario(usuario); }
    @Override public int inserirProfessor(String usuario, String senha) { return professores.inserir(usuario, senha); }
    @Override public void alterarSenha(int idProfessor, String novaSenha) { professores.alterarSenha(idProfessor, novaSenha); }

    @Override
    public DadosProfessor carregar(int idProfessor) {
        return new DadosProfessor(
                turmas.listarDoProfessor(idProfessor),
                alunos.listarDoProfessor(idProfessor),
                disciplinas.listarDoProfessor(idProfessor),
                disciplinas.listarTurmasDoProfessor(idProfessor),
                atividades.listarDoProfessor(idProfessor),
                atividades.listarTurmasDoProfessor(idProfessor),
                atividades.listarCriteriosDoProfessor(idProfessor),
                notas.listarDoProfessor(idProfessor),
                observacoes.listarDoProfessor(idProfessor),
                relatorios.listarDoProfessor(idProfessor));
    }

    // ----------------------------------------------------------- turmas
    @Override public int inserirTurma(int idProfessor, String nome, int ano, String turno) { return turmas.inserir(idProfessor, nome, ano, turno); }
    @Override public void alterarTurma(int idTurma, String nome, int ano, String turno) { turmas.alterar(idTurma, nome, ano, turno); }
    @Override public void excluirTurma(int idTurma) { turmas.excluir(idTurma); }

    // ----------------------------------------------------------- alunos
    @Override public int inserirAluno(String nome, String matricula, boolean distorcao, LocalDate dataMatricula, int idTurma) {
        return alunos.inserir(nome, matricula, distorcao, dataMatricula, idTurma);
    }
    @Override public void alterarAluno(int idAluno, String nome, String matricula, boolean distorcao, int idTurma) {
        alunos.alterar(idAluno, nome, matricula, distorcao, idTurma);
    }
    @Override public void excluirAluno(int idAluno) { alunos.excluir(idAluno); }

    // ----------------------------------------------------------- disciplinas
    @Override public int inserirDisciplina(int idProfessor, String nome, int cargaHoraria, String regra) {
        return disciplinas.inserir(idProfessor, nome, cargaHoraria, regra);
    }
    @Override public void alterarDisciplina(int idDisciplina, String nome, int cargaHoraria, String regra) {
        disciplinas.alterar(idDisciplina, nome, cargaHoraria, regra);
    }
    @Override public void excluirDisciplina(int idDisciplina) { disciplinas.excluir(idDisciplina); }
    @Override public void definirTurmasDaDisciplina(int idDisciplina, List<Integer> idsTurmas) {
        disciplinas.definirTurmas(idDisciplina, idsTurmas);
    }

    // ----------------------------------------------------------- atividades
    @Override
    public IdsAtividade inserirAtividade(int idDisciplina, String titulo, String descricao, String tipo,
                                         LocalDate aplicacao, LocalDate prazo, double valor, List<Integer> idsTurmas,
                                         List<String> descricoesCriterios, List<Double> notasMax) {
        return atividades.inserir(idDisciplina, titulo, descricao, tipo, aplicacao, prazo, valor, idsTurmas,
                descricoesCriterios, notasMax);
    }

    @Override
    public List<Integer> alterarAtividade(int idAtividade, String titulo, String descricao, String tipo,
                                          LocalDate aplicacao, LocalDate prazo, double valor, List<Integer> idsTurmas,
                                          boolean substituirCriterios, List<Integer> idsCriterios,
                                          List<String> descricoesCriterios, List<Double> notasMax) {
        return atividades.alterar(idAtividade, titulo, descricao, tipo, aplicacao, prazo, valor, idsTurmas,
                substituirCriterios, idsCriterios, descricoesCriterios, notasMax);
    }

    @Override public void excluirAtividade(int idAtividade) { atividades.excluir(idAtividade); }

    @Override public int inserirCriterio(int idAtividade, String descricao, double notaMax) {
        return atividades.inserirCriterio(idAtividade, descricao, notaMax);
    }

    // ----------------------------------------------------------- notas
    @Override public void salvarNotas(int idAluno, List<Integer> idsCriterios, List<Double> valores, LocalDate dataLancamento) {
        notas.salvarVarias(idAluno, idsCriterios, valores, dataLancamento);
    }

    @Override public void apagarNotas(int idAluno, int idAtividade) { notas.apagar(idAluno, idAtividade); }

    // ----------------------------------------------------------- observações e relatórios
    @Override public int inserirObservacao(int idAluno, int idProfessor, String texto, LocalDate data) {
        return observacoes.inserir(idAluno, idProfessor, texto, data);
    }
    @Override public int inserirRelatorio(int idProfessor, LocalDate dataGeracao) {
        return relatorios.inserir(idProfessor, dataGeracao);
    }
}
