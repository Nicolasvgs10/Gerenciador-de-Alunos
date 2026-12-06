package controller;

import model.Aluno;
import model.Atividade;
import model.CriterioAvaliacao;
import model.Disciplina;
import model.Formato;
import model.RegraNegocioException;
import model.RelatorioGeral;
import model.SistemaModel;
import model.Turma;
import view.RelatorioView;
import view.componentes.Opcao;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Tela Relatórios: por turma, por aluno (boletim) e por disciplina.
 *
 * As contas ficam no Model (RelatorioGeral). Este Controller só pega os números
 * e manda para a tela. "Gerar relatório" também grava a data na tabela RelatorioGeral.
 * "Salvar arquivo" grava o relatório da tela num arquivo .txt escolhido pelo professor.
 */
public class RelatorioController extends ControllerBase {

    private final RelatorioView view;

    public RelatorioController(SistemaModel model, RelatorioView view) {
        super(model);
        this.view = view;
        view.addGerarListener(e -> gerar());
        view.addSalvarListener(e -> salvar());
        view.addTipoAlteradoListener(e -> mostrar());
        view.addDisciplinaAlteradaListener(e -> carregarTurmasDaDisciplina());
        view.addDisciplinaDoBoletimListener(e -> mostrarNotasDoBoletim());
    }

    /** Ao abrir a tela: recarrega os filtros e mostra o relatório escolhido. */
    @Override
    public void atualizar() {
        view.carregarTurmas(opcoesDeTurmas(prof().getTurmas()));
        List<Opcao> alunos = new ArrayList<>();
        for (Aluno a : prof().getAlunos())
            alunos.add(new Opcao(a.getId(), a.getNomeAluno() + " (" + a.getMatricula() + ")"));
        view.carregarAlunos(alunos);
        view.carregarDisciplinas(opcoesDeDisciplinas(prof().getDisciplinas()));
        carregarTurmasDaDisciplina();
        mostrar();
    }

    private void carregarTurmasDaDisciplina() {
        Disciplina d = prof().buscarDisciplina(view.getIdDisciplina());
        view.carregarTurmasDaDisciplina(d == null ? new ArrayList<>() : opcoesDeTurmas(d.getTurmas()));
    }

    /** Botão "Gerar relatório": registra o relatório (data de geração) e mostra. */
    private void gerar() {
        try {
            prof().gerarRelatorio();
            if (mostrar()) view.mostrarSucesso("Relatório gerado!");
        } catch (RegraNegocioException ex) {
            view.mostrarErro(ex.getMessage());
        }
    }

    /**
     * Botão "Salvar arquivo": atualiza o relatório da tela, pergunta onde salvar
     * e grava um .txt (UTF-8) com cabeçalho, resumo e tabelas.
     */
    private void salvar() {
        try {
            if (!mostrar()) {   // nada para salvar (ex.: nenhuma turma cadastrada)
                view.mostrarErro("Não há relatório para salvar.");
                return;
            }
            File arquivo = view.escolherArquivo(nomeDoArquivo());
            if (arquivo == null) return;   // cancelou

            String texto = "GERENCIADOR DE ALUNOS\n"
                    + "Relatório por " + view.getTipo().toLowerCase()
                    + " · gerado em " + Formato.data(LocalDate.now())
                    + " · professor(a) " + prof().getUsuario() + "\n"
                    + "=".repeat(60) + "\n\n"
                    + view.getTextoDoRelatorio();
            Files.writeString(arquivo.toPath(), texto, StandardCharsets.UTF_8);
            view.mostrarSucesso("Relatório salvo em " + arquivo.getName());
        } catch (IOException ex) {
            view.mostrarErro("Não foi possível salvar o arquivo: " + ex.getMessage());
        } catch (RegraNegocioException ex) {
            view.mostrarErro(ex.getMessage());
        }
    }

    /** Ex.: "relatorio-turma-1-ano-a-2026-12-02" (sem acentos e espaços). */
    private String nomeDoArquivo() {
        String nome;
        switch (view.getTipo()) {
            case RelatorioView.POR_ALUNO: {
                Aluno a = prof().buscarAluno(view.getIdAluno());
                nome = "boletim-" + (a == null ? "" : a.getNomeAluno());
                break;
            }
            case RelatorioView.POR_DISCIPLINA: {
                Disciplina d = prof().buscarDisciplina(view.getIdDisciplina());
                nome = "relatorio-" + (d == null ? "" : d.getNomeDisciplina());
                break;
            }
            default: {
                Turma t = prof().buscarTurma(view.getIdTurma());
                nome = "relatorio-" + (t == null ? "" : t.getNome());
            }
        }
        String semAcento = java.text.Normalizer.normalize(nome, java.text.Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return semAcento.toLowerCase().replaceAll("[^a-z0-9]+", "-").replaceAll("^-|-$", "")
                + "-" + LocalDate.now();
    }

    /** O relatório mais recente do professor (cria um se ainda não tem). */
    private RelatorioGeral relatorio() {
        return prof().getRelatorios().isEmpty() ? prof().gerarRelatorio() : prof().getRelatorio();
    }

    /** Mostra o relatório do tipo escolhido. Devolve false se faltou escolher algo. */
    private boolean mostrar() {
        switch (view.getTipo()) {
            case RelatorioView.POR_ALUNO: return porAluno();
            case RelatorioView.POR_DISCIPLINA: return porDisciplina();
            default: return porTurma();
        }
    }

    // =====================================================================
    // Por turma
    // =====================================================================

    private boolean porTurma() {
        Turma t = prof().buscarTurma(view.getIdTurma());
        if (t == null) return vazio("Cadastre uma turma primeiro");
        RelatorioGeral r = relatorio();

        List<Disciplina> disciplinas = t.getDisciplinas();
        List<String> nomes = new ArrayList<>();
        for (Disciplina d : disciplinas) nomes.add(d.getNomeDisciplina());
        view.mostrarRelatorioTurma("Alunos do " + t.getNome(),
                "Média de cada aluno em cada disciplina · turno " + t.getTurno(), nomes);
        for (Aluno a : t.consultarAlunos()) {
            List<Double> medias = new ArrayList<>();
            for (Disciplina d : disciplinas) medias.add(d.calcularMedia(a));
            Double geral = r.mediaGeralDoAluno(a);
            view.adicionarAlunoTurma(a.getNomeAluno(), medias, geral, RelatorioGeral.situacao(geral));
        }
        view.setContagem(t.consultarAlunos().size() + " aluno(s)");

        RelatorioGeral.Resumo rs = r.gerarResumoGeralTurma(t);
        view.limparResumo(t.getNome() + " · " + t.consultarAlunos().size() + " alunos · "
                + disciplinas.size() + " disciplina(s)");
        resumoPadrao(rs, "Média geral da turma");
        return true;
    }

    // =====================================================================
    // Por aluno (boletim)
    // =====================================================================

    private boolean porAluno() {
        Aluno a = prof().buscarAluno(view.getIdAluno());
        if (a == null) return vazio("Cadastre um aluno primeiro");
        RelatorioGeral r = relatorio();

        view.mostrarBoletim("Boletim de " + a.getNomeAluno(),
                "Matrícula " + a.getMatricula() + " · " + a.getTurma().getNome() + " · " + a.getTurma().getTurno());
        int aprovadas = 0, recuperacao = 0, reprovadas = 0, semNota = 0;
        List<Disciplina> disciplinas = a.getTurma().getDisciplinas();
        for (Disciplina d : disciplinas) {
            Double m = d.calcularMedia(a);
            String situacao = RelatorioGeral.situacao(m);
            switch (situacao) {
                case "Aprovado": aprovadas++; break;
                case "Recuperação": recuperacao++; break;
                case "Reprovado": reprovadas++; break;
                default: semNota++;
            }
            int total = d.getAtividadesDa(a.getTurma()).size();
            view.adicionarDisciplinaBoletim(d.getId(), d.getNomeDisciplina(),
                    d.contarAtividadesComNota(a) + " de " + total, m, situacao);
        }
        view.setContagem(disciplinas.size() + " disciplina(s)");

        int pendentes = 0;   // atividades das disciplinas do aluno que ainda estão sem nota
        for (Disciplina d : disciplinas)
            for (Atividade at : d.getAtividadesDa(a.getTurma())) if (a.getNotaNaAtividade(at) == null) pendentes++;

        view.limparResumo(a.getNomeAluno() + " · " + a.getTurma().getNome());
        view.adicionarResumo("Média geral", media(r.mediaGeralDoAluno(a)), RelatorioView.RESUMO_MEDIA);
        view.adicionarResumo("Disciplinas aprovadas", aprovadas + " de " + disciplinas.size(), RelatorioView.RESUMO_APROVADOS);
        view.adicionarResumo("Em recuperação", String.valueOf(recuperacao), RelatorioView.RESUMO_RECUPERACAO);
        view.adicionarResumo("Reprovado em", String.valueOf(reprovadas), RelatorioView.RESUMO_REPROVADOS);
        view.adicionarResumo("Atividades sem nota", String.valueOf(pendentes), RelatorioView.RESUMO_PENDENTE);

        if (!disciplinas.isEmpty()) view.selecionarDisciplinaDoBoletim(disciplinas.get(0).getId());
        return true;
    }

    /** Clique numa disciplina do boletim: as notas do aluno em cada atividade dela. */
    private void mostrarNotasDoBoletim() {
        Aluno a = prof().buscarAluno(view.getIdAluno());
        Disciplina d = prof().buscarDisciplina(view.getIdDisciplinaDoBoletim());
        if (a == null || d == null) return;
        view.mostrarNotasDoBoletim("Notas de " + d.getNomeDisciplina() + " · " + d.getRegraCalculo().getDescricao());
        for (Atividade at : d.getAtividadesDa(a.getTurma())) {
            Double nota = a.getNotaNaAtividade(at);
            String texto = nota == null ? null : Formato.numero(nota) + " de " + Formato.numero(at.getValorAtvd());
            if (a.isNotaParcial(at)) texto = "parcial";   // falta critério: ainda não conta na média
            view.adicionarNotaBoletim(at.getTitulo(), Formato.data(at.getDataAplicacao()), texto, notasPorCriterio(a, at));
        }
    }

    /** Ex.: "Conteúdo 3 · Coesão 2,5 · Ortografia 2". Vazio se for nota única. */
    private static String notasPorCriterio(Aluno a, Atividade at) {
        if (at.isNotaUnica()) return "";
        StringBuilder sb = new StringBuilder();
        for (CriterioAvaliacao c : at.getCriterios()) {
            if (sb.length() > 0) sb.append(" · ");
            Double n = a.getNotaNoCriterio(c);
            sb.append(c.getDescricaoCA()).append(" ").append(n == null ? "—" : Formato.numero(n));
        }
        return sb.toString();
    }

    // =====================================================================
    // Por disciplina
    // =====================================================================

    private boolean porDisciplina() {
        Disciplina d = prof().buscarDisciplina(view.getIdDisciplina());
        if (d == null) return vazio("Cadastre uma disciplina primeiro");
        Turma filtro = view.getIdTurmaDaDisciplina() == -1 ? null : prof().buscarTurma(view.getIdTurmaDaDisciplina());
        RelatorioGeral r = relatorio();

        view.mostrarRelatorioDisciplina(d.getNomeDisciplina() + (filtro == null ? " por turma" : " · " + filtro.getNome()),
                d.getCargaHoraria() + "h · " + d.getRegraCalculo().getDescricao());
        int turmas = 0;
        for (Turma t : d.getTurmas()) {
            if (filtro != null && t != filtro) continue;
            RelatorioGeral.Resumo rs = r.gerarResumoTurma(t, d);
            view.adicionarTurmaDisciplina(t.getNome(), t.consultarAlunos().size(), rs.mediaTurma,
                    rs.aprovados, rs.recuperacao, rs.reprovados);
            turmas++;
        }
        view.setContagem(turmas + " turma(s)");

        view.mostrarAtividadesDaDisciplina("Média por atividade" + (filtro == null ? "" : " no " + filtro.getNome()));
        for (Atividade at : d.getAtividades()) {
            if (filtro != null && !at.getTurmas().contains(filtro)) continue;
            view.adicionarAtividadeDisciplina(at.getTitulo(), Formato.numero(at.getValorAtvd()),
                    at.textoCriterios(), r.mediaDaAtividade(at, filtro));
        }

        RelatorioGeral.Resumo rs = r.gerarResumoDisciplina(d, filtro);
        view.limparResumo(d.getNomeDisciplina() + " · " + (filtro == null ? turmas + " turma(s)" : filtro.getNome()));
        resumoPadrao(rs, "Média da disciplina");
        return true;
    }

    // =====================================================================

    private void resumoPadrao(RelatorioGeral.Resumo rs, String rotuloMedia) {
        view.adicionarResumo(rotuloMedia, media(rs.mediaTurma), RelatorioView.RESUMO_MEDIA);
        view.adicionarResumo("Aprovados", String.valueOf(rs.aprovados), RelatorioView.RESUMO_APROVADOS);
        view.adicionarResumo("Em recuperação", String.valueOf(rs.recuperacao), RelatorioView.RESUMO_RECUPERACAO);
        view.adicionarResumo("Reprovados", String.valueOf(rs.reprovados), RelatorioView.RESUMO_REPROVADOS);
        if (rs.semNotas > 0) view.adicionarResumo("Sem notas ainda", String.valueOf(rs.semNotas), RelatorioView.RESUMO_PENDENTE);
    }

    private boolean vazio(String mensagem) {
        view.limparRelatorio(mensagem);
        view.limparResumo(" ");
        return false;
    }
}
