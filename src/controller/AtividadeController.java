package controller;

import model.Aluno;
import model.Atividade;
import model.CriterioAvaliacao;
import model.Disciplina;
import model.Formato;
import model.RegraNegocioException;
import model.SistemaModel;
import model.TipoAtividade;
import model.Turma;
import view.AtividadeView;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Tela Atividades (UC009, UC011, UC014, UC015). */
public class AtividadeController extends ControllerBase {

    private static final String[] CAMPOS =
            {"disciplina", "titulo", "tipo", "aplicacao", "prazo", "valor", "descricao", "turmas", "criterios"};
    private final AtividadeView view;
    private final java.util.function.IntConsumer lancarNotas;   // abre a tela Notas na atividade (pode ser null)

    public AtividadeController(SistemaModel model, AtividadeView view) {
        this(model, view, null);
    }

    /** lancarNotas: chamado com o id da atividade criada, se o professor quiser lançar as notas na hora. */
    public AtividadeController(SistemaModel model, AtividadeView view, java.util.function.IntConsumer lancarNotas) {
        super(model);
        this.view = view;
        this.lancarNotas = lancarNotas;
        List<String> tipos = new ArrayList<>();
        for (TipoAtividade t : TipoAtividade.values()) tipos.add(t.getDescricao());
        view.carregarTipos(tipos);   // mesmos tipos do enum do Model

        view.addDisciplinaAlteradaListener(e -> mostrarAtividades());
        view.addCriarListener(e -> criar());
        view.addEditarListener(e -> abrirEdicao());
        view.addSalvarEdicaoListener(e -> salvarEdicao());
        view.addExcluirListener(e -> excluir());
        view.addDetalhesListener(e -> detalhes());
    }

    @Override
    public void atualizar() {
        view.carregarDisciplinas(opcoesDeDisciplinas(prof().getDisciplinas()));
        mostrarAtividades();
    }

    private void mostrarAtividades() {
        view.limparTabela();
        Disciplina d = prof().buscarDisciplina(view.getIdDisciplina());
        if (d == null) {
            view.setNomeDisciplina(null);
            view.carregarTurmas(new ArrayList<>());
            view.setSubtituloTabela("Cadastre uma disciplina primeiro");
            return;
        }
        view.setNomeDisciplina(d.getNomeDisciplina());
        view.carregarTurmas(opcoesDeTurmas(d.getTurmas()));   // só as turmas da disciplina
        for (Atividade at : d.getAtividades()) {
            view.adicionarAtividade(at.getId(), at.getTitulo(), at.getTipoAtvd().getDescricao(),
                    Formato.data(at.getPrazo()), Formato.numero(at.getValorAtvd()),
                    at.contarNotas(null) + "/" + at.getAlunos(null).size(),
                    at.isEncerrada() ? "Encerrada" : "Aberta");
        }
        if (d.getAtividades().isEmpty()) view.setSubtituloTabela("Nenhuma atividade ainda");
    }

    /** Converte os textos do formulário. Devolve null (e mostra o erro) se algo estiver inválido. */
    private Object[] lerFormulario() {
        if (view.getIdDisciplina() == -1) return falha("Selecione a disciplina.", "disciplina");
        if (view.getTitulo().trim().isEmpty()) return falha("Informe o título da atividade.", "titulo");
        TipoAtividade tipo;
        try {
            tipo = TipoAtividade.deTexto(view.getTipo());
        } catch (RegraNegocioException ex) {
            return falha(ex.getMessage(), "tipo");
        }
        LocalDate aplicacao = Formato.lerData(view.getAplicacao());
        if (aplicacao == null) return falha("Data de aplicação inválida. Use dd/mm/aaaa.", "aplicacao");
        LocalDate prazo = Formato.lerData(view.getPrazo());
        if (prazo == null) return falha("Prazo inválido. Use dd/mm/aaaa.", "prazo");
        Double valor = Formato.lerNumero(view.getValor());
        if (valor == null) return falha("O valor deve ser um número, ex.: 10.", "valor");
        // critérios de avaliação: os pontos chegam como texto
        List<String> descricoes = view.getCriteriosDescricoes();
        List<Double> pontos = new ArrayList<>();
        for (int i = 0; i < descricoes.size(); i++) {
            Double p = Formato.lerNumero(view.getCriteriosPontos().get(i));
            if (p == null) return falha("Pontos inválidos no critério \"" + descricoes.get(i) + "\".", "criterios");
            pontos.add(p);
        }
        return new Object[]{tipo, aplicacao, prazo, valor, descricoes, pontos};
    }

    private Object[] falha(String msg, String campo) {
        view.mostrarErro(msg);
        view.destacarCampo(campo);
        return null;
    }

    @SuppressWarnings("unchecked")
    private void criar() {
        Object[] f = lerFormulario();
        if (f == null) return;
        try {
            Atividade nova = prof().cadastrarAtividade(view.getIdDisciplina(), view.getTitulo(), (TipoAtividade) f[0],
                    (LocalDate) f[1], (LocalDate) f[2], (Double) f[3], view.getDescricao(), view.getTurmasMarcadas(),
                    (List<String>) f[4], (List<Double>) f[5]);
            view.limparFormulario();
            mostrarAtividades();
            view.mostrarSucesso("Atividade criada!");
            // UC009 passo 11 / FA03: as notas podem ser lançadas agora ou depois (UC010)
            if (lancarNotas != null && view.perguntar("Atividade criada! Deseja lançar as notas agora?"))
                lancarNotas.accept(nova.getId());
        } catch (RegraNegocioException ex) {
            erro(view, ex, CAMPOS);
        }
    }

    private void abrirEdicao() {
        Atividade at = prof().buscarAtividade(view.getIdAtividadeSelecionada());
        if (at == null) { view.mostrarInfo("Selecione a atividade que deseja editar."); return; }
        List<Integer> ids = new ArrayList<>();
        for (Turma t : at.getTurmas()) ids.add(t.getId());
        view.editarAtividade(at.getId(), at.getDisciplina().getId(), at.getTitulo(), at.getTipoAtvd().getDescricao(),
                Formato.numero(at.getValorAtvd()), Formato.data(at.getDataAplicacao()), Formato.data(at.getPrazo()),
                at.getDescricaoAtvd(), ids);
        // critérios: nota única aparece como lista vazia
        List<String> descricoes = new ArrayList<>();
        List<String> pontos = new ArrayList<>();
        if (!at.isNotaUnica()) {
            for (CriterioAvaliacao c : at.getCriterios()) {
                descricoes.add(c.getDescricaoCA());
                pontos.add(Formato.numero(c.getNotaMax()));
            }
        }
        view.setCriterios(descricoes, pontos);
        if (at.temNotas() && !at.isNotaUnica())
            view.mostrarInfo("Esta atividade já tem notas: dá para corrigir o nome dos critérios, mas não os pontos.");
    }

    @SuppressWarnings("unchecked")
    private void salvarEdicao() {
        int id = view.getIdEmEdicao();
        if (prof().buscarAtividade(id) == null) {
            view.mostrarErro("Esta atividade não existe mais.");
            view.limparFormulario();
            return;
        }
        Object[] f = lerFormulario();
        if (f == null) return;
        try {
            prof().alterarAtividade(id, view.getTitulo(), (TipoAtividade) f[0], (LocalDate) f[1], (LocalDate) f[2],
                    (Double) f[3], view.getDescricao(), view.getTurmasMarcadas(),
                    (List<String>) f[4], (List<Double>) f[5]);
            view.limparFormulario();
            mostrarAtividades();
            view.mostrarSucesso("Atividade alterada!");
        } catch (RegraNegocioException ex) {
            erro(view, ex, CAMPOS);
        }
    }

    private void excluir() {
        Atividade at = prof().buscarAtividade(view.getIdAtividadeSelecionada());
        if (at == null) { view.mostrarInfo("Selecione a atividade que deseja excluir."); return; }
        int qtd = 0;   // alunos com nota (completa ou parcial) nesta atividade
        for (Aluno a : at.getAlunos(null)) if (a.temAlgumaNotaNa(at)) qtd++;
        String aviso = qtd > 0 ? "\nAs notas de " + qtd + " aluno(s) também serão apagadas." : "";
        if (!view.confirmar("Excluir a atividade \"" + at.getTitulo() + "\"?" + aviso)) return;
        try {
            prof().excluirAtividade(at.getId());
            if (view.getIdEmEdicao() == at.getId()) view.limparFormulario();
            mostrarAtividades();
            view.mostrarSucesso("Atividade excluída!");
        } catch (RegraNegocioException ex) {   // ex.: erro no banco
            view.mostrarErro(ex.getMessage());
        }
    }

    private void detalhes() {
        Atividade at = prof().buscarAtividade(view.getIdAtividadeSelecionada());
        if (at == null) return;
        StringBuilder turmas = new StringBuilder();
        for (Turma t : at.getTurmas()) {
            if (turmas.length() > 0) turmas.append(", ");
            turmas.append(t.getNome());
        }
        view.mostrarDetalhes(at.getTitulo(), at.getTipoAtvd().toString(),
                at.isEncerrada() ? "Encerrada" : "Aberta",
                at.getDisciplina().getNomeDisciplina(), turmas.toString(),
                Formato.data(at.getDataAplicacao()), Formato.data(at.getPrazo()),
                Formato.numero(at.getValorAtvd()) + " pontos", at.textoCriterios(),
                at.contarNotas(null), at.getAlunos(null).size(), at.getDescricaoAtvd());
    }
}
