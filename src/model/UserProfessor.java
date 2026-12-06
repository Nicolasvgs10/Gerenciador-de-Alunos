package model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Professor usuário do sistema. Guarda os dados dele e faz os cadastros.
 * Diagrama: usuario, senha, cadastrarTurmas(), cadastrarAluno(), cadastrarDisciplina(), cadastrarAtividade().
 *
 * UserProfessor 1 <>-- 1..* Turma · 1 <>-- 1..* RelatorioGeral · 1 --> 0..* Observacao
 *
 * Todos os métodos que alteram dados lançam RegraNegocioException quando algo não pode
 * ser feito; a mensagem já está pronta para mostrar ao usuário.
 *
 * Banco de dados: cada alteração é feita primeiro nos objetos (onde ficam as regras) e
 * depois gravada pela {@link Persistencia}. Se o banco der erro, os dados do professor são
 * recarregados do banco, para a memória nunca ficar diferente do que está gravado.
 */
public class UserProfessor {

    private int idProfessor;
    private final String usuario;
    private String senha;
    private final Persistencia banco;

    private final List<Turma> turmas = new ArrayList<>();
    private final List<Disciplina> disciplinas = new ArrayList<>();
    private final List<Observacao> observacoes = new ArrayList<>();
    private final List<RelatorioGeral> relatorios = new ArrayList<>();

    /** Professor só na memória (nada é gravado). */
    public UserProfessor(String usuario, String senha) {
        this(0, usuario, senha, Persistencia.MEMORIA);
        relatorios.add(new RelatorioGeral());
    }

    /** Usado pelo SistemaModel. Não cria relatório: veja criarNoBanco e carregarDoBanco. */
    UserProfessor(int idProfessor, String usuario, String senha, Persistencia banco) {
        this.idProfessor = idProfessor;
        this.usuario = Validar.texto(usuario, 50, "Informe o usuário.", "O usuário", "usuario");
        Validar.verdade(senha != null && senha.length() >= 4, "A senha deve ter pelo menos 4 caracteres.", "senha");
        this.senha = senha;
        this.banco = banco;
    }

    // =====================================================================
    // Banco de dados
    // =====================================================================

    /** Grava um professor novo (e o primeiro relatório dele). */
    void criarNoBanco() {
        idProfessor = banco.inserirProfessor(usuario, senha);
        gerarRelatorio();
    }

    /** Monta turmas, alunos, disciplinas, atividades, notas e observações a partir do banco. */
    void carregarDoBanco() {
        Persistencia.DadosProfessor d = banco.carregar(idProfessor);
        turmas.clear();
        disciplinas.clear();
        observacoes.clear();
        relatorios.clear();

        java.util.Map<Integer, Turma> turmaPorId = new java.util.HashMap<>();
        for (Persistencia.LinhaTurma l : d.turmas()) {
            Turma t = new Turma(l.id(), l.nome(), l.ano(), l.turno());
            turmas.add(t);
            turmaPorId.put(l.id(), t);
        }

        java.util.Map<Integer, Aluno> alunoPorId = new java.util.HashMap<>();
        for (Persistencia.LinhaAluno l : d.alunos()) {
            Turma t = turmaPorId.get(l.idTurma());
            if (t == null) continue;
            alunoPorId.put(l.id(), new Aluno(l.id(), l.nome(), l.matricula(), l.distorcao(), l.dataMatricula(), t));
        }

        java.util.Map<Integer, Disciplina> disciplinaPorId = new java.util.HashMap<>();
        for (Persistencia.LinhaDisciplina l : d.disciplinas()) {
            Disciplina disc = new Disciplina(l.id(), l.nome(), l.cargaHoraria(), MetodoCalculo.valueOf(l.regra()));
            disciplinas.add(disc);
            disciplinaPorId.put(l.id(), disc);
        }
        java.util.Map<Disciplina, List<Turma>> turmasDaDisciplina = new java.util.LinkedHashMap<>();
        for (Persistencia.LinhaTurmaDisciplina l : d.turmasDisciplinas()) {
            Disciplina disc = disciplinaPorId.get(l.idDisciplina());
            Turma t = turmaPorId.get(l.idTurma());
            if (disc != null && t != null) turmasDaDisciplina.computeIfAbsent(disc, k -> new ArrayList<>()).add(t);
        }
        turmasDaDisciplina.forEach(Disciplina::definirTurmas);

        java.util.Map<Integer, List<Turma>> turmasDaAtividade = new java.util.HashMap<>();
        for (Persistencia.LinhaAtividadeTurma l : d.atividadesTurmas()) {
            Turma t = turmaPorId.get(l.idTurma());
            if (t != null) turmasDaAtividade.computeIfAbsent(l.idAtividade(), k -> new ArrayList<>()).add(t);
        }
        java.util.Map<Integer, Atividade> atividadePorId = new java.util.HashMap<>();
        for (Persistencia.LinhaAtividade l : d.atividades()) {
            Disciplina disc = disciplinaPorId.get(l.idDisciplina());
            if (disc == null) continue;
            Atividade at = new Atividade(l.id(), disc, l.titulo(), TipoAtividade.valueOf(l.tipo()), l.aplicacao(),
                    l.prazo(), l.valor(), l.descricao(),
                    turmasDaAtividade.getOrDefault(l.id(), List.of()), true);
            disc.adicionarAtividade(at);
            atividadePorId.put(l.id(), at);
        }

        java.util.Map<Integer, CriterioAvaliacao> criterioPorId = new java.util.HashMap<>();
        for (Persistencia.LinhaCriterio l : d.criterios()) {
            Atividade at = atividadePorId.get(l.idAtividade());
            if (at == null) continue;
            CriterioAvaliacao c = new CriterioAvaliacao(at, l.descricao(), l.notaMax());
            c.setId(l.id());
            at.adicionarCriterioCarregado(c);
            criterioPorId.put(l.id(), c);
        }
        // Toda atividade precisa do critério principal (a tela de notas usa ele)
        for (Atividade at : atividadePorId.values()) {
            if (at.getCriterios().isEmpty()) {
                CriterioAvaliacao c = new CriterioAvaliacao(at, CriterioAvaliacao.PADRAO, at.getValorAtvd());
                c.setId(banco.inserirCriterio(at.getId(), c.getDescricaoCA(), c.getNotaMax()));
                at.adicionarCriterioCarregado(c);
            }
        }

        for (Persistencia.LinhaNota l : d.notas()) {
            Aluno a = alunoPorId.get(l.idAluno());
            CriterioAvaliacao c = criterioPorId.get(l.idCriterio());
            if (a != null && c != null) a.adicionarNota(new Nota(a, c, l.valor(), l.dataLancamento()));
        }

        for (Persistencia.LinhaObservacao l : d.observacoes()) {
            Aluno a = alunoPorId.get(l.idAluno());
            if (a != null) new Observacao(this, a, l.descricao()).registrarCarregada(l.data());
        }

        for (Persistencia.LinhaRelatorio l : d.relatorios()) relatorios.add(new RelatorioGeral(l.dataGeracao()));
        if (relatorios.isEmpty()) gerarRelatorio();
    }

    /**
     * Grava no banco. Se o banco der erro, recarrega tudo do banco (desfaz o que mudou na memória)
     * e repassa o erro, que o Controller mostra na tela.
     */
    private void gravar(Runnable acao) {
        try {
            acao.run();
        } catch (ErroBancoException e) {
            if (banco.isPermanente()) {
                try {
                    carregarDoBanco();
                } catch (RuntimeException ignorado) {
                    // sem conexão: mantém a mensagem do erro original
                }
            }
            throw e;
        }
    }

    private static List<Integer> ids(List<Turma> lista) {
        List<Integer> ids = new ArrayList<>();
        for (Turma t : lista) ids.add(t.getId());
        return ids;
    }

    public boolean autenticar(String usuario, String senha) {
        return this.usuario.equals(usuario) && this.senha.equals(senha);
    }

    public void alterarSenha(String atual, String nova) {
        Validar.verdade(senha.equals(atual), "Senha atual incorreta.", "senha");
        Validar.verdade(nova != null && nova.length() >= 4, "A senha deve ter pelo menos 4 caracteres.", "senha");
        gravar(() -> banco.alterarSenha(idProfessor, nova));
        senha = nova;
    }

    // =====================================================================
    // Turmas (UC002, UC004)
    // =====================================================================

    public Turma cadastrarTurmas(String nome, int ano, String turno) {
        verificarTurmaRepetida(nome, ano, null);
        Turma t = new Turma(0, nome, ano, turno);
        gravar(() -> t.setId(banco.inserirTurma(idProfessor, t.getNome(), t.getAnoTurma(), t.getTurno())));
        turmas.add(t);
        return t;
    }

    public void alterarTurma(int id, String nome, int ano, String turno) {
        Turma t = exigirTurma(id);
        verificarTurmaRepetida(nome, ano, t);
        t.alterar(nome, ano, turno);
        gravar(() -> banco.alterarTurma(id, t.getNome(), t.getAnoTurma(), t.getTurno()));
    }

    /** Só exclui turma sem alunos e sem atividades. */
    public void excluirTurma(int id) {
        Turma t = exigirTurma(id);
        int qtd = t.consultarAlunos().size();
        if (qtd > 0)
            throw new RegraNegocioException("A turma tem " + qtd + " aluno(s). Exclua ou transfira os alunos antes.");
        for (Atividade at : getAtividades()) {
            if (at.getTurmas().contains(t))
                throw new RegraNegocioException("A turma participa da atividade \"" + at.getTitulo() + "\".");
        }
        for (Disciplina d : disciplinas) {
            if (d.getTurmas().contains(t)) {
                List<Turma> restantes = new ArrayList<>(d.getTurmas());
                restantes.remove(t);
                d.definirTurmas(restantes);
            }
        }
        turmas.remove(t);
        gravar(() -> banco.excluirTurma(id));   // Turma_Disciplina sai junto (CASCADE)
    }

    private void verificarTurmaRepetida(String nome, int ano, Turma ignorar) {
        if (nome == null) return;
        for (Turma t : turmas) {
            if (t != ignorar && t.getAnoTurma() == ano && t.getNome().equalsIgnoreCase(nome.trim()))
                throw new RegraNegocioException("Já existe a turma " + t.getNome() + " em " + ano + ".", "nome");
        }
    }

    public Turma buscarTurma(int id) {
        for (Turma t : turmas) if (t.getId() == id) return t;
        return null;
    }

    private Turma exigirTurma(int id) {
        Turma t = buscarTurma(id);
        if (t == null) throw new RegraNegocioException("Selecione uma turma.", "turma");
        return t;
    }

    public List<Turma> getTurmas() {
        return Collections.unmodifiableList(turmas);
    }

    // =====================================================================
    // Alunos (UC003, UC005)
    // =====================================================================

    public Aluno cadastrarAluno(String nome, String matricula, int idTurma, boolean distorcao) {
        verificarMatriculaRepetida(matricula, null);
        Turma t = buscarTurma(idTurma);
        Validar.verdade(t != null, "Selecione a turma do aluno.", "turma");
        Aluno a = new Aluno(0, nome, matricula, distorcao, t);
        gravar(() -> a.setId(banco.inserirAluno(a.getNomeAluno(), a.getMatricula(), a.isDistorcaoIdade(),
                a.getDataMatricula(), t.getId())));
        return a;
    }

    public void alterarAluno(int id, String nome, String matricula, int idTurma, boolean distorcao) {
        Aluno a = exigirAluno(id);
        verificarMatriculaRepetida(matricula, a);
        Turma t = buscarTurma(idTurma);
        Validar.verdade(t != null, "Selecione a turma do aluno.", "turma");
        a.alterar(nome, matricula, distorcao);
        if (t != a.getTurma()) a.mudarTurma(t);
        gravar(() -> banco.alterarAluno(id, a.getNomeAluno(), a.getMatricula(), a.isDistorcaoIdade(), t.getId()));
    }

    /** Exclui o aluno com as notas e observações dele. */
    public void excluirAluno(int id) {
        Aluno a = exigirAluno(id);
        a.getTurma().removerAluno(a);
        observacoes.removeIf(o -> o.getAluno() == a);
        gravar(() -> banco.excluirAluno(id));   // notas e observações saem junto (CASCADE)
    }

    private void verificarMatriculaRepetida(String matricula, Aluno ignorar) {
        if (matricula == null) return;
        for (Aluno a : getAlunos()) {
            if (a != ignorar && a.getMatricula().equalsIgnoreCase(matricula.trim()))
                throw new RegraNegocioException("A matrícula " + a.getMatricula()
                        + " já é de " + a.getNomeAluno() + ".", "matricula");
        }
    }

    public Aluno buscarAluno(int id) {
        for (Aluno a : getAlunos()) if (a.getId() == id) return a;
        return null;
    }

    private Aluno exigirAluno(int id) {
        Aluno a = buscarAluno(id);
        if (a == null) throw new RegraNegocioException("Selecione um aluno.", "aluno");
        return a;
    }

    /** Todos os alunos, em ordem alfabética. */
    public List<Aluno> getAlunos() {
        List<Aluno> lista = new ArrayList<>();
        for (Turma t : turmas) lista.addAll(t.consultarAlunos());
        lista.sort(Comparator.comparing(Aluno::getNomeAluno, String.CASE_INSENSITIVE_ORDER));
        return lista;
    }

    /** Pesquisa por nome ou matrícula; idTurma = -1 para todas. */
    public List<Aluno> pesquisarAlunos(String texto, int idTurma) {
        String busca = texto == null ? "" : texto.trim().toLowerCase();
        List<Aluno> lista = new ArrayList<>();
        for (Aluno a : getAlunos()) {
            boolean bateTexto = a.getNomeAluno().toLowerCase().contains(busca)
                    || a.getMatricula().toLowerCase().contains(busca);
            boolean bateTurma = idTurma == -1 || a.getTurma().getId() == idTurma;
            if (bateTexto && bateTurma) lista.add(a);
        }
        return lista;
    }

    // =====================================================================
    // Disciplinas (UC006, UC007, UC008)
    // =====================================================================

    public Disciplina cadastrarDisciplina(String nome, int cargaHoraria, MetodoCalculo regra) {
        verificarDisciplinaRepetida(nome, null);
        Disciplina d = new Disciplina(0, nome, cargaHoraria, regra);
        gravar(() -> d.setId(banco.inserirDisciplina(idProfessor, d.getNomeDisciplina(), d.getCargaHoraria(),
                d.getRegraCalculo().name())));
        disciplinas.add(d);
        return d;
    }

    public void alterarDisciplina(int id, String nome, int cargaHoraria, MetodoCalculo regra) {
        Disciplina d = exigirDisciplina(id);
        verificarDisciplinaRepetida(nome, d);
        d.alterar(nome, cargaHoraria, regra);
        gravar(() -> banco.alterarDisciplina(id, d.getNomeDisciplina(), d.getCargaHoraria(), d.getRegraCalculo().name()));
    }

    /** RN005: disciplina com atividades não pode ser excluída. */
    public void excluirDisciplina(int id) {
        Disciplina d = exigirDisciplina(id);
        if (!d.getAtividades().isEmpty())
            throw new RegraNegocioException(d.getNomeDisciplina() + " tem atividades e não pode ser excluída.");
        d.desvincularTodas();
        disciplinas.remove(d);
        gravar(() -> banco.excluirDisciplina(id));
    }

    /** Define quais turmas têm a disciplina. */
    public void definirTurmasDaDisciplina(int idDisciplina, List<Integer> idsTurmas) {
        Disciplina d = exigirDisciplina(idDisciplina);
        List<Turma> lista = new ArrayList<>();
        for (int idT : idsTurmas) {
            Turma t = buscarTurma(idT);
            if (t != null) lista.add(t);
        }
        d.definirTurmas(lista);
        gravar(() -> banco.definirTurmasDaDisciplina(idDisciplina, ids(d.getTurmas())));
    }

    private void verificarDisciplinaRepetida(String nome, Disciplina ignorar) {
        if (nome == null) return;
        for (Disciplina d : disciplinas) {
            if (d != ignorar && d.getNomeDisciplina().equalsIgnoreCase(nome.trim()))
                throw new RegraNegocioException("A disciplina " + d.getNomeDisciplina() + " já existe.", "nome");
        }
    }

    public Disciplina buscarDisciplina(int id) {
        for (Disciplina d : disciplinas) if (d.getId() == id) return d;
        return null;
    }

    private Disciplina exigirDisciplina(int id) {
        Disciplina d = buscarDisciplina(id);
        if (d == null) throw new RegraNegocioException("Selecione a disciplina.", "disciplina");
        return d;
    }

    public List<Disciplina> getDisciplinas() {
        return Collections.unmodifiableList(disciplinas);
    }

    // =====================================================================
    // Atividades (UC009, UC011, UC014, UC015)
    // =====================================================================

    /** Atividade com nota única (o critério padrão "Envio", que vale a atividade inteira). */
    public Atividade cadastrarAtividade(int idDisciplina, String titulo, TipoAtividade tipo, LocalDate aplicacao,
                                        LocalDate prazo, double valor, String descricao, List<Integer> idsTurmas) {
        return cadastrarAtividade(idDisciplina, titulo, tipo, aplicacao, prazo, valor, descricao, idsTurmas,
                List.of(), List.of());
    }

    /**
     * Atividade com critérios de avaliação (ex.: Conteúdo 4 + Organização 3 + Apresentação 3).
     * descricoesCriterios vazia = nota única. A soma dos pontos tem que dar o valor da atividade.
     */
    public Atividade cadastrarAtividade(int idDisciplina, String titulo, TipoAtividade tipo, LocalDate aplicacao,
                                        LocalDate prazo, double valor, String descricao, List<Integer> idsTurmas,
                                        List<String> descricoesCriterios, List<Double> pontosCriterios) {
        Disciplina d = exigirDisciplina(idDisciplina);
        Atividade at = new Atividade(0, d, titulo, tipo, aplicacao, prazo, valor, descricao,
                turmasDosIds(idsTurmas));
        List<CriterioAvaliacao> novos = at.prepararCriterios(descricoesCriterios, pontosCriterios, at.getValorAtvd());
        if (novos != null) at.trocarCriterios(novos);
        List<CriterioAvaliacao> lista = at.getCriterios();
        gravar(() -> {   // atividade, turmas e critérios numa transação só (RNF06)
            Persistencia.IdsAtividade ids = banco.inserirAtividade(d.getId(), at.getTitulo(), at.getDescricaoAtvd(),
                    at.getTipoAtvd().name(), at.getDataAplicacao(), at.getPrazo(), at.getValorAtvd(),
                    ids(at.getTurmas()), descricoes(lista), maximos(lista));
            at.setId(ids.idAtividade());
            for (int i = 0; i < lista.size(); i++) lista.get(i).setId(ids.idsCriterios().get(i));
        });
        d.adicionarAtividade(at);
        return at;
    }

    /** Altera a atividade sem mexer nos critérios (nota única acompanha o valor). */
    public void alterarAtividade(int id, String titulo, TipoAtividade tipo, LocalDate aplicacao,
                                 LocalDate prazo, double valor, String descricao, List<Integer> idsTurmas) {
        Atividade at = exigirAtividade(id);
        List<String> desc = new ArrayList<>();
        List<Double> pontos = new ArrayList<>();
        if (!at.isNotaUnica()) {
            for (CriterioAvaliacao c : at.getCriterios()) { desc.add(c.getDescricaoCA()); pontos.add(c.getNotaMax()); }
        }
        alterarAtividade(id, titulo, tipo, aplicacao, prazo, valor, descricao, idsTurmas, desc, pontos);
    }

    /**
     * Altera a atividade e os critérios dela.
     * Os critérios só podem mudar enquanto a atividade não tem notas.
     */
    public void alterarAtividade(int id, String titulo, TipoAtividade tipo, LocalDate aplicacao,
                                 LocalDate prazo, double valor, String descricao, List<Integer> idsTurmas,
                                 List<String> descricoesCriterios, List<Double> pontosCriterios) {
        Atividade at = exigirAtividade(id);
        // confere tudo antes de mudar qualquer coisa
        List<CriterioAvaliacao> novos = at.prepararCriterios(descricoesCriterios, pontosCriterios, valor);
        at.alterar(titulo, tipo, aplicacao, prazo, valor, descricao, turmasDosIds(idsTurmas));
        boolean substituir = novos != null;
        if (substituir) {
            // notas antigas que ainda estejam presas a esta atividade (ex.: de aluno transferido de turma)
            // somem no banco junto com os critérios (CASCADE); tira da memória também
            for (Aluno a : getAlunos()) a.removerNotasDa(at);
            at.trocarCriterios(novos);
        } else {
            at.renomearCriterios(descricoesCriterios);   // nada mudou, ou só o nome dos critérios
        }
        List<CriterioAvaliacao> lista = at.getCriterios();
        gravar(() -> {   // atividade, turmas e critérios numa transação só (RNF06)
            List<Integer> idsCriterios = banco.alterarAtividade(id, at.getTitulo(), at.getDescricaoAtvd(),
                    at.getTipoAtvd().name(), at.getDataAplicacao(), at.getPrazo(), at.getValorAtvd(),
                    ids(at.getTurmas()), substituir, idsDosCriterios(lista), descricoes(lista), maximos(lista));
            for (int i = 0; i < lista.size(); i++) lista.get(i).setId(idsCriterios.get(i));
        });
    }

    private static List<String> descricoes(List<CriterioAvaliacao> lista) {
        List<String> r = new ArrayList<>();
        for (CriterioAvaliacao c : lista) r.add(c.getDescricaoCA());
        return r;
    }

    private static List<Double> maximos(List<CriterioAvaliacao> lista) {
        List<Double> r = new ArrayList<>();
        for (CriterioAvaliacao c : lista) r.add(c.getNotaMax());
        return r;
    }

    private static List<Integer> idsDosCriterios(List<CriterioAvaliacao> lista) {
        List<Integer> r = new ArrayList<>();
        for (CriterioAvaliacao c : lista) r.add(c.getId());
        return r;
    }

    /** Exclui a atividade e as notas dela. */
    public void excluirAtividade(int id) {
        Atividade at = exigirAtividade(id);
        for (Aluno a : getAlunos()) a.removerNotasDa(at);
        at.getDisciplina().removerAtividade(at);
        gravar(() -> banco.excluirAtividade(id));   // turmas, critérios e notas saem junto (CASCADE)
    }

    private List<Turma> turmasDosIds(List<Integer> ids) {
        List<Turma> lista = new ArrayList<>();
        if (ids != null) {
            for (int id : ids) {
                Turma t = buscarTurma(id);
                if (t != null) lista.add(t);
            }
        }
        return lista;
    }

    public Atividade buscarAtividade(int id) {
        for (Atividade at : getAtividades()) if (at.getId() == id) return at;
        return null;
    }

    private Atividade exigirAtividade(int id) {
        Atividade at = buscarAtividade(id);
        if (at == null) throw new RegraNegocioException("Selecione uma atividade.", "atividade");
        return at;
    }

    public List<Atividade> getAtividades() {
        List<Atividade> lista = new ArrayList<>();
        for (Disciplina d : disciplinas) lista.addAll(d.getAtividades());
        return lista;
    }

    /** Atividades ainda no prazo, da mais próxima para a mais distante. */
    public List<Atividade> getAtividadesAbertas() {
        List<Atividade> lista = new ArrayList<>();
        for (Atividade at : getAtividades()) if (!at.isEncerrada()) lista.add(at);
        lista.sort(Comparator.comparing(Atividade::getPrazo));
        return lista;
    }

    // =====================================================================
    // Notas (UC010)
    // =====================================================================

    /**
     * Lança ou corrige a nota do aluno na atividade.
     * Só serve para atividade com nota única; com critérios, use lancarNotas(...).
     */
    public Nota lancarNota(int idAtividade, int idAluno, double valor) {
        Atividade at = exigirAtividade(idAtividade);
        Validar.verdade(at.getCriterios().size() == 1,
                "Esta atividade tem critérios: lance uma nota para cada critério.", "nota");
        lancarNotas(idAtividade, idAluno, List.of(valor));
        return exigirAluno(idAluno).buscarNota(at.getCriterioPrincipal());
    }

    /**
     * Lança ou corrige as notas do aluno nos critérios da atividade.
     * valores vem na mesma ordem de atividade.getCriterios().
     * Cada critério pode ser definido ou alterado sozinho (doc. de requisitos V1.3):
     * null = aquele critério fica sem nota (se tinha, a nota é apagada).
     * Pelo menos um valor precisa vir preenchido (para apagar tudo, use apagarNota).
     * A nota da atividade é a soma dos critérios e só entra na média quando todos têm nota.
     * Campo do erro: "criterio0", "criterio1"... (qual critério está errado).
     */
    public void lancarNotas(int idAtividade, int idAluno, List<Double> valores) {
        Atividade at = exigirAtividade(idAtividade);
        Aluno a = exigirAluno(idAluno);
        Validar.verdade(at.getTurmas().contains(a.getTurma()),
                a.getNomeAluno() + " não é de uma turma desta atividade.", "nota");
        List<CriterioAvaliacao> criterios = at.getCriterios();
        Validar.verdade(valores != null && valores.size() == criterios.size(),
                "Preencha a nota de todos os critérios.", "nota");

        // 1) confere todas as notas antes de mudar alguma
        boolean algumaNota = false;
        for (Double v : valores) if (v != null) algumaNota = true;
        Validar.verdade(algumaNota,
                "Digite a nota de pelo menos um critério (para apagar todas, use \"Deixar sem nota\").", "criterio0");
        for (int i = 0; i < criterios.size(); i++) {
            CriterioAvaliacao c = criterios.get(i);
            Double v = valores.get(i);
            if (v == null) continue;   // critério em branco: fica sem nota
            String onde = criterios.size() == 1 ? "" : " em \"" + c.getDescricaoCA() + "\"";
            Validar.duasCasas(v, "criterio" + i);
            Validar.verdade(v >= 0 && v <= c.getNotaMax() + 1e-9,
                    "Nota inválida" + onde + ". Use um número de 0 a " + Formato.numero(c.getNotaMax()) + ".",
                    "criterio" + i);
        }
        // 2) lança (ou corrige) cada uma; critério em branco perde a nota que tinha
        List<Integer> idsGravar = new ArrayList<>();
        List<Double> valoresGravar = new ArrayList<>();   // null = apagar no banco
        for (int i = 0; i < criterios.size(); i++) {
            CriterioAvaliacao c = criterios.get(i);
            Nota nota = a.buscarNota(c);
            Double v = valores.get(i);
            if (v == null) {
                if (nota == null) continue;   // continua sem nota: nada a gravar
                a.removerNota(nota);
            } else if (nota != null) {
                nota.setValorNota(v);
            } else {
                a.adicionarNota(new Nota(a, c, v));
            }
            idsGravar.add(c.getId());
            valoresGravar.add(v);
        }
        LocalDate hoje = LocalDate.now();
        gravar(() -> banco.salvarNotas(a.getId(), idsGravar, valoresGravar, hoje));   // tudo ou nada (RNF06)
    }

    public void apagarNota(int idAtividade, int idAluno) {
        Atividade at = exigirAtividade(idAtividade);
        Aluno a = exigirAluno(idAluno);
        a.removerNotasDa(at);
        gravar(() -> banco.apagarNotas(idAluno, idAtividade));
    }

    // =====================================================================
    // Observações e relatórios (UC016)
    // =====================================================================

    /** Registra uma observação sobre o aluno. */
    public Observacao registrarObservacao(int idAluno, String texto) {
        Observacao o = new Observacao(this, buscarAluno(idAluno), texto);
        o.registrarObs();
        gravar(() -> banco.inserirObservacao(idAluno, idProfessor, o.getDescricaoObs(), o.getDataObs()));
        return o;
    }

    void guardarObservacao(Observacao o) {
        observacoes.add(0, o);   // a mais nova primeiro
    }

    /** Observações dos alunos da turma, a mais nova primeiro. */
    public List<Observacao> getObservacoesDa(Turma turma) {
        List<Observacao> lista = new ArrayList<>();
        for (Observacao o : observacoes) if (o.getAluno().getTurma() == turma) lista.add(o);
        return lista;
    }

    /** Gera um relatório novo e guarda no histórico do professor. */
    public RelatorioGeral gerarRelatorio() {
        RelatorioGeral r = new RelatorioGeral();
        gravar(() -> banco.inserirRelatorio(idProfessor, r.getDataGeracao()));
        relatorios.add(r);
        return r;
    }

    /** O relatório mais recente (as telas usam este para as consultas). */
    public RelatorioGeral getRelatorio() {
        return relatorios.get(relatorios.size() - 1);
    }

    public int getIdProfessor() { return idProfessor; }
    public String getUsuario() { return usuario; }
    public List<Observacao> getObservacoes() { return Collections.unmodifiableList(observacoes); }
    public List<RelatorioGeral> getRelatorios() { return Collections.unmodifiableList(relatorios); }
}
