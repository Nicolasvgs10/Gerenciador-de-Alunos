package view;

import view.componentes.Icone;
import view.componentes.Logo;
import view.componentes.MenuLateral;
import view.componentes.Tema;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;

/**
 * Janela principal: menu lateral + área central que troca de tela.
 *
 * Em vez de abrir uma janela nova para cada tela, as telas ficam empilhadas
 * num CardLayout (como cartas de baralho) e só uma aparece por vez.
 */
public class PrincipalView extends JFrame {

    /** Abaixo desta largura de janela o menu lateral mostra só os ícones. */
    public static final int LARGURA_MENU_COMPACTO = 1100;

    private final MenuLateral menu = new MenuLateral();
    private final CardLayout cartas = new CardLayout();
    private final JPanel area = new JPanel(cartas);

    public PrincipalView() {
        super("Gerenciador de Alunos");
        setIconImages(Logo.imagensDaJanela());   // logotipo na janela e na barra de tarefas
        // tamanho inicial: o que couber na tela (descontando a barra de tarefas), até 1320 x 820
        Rectangle tela = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setSize(Math.min(1320, tela.width - 40), Math.min(820, tela.height - 40));
        setMinimumSize(new Dimension(720, 520));
        setLocationRelativeTo(null);
        if (tela.width < 1100) setExtendedState(MAXIMIZED_BOTH);   // tela pequena: abre maximizada
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        menu.adicionarItem("Início", Icone.Tipo.INICIO, Navegacao.INICIO);
        menu.adicionarItem("Turmas", Icone.Tipo.TURMAS, Navegacao.TURMAS);
        menu.adicionarItem("Alunos", Icone.Tipo.ALUNOS, Navegacao.ALUNOS);
        menu.adicionarItem("Disciplinas", Icone.Tipo.DISCIPLINAS, Navegacao.DISCIPLINAS);
        menu.adicionarItem("Atividades", Icone.Tipo.ATIVIDADES, Navegacao.ATIVIDADES);
        menu.adicionarItem("Notas", Icone.Tipo.NOTAS, Navegacao.NOTAS);
        menu.adicionarItem("Médias", Icone.Tipo.MEDIAS, Navegacao.MEDIAS);
        menu.adicionarItem("Desempenho", Icone.Tipo.DESEMPENHO, Navegacao.DESEMPENHO);
        menu.adicionarItem("Relatórios", Icone.Tipo.RELATORIOS, Navegacao.RELATORIOS);
        menu.adicionarSair("Sair", Navegacao.SAIR);

        area.setBackground(Tema.FUNDO);
        add(menu, BorderLayout.WEST);
        add(area, BorderLayout.CENTER);

        // responsivo: janela estreita = menu só com ícones
        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                menu.setCompacto(getWidth() < LARGURA_MENU_COMPACTO);
            }
        });
    }

    // ===== Métodos para o Controller =====

    public void adicionarTela(String nome, JComponent tela) {
        area.add(tela, nome);
    }

    public void mostrarTela(String nome) {
        cartas.show(area, nome);
        menu.setAtivo(nome);
    }

    public void setProfessor(String nome) { menu.setProfessor(nome); }

    public void addNavegacaoListener(ActionListener ouvinte) { menu.addNavegacaoListener(ouvinte); }

    public boolean confirmarSaida() {
        return JOptionPane.showConfirmDialog(this, "Deseja realmente encerrar a sessão?", "Sair",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }
}
