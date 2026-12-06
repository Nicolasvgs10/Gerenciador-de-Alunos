# Atualização para o Back-end e o Banco de Dados

Este documento cobre só o que afeta a estrutura de dados e a integração. A base de comparação é
o back-end e o banco V4 que a equipe entregou (`banco/gerenciaEDesempenhoDeAlunosV4.sql`).

## 0. Resumo

| Item | Situação |
|---|---|
| Estrutura do banco V4 (tabelas, colunas, tipos, FKs) | **não mudou**: não há DDL para rodar. A única alteração no script é um comentário (critério padrão "Envio") |
| Interface `model.Persistencia` | **mudou**: 3 assinaturas (atividade e notas por critério, em transação) |
| DAOs | `AtividadeDAO`, `NotaDAO` e `PersistenciaMySQL` reescritos nesses pontos |
| Model | critérios de avaliação reais, nota por critério, médias com 2 casas, validações de tamanho e de casas decimais |
| Telas novas | Relatórios (turma / aluno / disciplina, com "Salvar arquivo" em .txt) e "Criar conta" no login |
| **Ainda não testado no MySQL** | o SQL novo de `AtividadeDAO.inserir`, `AtividadeDAO.alterar` e `NotaDAO.salvarVarias` |

---

## 1. Alterações nas entidades e modelos

### 1.1 Entidades (model ↔ tabela)

| Entidade / tabela | O que mudou | Impacto no banco |
|---|---|---|
| `CriterioAvaliacao` / `CriterioAvaliacao` | A atividade passa a ter **1..N critérios de verdade**. Sem critérios, ela tem um critério padrão `"Envio"` com `notaMax = valorAtvd` ("nota única"). O nome antigo, `"Nota"`, continua aceito como padrão. | Nenhuma coluna nova. A regra **Σ `notaMax` = `Atividade.valorAtvd`** fica no Java (não dá para expressar como CHECK entre linhas). |
| `Nota` / `nota` | Uma nota por **aluno × critério** (já era o `uq_nota_aluno_criterio`). A nota da atividade é a **soma** dos critérios e só existe quando **todos** os critérios têm nota. | Nenhuma. A regra `valorNota <= notaMax` continua no Java. |
| `Atividade` / `Atividade` | Depois que a atividade tem notas, só o **nome** dos critérios pode mudar. Pontos e quantidade de critérios ficam travados. Sem notas, os critérios podem ser substituídos. | `UPDATE` em `descricaoCA` e `notaMax` por `idCriterio`, ou `DELETE` + `INSERT` dos critérios (ver 1.3). |
| `Aluno` / `Aluno` | A matrícula passa a ser validada: `^\d{4,12}$` no cadastro e na edição. Ao carregar do banco, esse formato não é exigido, para um aluno antigo não travar o login. | `matricula VARCHAR(20)` comporta. Continua `UNIQUE` **global** (não por professor). |
| `UserProfessor` / `user_Professor` | O cadastro agora vem da tela (UC001). Usuário com até 50 caracteres; senha com pelo menos 4. | Nenhum. A senha continua em **texto puro** (ver 5). |
| `RelatorioGeral` / `RelatorioGeral` | Só guarda `dataGeracao`. "Gerar relatório" faz `INSERT`. As consultas (boletim, médias) **não** alteram mais a data. | Nenhum. |
| `Observacao` / `ObservacaoAluno` | Sempre de um aluno. A opção "Turma inteira" saiu da tela. | Nenhum. |

Nenhuma entidade, atributo ou relacionamento foi **removido**.

### 1.2 Limites que o model valida antes de gravar (iguais ao V4)

| Campo | Regra no Java | Coluna |
|---|---|---|
| `Turma.nome`, `Disciplina.nomeDisciplina` | 1–45 caracteres | `VARCHAR(45)` |
| `Atividade.titulo` | 1–100 | `VARCHAR(100)` |
| `Aluno.nomeAluno`, `CriterioAvaliacao.descricaoCA` | 1–200 | `VARCHAR(200)` |
| `UserProfessor.usuario` | 1–50 | `VARCHAR(50)` |
| `valorAtvd` | 0,01–100 e no máximo 2 casas | `DECIMAL(5,2)` + `ck_atividade_valor` |
| `notaMax`, `valorNota` | > 0 (critério), 0..`notaMax` (nota), no máximo 2 casas | `DECIMAL(5,2)` |
| `cargaHoraria` | 1–2000 | `ck_disciplina_carga` |

Qualquer mudança de tamanho ou de tipo no banco precisa ser repetida em `Validar.texto(...)` / `Validar.duasCasas(...)`
nas classes do model.

### 1.3 Contrato `model.Persistencia` (o que o DAO precisa implementar)

| Antes | Agora | Transação |
|---|---|---|
| `IdsAtividade(int idAtividade, int idCriterio)` | `IdsAtividade(int idAtividade, List<Integer> idsCriterios)`: ids na **mesma ordem** das listas enviadas | — |
| `inserirAtividade(..., String descricaoCriterio, double notaMaxCriterio)` | `inserirAtividade(..., List<String> descricoesCriterios, List<Double> notasMax)` | `Atividade` + `Atividade_Turma` + **todos** os `CriterioAvaliacao` em **uma** transação |
| `void alterarAtividade(..., int idCriterioPrincipal, double notaMax)` | `List<Integer> alterarAtividade(..., boolean substituirCriterios, List<Integer> idsCriterios, List<String> descricoes, List<Double> notasMax)` | uma transação. `substituirCriterios = true`: `DELETE` nos critérios e `INSERT` dos novos (só acontece quando não há notas). `false`: `UPDATE descricaoCA, notaMax WHERE idCriterio = ?`. Devolve os ids finais. |
| `void salvarNota(idAluno, idCriterio, valor, data)` | `void salvarNotas(int idAluno, List<Integer> idsCriterios, List<Double> valores, LocalDate data)` | uma transação. `valor == null` → `DELETE`; senão `INSERT ... ON DUPLICATE KEY UPDATE` |
| — | `inserirCriterio(idAtividade, descricao, notaMax)` (mantido) | usado só ao carregar, para atividade antiga sem nenhum critério |
| — | `apagarNotas(idAluno, idAtividade)` (mantido) | "Deixar sem nota": apaga todas as notas do aluno na atividade |

Os demais métodos (`carregar`, CRUD de turma, aluno e disciplina, observação, relatório) não mudaram.

Implementação de referência: `dao/AtividadeDAO.java` (`inserir`, `alterar`, `gravarCriterios`) e
`dao/NotaDAO.java` (`salvarVarias`), usando `DaoBase.transacao(...)`.

### 1.4 Valores de ENUM repetidos no código

Se alguma ENUM do banco mudar, estes pontos mudam junto:

| ENUM no banco | Java |
|---|---|
| `Turma.turno ('Manhã','Tarde','Noite')` | `view/TurmaView.java` (opções do JRadioButton), gravado como texto |
| `Atividade.tipoAtvd ('PROVA','SEMINARIO','EXERCICIO','TRABALHO')` | `model/TipoAtividade.java` (gravado por `name()`) e `view/AtividadeView.TIPOS_PADRAO` |
| `Disciplina.regraCalculo ('MEDIA_SIMPLES','MEDIA_PONDERADA')` | `model/MetodoCalculo.java` (gravado por `name()`) |

---

## 2. Regras de negócio e cálculos

**Nada calculado é gravado.** Médias, situação e resumos são calculados no Java a partir de `nota` e
`CriterioAvaliacao` (o `RelatorioGeral` só guarda a data). Se o back-end quiser mover algum cálculo para SQL
(VIEW ou consulta), precisa reproduzir **exatamente** as regras abaixo.

### 2.1 Nota da atividade

```
notaAtividade(aluno, atv) = Σ valorNota dos critérios de atv     se TODOS os critérios têm nota
                          = null ("parcial" ou "sem nota")       caso contrário
```
Uma atividade com nota `null` **não entra** em nenhuma média.

### 2.2 Média do aluno na disciplina (`Disciplina.calcularMedia`)

Entram só as atividades da disciplina aplicadas à turma do aluno e com nota completa. Cada par é `(nota, valorAtvd)`.

| `regraCalculo` | Fórmula (0 a 10) |
|---|---|
| `MEDIA_SIMPLES` | `média( nota / valorAtvd × 10 )` |
| `MEDIA_PONDERADA` | `Σ nota / Σ valorAtvd × 10` |

- Nenhum par → `null` (situação "Sem notas").
- **Arredondamento (RNF07):** `Math.round(media * 100) / 100.0` (meio para cima, 2 casas), aplicado **antes**
  de decidir a situação.

### 2.3 Situação (`RelatorioGeral.situacao`)

| Média | Texto exato |
|---|---|
| `null` | `"Sem notas"` |
| `>= 7` | `"Aprovado"` |
| `>= 5` | `"Recuperação"` |
| `< 5` | `"Reprovado"` |

### 2.4 Agregados usados nas telas (todos arredondados em 2 casas)

| Valor | Definição | Tela |
|---|---|---|
| Média geral do aluno | média aritmética das médias do aluno nas disciplinas da turma (ignora `null`) | Relatórios (turma e aluno), ficha do aluno |
| Resumo (média, aprovados, recuperação, reprovados, sem notas) | sobre a lista de médias do recorte | Médias, Relatórios |
| Média geral da turma | média de todas as médias aluno × disciplina da turma | gráfico do Início |
| Média da atividade | média de `nota / valorAtvd × 10` dos alunos com nota completa | Desempenho, Relatórios (disciplina) |

### 2.5 Formato dos dados entre tela e model

- Números chegam como `String` com vírgula ou ponto (`Formato.lerNumero`). As médias vão para a tela como
  `Double` (`null` = sem nota) e são exibidas em pt-BR com 2 casas.
- Datas: `dd/MM/aaaa` na tela, `LocalDate` no model, `DATE` no banco.
- Notas por critério: a tela manda uma `String` por critério, na ordem de `Atividade.getCriterios()`.
  Vazio = `null` = apagar a nota daquele critério.
- Erros: o model lança `RegraNegocioException(mensagem, campo)`. Erros de SQL viram `ErroBancoException`
  (subclasse), com mensagem em português (`DaoBase.traduzir`).

### 2.6 Filtros dos relatórios

| Relatório | Filtro | Recorte |
|---|---|---|
| Por turma | `idTurma` | alunos da turma × disciplinas da turma |
| Por aluno (boletim) | `idAluno` | disciplinas da turma do aluno. Detalhe: notas por atividade e por critério de uma disciplina |
| Por disciplina | `idDisciplina` + `idTurma` (`-1` = todas) | turmas que têm a disciplina. Detalhe: média por atividade |

"Gerar relatório" → `INSERT INTO RelatorioGeral (dataGeracao, idProfessor)`.
"Salvar arquivo" → gera um `.txt` local. **Não acessa o banco.**

---

## 3. Pontos de integração (mocks e stubs)

As telas não têm dados fixos. Tudo vem do model, que carrega do banco no login. Os pontos simulados são estes:

| Onde | O que é | Ação para produção |
|---|---|---|
| `src/Main.java`, linhas 33–35 | cria o professor `jorge / 1234` e chama `DadosExemplo.carregar(prof)` se ele não existir | **remover** o bloco |
| `src/Main.java`, linha 43 | dica "Teste: usuário jorge · senha 1234" na tela de login | trocar por `null` ou outro texto |
| `src/model/DadosExemplo.java` | turmas, alunos, disciplinas, atividades e notas de exemplo, gravadas pelo próprio model (passam pelo banco) | **apagar** a classe depois de remover a chamada no `Main` |
| `src/model/Persistencia.java`, linhas 102–149 (`Persistencia.MEMORIA`) | stub que não grava nada e gera ids com um contador | **manter**: é o modo sem banco. Toda mudança na interface precisa ser repetida aqui |
| `src/Main.java`, `conectarAoBanco()` | se o MySQL falhar, avisa e abre com `Persistencia.MEMORIA` | decidir: manter o fallback ou encerrar o sistema com erro |
| `src/model/UserProfessor.java`, linhas 121–127 | ao carregar, uma atividade sem critério ganha o critério `"Envio"` (com `INSERT`) | **manter**: compatibilidade com dados antigos |
| `banco.properties` | URL, usuário e senha do MySQL (`root` sem senha) | ajustar por ambiente |

Removido nesta versão: `src/demo/DemonstracaoTelas.java`, que tinha as telas com dados fictícios.

---

## 4. Requisitos de consulta

### 4.1 Como funciona hoje

No login, `PersistenciaMySQL.carregar(idProfessor)` faz **10 SELECTs**: turmas, alunos, disciplinas,
`Turma_Disciplina`, atividades, `Atividade_Turma`, critérios, notas, observações e relatórios, todos filtrados
pelo professor. O model monta os objetos, e **todos os filtros das telas rodam em memória**.

Para manter essa arquitetura, basta que essas 10 consultas devolvam os dados completos do professor,
**ordenados por id** (os records `Persistencia.Linha*`).

### 4.2 Buscas que as telas fazem (para quem quiser levar alguma ao SQL)

| Tela | Busca | Método no model | SQL equivalente (resumo) |
|---|---|---|---|
| Início | atividades em aberto por prazo | `getAtividadesAbertas()` | `Atividade WHERE prazo >= CURDATE() ORDER BY prazo` (índice `idx_atividade_prazo`) |
| Início | média geral por turma | `RelatorioGeral.mediaGeralDaTurma(t)` | cálculo 2.4 |
| Alunos | pesquisa por nome **ou** matrícula (contém), filtro opcional por turma | `pesquisarAlunos(texto, idTurma)` | `Aluno WHERE (nomeAluno LIKE ? OR matricula LIKE ?) AND (? = -1 OR idTurma = ?)` |
| Turmas | alunos da turma | `Turma.consultarAlunos()` | `Aluno WHERE idTurma = ? ORDER BY idAluno` |
| Disciplinas | turmas da disciplina | `Disciplina.getTurmas()` | `Turma_Disciplina WHERE idDisciplina = ?` |
| Atividades | atividades por disciplina (+ filtro de turma) | `Disciplina.getAtividadesDa(turma)` | `Atividade a JOIN Atividade_Turma t WHERE a.idDisciplina = ? AND t.idTurma = ?` |
| Atividades / Notas | critérios da atividade, na ordem | `Atividade.getCriterios()` | `CriterioAvaliacao WHERE idAtividade = ? ORDER BY idCriterio` |
| Notas | alunos da atividade (filtro de turma) com nota por critério | `Atividade.getAlunos(turma)`, `Aluno.getNotaNoCriterio(c)` | `Aluno JOIN Atividade_Turma LEFT JOIN nota` por `idCriterio` |
| Médias | média de cada aluno da turma na disciplina | `RelatorioGeral.consultarMedias(t, d)` | cálculo 2.2 |
| Desempenho | média por atividade (turma × disciplina) | `RelatorioGeral.mediasPorAtividade(t, d)` | cálculo 2.4 |
| Desempenho | observações dos alunos da turma | `getObservacoesDa(turma)` | `ObservacaoAluno o JOIN Aluno a WHERE a.idTurma = ? ORDER BY dataObs` |
| Relatórios | ver 2.6 | `RelatorioController` | cálculos 2.2–2.4 |

Os índices do V4 já cobrem essas buscas. Não falta nenhum.

### 4.3 Escritas

| Operação | Tabelas | Transação |
|---|---|---|
| Criar atividade | `Atividade`, `Atividade_Turma`, `CriterioAvaliacao` | sim |
| Alterar atividade | as mesmas (+ `nota` via CASCADE, se os critérios forem substituídos) | sim |
| Lançar / corrigir / apagar notas de um aluno | `nota` | sim |
| Definir turmas da disciplina | `Turma_Disciplina` | sim |
| Demais CRUDs | uma tabela cada | não precisa |

---

## 5. Decisões pendentes para o back-end / BD (não implementadas)

| Item | Proposta | Impacto |
|---|---|---|
| Senha em texto puro (RNF04) | guardar hash SHA-256 (`MessageDigest`); `senhaProfessor VARCHAR(255)` já comporta | os professores já gravados precisam redefinir a senha. Mexe em `SistemaModel.entrar`, `UserProfessor.autenticar` e `alterarSenha` |
| Tipo "Recuperação" (minimundo) | `ALTER TABLE Atividade MODIFY tipoAtvd ENUM('PROVA','SEMINARIO','EXERCICIO','TRABALHO','RECUPERACAO') NOT NULL;` + `RECUPERACAO("Recuperação")` em `TipoAtividade` + `AtividadeView.TIPOS_PADRAO` | só acréscimo |
| Matrícula `UNIQUE` global | manter (matrícula é da escola) ou mudar para única por professor | hoje dois professores não conseguem cadastrar a mesma matrícula |
| Σ critérios = valor e nota ≤ `notaMax` | ficam no Java. Opcional: trigger `BEFORE INSERT/UPDATE` em `nota` | defesa extra para quem acessa o banco direto |
| Teste no MySQL | rodar: criar atividade com 3 critérios → editar o nome de um critério → lançar notas parciais e completas → apagar | valida `AtividadeDAO` e `NotaDAO` |

Divergências entre a documentação V1.3 e a modelagem (ER desatualizado, métodos novos no diagrama de classes,
tipos de atividade no RF11/UC011): ver o `REVISAO.md`, seção 2.
