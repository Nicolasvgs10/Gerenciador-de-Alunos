package controller;

import model.SistemaModel;
import model.UserProfessor;
import view.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Janela principal: cria as telas e os Controllers e cuida do menu lateral.
 * Antes de mostrar uma tela, chama atualizar() do Controller dela.
 */
public class PrincipalController {

    private final SistemaModel model;
    private final PrincipalView principal = new PrincipalView();
    private final Map<String, Atualizavel> controllers = new HashMap<>();
    private final Runnable aoSair;

    public PrincipalController(SistemaModel model, UserProfessor professor, Runnable aoSair) {
        this.model = model;
        this.aoSair = aoSair;
        principal.setProfessor(professor.getUsuario());

        DashboardView inicio = new DashboardView();
        TurmaView turmas = new TurmaView();
        AlunoView alunos = new AlunoView();
        DisciplinaView disciplinas = new DisciplinaView();
        AtividadeView atividades = new AtividadeView();
        NotaView notas = new NotaView();
        MediaView medias = new MediaView();
        DesempenhoView desempenho = new DesempenhoView();
        RelatorioView relatorios = new RelatorioView();

        registrar(Navegacao.INICIO, inicio, new DashboardController(model, inicio, this::navegar));
        registrar(Navegacao.TURMAS, turmas, new TurmaController(model, turmas));
        registrar(Navegacao.ALUNOS, alunos, new AlunoController(model, alunos));
        registrar(Navegacao.DISCIPLINAS, disciplinas, new DisciplinaController(model, disciplinas));
        NotaController notaController = new NotaController(model, notas);
        registrar(Navegacao.ATIVIDADES, atividades, new AtividadeController(model, atividades, idAtividade -> {
            navegar(Navegacao.NOTAS);                    // UC009 passo 11: lançar notas logo depois de criar
            notaController.abrirAtividade(idAtividade);
        }));
        registrar(Navegacao.NOTAS, notas, notaController);
        registrar(Navegacao.MEDIAS, medias, new MediaController(model, medias));
        registrar(Navegacao.DESEMPENHO, desempenho, new DesempenhoController(model, desempenho));
        registrar(Navegacao.RELATORIOS, relatorios, new RelatorioController(model, relatorios));

        principal.addNavegacaoListener(e -> navegar(e.getActionCommand()));
        navegar(Navegacao.INICIO);
        principal.setVisible(true);
    }

    private void registrar(String nome, Pagina tela, Atualizavel controller) {
        principal.adicionarTela(nome, tela);
        controllers.put(nome, controller);
    }

    /** Troca de tela (usado pelo menu e pelos atalhos do Início). */
    public void navegar(String tela) {
        if (Navegacao.SAIR.equals(tela)) {
            if (principal.confirmarSaida()) {
                model.sair();
                principal.dispose();
                if (aoSair != null) aoSair.run();
            }
            return;
        }
        Atualizavel c = controllers.get(tela);
        if (c != null) c.atualizar();   // a tela abre sempre com os dados atuais
        principal.mostrarTela(tela);
    }
}
