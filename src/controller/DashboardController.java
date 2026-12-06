package controller;

import model.Atividade;
import model.Formato;
import model.RelatorioGeral;
import model.SistemaModel;
import model.Turma;
import model.UserProfessor;
import view.DashboardView;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** Tela Início: totais, gráfico de médias por turma e próximos prazos. */
public class DashboardController extends ControllerBase {

    private final DashboardView view;

    public DashboardController(SistemaModel model, DashboardView view, Consumer<String> navegar) {
        super(model);
        this.view = view;
        view.addAtalhoListener(e -> navegar.accept(e.getActionCommand()));
    }

    @Override
    public void atualizar() {
        UserProfessor p = prof();
        view.setNomeProfessor(p.getUsuario());
        List<Atividade> abertas = p.getAtividadesAbertas();
        view.setTotais(p.getTurmas().size(), p.getAlunos().size(), p.getDisciplinas().size(), p.getAtividades().size());
        view.setDetalhes("cadastradas", "matriculados", "lecionadas", abertas.size() + " em aberto");

        view.limparPrazos();
        for (Atividade at : abertas) {
            long dias = ChronoUnit.DAYS.between(LocalDate.now(), at.getPrazo());
            String faltam = dias == 0 ? "Hoje" : dias == 1 ? "Amanhã" : dias + " dias";
            view.adicionarPrazo(at.getTitulo(), at.getDisciplina().getNomeDisciplina(), Formato.data(at.getPrazo()), faltam);
        }

        RelatorioGeral rel = p.getRelatorio();
        List<String> nomes = new ArrayList<>();
        List<Double> medias = new ArrayList<>();
        for (Turma t : p.getTurmas()) {
            nomes.add(t.getNome());
            medias.add(rel.mediaGeralDaTurma(t));
        }
        view.setMediasPorTurma(nomes, medias);
    }
}
