# Back-end (Model + Controller)

Rodar: classe `Main` → login **jorge / 1234** (já vem com dados de exemplo).
Para começar vazio, apague a linha `DadosExemplo.carregar(prof);` do `Main`.

- `model/`: as classes do diagrama e as regras de negócio. Não usa Swing nem SQL.
- `dao/`: acesso ao MySQL (JDBC). Um DAO por tabela.
- `controller/`: um Controller por tela, mais o `LoginController` e o `PrincipalController` (menu).

---

# Banco de dados (MySQL)

## Primeira vez

1. **Criar o banco:** no MySQL Workbench, abra um dos scripts da pasta `banco/` e execute (⚡).
   Precisa do MySQL 8.0.16 ou mais novo. Os dois criam o schema gerencia_alunos (e apagam um que já exista):
   - `gerencia_alunos_com_dados.sql`: estrutura V4 **com os dados** já cadastrados (turmas, alunos, notas...).
   - `gerenciaEDesempenhoDeAlunosV4.sql`: só a estrutura, com o banco vazio.
2. **Driver:** o `mysql-connector-j-9.1.0.jar` já está na pasta `lib/`. O IntelliJ e o VS Code já leem essa pasta.
3. **Usuário e senha do MySQL:** edite o `banco.properties` (na pasta do projeto).
4. Rode o `Main`. Na primeira vez, o professor **jorge / 1234** é criado no banco com os dados de exemplo.

Se o MySQL estiver desligado, o driver faltar ou a senha estiver errada, o `Main` mostra o motivo
e abre o sistema **só na memória** (como antes).

## Como funciona

```
 Controller ──► UserProfessor (regras, objetos na memória) ──► Persistencia ──► dao.* ──► MySQL
```

- `model.Persistencia` é uma interface: o model só chama `inserirTurma(...)`, `salvarNotas(...)` etc.
  e não sabe que existe SQL. `Persistencia.MEMORIA` não grava nada; `dao.PersistenciaMySQL` grava no banco.
- **Login:** o `SistemaModel` busca o professor no banco e carrega tudo dele (turmas, alunos,
  disciplinas, atividades, notas, observações).
- **Cada alteração:** primeiro o model aplica as regras nos objetos; se passou, grava no banco na hora.
  Se uma regra barrar, nada é gravado.
- **Erro no banco:** vira `ErroBancoException` (filha de `RegraNegocioException`), então os Controllers
  mostram a mensagem na tela sem mudar nada neles. O professor é recarregado do banco, para a memória
  não ficar diferente do que está gravado.
- Os ids (`getId()`) agora são os do banco (AUTO_INCREMENT).
- Os enums são gravados pelo nome: `TipoAtividade.PROVA` → `'PROVA'`, `MetodoCalculo.MEDIA_SIMPLES` → `'MEDIA_SIMPLES'`.

| Tabela | DAO |
|---|---|
| user_Professor | `ProfessorDAO` |
| Turma | `TurmaDAO` |
| Aluno | `AlunoDAO` |
| Disciplina, Turma_Disciplina | `DisciplinaDAO` |
| Atividade, Atividade_Turma, CriterioAvaliacao | `AtividadeDAO` |
| nota | `NotaDAO` |
| ObservacaoAluno | `ObservacaoDAO` |
| RelatorioGeral | `RelatorioDAO` |

---

# O que mudar no diagrama (V3 → V4)

Isto é só o que **as telas obrigam**. O resto do código segue o V3:
- os nomes de classes, atributos e enums são os mesmos;
- `TipoAtividade` tem só os 4 tipos do diagrama;
- a observação é sempre sobre um aluno.

## 1. Atributos novos

| Classe | Acrescentar | Por quê |
|---|---|---|
| Turma | `- id : int` · `- nome : String` | a tela tem o campo "Nome da turma" (ex.: "1º Ano A") |
| Aluno | `- id : int` · `- matricula : String` | a tela tem o campo "Nº de matrícula" e pesquisa por ele |
| Disciplina | `- id : int` | combos e tabelas identificam cada registro pelo id |
| Atividade | `- id : int` · `- titulo : String` | o formulário tem "Título" separado de "Descrição" |

Os atributos que já estavam no V3 continuam iguais.

## 2. Associações novas ou alteradas

| Mudança | Por quê |
|---|---|
| **Nova:** `Atividade 0..* —— 1..* Turma` | o formulário de atividade pede "Turmas que farão a atividade" |
| **Nova:** `UserProfessor 1 ◇—— 0..* Disciplina` | a disciplina é cadastrada antes de ganhar turmas, então alguém precisa guardá-la |
| **Multiplicidade:** `UserProfessor —— Turma`: de `1..*` para `0..*` | o professor começa sem turmas |
| **Multiplicidade:** `Turma —— Disciplina`: lado da Turma de `1..*` para `0..*` | a disciplina é cadastrada primeiro e as turmas são marcadas depois |

## 3. Métodos novos (os do V3 continuam)

| Classe | Acrescentar |
|---|---|
| UserProfessor | `+ autenticar(usuario, senha) : boolean` · `+ alterarSenha(atual, nova) : void` |
| | `+ alterarTurma(...) : void` · `+ excluirTurma(id) : void` |
| | `+ alterarAluno(...) : void` · `+ excluirAluno(id) : void` · `+ pesquisarAlunos(texto, idTurma) : List<Aluno>` |
| | `+ alterarDisciplina(...) : void` · `+ excluirDisciplina(id) : void` · `+ definirTurmasDaDisciplina(id, idsTurmas) : void` |
| | `+ alterarAtividade(...) : void` · `+ excluirAtividade(id) : void` |
| | `+ lancarNota(idAtividade, idAluno, valor) : Nota` · `+ lancarNotas(idAtividade, idAluno, valores) : void` · `+ apagarNota(idAtividade, idAluno) : void` |
| | `+ registrarObservacao(idAluno, texto) : Observacao` · `+ gerarRelatorio() : RelatorioGeral` |
| Disciplina | `+ calcularMedia(aluno) : Double` |
| Atividade | `+ isEncerrada() : boolean` |
| Aluno | `+ getNotaNaAtividade(atividade) : Double` |
| RelatorioGeral | `+ situacao(media) : String` · `+ mediasPorAtividade(turma, disciplina)` · `+ mediaGeralDaTurma(turma) : Double` |
| | `+ mediaGeralDoAluno(aluno) : Double` · `+ gerarResumoGeralTurma(turma) : Resumo` · `+ gerarResumoDisciplina(disciplina, turma) : Resumo` · `+ mediaDaAtividade(atividade, turma) : Double` |
| MetodoCalculo | `+ calcular(notas) : double` (o `mediaSimples()` e o `mediaPonderada()` do V3 continuam) |

Os métodos do V3 ganharam parâmetros e retorno. Por exemplo, o V3 tem `consultarMedias() : void`
e o código tem `consultarMedias(turma, disciplina) : Map<Aluno, Double>`. No V4, vale escrever
assim, para mostrar o que cada método recebe e devolve.

Getters, setters e métodos de busca (`buscarTurma(id)` etc.) não costumam aparecer no diagrama.

## 4. Classes novas

| Classe | O que é | Entra no diagrama? |
|---|---|---|
| `SistemaModel` | guarda os professores e quem está logado (`entrar`, `sair`) · `SistemaModel 1 ◇—— 1..* UserProfessor` | **sim**: é o ponto de entrada do login |
| `RegraNegocioException` | erro com a mensagem e o nome do campo errado | opcional (classe técnica) |
| `Formato`, `Validar`, `DadosExemplo` | conversão de texto, validação e dados de teste | normalmente não (são utilitárias) |
| Controllers | ligação entre tela e model | não entram no diagrama de classes de domínio. Se o professor pedir, vão num diagrama MVC separado |

---

## Regras implementadas

- Turma: nome e ano não podem se repetir. Só pode ser excluída se estiver sem alunos e sem atividades.
- Professor (UC001): usuário único (até 50 letras) e senha com pelo menos 4 caracteres. A conta pode ser criada na tela de login.
- Aluno: a matrícula é única e tem só números, de 4 a 12 dígitos. Ao excluir, as notas e as observações dele também são apagadas.
- Tamanhos iguais aos do banco V4: turma e disciplina até 45 letras, título da atividade até 100, aluno e critério até 200.
- Disciplina (RN005): com atividades, não pode ser excluída. Uma turma que tem atividade da disciplina não pode ser desmarcada.
- Atividade (RN002):
  - todos os campos são obrigatórios e o prazo não pode ser antes da aplicação;
  - só pode ter turmas que têm a disciplina;
  - o valor não pode ficar menor que uma nota já lançada.
- Critérios de avaliação (pedido do professor):
  - a atividade pode ter vários critérios (ex.: Conteúdo 4 + Organização 3 + Apresentação 3);
  - a soma dos pontos dos critérios tem que ser igual ao valor da atividade;
  - sem critérios, a atividade tem o critério padrão "Envio", que vale o valor inteiro ("nota única"), como no minimundo do doc. V1.3 (o nome antigo, "Nota", ainda é aceito);
  - a nota de cada critério pode ser lançada, alterada ou apagada sozinha (`lancarNotas` com `null` = critério sem nota);
  - enquanto falta nota em algum critério, a nota é "parcial": `getNotaNaAtividade` devolve `null` e a atividade não entra na média;
  - depois que a atividade tem notas, só o nome dos critérios pode ser corrigido (pontos e quantidade, só apagando as notas antes).
- Nota: uma por critério, de 0 até os pontos do critério. A nota da atividade é a soma dos critérios.
- Notas, valores e pontos: no máximo 2 casas decimais (o banco guarda DECIMAL(5,2)).
- Média (RN004): calculada de 0 a 10 e arredondada em 2 casas decimais (RNF07); a situação usa o valor arredondado.
  - Simples: média dos aproveitamentos.
  - Ponderada: soma das notas ÷ soma dos valores × 10.
- Situação: Aprovado se a média for ≥ 7, Recuperação se for ≥ 5, Reprovado se for menor que 5.
- Os dados ficam no MySQL (veja "Banco de dados" no começo). Sem banco, ficam só na memória.
- Gravação transacional (RNF06): criar ou alterar uma atividade (com turmas e critérios) e lançar as notas
  de um aluno são gravados numa transação só. Se algo falhar, nada fica pela metade.

## Observações (UC016)

A observação é sempre sobre um aluno (diagrama de classes e modelo ER: Aluno 1 ◆ 0..* Observacao).
O "desempenho da turma" do UC016 é a tela Desempenho: o gráfico da turma e o histórico com as observações
de todos os alunos dela. A opção "Turma inteira", que o back-end recusava, foi tirada da tela.
