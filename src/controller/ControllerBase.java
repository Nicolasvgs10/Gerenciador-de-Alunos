package controller;

import model.Disciplina;
import model.RegraNegocioException;
import model.SistemaModel;
import model.Turma;
import model.UserProfessor;
import view.Pagina;
import view.componentes.Opcao;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** O que todos os Controllers de tela têm em comum. */
abstract class ControllerBase implements Atualizavel {

    protected final SistemaModel model;

    protected ControllerBase(SistemaModel model) {
        this.model = model;
    }

    /** O professor logado (é ele quem guarda os dados). */
    protected UserProfessor prof() {
        return model.getProfessorLogado();
    }

    /**
     * Mostra o erro do Model na tela e destaca o campo, se a tela tiver um campo com esse nome.
     * camposDaTela = nomes que a view aceita em destacarCampo (veja o contrato).
     */
    protected static void erro(Pagina view, RegraNegocioException ex, String... camposDaTela) {
        view.mostrarErro(ex.getMessage());
        if (ex.getCampo() != null && Arrays.asList(camposDaTela).contains(ex.getCampo())) {
            view.destacarCampo(ex.getCampo());
        }
    }

    /** Turmas como opções de combo: "1º Ano A (2026)". */
    protected static List<Opcao> opcoesDeTurmas(List<Turma> turmas) {
        List<Opcao> ops = new ArrayList<>();
        for (Turma t : turmas) ops.add(new Opcao(t.getId(), t.getRotulo()));
        return ops;
    }

    protected static List<Opcao> opcoesDeDisciplinas(List<Disciplina> disciplinas) {
        List<Opcao> ops = new ArrayList<>();
        for (Disciplina d : disciplinas) ops.add(new Opcao(d.getId(), d.getNomeDisciplina()));
        return ops;
    }

    /** Média com 2 casas decimais (RNF07), ou "—". */
    protected static String media(Double m) {
        return m == null ? "—" : String.format(java.util.Locale.forLanguageTag("pt-BR"), "%.2f", m);
    }
}
