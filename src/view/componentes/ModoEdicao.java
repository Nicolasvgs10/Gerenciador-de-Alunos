package view.componentes;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

/**
 * Faz um formulário de cadastro servir também para EDITAR.
 *
 *   modo "novo"   : título "Nova turma", botão "Cadastrar turma"   -> avisa os ouvintes de cadastrar
 *   modo "editar" : título "Editar turma", botão "Salvar alterações" + "Cancelar"
 *                   -> avisa os ouvintes de salvar; getId() diz qual registro está sendo editado
 *
 * O cartão ganha um contorno roxo enquanto está editando, para o usuário
 * perceber que não está cadastrando um registro novo.
 */
public class ModoEdicao {

    private final Cartao cartao;
    private final Botao principal;
    private final Botao cancelar = new Botao("Cancelar", Botao.Estilo.SECUNDARIO);
    private final String tituloNovo, subtituloNovo, textoNovo, tituloEdicao;
    private final Icone.Tipo iconeNovo;
    private final List<ActionListener> aoCadastrar = new ArrayList<>();
    private final List<ActionListener> aoSalvar = new ArrayList<>();
    private Runnable aoCancelar = () -> { };
    private int id = -1;

    public ModoEdicao(Cartao cartao, Botao principal, Icone.Tipo iconeNovo,
                      String tituloNovo, String subtituloNovo, String tituloEdicao) {
        this.cartao = cartao;
        this.principal = principal;
        this.iconeNovo = iconeNovo;
        this.tituloNovo = tituloNovo;
        this.subtituloNovo = subtituloNovo;
        this.tituloEdicao = tituloEdicao;
        this.textoNovo = principal.getText();
        cancelar.setVisible(false);
        principal.addActionListener(e -> {
            List<ActionListener> alvo = isEditando() ? aoSalvar : aoCadastrar;
            ActionEvent ev = new ActionEvent(principal, ActionEvent.ACTION_PERFORMED, isEditando() ? "salvar" : "cadastrar");
            for (ActionListener o : new ArrayList<>(alvo)) o.actionPerformed(ev);
        });
        cancelar.addActionListener(e -> {
            sair();
            aoCancelar.run();
        });
    }

    /** Botão principal + "Cancelar" (que só aparece quando está editando). */
    public JPanel botoes() {
        JPanel p = new JPanel(new BorderLayout(8, 0));
        p.setOpaque(false);
        p.add(principal, BorderLayout.CENTER);
        p.add(cancelar, BorderLayout.EAST);
        return p;
    }

    public void addCadastrarListener(ActionListener o) { aoCadastrar.add(o); }
    public void addSalvarListener(ActionListener o) { aoSalvar.add(o); }

    /** O que a tela faz quando o usuário clica em "Cancelar" (normalmente limpar os campos). */
    public void aoCancelar(Runnable acao) { aoCancelar = acao; }

    /** Entra no modo de edição do registro de id informado. */
    public void editar(int id, String nomeDoRegistro) {
        this.id = id;
        cartao.setTitulo(tituloEdicao);
        cartao.setSubtitulo("Alterando: " + nomeDoRegistro);
        cartao.setDestaque(Tema.comAlfa(Tema.PRIMARIA, 150));
        principal.setText("Salvar alterações");
        principal.setIcone(Icone.Tipo.CHECK);
        cancelar.setVisible(true);
        if (principal.getParent() != null) principal.getParent().revalidate();
    }

    /** Volta para o modo de cadastro. */
    public void sair() {
        id = -1;
        cartao.setTitulo(tituloNovo);
        cartao.setSubtitulo(subtituloNovo);
        cartao.setDestaque(null);
        principal.setText(textoNovo);
        principal.setIcone(iconeNovo);
        cancelar.setVisible(false);
        if (principal.getParent() != null) principal.getParent().revalidate();
    }

    public boolean isEditando() { return id != -1; }

    /** Id do registro que está sendo editado, ou -1 no modo de cadastro. */
    public int getId() { return id; }
}
