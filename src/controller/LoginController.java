package controller;

import model.RegraNegocioException;
import model.SistemaModel;
import model.UserProfessor;
import view.LoginView;

/** Tela de login: confere usuário e senha e abre a janela principal. */
public class LoginController {

    private final SistemaModel model;
    private final LoginView view;
    private final String dica;

    public LoginController(SistemaModel model, LoginView view) {
        this(model, view, null);
    }

    private LoginController(SistemaModel model, LoginView view, String dica) {
        this.model = model;
        this.view = view;
        this.dica = dica;
        if (dica != null) view.setDica(dica);
        view.addEntrarListener(e -> entrar());
        view.addCadastrarListener(e -> cadastrar());   // UC001 / RF01
    }

    /** Cria a tela de login e mostra. dica = texto pequeno embaixo do botão (pode ser null). */
    public static void abrir(SistemaModel model, String dica) {
        LoginView login = new LoginView();
        new LoginController(model, login, dica);
        login.setVisible(true);
    }

    /**
     * UC001 - Cadastrar Professor: valida os dados (FA01), não deixa repetir o usuário (FA02),
     * registra e volta para o login com o usuário preenchido.
     */
    private void cadastrar() {
        if (!view.getSenha().equals(view.getConfirmacao())) {
            view.mostrarErro("As senhas não são iguais.", "confirmar");
            return;
        }
        try {
            UserProfessor p = model.cadastrarProfessor(view.getUsuario(), view.getSenha());
            view.voltarParaEntrar(p.getUsuario());
            view.setDica("Conta criada! Agora entre com sua senha.");
        } catch (RegraNegocioException ex) {
            view.mostrarErro(ex.getMessage(), "senha".equals(ex.getCampo()) ? "senha" : "usuario");
        }
    }

    private void entrar() {
        try {
            UserProfessor p = model.entrar(view.getUsuario(), view.getSenha());
            view.dispose();
            new PrincipalController(model, p, () -> abrir(model, dica));
        } catch (RegraNegocioException ex) {
            view.mostrarErro(ex.getMessage(), "senha".equals(ex.getCampo()) ? "senha" : "usuario");
        }
    }
}
