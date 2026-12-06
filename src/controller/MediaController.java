package controller;

import model.Aluno;
import model.Disciplina;
import model.RelatorioGeral;
import model.SistemaModel;
import model.Turma;
import view.MediaView;

import java.util.Map;

/** Tela Médias (UC012, UC013). */
public class MediaController extends ControllerBase {

    private final MediaView view;

    public MediaController(SistemaModel model, MediaView view) {
        super(model);
        this.view = view;
        view.addTurmaAlteradaListener(e -> carregarDisciplinas());
        view.addDisciplinaAlteradaListener(e -> mostrar());
    }

    @Override
    public void atualizar() {
        view.carregarTurmas(opcoesDeTurmas(prof().getTurmas()));
        carregarDisciplinas();
    }

    private void carregarDisciplinas() {
        Turma t = prof().buscarTurma(view.getIdTurma());
        view.carregarDisciplinas(opcoesDeDisciplinas(t == null ? java.util.List.of() : t.getDisciplinas()));
        mostrar();
    }

    private void mostrar() {
        view.limparTabela();
        Turma t = prof().buscarTurma(view.getIdTurma());
        Disciplina d = prof().buscarDisciplina(view.getIdDisciplina());
        if (t == null || d == null) {
            view.setRegra(t == null ? "Cadastre uma turma primeiro." : "Esta turma ainda não tem disciplinas.");
            view.setResumo(null, 0, 0, 0, 0);
            return;
        }
        view.setRegra(d.getRegraCalculo().getDescricao() + ": " + d.getRegraCalculo().getExplicacao());

        RelatorioGeral rel = prof().getRelatorio();
        int total = d.getAtividadesDa(t).size();
        for (Map.Entry<Aluno, Double> e : rel.consultarMedias(t, d).entrySet()) {
            Aluno a = e.getKey();
            view.adicionarAluno(a.getNomeAluno(), e.getValue(), RelatorioGeral.situacao(e.getValue()),
                    d.contarAtividadesComNota(a) + " de " + total);
        }
        RelatorioGeral.Resumo r = rel.gerarResumoTurma(t, d);
        view.setResumo(r.mediaTurma, r.aprovados, r.recuperacao, r.reprovados, r.semNotas);
    }
}
