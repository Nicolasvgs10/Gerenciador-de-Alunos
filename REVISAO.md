# Revisão do projeto: documento V1.3 × código × banco V4

Revisei o código inteiro (model, dao, controller, view), o script `gerenciaEDesempenhoDeAlunosV4.sql` e o
documento de requisitos V1.3 (RFs, UCs, RNs, RNFs, diagrama de casos de uso, de classes, de atividades,
modelo ER e protótipo). Abaixo está tudo o que precisava de ajuste, por que, e o que foi feito.

- **Corrigido no código:** itens marcados com ✅.
- **Precisa mudar o documento** (o código já segue a modelagem mais recente): itens marcados com 📄.
- **Recomendação, não feita** (mudaria dados ou a modelagem): itens marcados com 💡.

A arquitetura não mudou: as telas continuam sem importar `model`, as regras ficam no `model`,
o SQL fica no `dao` e o banco V4 continua o mesmo (só um comentário do script mudou).

---

## 1. Funcionalidades desconectadas e fluxos que não faziam sentido

### 1.1 ✅ Não havia como o usuário se cadastrar (RF01 / UC001)
**Problema:** o RF01 e o UC001 dizem que o usuário "acessa a opção Cadastrar-se". O model já tinha
`SistemaModel.cadastrarProfessor`, mas nenhuma tela chamava: o único professor era o `jorge`, criado pelo `Main`.

**Correção:** a tela de login ganhou o modo **Criar conta** (usuário, senha, confirmar senha).
- `LoginView`: `setModoCadastro(boolean)`, `getConfirmacao()`, `addCadastrarListener(...)`, `voltarParaEntrar(usuario)`
  e o campo `"confirmar"` em `mostrarErro`.
- `LoginController.cadastrar()`: confere se as senhas são iguais, chama `model.cadastrarProfessor(...)`
  (FA01 dados inválidos e FA02 usuário repetido já vêm do model) e volta para "Entrar" com o usuário preenchido.

### 1.2 ✅ "Turma inteira" na tela de Desempenho sempre dava erro (UC016)
**Problema:** o campo "Sobre" oferecia "Turma inteira", mas o model recusa (observação sem aluno). Era uma opção
na tela que nunca funcionava.

**Por quê:** o diagrama de classes, o modelo ER e o minimundo dizem que a observação é **de um aluno**
(`Aluno 1 ◆ 0..* Observacao`); o banco só tem `ObservacaoAluno`.

**Correção:** `DesempenhoView.carregarAlunos` mostra só os alunos da turma (rótulo "Aluno").
O histórico da turma continua sendo a soma das observações dos alunos dela. Veja também o item 2.5.

### 1.3 ✅ UC009, passo 11: "o professor informa, se desejar, as notas dos alunos"
**Problema:** depois de criar uma atividade não havia caminho para lançar as notas; era preciso ir ao menu Notas
e escolher disciplina e atividade de novo.

**Correção:** ao criar a atividade, o sistema pergunta "Deseja lançar as notas agora?". Se sim, abre a tela
Notas já na atividade (FA03 continua: dá para lançar depois).
- `AtividadeController` recebe um `IntConsumer lancarNotas` (construtor novo; o antigo continua).
- `NotaController.abrirAtividade(id)` e `NotaView.selecionarAtividade(idDisciplina, idAtividade)`.
- `Pagina.perguntar(...)`: Sim/Não neutro (o `confirmar` tem ícone de aviso, para exclusões).

### 1.4 ✅ `criarCriterio()` nunca funcionava
**Problema:** `Atividade.criarCriterio` (do diagrama) e `UserProfessor.criarCriterio` só aceitavam um critério se
a soma não passasse do valor, mas toda atividade já nasce com o critério padrão valendo o valor inteiro.
Resultado: sempre dava erro, e o método não era usado por nenhuma tela.

**Correção:** `Atividade.criarCriterio(descricao, notaMax)` agora só **cria** o critério (é ele que a regra de
critérios usa); quem coloca na atividade é `trocarCriterios`, depois da conferência da soma.
O `UserProfessor.criarCriterio`, que não está no diagrama e não era usado, foi removido.

### 1.5 ✅ A tela listava 7 tipos de atividade, mas só 4 existem
**Problema:** `AtividadeView.TIPOS_PADRAO` tinha Prova, Atividade, Redação, Trabalho, Exercício, Seminário e
Recuperação; o enum `TipoAtividade` e o banco só têm 4.

**Correção:** a lista padrão da tela ficou igual ao enum (Prova, Seminário, Exercício, Trabalho). O Controller
continua carregando os tipos do enum. Sobre a diferença no documento, veja o item 2.4.

### 1.6 ✅ Regras da média escritas em dois lugares
**Problema:** os textos "Média simples/ponderada" e as explicações estavam fixos na `DisciplinaView`; se o enum
mudasse, a tela ficava diferente.

**Correção:** o `DisciplinaController` carrega as regras e explicações do enum `MetodoCalculo`
(`view.carregarRegras(...)`), como já era feito com os tipos de atividade.

---

## 2. Divergências entre o código e a documentação

### 2.1 ✅ RNF07: médias com 2 casas decimais
**Problema:** as médias apareciam com 1 casa (7,3) e a situação era decidida com o número sem arredondar.
Ex.: média 6,996 aparecia "7,0" e o aluno saía "Recuperação".

**Correção:**
- `MetodoCalculo.arredondar(media)`: arredonda em 2 casas. Usado em `Disciplina.calcularMedia` e em todas as
  médias do `RelatorioGeral` (resumo, média geral do aluno e da turma, média por atividade).
- Telas mostram 2 casas com vírgula: `Tema.media(valor)` e `ControllerBase.media(...)` (Médias, Alunos,
  Relatórios, gráficos e tabelas). Legenda de Médias: "Recuperação: de 5 a 6,99".

### 2.2 ✅ RNF06: gravação transacional sem perda de dados
**Problema:** algumas operações gravavam em várias etapas separadas. Se a 2ª falhasse, a 1ª já estava no banco:
- criar atividade com critérios: a atividade e o 1º critério numa transação, os outros critérios em outras;
- alterar atividade: dados, troca de critérios e nomes em chamadas separadas;
- lançar notas por critério: uma gravação por critério.

**Correção (interface `Persistencia` e DAOs):**
- `inserirAtividade(..., descricoesCriterios, notasMax)` grava atividade, turmas e **todos** os critérios numa
  transação e devolve `IdsAtividade(idAtividade, idsCriterios)`.
- `alterarAtividade(..., substituirCriterios, idsCriterios, descricoes, notasMax)`: dados, turmas e critérios numa
  transação (troca os critérios ou atualiza nome e nota máxima de cada um).
- `salvarNotas(idAluno, idsCriterios, valores, data)`: lança, corrige e apaga (valor `null`) as notas de um aluno
  numa transação (`NotaDAO.salvarVarias`).
- Saíram `substituirCriterios`, `renomearCriterio`, `apagarNotaDoCriterio` e `salvarNota`, que ficaram sem uso.

### 2.3 ✅ RF01 / UC001 Cadastrar Professor
Veja o item 1.1.

### 2.4 📄 Tipos de atividade: o documento se contradiz
- RF11 e UC011: prova, atividade, redação.
- Diagrama de classes (V1.3) e banco V4: prova, seminário, exercício, trabalho.
- Minimundo: exercícios, trabalhos, provas, seminários **e atividades de recuperação**.

O código segue o diagrama de classes (a modelagem corrigida na V1.3). **Ajuste no documento:** trocar os tipos do
RF11 e do UC011 pelos do diagrama.
💡 Se o grupo quiser "Recuperação", são três passos: `RECUPERACAO("Recuperação")` no enum `TipoAtividade`,
`ALTER TABLE Atividade MODIFY tipoAtvd ENUM('PROVA','SEMINARIO','EXERCICIO','TRABALHO','RECUPERACAO') NOT NULL;`
no banco, e o tipo no diagrama.

### 2.5 📄 UC016 "Registrar Desempenho da Turma" × observação do aluno
O UC016 fala em registro "associado à turma", mas o minimundo ("observações relacionadas à evolução de cada
aluno"), o diagrama de classes e o ER guardam a observação **por aluno**. O código segue a modelagem: a tela
Desempenho mostra o gráfico da turma e o histórico das observações dos alunos dela.
**Ajuste no documento:** no UC016, passo 5, "o professor escolhe o aluno e informa a observação"; pós-condição
"a observação fica associada ao aluno e aparece no histórico da turma dele".

### 2.6 📄 Modelo ER desatualizado em relação ao banco V4
| No ER | No banco V4 / diagrama de classes |
|---|---|
| `Disciplina.fCalcMedia` | `regraCalculo` (MEDIA_SIMPLES / MEDIA_PONDERADA) |
| `CriterioAvaliacao.QTDCriterios` | não existe (a quantidade é o número de critérios) |
| `Nota` ligada a `Atividade` | `Nota` ligada a `CriterioAvaliacao` (+ `dataLancamento`) |
| `GradeCurricular` com `cargaHoraria` | `Turma_Disciplina` sem atributos; `cargaHoraria` está em `Disciplina` |
| `Observacao.periodo (data, trimestre)` | só `dataObs` |
| sem `Turma.nome`, `Aluno.idAluno`, `Atividade_Turma`, professor dono de turma e disciplina | existem no V4 |

**Ajuste no documento:** refazer o ER a partir do script V4.

### 2.7 📄 Diagrama de classes: métodos que o código usa e o diagrama não mostra
| Classe | Acrescentar |
|---|---|
| UserProfessor | `+ cadastrarAtividade(..., criterios, pontos) : Atividade` · `+ alterarAtividade(..., criterios, pontos) : void` · `+ lancarNotas(idAtividade, idAluno, valores) : void` |
| Atividade | `+ temNotas() : boolean` · `+ isNotaUnica() : boolean` · `+ textoCriterios() : String` |
| Aluno | `+ getNotaNoCriterio(criterio) : Double` · `+ getSomaDasNotas(atividade) : Double` · `+ isNotaParcial(atividade) : boolean` |
| RelatorioGeral | `+ mediaGeralDoAluno(aluno) : Double` · `+ gerarResumoGeralTurma(turma) : Resumo` · `+ gerarResumoDisciplina(disciplina, turma) : Resumo` · `+ mediaDaAtividade(atividade, turma) : Double` |
| MetodoCalculo | `+ arredondar(media) : double` |
| CriterioAvaliacao | `PADRAO = "Envio"` (critério padrão do minimundo) |

### 2.8 📄 Diagrama de atividades
- A nota ao lado diz "o professor, sendo o único usuário, já foi previamente cadastrado": agora existe o
  "Criar conta" no login (RF01). Acrescentar o caminho **login → criar conta → login**.
- Falta a tela **Relatórios** (pedido do professor): menu → escolher tipo (turma/aluno/disciplina) → gerar.
- Em Notas: "selecionar atividade → selecionar aluno → informar a nota **de cada critério** → [válida] atualizar".

### 2.9 📄 Erros de texto no documento
- **UC002:** o fluxo principal foi copiado do UC001 ("acessa a opção Cadastrar-se... registra o professor").
  Deve ser: acessa Turmas → informa nome, ano e turno → sistema valida (nome e ano não se repetem) → registra.
- **UC003:** o nome está "Cadastrar Turmas"; deve ser "Cadastrar Aluno". O fluxo não cita matrícula nem distorção idade-série.
- **RF03** aparece duas vezes (uma grudada no RF02). **RF02** cita só o ano; o sistema também pede nome e turno.
- **Critérios de avaliação e Relatórios** não têm RF nem UC. Sugestão: **RF18** "Definir critérios de avaliação
  da atividade" (incluído no UC009 e no UC010) e **RF19 / UC018** "Gerar relatório por turma, aluno ou disciplina"
  (atende o RNF09).

### 2.10 💡 RNF04 Segurança: senha guardada em texto
A senha do professor fica no banco como foi digitada (a coluna já tem tamanho para um hash). Dá para guardar um
hash SHA-256 com `java.security.MessageDigest`, mas os professores já gravados precisariam trocar a senha.
Não fiz isso porque mudaria os dados existentes; fica como recomendação para o grupo decidir.

### 2.11 💡 "Ao longo do trimestre" (minimundo) e `periodo/trimestre` (ER)
Não existe trimestre no banco V4 nem no diagrama de classes; as observações e notas têm só a data.
Se o professor cobrar, o caminho é acrescentar a coluna e o atributo. Por ora, só o texto do documento precisa
ficar coerente com o banco.

---

## 3. Falhas de validação, bugs e dados que não transitavam bem entre as camadas

### 3.1 ✅ Textos maiores que as colunas do banco
**Problema:** o model aceitava qualquer tamanho; no modo memória funcionava e no MySQL dava "Erro no banco de
dados: Data too long" (mensagem genérica).
**Correção:** `Validar.texto(valor, max, ...)` com os tamanhos do V4: turma e disciplina 45, título 100,
nome do aluno e critério 200, usuário 50.

### 3.2 ✅ Mais de 2 casas decimais
**Problema:** notas, valores e pontos são `DECIMAL(5,2)` no banco. Uma nota 3,333 ficava 3,333 na memória e
3,33 no banco; ao reabrir o sistema, a média mudava.
**Correção:** `Validar.duasCasas(...)` em `Nota`, no valor da atividade e nos pontos dos critérios
("Use no máximo 2 casas decimais, ex.: 7,25.").

### 3.3 ✅ Matrícula: a tela prometia uma regra que ninguém conferia
**Problema:** a dica do campo diz "só números, de 4 a 12 dígitos", mas o model aceitava qualquer texto.
**Correção:** `Aluno.alterar` confere o formato no cadastro e na edição. Ao **carregar do banco** a regra não é
aplicada, para um aluno antigo não travar o login.

### 3.4 ✅ Operações gravadas pela metade
Veja o item 2.2 (RNF06).

### 3.5 ✅ Excluir atividade e "Deixar sem nota" sem tratamento de erro
**Problema:** `AtividadeController.excluir` e `NotaController.apagarNota` não tinham `try/catch`. Um erro de
banco virava exceção no console e a tela ficava desatualizada.
**Correção:** os dois mostram a mensagem com `view.mostrarErro(...)`, como os outros controllers.

### 3.6 ✅ Aviso ao excluir atividade ignorava notas parciais
**Problema:** a pergunta "As N nota(s) também serão apagadas" contava só alunos com todos os critérios lançados.
**Correção:** conta os alunos com qualquer nota na atividade (`Aluno.temAlgumaNotaNa`).

### 3.7 ✅ Consultar médias mudava a data do relatório
**Problema:** `RelatorioGeral.gerarBoletimAluno` e `consultarMedias` trocavam `dataGeracao` para hoje a cada
consulta (até ao abrir a ficha do aluno), sem gravar no banco: memória e banco ficavam com datas diferentes.
**Correção:** as consultas não mexem mais na data; quem registra um relatório novo é `gerarRelatorio()`
(botão "Gerar relatório").

### 3.8 ✅ Situação diferente do número mostrado
Veja o item 2.1.

### 3.9 ✅ Notas presas a critérios que foram trocados
**Problema:** um aluno transferido de turma continua com as notas antigas. Se a atividade da turma antiga tivesse
os critérios trocados, o banco apagava essas notas (CASCADE), mas a memória continuava com elas, e a soma
parcial aparecia errada.
**Correção:** ao trocar os critérios, `UserProfessor.alterarAtividade` tira da memória as notas antigas
daquela atividade, igual ao que o banco faz.

### 3.10 ✅ Nota inválida num critério alterava os outros na memória
**Problema:** em `lancarNotas`, a regra de casas decimais só era conferida dentro de `Nota.setValorNota`, depois de
os primeiros critérios já terem mudado. Um erro no 3º critério deixava o 1º e o 2º alterados na memória e nada no banco.
**Correção:** a conferência de casas decimais entrou no passo 1 (tudo é conferido antes de mudar qualquer nota).

### 3.11 ✅ Nome diferente para a mesma coisa
O cartão da tela Médias dizia "Abaixo de 5"; o resto do sistema diz "Reprovado(s)". Agora é "Reprovados".

---

## 4. Conferido e de acordo com a documentação

| Item | Onde |
|---|---|
| RF02–RF08, UC002–UC008 (turmas, alunos, disciplinas, relacionar e consultar) | Turmas, Alunos, Disciplinas |
| RF09, RF10, RF13, RN002 (atividade com todos os campos e turmas da disciplina) | Atividades; `Atividade.validar` |
| RF12, RN003, UC010 (nota agora ou depois; nota inválida, FA02) | Notas; `UserProfessor.lancarNotas` |
| RF14, RN004, UC012 (média pela regra da disciplina; aluno sem nota não gera média, FA01) | `Disciplina.calcularMedia`, `MetodoCalculo` |
| RF15, UC013 (consultar médias) | Médias |
| RF16, UC014 (atividades de uma disciplina; detalhes com duplo clique) | Atividades |
| RF17 / UC016 (desempenho e observações) | Desempenho (veja 2.5) |
| RN005, RNF03 (vínculos consistentes, sem registros órfãos) | regras do model + chaves estrangeiras do V4 |
| Critérios (minimundo: padrão "Envio", vários critérios, nota por critério) | Atividades, Notas |
| RNF09 (visão por aluno e por turma) | Relatórios, ficha do aluno |
| Diagrama de classes: classes, atributos e associações | pacote `model` |

---

## 5. Como testar o que mudou

1. Login → "Ainda não tem conta? Cadastre-se" → senhas diferentes (erro) → senhas iguais (volta para Entrar).
2. Alunos → matrícula "AB12" (erro) → "20260099" (ok).
3. Atividades → criar com critérios → "Deseja lançar as notas agora?" → Sim (abre Notas na atividade).
4. Notas → nota 7,333 (erro: 2 casas) → 7,25 (ok).
5. Médias → valores com 2 casas.
6. Desempenho → o campo "Aluno" lista só os alunos da turma.
7. **Com o MySQL:** criar e editar uma atividade com critérios e lançar notas. As consultas novas
   (transações de atividade e de notas) não puderam ser testadas sem o banco.
