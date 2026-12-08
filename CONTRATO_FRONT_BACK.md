# Contrato front-end ↔ back-end

Este documento explica como o back-end (Model + Controller) se liga às telas
prontas do pacote `view`. As telas **não mudam**: o back-end só chama os
métodos listados aqui.

## Como as camadas conversam (Aula 09)

```
 Usuário clica ──► VIEW ──(ouvinte)──► CONTROLLER ──► MODEL
                    ▲                     │  valida e guarda
                    └──── atualiza ───────┘  devolve se deu certo
```

- A **View** (pronta) não conhece o Model. Ela só oferece três tipos de método:
  - **ler**: `getNomeTurma()`, `getIdTurma()`… (o que o usuário digitou ou escolheu)
  - **ouvir**: `addCadastrarListener(e -> ...)`… (registrar o que fazer no clique)
  - **atualizar**: `adicionarTurma(...)`, `limparFormulario()`… (mudar o que aparece)
- O **Controller** (back-end) registra os ouvintes, lê a View, chama o Model e manda a View atualizar.
- O **Model** (back-end) guarda os dados e aplica as regras. Não usa Swing.

## Regras gerais

1. **Antes de criar qualquer tela**, chame `view.componentes.Tema.aplicar();` uma vez no `main`.
2. Crie as telas dentro de `SwingUtilities.invokeLater(() -> { ... })`.
3. **Combos e listas usam `Opcao`** (`view.componentes.Opcao`): um `id` (que o back-end usa)
   e um `texto` (que o usuário vê). Exemplo:
   ```java
   List<Opcao> turmas = new ArrayList<>();
   for (Turma t : model.getTurmas()) turmas.add(new Opcao(t.getId(), t.getNome() + " (" + t.getAno() + ")"));
   view.carregarTurmas(turmas);
   int idEscolhido = view.getIdTurma();   // -1 = nada escolhido
   ```
4. **Tudo que vem de campo de texto chega como `String`** (como na Aula 08). Quem converte
   (`Integer.parseInt`, datas…) e valida é o back-end.
5. **Mensagens.** Todas as telas internas herdam de `Pagina` e têm:
   | Método | O que faz |
   |---|---|
   | `mostrarSucesso(msg)` | notificação verde no canto (some sozinha) |
   | `mostrarErro(msg)` | notificação vermelha no canto |
   | `mostrarInfo(msg)` | notificação roxa no canto |
   | `confirmar(pergunta)` | caixa Sim/Não (JOptionPane); devolve `true` se clicou Sim |
   | `destacarCampo(nome)` | pinta o campo de vermelho e põe o cursor nele (nomes abaixo) |
6. **Médias e notas** são `Double` de 0 a 10. `null` = sem nota (a tela mostra "—").
7. **Textos com cor automática** (etiquetas): `"Aprovado"`, `"Recuperação"`, `"Reprovado"`, `"Sem notas"`,
   `"Aberta"`, `"Encerrada"`, `"Hoje"`, `"Amanhã"`, `"Sim"`, `"Não"`, turnos (`"Manhã"`, `"Tarde"`, `"Noite"`)
   e tipos de atividade (`"Prova"`, `"Atividade"`, `"Redação"`, `"Trabalho"`, `"Exercício"`, `"Seminário"`, `"Recuperação"`).
8. **Edição (Turmas, Alunos, Disciplinas, Atividades).** O formulário de cadastro também serve para editar:
   1. o usuário clica em **Editar** (ou dá dois cliques na linha) → dispara `addEditarListener`;
   2. o Controller busca o registro selecionado no Model e chama `editar<Coisa>(...)` com os dados;
   3. o formulário muda para "Editar …" e o botão vira **Salvar alterações** → dispara `addSalvarEdicaoListener`;
   4. o Controller lê os campos, usa `getIdEmEdicao()` para saber qual registro alterar, salva e chama `limparFormulario()`,
      que limpa os campos e volta ao modo de cadastro. O botão **Cancelar** a própria tela resolve.

   No modo de cadastro o botão dispara `addCadastrarListener` (ou `addCriarListener` em Atividades), como antes.
   - Se o Controller mandar para `editar…(...)` um valor que não está na lista (uma turma, um turno, um tipo
     que não existe), o campo fica **sem nada escolhido**: a validação do back-end avisa ao salvar.
   - Em Atividades, a disciplina fica travada durante a edição (a atividade pertence a ela) e destrava ao
     salvar ou cancelar.

   **Atenção:** se o usuário excluir o registro que está aberto para edição, o Controller deve chamar
   `limparFormulario()` depois de excluir (quando `getIdEmEdicao()` for o id excluído), para o formulário
   não ficar editando um registro que não existe mais.
9. **O evento que os ouvintes recebem.** Todo `add…Listener` entrega um `ActionEvent` de verdade (nunca `null`):
   `e.getSource()` é a tela ou o componente que avisou, e `e.getActionCommand()` diz o que aconteceu:
   `"selecao"` (clique numa linha da tabela), `"duploClique"` (dois cliques), `"pesquisa"` (digitou na pesquisa de alunos), `"mudou"` (opção de combo ou de
   botão de opção), `"cadastrar"` / `"salvar"` (botão do formulário) ou o texto do botão. Na navegação,
   o comando é o nome da tela (`Navegacao.TURMAS`…).
10. **Ouvintes de combo** (`add...AlteradaListener`) só disparam quando a opção escolhida realmente muda,
   inclusive quando o back-end recarrega a lista e a opção anterior some.

---

## Ligando tudo: `Main`, login e navegação

```java
public static void main(String[] args) {
    SwingUtilities.invokeLater(() -> {
        Tema.aplicar();
        SistemaModel model = new SistemaModel();
        LoginView login = new LoginView();
        new LoginController(model, login);   // ao entrar: login.dispose() e abre a PrincipalView
        login.setVisible(true);
    });
}
```

### LoginView
| Tipo | Método |
|---|---|
| ler | `getUsuario()`, `getSenha()`, `getConfirmacao()` *(Criar conta)* |
| ouvir | `addEntrarListener(...)` (o ENTER também dispara) · `addCadastrarListener(...)`: botão "Cadastrar" do modo Criar conta (UC001) |
| atualizar | `mostrarErro(msg, campo)` com campo `"usuario"`, `"senha"` ou `"confirmar"`: pinta de vermelho e balança a janela |
| | `setModoCadastro(boolean)` · `voltarParaEntrar(usuario)`: depois de criar a conta, volta para Entrar com o usuário preenchido |
| | `setDica(texto)`: texto pequeno embaixo do botão · `limpar()` · `dispose()` para fechar |

### PrincipalView (menu lateral + troca de telas)
```java
PrincipalView principal = new PrincipalView();
principal.setProfessor("Jorge Lucas");

TurmaView turmaView = new TurmaView();
principal.adicionarTela(Navegacao.TURMAS, turmaView);
new TurmaController(model, turmaView);
// ... o mesmo para as outras telas (Navegacao.INICIO, ALUNOS, DISCIPLINAS, ATIVIDADES, NOTAS, MEDIAS, DESEMPENHO)

principal.addNavegacaoListener(e -> {
    String tela = e.getActionCommand();        // ex.: Navegacao.TURMAS
    if (tela.equals(Navegacao.SAIR)) {
        if (principal.confirmarSaida()) { principal.dispose(); /* abrir o login de novo */ }
        return;
    }
    // recarregar os dados da tela antes de mostrar (ex.: turmaController.atualizar())
    principal.mostrarTela(tela);
});
principal.mostrarTela(Navegacao.INICIO);
principal.setVisible(true);
```
Dica: crie uma interface `atualizar()` nos Controllers e chame-a antes de `mostrarTela`, para
cada tela abrir sempre com os dados mais recentes.

---

### Pagina (todas as telas internas)
`mostrarSucesso(msg)` · `mostrarErro(msg)` · `mostrarInfo(msg)` · `confirmar(pergunta)` (aviso, para excluir) ·
`perguntar(pergunta)` (Sim/Não neutro, ex.: "Deseja lançar as notas agora?") · `destacarCampo(campo)`

## Telas

### DashboardView (Início)
| Tipo | Método |
|---|---|
| ouvir | `addAtalhoListener(...)`: clique nos cartões de números; `e.getActionCommand()` é a tela (`Navegacao.TURMAS`…) |
| atualizar | `setNomeProfessor(nome)` · `setTotais(turmas, alunos, disciplinas, atividades)` |
| | `setDetalhes(txtTurmas, txtAlunos, txtDisciplinas, txtAtividades)`: linha pequena embaixo de cada número |
| | `setMediasPorTurma(List<String> turmas, List<Double> medias)`: gráfico |
| | `limparPrazos()` · `adicionarPrazo(atividade, disciplina, "dd/mm/aaaa", faltam)` com faltam `"Hoje"`, `"Amanhã"` ou `"3 dias"` |

### TurmaView (UC002, UC004)
| Tipo | Método |
|---|---|
| ler | `getNomeTurma()`, `getAno()` *(String)*, `getTurno()` *("Manhã"/"Tarde"/"Noite")*, `getIdTurmaSelecionada()` *(-1 = nenhuma)* |
| ouvir | `addCadastrarListener` · `addExcluirListener` · `addTurmaSelecionadaListener` (clique numa turma da tabela) |
| editar | `addEditarListener` → chamar `editarTurma(id, nome, ano, turno)` · `addSalvarEdicaoListener` · `getIdEmEdicao()` |
| atualizar | `limparTabela()` · `adicionarTurma(id, nome, ano, turno, qtdAlunos)` · `selecionarTurma(id)` |
| | `mostrarAlunos(nomeTurma, List<String> nomes)` (use `nomeTurma = null` para limpar) · `limparFormulario()` |
| campos | `destacarCampo("nome" \| "ano" \| "turno")` |

### AlunoView (UC003, UC005)
| Tipo | Método |
|---|---|
| ler | `getNomeAluno()`, `getMatricula()`, `getIdTurma()`, `isDistorcao()` |
| | `getTextoPesquisa()` (nome ou matrícula), `getIdTurmaFiltro()` *(-1 = todas)*, `getIdAlunoSelecionado()` |
| ouvir | `addCadastrarListener` · `addExcluirListener` · `addAlunoSelecionadoListener` |
| editar | `addEditarListener` → chamar `editarAluno(id, nome, matricula, idTurma, distorcao)` · `addSalvarEdicaoListener` · `getIdEmEdicao()` |
| | `addPesquisaListener`: dispara enquanto o usuário digita na pesquisa e ao trocar o filtro de turma |
| atualizar | `carregarTurmas(List<Opcao>)`: preenche o formulário e o filtro (o filtro ganha "Todas as turmas") |
| | `limparTabela()` · `adicionarAluno(id, nome, turma, matricula, distorcao)` · `setTotal(encontrados, total)` · `selecionarAluno(id)` |
| | `mostrarFicha(nome, info, List<String> disciplinas, List<Double> medias, List<String> situacoes)` · `esconderFicha()` |
| | `limparFormulario()` |
| campos | `destacarCampo("nome" \| "matricula" \| "turma")` |

### DisciplinaView (UC006, UC007, UC008)
| Tipo | Método |
|---|---|
| ler | `getNomeDisciplina()`, `getCargaHoraria()` *(String)*, `getRegra()` *(`DisciplinaView.MEDIA_SIMPLES` ou `MEDIA_PONDERADA`)* |
| | `getIdDisciplinaSelecionada()`, `getTurmasMarcadas()` *(List de ids)* |
| ouvir | `addCadastrarListener` · `addDisciplinaSelecionadaListener` · `addSalvarTurmasListener` · `addExcluirListener` |
| editar | `addEditarListener` → chamar `editarDisciplina(id, nome, cargaHoraria, regra)` · `addSalvarEdicaoListener` · `getIdEmEdicao()` |
| atualizar | `carregarTurmas(List<Opcao>)`: caixinhas de turmas |
| | `editarTurmasDe(nomeDisciplina, List<Integer> idsTurmas)`: marca as turmas da disciplina clicada (`null` desliga a caixa) |
| | `limparTabela()` · `adicionarDisciplina(id, nome, carga, regra, turmasTexto, qtdAtividades)` · `selecionarDisciplina(id)` |
| | `carregarRegras(nomes, explicacoes)`: opcional; já vem com as duas regras do diagrama · `limparFormulario()` |
| campos | `destacarCampo("nome" \| "carga" \| "regra")` |

### AtividadeView (UC009, UC011, UC014, UC015)
| Tipo | Método |
|---|---|
| ler | `getIdDisciplina()`, `getTitulo()`, `getTipo()`, `getValor()` *(String, pode ter vírgula)* |
| | `getAplicacao()`, `getPrazo()` *(String "dd/mm/aaaa")*, `getDescricao()`, `getTurmasMarcadas()`, `getIdAtividadeSelecionada()` |
| ouvir | `addCriarListener` · `addExcluirListener` · `addDisciplinaAlteradaListener` · `addDetalhesListener` (duplo clique) |
| editar | `addEditarListener` → chamar `editarAtividade(id, idDisciplina, titulo, tipo, valor, "dd/mm/aaaa", "dd/mm/aaaa", descricao, idsTurmas)` · `addSalvarEdicaoListener` · `getIdEmEdicao()` |
| atualizar | `carregarDisciplinas(List<Opcao>)` · `carregarTurmas(List<Opcao>)`: **só as turmas da disciplina escolhida** |
| | `setNomeDisciplina(nome)` · `limparTabela()` · `adicionarAtividade(id, titulo, tipo, prazo, valor, notas, situacao)` |
| | exemplo: `adicionarAtividade(3, "Trabalho", "Trabalho", "26/11/2026", "5", "0/7", "Aberta")` |
| | `setSubtituloTabela(txt)` · `mostrarDetalhes(titulo, tipo, situacao, disciplina, turmas, aplicacao, prazo, valor, criterios, notasLancadas, totalAlunos, descricao)` · `limparFormulario()` |
| | `carregarTipos(List<String>)`: o Controller manda os tipos do enum `TipoAtividade` (Prova, Seminário, Exercício, Trabalho, como no diagrama de classes) |
| critérios | `getCriteriosDescricoes()` *(List<String>)* · `getCriteriosPontos()` *(List<String>, pode ter vírgula)*: listas vazias = **nota única** |
| | ao editar, depois de `editarAtividade(...)`: `setCriterios(descricoes, pontos)` (listas vazias se for nota única) |
| campos | `destacarCampo("disciplina" \| "titulo" \| "tipo" \| "aplicacao" \| "prazo" \| "valor" \| "descricao" \| "turmas" \| "criterios")` |

**Critérios de avaliação** (pedido do professor): no formulário há o bloco "Critérios de avaliação (opcional)".
O professor digita o critério e os pontos e clica em **+** (ou ENTER). Embaixo aparece o total, verde quando
fecha o valor da atividade. Sem critérios, a atividade recebe uma nota só, como antes. Quem confere as regras
(soma = valor, não mudar critérios depois de lançar notas) é o back-end.

### NotaView (UC010)
Fluxo da tela: escolher disciplina → atividade → clicar no aluno → digitar a nota → ENTER.
| Tipo | Método |
|---|---|
| ler | `getIdDisciplina()`, `getIdAtividade()`, `getIdTurma()` *(-1 = todas)*, `getIdAlunoSelecionado()`, `getNotasDigitadas()` *(uma String por critério; vazio = sem nota)* |
| | `getNotasDigitadas()` *(List<String>)*: uma nota por critério, na ordem dos critérios (nota única = lista com 1 item); campo em branco = aquele critério fica sem nota |
| ouvir | `addDisciplinaAlteradaListener` → recarregar atividades · `addAtividadeAlteradaListener` → recarregar turmas e alunos |
| | `addTurmaAlteradaListener` → recarregar alunos · `addAlunoSelecionadoListener` → chamar `mostrarAluno(...)` |
| | `addSalvarNotaListener` (botão e ENTER) · `addApagarNotaListener` ("Deixar sem nota") |
| atualizar | `carregarDisciplinas` · `carregarAtividades` · `carregarTurmas` (a tela acrescenta "Todas as turmas") |
| | `limparTabela()` · `adicionarAluno(id, nome, turma, nota, aproveitamento)`: nota `String` ou `null`, aproveitamento 0–10 ou `null` |
| | `setTituloTabela(titulo, subtitulo)` · `setContador(comNota, total)` · `setMensagemVazia(msg)` |
| | `mostrarAluno(nome, turma, notaAtual, valorMaximo)` · `esconderAluno(msg)` |
| | `mostrarAluno(nome, turma, notaAtual, valorMaximo, criterios, maximos, notasAtuais)`: um campo por critério (com 1 critério fica igual à nota única) |
| | depois de salvar: `atualizarLinha(idAluno, nota, aproveitamento)` e `selecionarProximo()` (devolve `false` no último) |
| | `selecionarAluno(idAluno)`: seleciona um aluno na tabela (ex.: voltar a ele depois de recarregar) |
| | `selecionarAtividade(idDisciplina, idAtividade)`: abre a tela já na atividade (depois de criar uma atividade, UC009 passo 11) |
| campos | `destacarCampo("nota")`: nota inválida · `destacarCampo("criterio0")`, `"criterio1"`...: nota inválida naquele critério |

### MediaView (UC012, UC013)
| Tipo | Método |
|---|---|
| ler | `getIdTurma()`, `getIdDisciplina()` |
| ouvir | `addTurmaAlteradaListener` → carregar as disciplinas da turma · `addDisciplinaAlteradaListener` → mostrar as médias |
| atualizar | `carregarTurmas` · `carregarDisciplinas` · `setRegra(texto)` |
| | `setResumo(mediaTurma, aprovados, recuperacao, reprovados, semNotas)` (mediaTurma `null` = sem notas) |
| | `limparTabela()` · `adicionarAluno(nome, media, situacao, "2 de 3")` |

### DesempenhoView (UC016)
| Tipo | Método |
|---|---|
| ler | `getIdTurma()`, `getIdDisciplina()`, `getIdAluno()` *(-1 = turma inteira)*, `getObservacao()` |
| ouvir | `addTurmaAlteradaListener` · `addDisciplinaAlteradaListener` · `addRegistrarListener` |
| atualizar | `carregarTurmas` · `carregarDisciplinas` · `carregarAlunos(List<Opcao>)`: a observação é sempre de um aluno (diagrama de classes) |
| | `setGrafico(List<String> atividades, List<Double> medias, resumo)` |
| | `limparHistorico()` · `adicionarObservacao("dd/mm/aaaa", sobre, texto)` · `limparObservacao()` |
| campos | `destacarCampo("turma" \| "aluno" \| "observacao")` |

### RelatorioView (relatórios por turma, aluno e disciplina)
Pedido do professor. "Gerar relatório" também grava a data na tabela `RelatorioGeral`.
| Tipo | Método |
|---|---|
| ler | `getTipo()` → `RelatorioView.POR_TURMA` \| `POR_ALUNO` \| `POR_DISCIPLINA` |
| | `getIdTurma()`, `getIdAluno()`, `getIdDisciplina()`, `getIdTurmaDaDisciplina()` *(-1 = todas)*, `getIdDisciplinaDoBoletim()` |
| ouvir | `addGerarListener` · `addSalvarListener` · `addTipoAlteradoListener` · `addDisciplinaAlteradaListener` → recarregar as turmas da disciplina |
| | `addDisciplinaDoBoletimListener`: clique numa disciplina do boletim → mostrar as notas dela |
| filtros | `carregarTurmas` · `carregarAlunos` · `carregarDisciplinas` · `carregarTurmasDaDisciplina` (a tela acrescenta "Todas as turmas") |
| resumo | `limparResumo(subtitulo)` · `adicionarResumo(rotulo, valor, tipo)` com tipo `RESUMO_MEDIA`, `RESUMO_APROVADOS`, `RESUMO_RECUPERACAO`, `RESUMO_REPROVADOS` ou `RESUMO_PENDENTE` |
| geral | `limparRelatorio(mensagem)` · `setContagem("28 aluno(s)")` |
| por turma | `mostrarRelatorioTurma(titulo, subtitulo, List<String> disciplinas)` · `adicionarAlunoTurma(nome, List<Double> medias, mediaGeral, situacao)` |
| por aluno | `mostrarBoletim(titulo, subtitulo)` · `adicionarDisciplinaBoletim(idDisciplina, disciplina, "2 de 3", media, situacao)` · `selecionarDisciplinaDoBoletim(id)` |
| | `mostrarNotasDoBoletim(titulo)` · `adicionarNotaBoletim(atividade, "dd/mm/aaaa", "6 de 10", "Conteúdo 3 · Organização 2")` |
| por disciplina | `mostrarRelatorioDisciplina(titulo, subtitulo)` · `adicionarTurmaDisciplina(turma, alunos, media, aprovados, recuperacao, reprovados)` |
| | `mostrarAtividadesDaDisciplina(titulo)` · `adicionarAtividadeDisciplina(atividade, valor, criterios, media)` |
| salvar arquivo | `escolherArquivo(nomeSugerido)` → `File` com ".txt" (ou `null` se cancelou) · `getTextoDoRelatorio()` → o relatório da tela em texto (resumo e tabelas alinhadas). Quem grava é o Controller (`Files.writeString`, UTF-8) |

Médias de 0 a 10 vão como `Double` (`null` = sem nota). A cor (verde, amarelo, vermelho) é a da situação: ≥ 7, ≥ 5, < 5.

---

## Telas responsivas

As telas se ajustam sozinhas ao tamanho da janela; o back-end não precisa fazer nada:
- janela com menos de 1100 px de largura: o menu lateral mostra só os ícones (o nome aparece ao passar o mouse);
- janela estreita: formulário e tabela, que ficam lado a lado, passam a ficar um embaixo do outro;
- cartões e filtros se reorganizam em 4, 2 ou 1 por linha;
- quando o conteúdo não cabe na altura, a página ganha rolagem;
- a janela principal abre num tamanho que cabe na tela de cada computador.

## Exemplo completo de um Controller

```java
package controller;

import model.SistemaModel;
import model.Turma;
import view.TurmaView;

public class TurmaController {
    private final SistemaModel model;
    private final TurmaView view;

    public TurmaController(SistemaModel model, TurmaView view) {
        this.model = model;
        this.view = view;
        view.addCadastrarListener(e -> cadastrar());          // 1. ouvir
        view.addEditarListener(e -> abrirEdicao());
        view.addSalvarEdicaoListener(e -> salvarEdicao());
    }

    private void abrirEdicao() {                              // "Editar" ou dois cliques na tabela
        Turma t = model.buscarTurma(view.getIdTurmaSelecionada());
        if (t == null) { view.mostrarInfo("Selecione uma turma."); return; }
        view.editarTurma(t.getId(), t.getNome(), t.getAno(), t.getTurno());
    }

    private void salvarEdicao() {                             // "Salvar alterações"
        int id = view.getIdEmEdicao();
        // ... validar como em cadastrar() e chamar model.alterarTurma(id, nome, ano, turno)
        view.mostrarSucesso("Turma alterada!");
        view.limparFormulario();                              // volta para o modo de cadastro
        atualizar();
    }

    public void atualizar() {                                 // chamado ao abrir a tela
        view.limparTabela();
        for (Turma t : model.getTurmas()) {
            view.adicionarTurma(t.getId(), t.getNome(), t.getAno(), t.getTurno(), t.getAlunos().size());
        }
    }

    private void cadastrar() {
        String nome = view.getNomeTurma();                    // 2. ler a tela
        if (nome.trim().isEmpty()) {
            view.mostrarErro("Informe o nome da turma.");    // 4. atualizar a tela (erro)
            view.destacarCampo("nome");
            return;
        }
        int ano;
        try {
            ano = Integer.parseInt(view.getAno().trim());
        } catch (NumberFormatException ex) {
            view.mostrarErro("O ano deve ser um número.");
            view.destacarCampo("ano");
            return;
        }
        boolean ok = model.cadastrarTurma(nome, ano, view.getTurno());   // 3. o Model decide
        if (!ok) {
            view.mostrarErro("Essa turma já existe.");
            view.destacarCampo("nome");
            return;
        }
        view.mostrarSucesso("Turma cadastrada!");            // 4. atualizar a tela (sucesso)
        view.limparFormulario();
        atualizar();
    }
}
```
Os nomes `model.getTurmas()`, `cadastrarTurma(...)` etc. são do back-end: podem ser diferentes.
O importante é chamar os métodos da View deste contrato.
