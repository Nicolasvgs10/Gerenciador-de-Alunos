# Gerenciador de Alunos (Java Swing + MySQL)

Sistema de gerência e desempenho de alunos, feito em Java Swing seguindo o padrão MVC (Aula 09):
`view` (telas), `controller` (ligação), `model` (regras de negócio) e `dao` (MySQL).
Documentos:
- `ATUALIZACAO_BACKEND_BD.md`: o que mudou nas entidades, regras e consultas (para o back-end e o banco);
- `BACKEND.md`: como configurar o banco e as regras de negócio implementadas;
- `CONTRATO_FRONT_BACK.md`: os métodos de cada tela;
- `REVISAO.md`: revisão do projeto contra o documento de requisitos V1.3.

## Abrir no IntelliJ

1. **File → Open…** e escolha a pasta `Gerenciador de Alunos` (a que tem este arquivo).
2. Se aparecer o aviso *"Project JDK is not defined"*, clique em **Setup SDK** e escolha
   o JDK instalado (versão 17 ou mais nova).
3. Na barra de cima, escolha a configuração **Main** e clique em ▶.

O `Main` abre o **sistema de verdade** (MySQL; sem banco, só na memória). Login de teste:
**jorge / 1234**. Na tela de login também dá para **criar uma conta** (UC001).

## Abrir sem IDE (programa pronto)

A pasta `dist/` tem o sistema já compilado (`GerenciadorAlunos.jar`, com o driver do MySQL dentro).
Preencha a senha do MySQL no `dist/banco.properties` e dê dois cliques em `Abrir Gerenciador.bat`
(ou no próprio `.jar`, se o Java estiver instalado). Precisa do Java 17 ou mais novo e do banco criado (ver `BACKEND.md`).

## Organização

```
Gerenciador de Alunos/
├── README.md, ATUALIZACAO_BACKEND_BD.md, BACKEND.md, CONTRATO_FRONT_BACK.md, REVISAO.md
├── banco.properties          ← usuário e senha do MySQL
├── banco/                    ← scripts do banco: gerencia_alunos_com_dados.sql (com dados)
│                               e gerenciaEDesempenhoDeAlunosV4.sql (vazio). Ver BACKEND.md
├── lib/                      ← driver do MySQL (mysql-connector-j-9.1.0.jar, já incluído)
├── imagens-telas/            ← imagem de cada tela (para a documentação)
└── src/
    ├── Main.java             ← liga Model, View e Controller e abre o login
    ├── view/                 ← FRONT-END
    │   ├── LoginView, PrincipalView (menu + troca de telas), Pagina (molde)
    │   ├── DashboardView, TurmaView, AlunoView, DisciplinaView, AtividadeView,
    │   │   NotaView, MediaView, DesempenhoView, RelatorioView
    │   ├── Navegacao         ← nomes das telas usados no menu
    │   └── componentes/      ← visual reutilizável (Tema, Cartao, Botao, Campo, Combo,
    │                            Tabela, EditorCriterios, GraficoBarras, Toast, Icone...)
    ├── controller/           ← um Controller por tela
    ├── model/                ← classes do diagrama e regras de negócio
    └── dao/                  ← acesso ao MySQL (um DAO por tabela)
```

## Divisão de responsabilidades

| Front-end (`view`) | Back-end (`model` + `controller`) |
|---|---|
| Montar as telas e os componentes | Classes do diagrama e regras de negócio (RN001–RN005) |
| Mostrar dados, mensagens e erros | Validar dados (campos obrigatórios, duplicados, limites de nota...) |
| Oferecer métodos para ler os campos | Guardar e consultar dados |
| Oferecer métodos para registrar ouvintes | Calcular médias pela regra da disciplina |
| Oferecer métodos para atualizar a tela | Ligar View e Model (Controllers) e o `Main` |

As telas **não importam nada** de `model` nem de `controller`. Toda a ligação é feita
pelos métodos descritos no [CONTRATO_FRONT_BACK.md](CONTRATO_FRONT_BACK.md).

## Telas

| Tela | Casos de uso | O que tem |
|---|---|---|
| Login | UC001 | usuário, senha, "mostrar senha" e **criar conta**; erro deixa o campo vermelho e balança a janela |
| Início | — | totais clicáveis, gráfico de média por turma, próximos prazos |
| Turmas | UC002, UC004 | cadastro e **edição** (nome, ano, turno), tabela, alunos da turma selecionada |
| Alunos | UC003, UC005 | cadastro e **edição** (nome, matrícula, turma, distorção idade-série), pesquisa ao digitar, ficha com médias |
| Disciplinas | UC006–UC008 | cadastro, **edição** e exclusão (nome, carga horária, regra da média), relacionar turmas com caixinhas |
| Atividades | UC009, UC011, UC014, UC015 | formulário completo (RN002) com **edição**, tabela por disciplina, detalhes com duplo clique |
| Notas | UC010 | escolher atividade → clicar no aluno → digitar a nota → ENTER (já vai para o próximo) |
| Médias | UC012, UC013 | resumo da turma (média, aprovados, recuperação, reprovados) e média de cada aluno |
| Desempenho | UC016 | gráfico da turma por atividade, registro de observações de cada aluno e histórico da turma |
| Relatórios | pedido do professor | relatório por turma (médias de cada aluno em cada disciplina), por aluno (boletim com as notas de cada atividade) e por disciplina (cada turma e cada atividade); "Salvar arquivo" grava o relatório num .txt |

Atividades e Notas agora têm **critérios de avaliação** (ex.: Conteúdo 4 + Organização 3 + Apresentação 3):
a atividade pode ser dividida em critérios, e a nota é lançada em cada um. Sem critérios, funciona como antes (nota única).

## Editar registros

Em Turmas, Alunos, Disciplinas e Atividades, selecione o registro na tabela e clique em **Editar**
(em Turmas, Alunos e Disciplinas, dois cliques na linha também funcionam). O formulário muda para
"Editar …", com os dados preenchidos, um contorno roxo e os botões **Salvar alterações** e **Cancelar**.

## Telas responsivas

Feito só com Java (gerenciadores de layout próprios em `view/componentes`: `Responsivo` e `GradeResponsiva`):
- a janela abre num tamanho que cabe na tela do computador e pode ser redimensionada;
- abaixo de 1100 px de largura, o menu lateral mostra só os ícones;
- em janelas estreitas, formulário e tabela ficam um embaixo do outro;
- cartões e filtros se reorganizam em 4, 2 ou 1 por linha;
- quando o conteúdo não cabe na altura, a página ganha rolagem;
- o login esconde o lado colorido quando a janela fica estreita.

## Recursos visuais

- Menu lateral em degradê, com ícones desenhados e destaque na tela aberta
- Cartões arredondados com sombra e efeito ao passar o mouse
- Números que "contam" até o valor e gráficos de barras animados
- Notificações que aparecem no canto e somem sozinhas
- Campos com texto de exemplo, borda roxa no foco e vermelha quando têm erro
- Componentes das aulas: JTextField, JPasswordField, JTextArea, JCheckBox, JComboBox, JTable e **JRadioButton com ButtonGroup** (turno e regra da média: escolha única entre poucas opções, Aula 08)
- Máscara de data (digite só os números)
- Tabelas zebradas, avatar com iniciais, etiquetas coloridas e barras de progresso
- Confirmação antes de excluir ou sair (JOptionPane, Aula 07)

Nenhuma imagem ou biblioteca externa: ícones, avatares e gráficos são desenhados com
Java2D dentro de `view/componentes`.

## Prévia das telas

| | |
|---|---|
| **Login**<br>![Login](imagens-telas/00_login.png) | **Início**<br>![Início](imagens-telas/01_inicio.png) |
| **Turmas**<br>![Turmas](imagens-telas/02_turmas.png) | **Alunos**<br>![Alunos](imagens-telas/03_alunos.png) |
| **Disciplinas**<br>![Disciplinas](imagens-telas/04_disciplinas.png) | **Atividades**<br>![Atividades](imagens-telas/05_atividades.png) |
| **Notas**<br>![Notas](imagens-telas/06_notas.png) | **Médias**<br>![Médias](imagens-telas/07_medias.png) |
| **Desempenho**<br>![Desempenho](imagens-telas/08_desempenho.png) | **Editando um aluno**<br>![Edição](imagens-telas/09_edicao_aluno.png) |
| **Janela média (menu compacto)**<br>![Janela média](imagens-telas/11_janela_media_inicio.png) | **Janela pequena (empilhado)**<br>![Janela pequena](imagens-telas/10_janela_pequena_turmas.png) |
| **Atividade com critérios**<br>![Critérios](imagens-telas/12_atividade_criterios.png) | **Notas por critério**<br>![Notas por critério](imagens-telas/13_notas_criterios.png) |
| **Relatório por turma**<br>![Relatório por turma](imagens-telas/14_relatorio_turma.png) | **Relatório por aluno (boletim)**<br>![Boletim](imagens-telas/15_relatorio_aluno.png) |
| **Relatório por disciplina**<br>![Relatório por disciplina](imagens-telas/16_relatorio_disciplina.png) | **Criar conta (UC001)**<br>![Criar conta](imagens-telas/00b_login_criar_conta.png) |
| **Salvar relatório (.txt)**<br>![Salvar relatório](imagens-telas/17_salvar_relatorio.png) | |
