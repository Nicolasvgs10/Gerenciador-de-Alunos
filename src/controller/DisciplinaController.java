package controller;

import model.Disciplina;
import model.Formato;
import model.MetodoCalculo;
import model.RegraNegocioException;
import model.SistemaModel;
import model.Turma;
import view.DisciplinaView;

import java.util.ArrayList;
import java.util.List;

/** Tela Disciplinas (UC006, UC007, UC008). */
public class DisciplinaController extends ControllerBase {

    private static final String[] CAMPOS = {"nome", "carga", "regra"};
    private final DisciplinaView view;

    public DisciplinaController(SistemaModel model, DisciplinaView view) {
        super(model);
        this.view = view;
        // As regras da tela vêm do enum MetodoCalculo (uma fonte só, como os tipos de atividade)
        List<String> regras = new ArrayList<>();
        List<String> explicacoes = new ArrayList<>();
        for (MetodoCalculo m : MetodoCalculo.values()) {
            regras.add(m.getDescricao());
            explicacoes.add(Character.toUpperCase(m.getExplicacao().charAt(0)) + m.getExplicacao().substring(1));
        }
        view.carregarRegras(regras, explicacoes);
        view.addCadastrarListener(e -> cadastrar());
        view.addEditarListener(e -> abrirEdicao());
        view.addSalvarEdicaoListener(e -> salvarEdicao());
        view.addExcluirListener(e -> excluir());
        view.addDisciplinaSelecionadaListener(e -> mostrarTurmas());
        view.addSalvarTurmasListener(e -> salvarTurmas());
    }

    @Override
    public void atualizar() {
        view.carregarTurmas(opcoesDeTurmas(prof().getTurmas()));
        listar();
    }

    private void listar() {
        int selecionada = view.getIdDisciplinaSelecionada();
        view.limparTabela();
        for (Disciplina d : prof().getDisciplinas()) {
            view.adicionarDisciplina(d.getId(), d.getNomeDisciplina(), d.getCargaHoraria(),
                    d.getRegraCalculo().getDescricao(), d.getNomesDasTurmas(), d.getAtividades().size());
        }
        if (selecionada != -1 && prof().buscarDisciplina(selecionada) != null) view.selecionarDisciplina(selecionada);
        else view.editarTurmasDe(null, null);
    }

    private void mostrarTurmas() {
        Disciplina d = prof().buscarDisciplina(view.getIdDisciplinaSelecionada());
        if (d == null) { view.editarTurmasDe(null, null); return; }
        view.editarTurmasDe(d.getNomeDisciplina(), idsDasTurmas(d));
    }

    private static List<Integer> idsDasTurmas(Disciplina d) {
        List<Integer> ids = new ArrayList<>();
        for (Turma t : d.getTurmas()) ids.add(t.getId());
        return ids;
    }

    private Integer lerCarga() {
        Integer carga = Formato.lerInteiro(view.getCargaHoraria());
        if (carga == null) {
            view.mostrarErro("A carga horária deve ser um número.");
            view.destacarCampo("carga");
        }
        return carga;
    }

    private MetodoCalculo lerRegra() {
        try {
            return MetodoCalculo.deTexto(view.getRegra());
        } catch (RegraNegocioException ex) {
            erro(view, ex, CAMPOS);
            return null;
        }
    }

    private void cadastrar() {
        Integer carga = lerCarga();
        if (carga == null) return;
        MetodoCalculo regra = lerRegra();
        if (regra == null) return;
        try {
            Disciplina d = prof().cadastrarDisciplina(view.getNomeDisciplina(), carga, regra);
            view.limparFormulario();
            listar();
            view.selecionarDisciplina(d.getId());
            view.mostrarSucesso("Disciplina cadastrada! Agora marque as turmas dela.");
        } catch (RegraNegocioException ex) {
            erro(view, ex, CAMPOS);
        }
    }

    private void abrirEdicao() {
        Disciplina d = prof().buscarDisciplina(view.getIdDisciplinaSelecionada());
        if (d == null) { view.mostrarInfo("Selecione a disciplina que deseja editar."); return; }
        view.editarDisciplina(d.getId(), d.getNomeDisciplina(), d.getCargaHoraria(), d.getRegraCalculo().getDescricao());
    }

    private void salvarEdicao() {
        int id = view.getIdEmEdicao();
        if (prof().buscarDisciplina(id) == null) {
            view.mostrarErro("Esta disciplina não existe mais.");
            view.limparFormulario();
            return;
        }
        Integer carga = lerCarga();
        if (carga == null) return;
        MetodoCalculo regra = lerRegra();
        if (regra == null) return;
        try {
            prof().alterarDisciplina(id, view.getNomeDisciplina(), carga, regra);
            view.limparFormulario();
            listar();
            view.selecionarDisciplina(id);
            view.mostrarSucesso("Disciplina alterada!");
        } catch (RegraNegocioException ex) {
            erro(view, ex, CAMPOS);
        }
    }

    private void excluir() {
        Disciplina d = prof().buscarDisciplina(view.getIdDisciplinaSelecionada());
        if (d == null) { view.mostrarInfo("Selecione a disciplina que deseja excluir."); return; }
        if (!d.getAtividades().isEmpty()) {   // RN005: avisa antes de perguntar
            view.mostrarErro(d.getNomeDisciplina() + " tem atividades e não pode ser excluída.");
            return;
        }
        if (!view.confirmar("Excluir a disciplina " + d.getNomeDisciplina() + "?")) return;
        try {
            prof().excluirDisciplina(d.getId());
            if (view.getIdEmEdicao() == d.getId()) view.limparFormulario();
            listar();
            view.mostrarSucesso("Disciplina excluída!");
        } catch (RegraNegocioException ex) {
            view.mostrarErro(ex.getMessage());
        }
    }

    private void salvarTurmas() {
        Disciplina d = prof().buscarDisciplina(view.getIdDisciplinaSelecionada());
        if (d == null) { view.mostrarInfo("Selecione uma disciplina."); return; }
        try {
            prof().definirTurmasDaDisciplina(d.getId(), view.getTurmasMarcadas());
            listar();
            view.selecionarDisciplina(d.getId());
            view.mostrarSucesso("Turmas de " + d.getNomeDisciplina() + " salvas!");
        } catch (RegraNegocioException ex) {
            view.mostrarErro(ex.getMessage());
            view.editarTurmasDe(d.getNomeDisciplina(), idsDasTurmas(d));   // volta as caixinhas como estavam
        }
    }
}
