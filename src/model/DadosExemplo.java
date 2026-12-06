package model;

import java.time.LocalDate;
import java.util.List;

/**
 * Dados de exemplo para testar e apresentar o sistema.
 * As datas são calculadas a partir de hoje, para sempre haver atividades abertas e encerradas.
 *
 * Para começar com o sistema vazio, é só não chamar carregar(...) no Main.
 */
public final class DadosExemplo {

    private DadosExemplo() { }

    public static void carregar(UserProfessor p) {
        LocalDate hoje = LocalDate.now();

        Turma t1 = p.cadastrarTurmas("1º Ano A", hoje.getYear(), "Manhã");
        Turma t2 = p.cadastrarTurmas("1º Ano B", hoje.getYear(), "Tarde");
        Turma t3 = p.cadastrarTurmas("2º Ano A", hoje.getYear(), "Manhã");

        String ano = String.valueOf(hoje.getYear());
        Aluno ana    = p.cadastrarAluno("Ana Beatriz Souza", ano + "001", t1.getId(), false);
        Aluno bruno  = p.cadastrarAluno("Bruno Lima", ano + "002", t1.getId(), false);
        Aluno carla  = p.cadastrarAluno("Carla Dias", ano + "003", t1.getId(), false);
        Aluno davi   = p.cadastrarAluno("Davi Tukano", ano + "004", t1.getId(), true);
        Aluno eduarda = p.cadastrarAluno("Eduarda Ramos", ano + "005", t1.getId(), false);
        Aluno felipe = p.cadastrarAluno("Felipe Moraes", ano + "006", t2.getId(), false);
        Aluno gabi   = p.cadastrarAluno("Gabriela Kambeba", ano + "007", t2.getId(), false);
        Aluno heitor = p.cadastrarAluno("Heitor Nunes", ano + "008", t2.getId(), false);
        Aluno joao   = p.cadastrarAluno("João Pedro Silva", ano + "009", t3.getId(), false);
        Aluno kaua   = p.cadastrarAluno("Kauã Baniwa", ano + "010", t3.getId(), false);
        Aluno larissa = p.cadastrarAluno("Larissa Melo", ano + "011", t3.getId(), false);
        Aluno marcos = p.cadastrarAluno("Marcos Vinícius", ano + "012", t3.getId(), true);

        Disciplina cien = p.cadastrarDisciplina("Ciências", 40, MetodoCalculo.MEDIA_SIMPLES);
        Disciplina port = p.cadastrarDisciplina("Língua Portuguesa", 80, MetodoCalculo.MEDIA_SIMPLES);
        Disciplina mat  = p.cadastrarDisciplina("Matemática", 80, MetodoCalculo.MEDIA_PONDERADA);
        p.cadastrarDisciplina("Artes", 40, MetodoCalculo.MEDIA_SIMPLES);
        p.definirTurmasDaDisciplina(cien.getId(), List.of(t3.getId()));
        p.definirTurmasDaDisciplina(port.getId(), List.of(t1.getId(), t2.getId()));
        p.definirTurmasDaDisciplina(mat.getId(), List.of(t1.getId(), t2.getId(), t3.getId()));

        List<Integer> todas = List.of(t1.getId(), t2.getId(), t3.getId());
        List<Integer> primeiros = List.of(t1.getId(), t2.getId());

        Atividade prova = p.cadastrarAtividade(mat.getId(), "Prova 1 - Frações", TipoAtividade.PROVA,
                hoje.minusDays(30), hoje.minusDays(30), 10, "Operações com frações e números mistos.", todas);
        Atividade lista = p.cadastrarAtividade(mat.getId(), "Lista de exercícios 1", TipoAtividade.EXERCICIO,
                hoje.minusDays(14), hoje.minusDays(7), 2, "Exercícios 1 a 20 da página 45.", todas);
        // atividades com critérios de avaliação (a nota é a soma dos critérios)
        p.cadastrarAtividade(mat.getId(), "Trabalho em grupo", TipoAtividade.TRABALHO,
                hoje.minusDays(3), hoje.plusDays(4), 5, "Pesquisa sobre a matemática no cotidiano da aldeia.", primeiros,
                List.of("Pesquisa", "Organização", "Apresentação"), List.of(2.0, 1.5, 1.5));
        Atividade redacao = p.cadastrarAtividade(port.getId(), "Trabalho escrito - Minha comunidade", TipoAtividade.TRABALHO,
                hoje.minusDays(20), hoje.minusDays(13), 10, "Texto dissertativo de 20 a 30 linhas.", primeiros,
                List.of("Conteúdo", "Coesão e coerência", "Ortografia"), List.of(4.0, 3.0, 3.0));
        p.cadastrarAtividade(port.getId(), "Seminário - Contos indígenas", TipoAtividade.SEMINARIO,
                hoje.plusDays(1), hoje.plusDays(1), 10, "Apresentação em grupos de 4 alunos.", primeiros);
        Atividade provaCien = p.cadastrarAtividade(cien.getId(), "Prova - Ecossistemas", TipoAtividade.PROVA,
                hoje.minusDays(10), hoje.minusDays(10), 10, "Cadeia alimentar e biomas brasileiros.", List.of(t3.getId()));

        notas(p, prova, new Aluno[]{ana, bruno, carla, davi, eduarda, felipe, gabi, heitor, joao, kaua, larissa, marcos},
                8.5, 6, 9.5, 4.5, 7, 7.5, 9, 5.5, 8, 6.5, 9.5, 7);
        notas(p, lista, new Aluno[]{ana, bruno, carla, davi, eduarda, felipe, gabi, heitor, joao, kaua, larissa, marcos},
                2, 1.5, 2, 1, 1.5, 2, 2, 1, 1.5, 1.5, 2, 2);
        Aluno[] turmaRedacao = {ana, bruno, carla, davi, eduarda, felipe, gabi, heitor};
        double[][] porCriterio = {{4, 2.5, 2.5}, {3, 2, 2}, {3.5, 2.5, 2}, {2.5, 2, 1.5},
                {3.5, 2.5, 2.5}, {3, 2.5, 2}, {4, 3, 2.5}, {2.5, 2, 2}};
        for (int i = 0; i < turmaRedacao.length; i++) {
            double[] n = porCriterio[i];
            p.lancarNotas(redacao.getId(), turmaRedacao[i].getId(), List.of(n[0], n[1], n[2]));
        }
        notas(p, provaCien, new Aluno[]{joao, kaua, larissa, marcos}, 7, 8.5, 6, 5);

        p.registrarObservacao(carla.getId(), "Muito participativa nas aulas práticas.");
        p.registrarObservacao(davi.getId(), "Dificuldade com frações; combinar reforço no contraturno.");
        p.registrarObservacao(gabi.getId(), "Melhorou bastante na leitura em voz alta.");
    }

    private static void notas(UserProfessor p, Atividade at, Aluno[] alunos, double... valores) {
        for (int i = 0; i < alunos.length; i++) p.lancarNota(at.getId(), alunos[i].getId(), valores[i]);
    }
}
