package view;

/**
 * Nomes das telas. São usados como ActionCommand dos itens do menu:
 * o Controller descobre o que foi clicado com e.getActionCommand().
 */
public final class Navegacao {

    private Navegacao() { }

    public static final String INICIO      = "INICIO";
    public static final String TURMAS      = "TURMAS";
    public static final String ALUNOS      = "ALUNOS";
    public static final String DISCIPLINAS = "DISCIPLINAS";
    public static final String ATIVIDADES  = "ATIVIDADES";
    public static final String NOTAS       = "NOTAS";
    public static final String MEDIAS      = "MEDIAS";
    public static final String DESEMPENHO  = "DESEMPENHO";
    public static final String RELATORIOS  = "RELATORIOS";
    public static final String SAIR        = "SAIR";
}
