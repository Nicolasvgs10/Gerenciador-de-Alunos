package view;

import view.componentes.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionListener;

/**
 * Tela de login: metade em degradê com o nome do sistema, metade com o formulário.
 * Se o login falhar, os campos ficam vermelhos e a janela "balança".
 */
public class LoginView extends JFrame {

    private final Campo campoUsuario = new Campo("Digite seu usuário");
    private final CampoSenha campoSenha = new CampoSenha("Digite sua senha");
    private final JCheckBox cbMostrar = new JCheckBox("Mostrar senha");
    private final Botao btnEntrar = new Botao("Entrar", Botao.Estilo.PRIMARIO);
    private final JLabel lblErro = new JLabel(" ");
    private final JLabel lblDica = Tema.dica(" ");

    // UC001 / RF01 - Cadastrar Professor: o mesmo formulário vira "Criar conta"
    private final CampoSenha campoConfirmar = new CampoSenha("Digite a senha de novo");
    private final JLabel lblOla = new JLabel("Bem-vindo(a)!");
    private final JLabel lblSub = new JLabel("Entre com seu usuário e senha para continuar.");
    private final JButton btnAlternar = new JButton("Ainda não tem conta? Cadastre-se");
    private final JPanel form = new JPanel(new GridLayout(0, 1, 0, 8));
    private final java.util.List<ActionListener> ouvintesEntrar = new java.util.ArrayList<>();
    private final java.util.List<ActionListener> ouvintesCadastrar = new java.util.ArrayList<>();
    private boolean modoCadastro = false;

    /** Abaixo desta largura o lado colorido some e o formulário ocupa a janela toda. */
    private static final int LARGURA_DUAS_COLUNAS = 760;

    private final JPanel ladoColorido;
    private final JPanel ladoFormulario;
    private Boolean duasColunasAntes = null;

    public LoginView() {
        super("Gerenciador de Alunos - Entrar");
        setIconImages(Logo.imagensDaJanela());   // logotipo na janela e na barra de tarefas
        Rectangle tela = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setSize(Math.min(980, tela.width - 40), Math.min(690, tela.height - 40));
        setMinimumSize(new Dimension(420, 640));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        ladoColorido = criarLadoColorido();
        ladoFormulario = criarFormulario();
        organizar(getWidth() >= LARGURA_DUAS_COLUNAS);
        getRootPane().setDefaultButton(btnEntrar);   // ENTER = Entrar

        // responsivo: janela estreita mostra só o formulário
        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                organizar(getWidth() >= LARGURA_DUAS_COLUNAS);
            }
        });
    }

    private void organizar(boolean duasColunas) {
        if (duasColunasAntes != null && duasColunasAntes == duasColunas) return;
        duasColunasAntes = duasColunas;
        Container c = getContentPane();
        c.removeAll();
        c.setLayout(new GridLayout(1, duasColunas ? 2 : 1));
        if (duasColunas) c.add(ladoColorido);
        c.add(ladoFormulario);
        c.revalidate();
        c.repaint();
    }

    private JPanel criarLadoColorido() {
        JPanel lado = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Tema.suave(g);
                g2.setPaint(new GradientPaint(0, 0, new Color(67, 56, 202), getWidth(), getHeight(), Tema.MENU_TOPO));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(255, 255, 255, 16));
                g2.fillOval(getWidth() - 220, -120, 360, 360);
                g2.fillOval(-120, getHeight() - 200, 320, 320);
                g2.setColor(new Color(255, 255, 255, 10));
                g2.fillOval(getWidth() / 2 - 40, getHeight() / 2 + 40, 160, 160);
                g2.dispose();
            }
        };
        lado.setBorder(new EmptyBorder(56, 56, 48, 56));

        JLabel icone = new JLabel(new Logo(72, Logo.Estilo.CLARO));   // logotipo do sistema
        icone.setHorizontalAlignment(SwingConstants.LEFT);
        JLabel titulo = new JLabel("<html>Gerenciador<br>de Alunos</html>");
        titulo.setFont(Tema.fonte(Font.BOLD, 38));
        titulo.setForeground(Color.WHITE);
        JLabel texto = new JLabel("<html><div style='width:300px'>Organize turmas, disciplinas e atividades, "
                + "lance notas e acompanhe a evolução de cada aluno em um só lugar.</div></html>");
        texto.setFont(Tema.fonte(Font.PLAIN, 15));
        texto.setForeground(new Color(224, 226, 255));

        JPanel miolo = new JPanel(new BorderLayout(0, 22));
        miolo.setOpaque(false);
        miolo.add(icone, BorderLayout.NORTH);
        miolo.add(titulo, BorderLayout.CENTER);
        miolo.add(texto, BorderLayout.SOUTH);

        JLabel escola = new JLabel("Escola Estadual Indígena Sandálias do Pescador");
        escola.setFont(Tema.PEQUENA);
        escola.setForeground(new Color(199, 202, 255));

        JPanel centro = new JPanel(new GridBagLayout());
        centro.setOpaque(false);
        centro.add(miolo);
        lado.add(centro, BorderLayout.CENTER);
        lado.add(escola, BorderLayout.SOUTH);
        return lado;
    }

    private JPanel criarFormulario() {
        lblOla.setFont(Tema.fonte(Font.BOLD, 28));
        lblOla.setForeground(Tema.TEXTO);
        lblSub.setFont(Tema.fonte(Font.PLAIN, 14));
        lblSub.setForeground(Tema.TEXTO_SUAVE);

        cbMostrar.setOpaque(false);
        cbMostrar.setFocusPainted(false);
        cbMostrar.setForeground(Tema.TEXTO_SUAVE);
        cbMostrar.setFont(Tema.PEQUENA);
        cbMostrar.setIconTextGap(8);
        cbMostrar.addActionListener(e -> {   // só visual
            campoSenha.setMostrar(cbMostrar.isSelected());
            campoConfirmar.setMostrar(cbMostrar.isSelected());
        });

        lblErro.setFont(Tema.fonte(Font.BOLD, 13));
        lblErro.setForeground(Tema.ERRO);

        btnEntrar.setFont(Tema.fonte(Font.BOLD, 15));
        btnEntrar.setBorder(new EmptyBorder(13, 18, 13, 18));
        // o botão principal avisa quem está ouvindo o modo atual (entrar ou cadastrar)
        btnEntrar.addActionListener(e -> {
            for (ActionListener o : modoCadastro ? ouvintesCadastrar : ouvintesEntrar) o.actionPerformed(e);
        });

        // "link" para trocar entre entrar e criar conta
        btnAlternar.setContentAreaFilled(false);
        btnAlternar.setBorderPainted(false);
        btnAlternar.setFocusPainted(false);
        btnAlternar.setFont(Tema.fonte(Font.BOLD, 13));
        btnAlternar.setForeground(Tema.PRIMARIA);
        btnAlternar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnAlternar.addActionListener(e -> setModoCadastro(!modoCadastro));

        lblDica.setHorizontalAlignment(SwingConstants.CENTER);

        form.setOpaque(false);
        montarFormulario();

        JPanel lado = new JPanel(new GridBagLayout());   // centraliza o formulário
        lado.setBackground(Color.WHITE);
        lado.add(form);
        return lado;
    }

    /** Monta as linhas do formulário de acordo com o modo (entrar ou criar conta). */
    private void montarFormulario() {
        form.removeAll();
        form.add(lblOla);
        form.add(lblSub);
        form.add(Box.createVerticalStrut(6));
        form.add(Tema.rotulo("Usuário"));
        form.add(campoUsuario);
        form.add(Tema.rotulo("Senha"));
        form.add(campoSenha);
        if (modoCadastro) {
            form.add(Tema.rotulo("Confirmar senha"));
            form.add(campoConfirmar);
        }
        form.add(cbMostrar);
        form.add(lblErro);
        form.add(btnEntrar);
        form.add(btnAlternar);
        form.add(lblDica);
        form.setPreferredSize(new Dimension(340, modoCadastro ? 600 : 510));
        form.revalidate();
        form.repaint();
    }

    /** Troca entre "Entrar" e "Criar conta" (UC001). */
    public void setModoCadastro(boolean cadastro) {
        modoCadastro = cadastro;
        lblOla.setText(cadastro ? "Criar conta" : "Bem-vindo(a)!");
        lblSub.setText(cadastro ? "Escolha usuário e senha (mínimo 4 caracteres)."
                : "Entre com seu usuário e senha para continuar.");
        btnEntrar.setText(cadastro ? "Cadastrar" : "Entrar");
        btnAlternar.setText(cadastro ? "Já tenho conta: entrar" : "Ainda não tem conta? Cadastre-se");
        lblErro.setText(" ");
        campoConfirmar.setText("");
        BordaCampo.setErro(campoUsuario, false);
        BordaCampo.setErro(campoSenha, false);
        BordaCampo.setErro(campoConfirmar, false);
        montarFormulario();
        campoUsuario.requestFocus();
    }


    // ===== O Controller LÊ =====
    public String getUsuario() { return campoUsuario.getText().trim(); }
    public String getSenha() { return new String(campoSenha.getPassword()); }
    /** Senha repetida no "Criar conta". */
    public String getConfirmacao() { return new String(campoConfirmar.getPassword()); }

    // ===== O Controller OUVE =====
    public void addEntrarListener(ActionListener ouvinte) { ouvintesEntrar.add(ouvinte); }
    /** Botão "Cadastrar" (modo Criar conta, UC001). */
    public void addCadastrarListener(ActionListener ouvinte) { ouvintesCadastrar.add(ouvinte); }

    // ===== O Controller ATUALIZA =====

    /** Mostra o erro, pinta o campo de vermelho e balança a janela. */
    public void mostrarErro(String msg, String campo) {
        lblErro.setText(msg);
        BordaCampo.setErro(campoUsuario, false);
        BordaCampo.setErro(campoSenha, false);
        BordaCampo.setErro(campoConfirmar, false);
        if ("usuario".equals(campo)) {
            BordaCampo.setErro(campoUsuario, true);
            campoUsuario.requestFocus();
        } else if ("confirmar".equals(campo)) {
            BordaCampo.setErro(campoConfirmar, true);
            campoConfirmar.setText("");
            campoConfirmar.requestFocus();
        } else {
            BordaCampo.setErro(campoSenha, true);
            campoSenha.setText("");
            campoSenha.requestFocus();
        }
        balancar();
    }

    private boolean balancando = false;

    private void balancar() {
        if (balancando) return;   // dois erros seguidos não podem tirar a janela do lugar
        balancando = true;
        final Point origem = getLocation();
        final long inicio = System.currentTimeMillis();
        Timer t = new Timer(12, null);
        t.addActionListener(e -> {
            long ms = System.currentTimeMillis() - inicio;
            if (ms > 360) { setLocation(origem); t.stop(); balancando = false; return; }
            int dx = (int) (Math.sin(ms / 22.0) * 10 * (1 - ms / 360.0));
            setLocation(origem.x + dx, origem.y);
        });
        t.start();
    }

    /** Texto pequeno embaixo do botão (ex.: login de teste, conta criada). */
    public void setDica(String texto) { lblDica.setText(texto); }

    /** Depois de criar a conta: volta para "Entrar" com o usuário já preenchido. */
    public void voltarParaEntrar(String usuario) {
        setModoCadastro(false);
        campoUsuario.setText(usuario);
        campoSenha.setText("");
        campoSenha.requestFocus();
    }

    public void limpar() {
        campoUsuario.setText("");
        campoSenha.setText("");
        lblErro.setText(" ");
        campoUsuario.requestFocus();
    }
}
