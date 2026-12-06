package view.componentes;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

/**
 * Menu da esquerda: fundo em degradê, logo, itens com ícone e destaque
 * no item da tela aberta, e o perfil do professor embaixo.
 *
 * Responsivo: em janelas estreitas fica COMPACTO (só os ícones, 76 px de largura);
 * o nome de cada item aparece ao passar o mouse.
 *
 * Cada item é um JButton com um "ActionCommand"; quem decide o que fazer
 * ao clicar é o Controller (addNavegacaoListener).
 */
public class MenuLateral extends JPanel {

    private static final int LARGURA_NORMAL = 240;
    private static final int LARGURA_COMPACTA = 76;

    private final JPanel itens = new JPanel(new GridLayout(0, 1, 0, 4));
    private final List<ItemMenu> botoes = new ArrayList<>();
    private final JLabel lblProfessor = new JLabel("Professor");
    private final Avatar avatar = new Avatar("Professor", 38);
    private final JPanel nomesSistema = new JPanel(new GridLayout(2, 1));
    private final JPanel textosPerfil = new JPanel(new GridLayout(2, 1));
    private final JLabel secao = new JLabel("MENU");
    private final JPanel marca = new JPanel(new BorderLayout(12, 0));
    private final JPanel perfil;
    private final JPanel sul = new JPanel(new BorderLayout(0, 8));
    private boolean compacto = false;

    public MenuLateral() {
        super(new BorderLayout());
        setPreferredSize(new Dimension(LARGURA_NORMAL, 0));
        setBorder(new EmptyBorder(24, 16, 20, 16));

        // ---- logo ----
        JLabel logo = new JLabel(new Logo(38, Logo.Estilo.CLARO));   // logotipo do sistema
        JLabel nome1 = new JLabel("Gerenciador");
        nome1.setFont(Tema.fonte(Font.BOLD, 17));
        nome1.setForeground(Color.WHITE);
        JLabel nome2 = new JLabel("de Alunos");
        nome2.setFont(Tema.fonte(Font.PLAIN, 13));
        nome2.setForeground(new Color(199, 202, 255));
        nomesSistema.setOpaque(false);
        nomesSistema.add(nome1);
        nomesSistema.add(nome2);
        marca.setOpaque(false);
        marca.setBorder(new EmptyBorder(0, 8, 30, 0));
        marca.add(logo, BorderLayout.WEST);
        marca.add(nomesSistema, BorderLayout.CENTER);

        secao.setFont(Tema.fonte(Font.BOLD, 11));
        secao.setForeground(new Color(165, 170, 230));
        secao.setBorder(new EmptyBorder(0, 12, 8, 0));

        itens.setOpaque(false);
        JPanel meio = new JPanel(new BorderLayout());
        meio.setOpaque(false);
        meio.add(secao, BorderLayout.NORTH);
        meio.add(itens, BorderLayout.CENTER);

        JPanel norte = new JPanel(new BorderLayout());
        norte.setOpaque(false);
        norte.add(marca, BorderLayout.NORTH);
        norte.add(meio, BorderLayout.CENTER);
        add(norte, BorderLayout.NORTH);

        // ---- perfil ----
        lblProfessor.setFont(Tema.NEGRITO);
        lblProfessor.setForeground(Color.WHITE);
        JLabel cargo = new JLabel("Professor(a)");
        cargo.setFont(Tema.PEQUENA);
        cargo.setForeground(new Color(180, 184, 240));
        textosPerfil.setOpaque(false);
        textosPerfil.add(lblProfessor);
        textosPerfil.add(cargo);
        perfil = new JPanel(new BorderLayout(10, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Tema.suave(g);
                g2.setColor(new Color(255, 255, 255, 20));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.dispose();
            }
        };
        perfil.setOpaque(false);
        perfil.setBorder(new EmptyBorder(10, 10, 10, 10));
        perfil.add(avatar, BorderLayout.WEST);
        perfil.add(textosPerfil, BorderLayout.CENTER);

        sul.setOpaque(false);
        sul.add(perfil, BorderLayout.NORTH);
        add(sul, BorderLayout.SOUTH);
    }

    public void adicionarItem(String texto, Icone.Tipo icone, String comando) {
        ItemMenu b = new ItemMenu(texto, icone, comando);
        botoes.add(b);
        itens.add(b);
    }

    /** O item "Sair" fica separado, embaixo. */
    public void adicionarSair(String texto, String comando) {
        ItemMenu b = new ItemMenu(texto, Icone.Tipo.SAIR, comando);
        botoes.add(b);
        sul.add(b, BorderLayout.SOUTH);
    }

    public void setAtivo(String comando) {
        for (ItemMenu b : botoes) b.setAtivo(b.getActionCommand().equals(comando));
    }

    public void addNavegacaoListener(ActionListener ouvinte) {
        for (ItemMenu b : botoes) b.addActionListener(ouvinte);
    }

    public void setProfessor(String nome) {
        lblProfessor.setText(nome);
        avatar.setNome(nome);
        avatar.setToolTipText(nome);
    }

    /** Compacto = só ícones. A janela principal chama isto quando muda de tamanho. */
    public void setCompacto(boolean c) {
        if (c == compacto) return;
        compacto = c;
        setPreferredSize(new Dimension(c ? LARGURA_COMPACTA : LARGURA_NORMAL, 0));
        setBorder(c ? new EmptyBorder(24, 10, 20, 10) : new EmptyBorder(24, 16, 20, 16));
        nomesSistema.setVisible(!c);
        textosPerfil.setVisible(!c);
        secao.setVisible(!c);
        marca.setBorder(c ? new EmptyBorder(0, 12, 30, 0) : new EmptyBorder(0, 8, 30, 0));
        perfil.setBorder(c ? new EmptyBorder(8, 7, 8, 7) : new EmptyBorder(10, 10, 10, 10));
        for (ItemMenu b : botoes) b.setCompacto(c);
        revalidate();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Tema.suave(g);
        g2.setPaint(new GradientPaint(0, 0, Tema.MENU_TOPO, 0, getHeight(), Tema.MENU_BASE));
        g2.fillRect(0, 0, getWidth(), getHeight());
        // círculos decorativos bem suaves
        g2.setColor(new Color(255, 255, 255, 10));
        g2.fillOval(-80, getHeight() - 260, 260, 260);
        g2.fillOval(120, -60, 180, 180);
        g2.dispose();
    }

    /** Um item do menu: ícone + texto, com fundo no hover e quando ativo. */
    private static class ItemMenu extends JButton {
        private boolean ativo;
        private final Icone.Tipo tipo;
        private final String texto;

        ItemMenu(String texto, Icone.Tipo tipo, String comando) {
            super(texto);
            this.texto = texto;
            this.tipo = tipo;
            setActionCommand(comando);
            setHorizontalAlignment(SwingConstants.LEFT);
            setFont(Tema.fonte(Font.PLAIN, 14));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setIconTextGap(14);
            setBorder(new EmptyBorder(11, 14, 11, 14));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            atualizarCores();
        }

        void setAtivo(boolean a) {
            ativo = a;
            setFont(Tema.fonte(a ? Font.BOLD : Font.PLAIN, 14));
            atualizarCores();
            repaint();
        }

        void setCompacto(boolean c) {
            setText(c ? "" : texto);
            setToolTipText(c ? texto : null);   // compacto: o nome aparece ao passar o mouse
            setHorizontalAlignment(c ? SwingConstants.CENTER : SwingConstants.LEFT);
            setBorder(c ? new EmptyBorder(11, 0, 11, 0) : new EmptyBorder(11, 14, 11, 14));
        }

        private void atualizarCores() {
            Color c = ativo ? Color.WHITE : new Color(199, 202, 245);
            setForeground(c);
            setIcon(new Icone(tipo, 20, c));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Tema.suave(g);
            if (ativo) {
                g2.setPaint(new GradientPaint(0, 0, new Color(99, 102, 241), getWidth(), 0, new Color(129, 140, 248)));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
            } else if (getModel().isRollover()) {
                g2.setColor(new Color(255, 255, 255, 22));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
