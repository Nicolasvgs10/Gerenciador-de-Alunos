package controller;

import model.Aluno;
import model.Atividade;
import model.Disciplina;
import model.Formato;
import model.Observacao;
import model.RegraNegocioException;
import model.RelatorioGeral;
import model.SistemaModel;
import model.Turma;
import view.DesempenhoView;
import view.componentes.Opcao;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Tela Desempenho (UC016): gráfico por atividade e observações. */
public class DesempenhoController extends ControllerBase {

    private final DesempenhoView view;

    public DesempenhoController(SistemaModel model, DesempenhoView view) {
        super(model);
        this.view = view;
        view.addTurmaAlteradaListener(e -> trocarTurma());
        view.addDisciplinaAlteradaListener(e -> grafico());
        view.addRegistrarListener(e -> registrar());
    }

    @Override
    public void atualizar() {
        view.carregarTurmas(opcoesDeTurmas(prof().getTurmas()));
        trocarTurma();
    }

    private void trocarTurma() {
        Turma t = prof().buscarTurma(view.getIdTurma());
        view.carregarDisciplinas(opcoesDeDisciplinas(t == null ? List.of() : t.getDisciplinas()));
        List<Opcao> alunos = new ArrayList<>();
        if (t != null) for (Aluno a : t.consultarAlunos()) alunos.add(new Opcao(a.getId(), a.getNomeAluno()));
        view.carregarAlunos(alunos);
        grafico();
        historico();
    }

    private void grafico() {
        Turma t = prof().buscarTurma(view.getIdTurma());
        Disciplina d = prof().buscarDisciplina(view.getIdDisciplina());
        List<String> nomes = new ArrayList<>();
        List<Double> medias = new ArrayList<>();
        if (t == null || d == null) {
            view.setGrafico(nomes, medias, t == null ? "Cadastre uma turma" : "Turma sem disciplinas");
            return;
        }
        RelatorioGeral rel = prof().getRelatorio();
        for (Map.Entry<Atividade, Double> e : rel.mediasPorAtividade(t, d).entrySet()) {
            nomes.add(e.getKey().getTitulo());
            medias.add(e.getValue());
        }
        RelatorioGeral.Resumo r = rel.gerarResumoTurma(t, d);
        view.setGrafico(nomes, medias, d.getNomeDisciplina() + "  •  média da turma: " + media(r.mediaTurma)
                + "  •  " + nomes.size() + " atividade(s)  •  " + t.consultarAlunos().size() + " aluno(s)");
    }

    private void historico() {
        view.limparHistorico();
        Turma t = prof().buscarTurma(view.getIdTurma());
        if (t == null) return;
        for (Observacao o : prof().getObservacoesDa(t)) {
            view.adicionarObservacao(Formato.data(o.getDataObs()), o.getAluno().getNomeAluno(), o.getDescricaoObs());
        }
    }

    private void registrar() {
        if (prof().buscarTurma(view.getIdTurma()) == null) {
            view.mostrarErro("Selecione uma turma.");
            view.destacarCampo("turma");
            return;
        }
        if (view.getIdAluno() == -1) {   // a observação é sempre de um aluno (diagrama de classes)
            view.mostrarErro("Esta turma ainda não tem alunos.");
            view.destacarCampo("aluno");
            return;
        }
        try {
            prof().registrarObservacao(view.getIdAluno(), view.getObservacao());
            historico();
            view.limparObservacao();
            view.mostrarSucesso("Observação registrada!");
        } catch (RegraNegocioException ex) {
            erro(view, ex, "turma", "aluno", "observacao");
        }
    }
}
