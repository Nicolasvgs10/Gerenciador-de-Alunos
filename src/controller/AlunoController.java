package controller;

import model.Aluno;
import model.Disciplina;
import model.RegraNegocioException;
import model.RelatorioGeral;
import model.SistemaModel;
import view.AlunoView;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Tela Alunos (UC003, UC005). */
public class AlunoController extends ControllerBase {

    private static final String[] CAMPOS = {"nome", "matricula", "turma"};
    private final AlunoView view;

    public AlunoController(SistemaModel model, AlunoView view) {
        super(model);
        this.view = view;
        view.addCadastrarListener(e -> cadastrar());
        view.addEditarListener(e -> abrirEdicao());
        view.addSalvarEdicaoListener(e -> salvarEdicao());
        view.addExcluirListener(e -> excluir());
        view.addPesquisaListener(e -> listar());
        view.addAlunoSelecionadoListener(e -> mostrarFicha());
    }

    @Override
    public void atualizar() {
        view.carregarTurmas(opcoesDeTurmas(prof().getTurmas()));
        listar();
    }

    private void listar() {
        int selecionado = view.getIdAlunoSelecionado();
        List<Aluno> achados = prof().pesquisarAlunos(view.getTextoPesquisa(), view.getIdTurmaFiltro());
        view.limparTabela();
        for (Aluno a : achados) {
            view.adicionarAluno(a.getId(), a.getNomeAluno(), a.getTurma().getNome(), a.getMatricula(), a.isDistorcaoIdade());
        }
        view.setTotal(achados.size(), prof().getAlunos().size());
        if (selecionado != -1 && achados.contains(prof().buscarAluno(selecionado))) view.selecionarAluno(selecionado);
        else view.esconderFicha();
    }

    private void mostrarFicha() {
        Aluno a = prof().buscarAluno(view.getIdAlunoSelecionado());
        if (a == null) { view.esconderFicha(); return; }
        List<String> nomes = new ArrayList<>();
        List<Double> medias = new ArrayList<>();
        List<String> situacoes = new ArrayList<>();
        for (Map.Entry<Disciplina, Double> e : prof().getRelatorio().gerarBoletimAluno(a).entrySet()) {
            nomes.add(e.getKey().getNomeDisciplina());
            medias.add(e.getValue());
            situacoes.add(RelatorioGeral.situacao(e.getValue()));
        }
        String info = "Matrícula " + a.getMatricula() + "  •  " + a.getTurma().getNome()
                + (a.isDistorcaoIdade() ? "  •  distorção idade-série" : "");
        view.mostrarFicha(a.getNomeAluno(), info, nomes, medias, situacoes);
    }

    private void cadastrar() {
        try {
            Aluno a = prof().cadastrarAluno(view.getNomeAluno(), view.getMatricula(), view.getIdTurma(), view.isDistorcao());
            view.mostrarSucesso(a.getNomeAluno() + " matriculado(a)!");
            view.limparFormulario();
            listar();
        } catch (RegraNegocioException ex) {
            erro(view, ex, CAMPOS);
        }
    }

    private void abrirEdicao() {
        Aluno a = prof().buscarAluno(view.getIdAlunoSelecionado());
        if (a == null) { view.mostrarInfo("Selecione o aluno que deseja editar."); return; }
        view.editarAluno(a.getId(), a.getNomeAluno(), a.getMatricula(), a.getTurma().getId(), a.isDistorcaoIdade());
    }

    private void salvarEdicao() {
        int id = view.getIdEmEdicao();
        if (prof().buscarAluno(id) == null) {
            view.mostrarErro("Este aluno não existe mais.");
            view.limparFormulario();
            return;
        }
        try {
            prof().alterarAluno(id, view.getNomeAluno(), view.getMatricula(), view.getIdTurma(), view.isDistorcao());
            view.limparFormulario();
            listar();
            view.mostrarSucesso("Dados de " + prof().buscarAluno(id).getNomeAluno() + " alterados!");
        } catch (RegraNegocioException ex) {
            erro(view, ex, CAMPOS);
        }
    }

    private void excluir() {
        Aluno a = prof().buscarAluno(view.getIdAlunoSelecionado());
        if (a == null) { view.mostrarInfo("Selecione o aluno que deseja excluir."); return; }
        if (!view.confirmar("Excluir " + a.getNomeAluno() + "?\nAs notas e observações do aluno também serão apagadas.")) return;
        try {
            prof().excluirAluno(a.getId());
            if (view.getIdEmEdicao() == a.getId()) view.limparFormulario();
            listar();
            view.mostrarSucesso(a.getNomeAluno() + " foi excluído(a).");
        } catch (RegraNegocioException ex) {
            view.mostrarErro(ex.getMessage());
        }
    }
}
