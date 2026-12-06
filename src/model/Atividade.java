package model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Atividade avaliativa de uma disciplina.
 * Diagrama: descricaoAtvd, tipoAtvd, dataAplicacao, prazo, valorAtvd, criarCriterio(), consultarAtividade().
 * Acrescentados para a tela: id, título e as turmas que fazem a atividade.
 *
 * Disciplina 1 <>-- 0..* Atividade · Atividade 1 <>-- 1..* CriterioAvaliacao
 */
public class Atividade {

    private int id;
    private final Disciplina disciplina;
    private String titulo;
    private String descricaoAtvd;
    private TipoAtividade tipoAtvd;
    private LocalDate dataAplicacao;
    private LocalDate prazo;
    private double valorAtvd;

    private final List<Turma> turmas = new ArrayList<>();
    private final List<CriterioAvaliacao> criterios = new ArrayList<>();

    Atividade(int id, Disciplina disciplina, String titulo, TipoAtividade tipo, LocalDate dataAplicacao,
              LocalDate prazo, double valor, String descricao, List<Turma> turmas) {
        Validar.verdade(disciplina != null, "Selecione a disciplina.", "disciplina");
        this.id = id;
        this.disciplina = disciplina;
        validar(titulo, tipo, dataAplicacao, prazo, valor, descricao, turmas);
        aplicar(titulo, tipo, dataAplicacao, prazo, valor, descricao, turmas);
        criterios.add(new CriterioAvaliacao(this, CriterioAvaliacao.PADRAO, valor));
    }

    /** Usado ao carregar do banco: os critérios vêm depois, com adicionarCriterioCarregado. */
    Atividade(int id, Disciplina disciplina, String titulo, TipoAtividade tipo, LocalDate dataAplicacao,
              LocalDate prazo, double valor, String descricao, List<Turma> turmas, boolean semCriterio) {
        Validar.verdade(disciplina != null, "Selecione a disciplina.", "disciplina");
        this.id = id;
        this.disciplina = disciplina;
        aplicar(titulo, tipo, dataAplicacao, prazo, valor, descricao, turmas);
        if (!semCriterio) criterios.add(new CriterioAvaliacao(this, CriterioAvaliacao.PADRAO, valor));
    }

    void adicionarCriterioCarregado(CriterioAvaliacao c) {
        criterios.add(c);
    }

    void alterar(String titulo, TipoAtividade tipo, LocalDate dataAplicacao, LocalDate prazo,
                 double valor, String descricao, List<Turma> novasTurmas) {
        validar(titulo, tipo, dataAplicacao, prazo, valor, descricao, novasTurmas);

        // Turma que já tem nota nesta atividade não pode sair
        for (Turma t : turmas) {
            if (novasTurmas.contains(t)) continue;
            for (Aluno a : t.consultarAlunos()) {
                if (a.temAlgumaNotaNa(this))
                    throw new RegraNegocioException("A turma " + t.getNome()
                            + " já tem notas nesta atividade e não pode ser desmarcada.", "turmas");
            }
        }
        // O valor novo não pode ficar abaixo de uma nota já lançada
        for (Aluno a : getAlunos(null)) {
            Double n = a.getSomaDasNotas(this);
            if (n != null && n > valor)
                throw new RegraNegocioException("Já existe nota " + Formato.numero(n)
                        + " nesta atividade; o valor não pode ser menor que ela.", "valor");
        }
        // Nota única: o critério acompanha o valor da atividade.
        // Com vários critérios, quem confere a soma é prepararCriterios(...).
        if (criterios.size() == 1) criterios.get(0).setNotaMax(valor);
        aplicar(titulo, tipo, dataAplicacao, prazo, valor, descricao, novasTurmas);
    }

    private void validar(String titulo, TipoAtividade tipo, LocalDate aplicacao, LocalDate prazo,
                         double valor, String descricao, List<Turma> turmas) {
        Validar.texto(titulo, 100, "Informe o título da atividade.", "O título", "titulo");
        Validar.verdade(tipo != null, "Selecione o tipo da atividade.", "tipo");
        Validar.verdade(aplicacao != null, "Data de aplicação inválida. Use dd/mm/aaaa.", "aplicacao");
        Validar.verdade(prazo != null, "Prazo inválido. Use dd/mm/aaaa.", "prazo");
        Validar.verdade(!prazo.isBefore(aplicacao), "O prazo não pode ser antes da data de aplicação.", "prazo");
        Validar.verdade(valor > 0 && valor <= 100, "O valor deve ser um número de 0,01 a 100, ex.: 10.", "valor");
        Validar.duasCasas(valor, "valor");
        Validar.texto(descricao, "Escreva uma descrição.", "descricao");
        Validar.verdade(turmas != null && !turmas.isEmpty(), "Marque pelo menos uma turma.", "turmas");
        for (Turma t : turmas) {
            Validar.verdade(disciplina.getTurmas().contains(t),
                    "A turma " + t.getNome() + " não tem a disciplina " + disciplina.getNomeDisciplina() + ".", "turmas");
        }
    }

    private void aplicar(String titulo, TipoAtividade tipo, LocalDate aplicacao, LocalDate prazo,
                         double valor, String descricao, List<Turma> novasTurmas) {
        this.titulo = titulo.trim();
        this.tipoAtvd = tipo;
        this.dataAplicacao = aplicacao;
        this.prazo = prazo;
        this.valorAtvd = valor;
        this.descricaoAtvd = descricao.trim();
        this.turmas.clear();
        this.turmas.addAll(novasTurmas);
    }

    /**
     * criarCriterio() do diagrama: cria um critério desta atividade (ainda sem colocar na lista).
     * Quem coloca na atividade é trocarCriterios(...), depois que prepararCriterios(...) conferiu
     * a regra "a soma dos critérios é igual ao valor da atividade".
     * (A versão antiga adicionava direto e nunca funcionava: o critério padrão já vale a atividade inteira.)
     */
    CriterioAvaliacao criarCriterio(String descricao, double notaMax) {
        return new CriterioAvaliacao(this, descricao, notaMax);
    }

    /**
     * Confere os critérios digitados no formulário, SEM mudar nada ainda.
     * Lista vazia = "nota única": o critério padrão "Envio", que vale a atividade inteira.
     *
     * Regras:
     *  - cada critério precisa de descrição e de pontos maiores que zero;
     *  - a soma dos pontos tem que ser igual ao valor da atividade;
     *  - se a atividade já tem notas, os critérios não podem mudar.
     *
     * Devolve os critérios novos, ou null se nada mudou (aí não precisa gravar).
     */
    List<CriterioAvaliacao> prepararCriterios(List<String> descricoes, List<Double> pontos, double valor) {
        if (valor <= 0 || valor > 100) return null;   // o erro do valor é mostrado por validar(...)
        boolean notaUnica = descricoes == null || descricoes.isEmpty();
        if (notaUnica && isNotaUnica()) return null;   // continua nota única (o valor é ajustado em alterar)
        if (notaUnica) {
            descricoes = List.of(CriterioAvaliacao.PADRAO);
            pontos = List.of(valor);
        }
        Validar.verdade(pontos != null && pontos.size() == descricoes.size(),
                "Informe os pontos de cada critério.", "criterios");

        double soma = 0;
        for (int i = 0; i < descricoes.size(); i++) {
            Validar.texto(descricoes.get(i), 200, "Informe a descrição de cada critério.", "O nome do critério", "criterios");
            Double p = pontos.get(i);
            Validar.verdade(p != null && p > 0,
                    "O critério \"" + descricoes.get(i).trim() + "\" precisa valer mais que zero.", "criterios");
            Validar.duasCasas(p, "criterios");
            soma += p;
        }
        Validar.verdade(Math.abs(soma - valor) < 0.001,
                "A soma dos critérios (" + Formato.numero(soma) + ") tem que ser igual ao valor da atividade ("
                        + Formato.numero(valor) + ").", "criterios");

        if (mesmosCriterios(descricoes, pontos)) return null;
        if (temNotas()) {
            // com notas, só dá para corrigir o NOME dos critérios (os pontos e a quantidade ficam)
            if (mesmosPontos(pontos)) return null;   // o UserProfessor renomeia depois de alterar
            throw new RegraNegocioException("Esta atividade já tem notas lançadas: dá para corrigir o nome dos "
                    + "critérios, mas não os pontos nem a quantidade. Para isso, apague as notas dela primeiro.", "criterios");
        }

        List<CriterioAvaliacao> novos = new ArrayList<>();
        for (int i = 0; i < descricoes.size(); i++)
            novos.add(criarCriterio(descricoes.get(i).trim(), pontos.get(i)));
        return novos;
    }

    /** Coloca os critérios conferidos por prepararCriterios(...) no lugar dos antigos. */
    void trocarCriterios(List<CriterioAvaliacao> novos) {
        criterios.clear();
        criterios.addAll(novos);
    }

    /** Mesma quantidade de critérios e os mesmos pontos, na mesma ordem (só o nome pode mudar). */
    private boolean mesmosPontos(List<Double> pontos) {
        if (pontos.size() != criterios.size()) return false;
        for (int i = 0; i < criterios.size(); i++)
            if (Math.abs(criterios.get(i).getNotaMax() - pontos.get(i)) > 0.001) return false;
        return true;
    }

    /**
     * Corrige o nome dos critérios (mesma ordem). Devolve os critérios que mudaram de nome,
     * para o UserProfessor gravar no banco. Lista vazia = nota única, nada a renomear.
     */
    List<CriterioAvaliacao> renomearCriterios(List<String> descricoes) {
        List<CriterioAvaliacao> mudaram = new ArrayList<>();
        if (descricoes == null || descricoes.size() != criterios.size()) return mudaram;
        for (int i = 0; i < criterios.size(); i++) {
            CriterioAvaliacao c = criterios.get(i);
            if (!c.getDescricaoCA().equals(descricoes.get(i).trim())) {
                c.setDescricaoCA(descricoes.get(i));
                mudaram.add(c);
            }
        }
        return mudaram;
    }

    private boolean mesmosCriterios(List<String> descricoes, List<Double> pontos) {
        if (descricoes.size() != criterios.size()) return false;
        for (int i = 0; i < criterios.size(); i++) {
            CriterioAvaliacao c = criterios.get(i);
            if (!c.getDescricaoCA().equals(descricoes.get(i).trim())) return false;
            if (Math.abs(c.getNotaMax() - pontos.get(i)) > 0.001) return false;
        }
        return true;
    }

    /** true se algum aluno já tem nota em algum critério desta atividade. */
    public boolean temNotas() {
        for (Aluno a : getAlunos(null)) if (a.temAlgumaNotaNa(this)) return true;
        return false;
    }

    /** "Nota única" = só o critério padrão ("Envio") valendo a atividade inteira (a tela mostra a lista vazia). */
    public boolean isNotaUnica() {
        if (criterios.size() != 1) return false;
        String d = criterios.get(0).getDescricaoCA();
        return d.equals(CriterioAvaliacao.PADRAO) || d.equals(CriterioAvaliacao.PADRAO_ANTIGO);
    }

    /** Critério usado pela tela de notas (o primeiro). */
    public CriterioAvaliacao getCriterioPrincipal() {
        return criterios.get(0);
    }

    /** Alunos das turmas desta atividade. turma = null para todas. */
    public List<Aluno> getAlunos(Turma turma) {
        List<Aluno> lista = new ArrayList<>();
        for (Turma t : turmas) {
            if (turma == null || t == turma) lista.addAll(t.consultarAlunos());
        }
        return lista;
    }

    /** Alunos com nota completa (todos os critérios). */
    public int contarNotas(Turma turma) {
        int qtd = 0;
        for (Aluno a : getAlunos(turma)) if (a.getNotaNaAtividade(this) != null) qtd++;
        return qtd;
    }

    /** Encerrada = o prazo já passou. */
    public boolean isEncerrada() {
        return prazo.isBefore(LocalDate.now());
    }

    /** Detalhes em HTML simples (UC014). */
    public String consultarAtividade() {
        StringBuilder nomes = new StringBuilder();
        for (Turma t : turmas) {
            if (nomes.length() > 0) nomes.append(", ");
            nomes.append(t.getNome());
        }
        return "<b>Disciplina:</b> " + disciplina.getNomeDisciplina()
                + "<br><b>Tipo:</b> " + tipoAtvd
                + "<br><b>Aplicação:</b> " + Formato.data(dataAplicacao)
                + " &nbsp; <b>Prazo:</b> " + Formato.data(prazo)
                + (isEncerrada() ? " (encerrada)" : "")
                + "<br><b>Valor:</b> " + Formato.numero(valorAtvd) + " pontos"
                + "<br><b>Turmas:</b> " + nomes
                + "<br><b>Critérios:</b> " + textoCriterios()
                + "<br><b>Notas lançadas:</b> " + contarNotas(null) + " de " + getAlunos(null).size()
                + "<br><br><b>Descrição:</b><br>" + descricaoAtvd;
    }

    /** Ex.: "Conteúdo (4) · Organização (3) · Apresentação (3)" ou "nota única". */
    public String textoCriterios() {
        if (isNotaUnica()) return "nota única";
        StringBuilder sb = new StringBuilder();
        for (CriterioAvaliacao c : criterios) {
            if (sb.length() > 0) sb.append(" · ");
            sb.append(c.getDescricaoCA()).append(" (").append(Formato.numero(c.getNotaMax())).append(")");
        }
        return sb.toString();
    }

    /** O id vem do banco (AUTO_INCREMENT) depois de gravar. */
    void setId(int id) { this.id = id; }

    public int getId() { return id; }
    public Disciplina getDisciplina() { return disciplina; }
    public String getTitulo() { return titulo; }
    public String getDescricaoAtvd() { return descricaoAtvd; }
    public TipoAtividade getTipoAtvd() { return tipoAtvd; }
    public LocalDate getDataAplicacao() { return dataAplicacao; }
    public LocalDate getPrazo() { return prazo; }
    public double getValorAtvd() { return valorAtvd; }
    public List<Turma> getTurmas() { return Collections.unmodifiableList(turmas); }
    public List<CriterioAvaliacao> getCriterios() { return Collections.unmodifiableList(criterios); }

    @Override
    public String toString() {
        return titulo;
    }
}
