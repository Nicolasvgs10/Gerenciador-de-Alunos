package controller;

import model.Aluno;
import model.Atividade;
import model.CriterioAvaliacao;
import model.Disciplina;
import model.Formato;
import model.RegraNegocioException;
import model.SistemaModel;
import model.Turma;
import view.NotaView;
import view.componentes.Opcao;

import java.util.ArrayList;
import java.util.List;

/**
 * Tela Notas (UC010).
 * Fluxo: disciplina -> atividade -> clicar no aluno -> digitar a nota -> ENTER.
 */
public class NotaController extends ControllerBase {

    private final NotaView view;

    public NotaController(SistemaModel model, NotaView view) {
        super(model);
        this.view = view;
        view.addDisciplinaAlteradaListener(e -> carregarAtividades());
        view.addAtividadeAlteradaListener(e -> carregarTurmas());
        view.addTurmaAlteradaListener(e -> carregarAlunos());
        view.addAlunoSelecionadoListener(e -> mostrarAluno());
        view.addSalvarNotaListener(e -> salvarNota());
        view.addApagarNotaListener(e -> apagarNota());
    }

    @Override
    public void atualizar() {
        view.carregarDisciplinas(opcoesDeDisciplinas(prof().getDisciplinas()));
        carregarAtividades();
    }

    /** Abre a tela já na atividade escolhida (UC009 passo 11: lançar as notas logo depois de criar). */
    public void abrirAtividade(int idAtividade) {
        Atividade at = prof().buscarAtividade(idAtividade);
        if (at != null) view.selecionarAtividade(at.getDisciplina().getId(), at.getId());
    }

    private Atividade atividade() {
        return prof().buscarAtividade(view.getIdAtividade());
    }

    private void carregarAtividades() {
        Disciplina d = prof().buscarDisciplina(view.getIdDisciplina());
        List<Opcao> ops = new ArrayList<>();
        if (d != null) for (Atividade at : d.getAtividades()) ops.add(new Opcao(at.getId(), at.getTitulo()));
        view.carregarAtividades(ops);
        carregarTurmas();
    }

    private void carregarTurmas() {
        Atividade at = atividade();
        view.carregarTurmas(at == null ? new ArrayList<>() : opcoesDeTurmas(at.getTurmas()));
        carregarAlunos();
    }

    private void carregarAlunos() {
        view.limparTabela();
        Atividade at = atividade();
        if (at == null) {
            view.setContador(0, 0);
            view.setTituloTabela("Alunos", "Nenhuma atividade selecionada");
            view.setMensagemVazia(prof().getDisciplinas().isEmpty()
                    ? "Cadastre uma disciplina primeiro" : "Esta disciplina ainda não tem atividades");
            view.esconderAluno("Escolha uma atividade lá em cima");
            return;
        }
        for (Aluno a : at.getAlunos(turmaFiltro())) {
            Double n = a.getNotaNaAtividade(at);
            view.adicionarAluno(a.getId(), a.getNomeAluno(), a.getTurma().getNome(), textoNota(a, at), aproveitamento(n, at));
        }
        atualizarContador(at);
        view.setMensagemVazia("Nenhum aluno nas turmas desta atividade");
        String criterios = at.isNotaUnica() ? "" : "  •  " + at.getCriterios().size() + " critérios";
        view.setTituloTabela(at.getTitulo(), at.getTipoAtvd() + "  •  vale " + Formato.numero(at.getValorAtvd())
                + " pontos" + criterios + "  •  prazo " + Formato.data(at.getPrazo()));
        view.esconderAluno("Clique em um aluno na tabela para lançar a nota");
    }

    private Turma turmaFiltro() {
        return view.getIdTurma() == -1 ? null : prof().buscarTurma(view.getIdTurma());
    }

    private void atualizarContador(Atividade at) {
        Turma t = turmaFiltro();
        view.setContador(at.contarNotas(t), at.getAlunos(t).size());
    }

    private static String textoNota(Double n) {
        return n == null ? null : Formato.numero(n);
    }

    /**
     * Nota do aluno para mostrar: "7,5", "parcial: 1,5" (falta algum critério) ou null (sem nota).
     * Nota parcial não entra na média até todos os critérios terem nota.
     */
    private static String textoNota(Aluno a, Atividade at) {
        if (a.isNotaParcial(at)) return Formato.numero(a.getSomaDasNotas(at)) + " (parcial)";
        return textoNota(a.getNotaNaAtividade(at));
    }

    /** Nota convertida para 0 a 10. */
    private static Double aproveitamento(Double n, Atividade at) {
        return n == null ? null : n / at.getValorAtvd() * 10;
    }

    private void mostrarAluno() {
        Atividade at = atividade();
        Aluno a = prof().buscarAluno(view.getIdAlunoSelecionado());
        if (at == null || a == null) {
            view.esconderAluno("Clique em um aluno na tabela para lançar a nota");
            return;
        }
        // um campo para cada critério de avaliação (nota única = um campo só)
        List<String> criterios = new ArrayList<>();
        List<String> maximos = new ArrayList<>();
        List<String> atuais = new ArrayList<>();
        for (CriterioAvaliacao c : at.getCriterios()) {
            criterios.add(c.getDescricaoCA());
            maximos.add(Formato.numero(c.getNotaMax()));
            atuais.add(textoNota(a.getNotaNoCriterio(c)));
        }
        view.mostrarAluno(a.getNomeAluno(), a.getTurma().getNome(), textoNota(a, at),
                Formato.numero(at.getValorAtvd()), criterios, maximos, atuais);
    }

    private void salvarNota() {
        Atividade at = atividade();
        int idAluno = view.getIdAlunoSelecionado();
        if (at == null || idAluno == -1) { view.mostrarInfo("Clique em um aluno na tabela."); return; }
        // uma nota para cada critério (nota única = uma nota só)
        List<String> textos = view.getNotasDigitadas();
        List<CriterioAvaliacao> criterios = at.getCriterios();
        List<Double> valores = new ArrayList<>();
        for (int i = 0; i < textos.size(); i++) {
            // com vários critérios, campo em branco = aquele critério fica sem nota
            if (criterios.size() > 1 && textos.get(i).trim().isEmpty()) {
                valores.add(null);
                continue;
            }
            Double v = Formato.lerNumero(textos.get(i));
            if (v == null) {
                CriterioAvaliacao c = criterios.get(Math.min(i, criterios.size() - 1));
                String onde = criterios.size() == 1 ? "" : " em \"" + c.getDescricaoCA() + "\"";
                view.mostrarErro("Nota inválida" + onde + ". Use um número de 0 a " + Formato.numero(c.getNotaMax()) + ".");
                view.destacarCampo("criterio" + i);
                return;
            }
            valores.add(v);
        }
        try {
            prof().lancarNotas(at.getId(), idAluno, valores);
            Aluno a = prof().buscarAluno(idAluno);
            Double valor = a.getNotaNaAtividade(at);   // soma dos critérios (null se falta algum)
            view.atualizarLinha(idAluno, textoNota(a, at), aproveitamento(valor, at));
            atualizarContador(at);
            view.mostrarSucesso(a.isNotaParcial(at) ? "Nota salva! Falta critério: ainda não entra na média." : "Nota salva!");
            if (!view.selecionarProximo()) {
                mostrarAluno();
                view.mostrarInfo("Último aluno da lista.");
            }
        } catch (RegraNegocioException ex) {
            view.mostrarErro(ex.getMessage());
            view.destacarCampo(ex.getCampo());
        }
    }

    private void apagarNota() {
        Atividade at = atividade();
        int idAluno = view.getIdAlunoSelecionado();
        if (at == null || idAluno == -1) return;
        try {
            prof().apagarNota(at.getId(), idAluno);
            view.atualizarLinha(idAluno, null, null);
            atualizarContador(at);
            if (!view.selecionarProximo()) mostrarAluno();
        } catch (RegraNegocioException ex) {   // ex.: erro no banco
            view.mostrarErro(ex.getMessage());
        }
    }
}
