package controller;

import model.Aluno;
import model.Formato;
import model.RegraNegocioException;
import model.SistemaModel;
import model.Turma;
import view.TurmaView;

import java.util.ArrayList;
import java.util.List;

/** Tela Turmas (UC002, UC004). */
public class TurmaController extends ControllerBase {

    private static final String[] CAMPOS = {"nome", "ano", "turno"};
    private final TurmaView view;

    public TurmaController(SistemaModel model, TurmaView view) {
        super(model);
        this.view = view;
        view.addCadastrarListener(e -> cadastrar());
        view.addEditarListener(e -> abrirEdicao());
        view.addSalvarEdicaoListener(e -> salvarEdicao());
        view.addExcluirListener(e -> excluir());
        view.addTurmaSelecionadaListener(e -> mostrarAlunos());
    }

    @Override
    public void atualizar() {
        int selecionada = view.getIdTurmaSelecionada();
        view.limparTabela();
        for (Turma t : prof().getTurmas()) {
            view.adicionarTurma(t.getId(), t.getNome(), t.getAnoTurma(), t.getTurno(), t.consultarAlunos().size());
        }
        if (selecionada != -1 && prof().buscarTurma(selecionada) != null) view.selecionarTurma(selecionada);
        else view.mostrarAlunos(null, new ArrayList<>());
    }

    private void mostrarAlunos() {
        Turma t = prof().buscarTurma(view.getIdTurmaSelecionada());
        if (t == null) { view.mostrarAlunos(null, new ArrayList<>()); return; }
        List<String> nomes = new ArrayList<>();
        for (Aluno a : t.consultarAlunos()) nomes.add(a.getNomeAluno());
        view.mostrarAlunos(t.getNome(), nomes);
    }

    /** Lê o ano da tela; null (e mensagem de erro) se não for número. */
    private Integer lerAno() {
        Integer ano = Formato.lerInteiro(view.getAno());
        if (ano == null) {
            view.mostrarErro("O ano deve ser um número, ex.: 2026.");
            view.destacarCampo("ano");
        }
        return ano;
    }

    private void cadastrar() {
        Integer ano = lerAno();
        if (ano == null) return;
        try {
            Turma t = prof().cadastrarTurmas(view.getNomeTurma(), ano, view.getTurno());
            view.mostrarSucesso("Turma " + t.getNome() + " cadastrada!");
            view.limparFormulario();
            atualizar();
            view.selecionarTurma(t.getId());
        } catch (RegraNegocioException ex) {
            erro(view, ex, CAMPOS);
        }
    }

    private void abrirEdicao() {
        Turma t = prof().buscarTurma(view.getIdTurmaSelecionada());
        if (t == null) { view.mostrarInfo("Selecione a turma que deseja editar."); return; }
        view.editarTurma(t.getId(), t.getNome(), t.getAnoTurma(), t.getTurno());
    }

    private void salvarEdicao() {
        int id = view.getIdEmEdicao();
        if (prof().buscarTurma(id) == null) {
            view.mostrarErro("Esta turma não existe mais.");
            view.limparFormulario();
            return;
        }
        Integer ano = lerAno();
        if (ano == null) return;
        try {
            prof().alterarTurma(id, view.getNomeTurma(), ano, view.getTurno());
            view.limparFormulario();
            atualizar();
            view.selecionarTurma(id);
            view.mostrarSucesso("Turma alterada!");
        } catch (RegraNegocioException ex) {
            erro(view, ex, CAMPOS);
        }
    }

    private void excluir() {
        Turma t = prof().buscarTurma(view.getIdTurmaSelecionada());
        if (t == null) { view.mostrarInfo("Selecione a turma que deseja excluir."); return; }
        if (!view.confirmar("Excluir a turma " + t.getNome() + "?")) return;
        try {
            prof().excluirTurma(t.getId());
            if (view.getIdEmEdicao() == t.getId()) view.limparFormulario();
            atualizar();
            view.mostrarSucesso("Turma excluída!");
        } catch (RegraNegocioException ex) {
            view.mostrarErro(ex.getMessage());
        }
    }
}
