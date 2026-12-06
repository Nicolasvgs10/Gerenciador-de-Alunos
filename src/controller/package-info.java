/**
 * CONTROLLER — parte do BACK-END.
 *
 * Um Controller para cada tela do pacote view (TurmaController para a
 * TurmaView etc.), mais um para o login e um para a navegação do menu.
 *
 * O que cada Controller faz (Aula 09):
 *   1. registra-se como ouvinte da View  -> view.addCadastrarListener(e -> cadastrar());
 *   2. lê o que o usuário digitou        -> view.getNomeTurma();
 *   3. entrega ao Model e vê o resultado -> model.cadastrarTurma(...);
 *   4. manda a View atualizar            -> view.adicionarTurma(...) / view.mostrarErro(...).
 *
 * O Controller NÃO cria componentes Swing: as telas já estão prontas no pacote view.
 * Os métodos de cada tela estão listados em CONTRATO_FRONT_BACK.md, na raiz do projeto.
 */
package controller;
