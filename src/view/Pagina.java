package view;

import view.componentes.Botao;
import view.componentes.Rolagem;
import view.componentes.Tema;
import view.componentes.Toast;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;

/**
 * Molde de todas as telas que aparecem dentro da janela principal.
 * Monta o título grande + subtítulo e oferece os métodos de mensagem
 * que o Controller usa em todas as telas.
 *
 * Responsivo: o conteúdo fica dentro de uma rolagem que só aparece quando a
 * janela é baixa demais, e as margens diminuem em janelas estreitas.
 */
public abstract class Pagina extends JPanel {

    /** Abaixo desta largura a página usa margens e título menores. */
    public static final int LARGURA_COMPACTA = 820;

    private final JLabel lblTitulo = new JLabel();
    private final JLabel lblSubtitulo = new JLabel();
    private Boolean compactaAntes = null;

    protected Pagina(String titulo, String subtitulo) {
        super(new BorderLayout(0, 18));
        setBackground(Tema.FUNDO);
        ajustarMargens(false);

        lblTitulo.setText(titulo);
        lblTitulo.setForeground(Tema.TEXTO);
        lblSubtitulo.setText(subtitulo);
        lblSubtitulo.setFont(Tema.fonte(Font.PLAIN, 14));
        lblSubtitulo.setForeground(Tema.TEXTO_SUAVE);

        JPanel textos = new JPanel(new GridLayout(2, 1, 0, 2));
        textos.setOpaque(false);
        textos.add(lblTitulo);
        textos.add(lblSubtitulo);

        JPanel cabecalho = new JPanel(new BorderLayout());
        cabecalho.setOpaque(false);
        cabecalho.add(textos, BorderLayout.CENTER);
        add(cabecalho, BorderLayout.NORTH);

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                boolean compacta = getWidth() < LARGURA_COMPACTA;
                if (compactaAntes == null || compacta != compactaAntes) {
                    compactaAntes = compacta;
                    ajustarMargens(compacta);
                    revalidate();
                }
            }
        });
    }

    private void ajustarMargens(boolean compacta) {
        setBorder(compacta ? new EmptyBorder(16, 16, 12, 16) : new EmptyBorder(26, 30, 22, 30));
        lblTitulo.setFont(compacta ? Tema.fonte(Font.BOLD, 22) : Tema.TITULO_PAGINA);
    }

    /** O conteúdo da tela (fica abaixo do título, dentro da rolagem da página). */
    protected void setConteudo(JComponent conteudo) {
        add(Rolagem.criarPagina(conteudo, Tema.FUNDO), BorderLayout.CENTER);
    }

    protected void setTitulo(String titulo) { lblTitulo.setText(titulo); }
    protected void setSubtitulo(String texto) { lblSubtitulo.setText(texto); }

    // ===== Mensagens (usadas pelo Controller) =====

    /** Notificação verde no canto da tela. */
    public void mostrarSucesso(String msg) { Toast.mostrar(this, msg, Toast.Tipo.SUCESSO); }

    /** Notificação vermelha no canto da tela (erros de validação). */
    public void mostrarErro(String msg) { Toast.mostrar(this, msg, Toast.Tipo.ERRO); }

    public void mostrarInfo(String msg) { Toast.mostrar(this, msg, Toast.Tipo.INFO); }

    /** Pergunta Sim/Não com o JOptionPane da Aula 07. */
    public boolean confirmar(String pergunta) {
        int r = JOptionPane.showConfirmDialog(this, pergunta, "Confirmação",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        return r == JOptionPane.YES_OPTION;
    }

    /** Pergunta Sim/Não neutra (sem o ícone de aviso do confirmar). */
    public boolean perguntar(String pergunta) {
        int r = JOptionPane.showConfirmDialog(this, pergunta, "Pergunta",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        return r == JOptionPane.YES_OPTION;
    }

    /**
     * Destaca em vermelho o campo com problema. Cada tela com formulário diz quais
     * nomes aceita (veja o contrato); telas sem formulário não fazem nada.
     */
    public void destacarCampo(String campo) { }

    // ===== Janela de detalhes (mesmo visual em todas as telas) =====

    /**
     * Abre uma janela com o visual do sistema: título grande, a linha de etiquetas logo
     * abaixo (ou null), uma linha separando, o corpo e o botão Fechar.
     * Enter ou Esc também fecham.
     */
    protected void mostrarJanela(String titulo, JComponent etiquetas, JComponent corpo) {
        JDialog janela = new JDialog(SwingUtilities.getWindowAncestor(this), titulo,
                Dialog.ModalityType.APPLICATION_MODAL);

        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(Tema.fonte(Font.BOLD, 20));
        lblTitulo.setForeground(Tema.TEXTO);
        JPanel topo = etiquetas == null ? Tema.pilha(0, lblTitulo) : Tema.pilha(10, lblTitulo, etiquetas);
        topo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Tema.BORDA),
                BorderFactory.createEmptyBorder(0, 0, 16, 0)));

        Botao btnFechar = new Botao("Fechar", Botao.Estilo.PRIMARIO);
        btnFechar.addActionListener(e -> janela.dispose());
        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        rodape.setOpaque(false);
        rodape.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));
        rodape.add(btnFechar);

        JPanel conteudo = new JPanel(new BorderLayout());
        conteudo.setBackground(Tema.CARTAO);
        conteudo.setBorder(BorderFactory.createEmptyBorder(24, 28, 20, 28));
        conteudo.add(Tema.pilha(18, topo, corpo), BorderLayout.CENTER);
        conteudo.add(rodape, BorderLayout.SOUTH);

        janela.setContentPane(conteudo);
        janela.getRootPane().setDefaultButton(btnFechar);   // Enter fecha
        janela.getRootPane().registerKeyboardAction(e -> janela.dispose(),   // Esc fecha
                KeyStroke.getKeyStroke("ESCAPE"), JComponent.WHEN_IN_FOCUSED_WINDOW);
        janela.setResizable(false);
        janela.pack();
        janela.setLocationRelativeTo(this);
        janela.setVisible(true);
    }

    /** Componentes lado a lado na linha de etiquetas da janela (ex.: [Prova] [Aberta]). */
    protected static JPanel linhaEtiquetas(JComponent... itens) {
        JPanel linha = new JPanel();
        linha.setLayout(new BoxLayout(linha, BoxLayout.X_AXIS));
        linha.setOpaque(false);
        for (int i = 0; i < itens.length; i++) {
            if (i > 0) linha.add(Box.createHorizontalStrut(8));
            linha.add(itens[i]);
        }
        return linha;
    }

    /** Texto comprido num bloco cinza claro, quebrando as linhas na largura dada (px). */
    protected static JPanel blocoTexto(String texto, int largura) {
        JLabel lbl = new JLabel("<html><div style='width:" + largura + "px'>"
                + html(texto).replace("\n", "<br>") + "</div></html>");
        lbl.setFont(Tema.NORMAL);
        lbl.setForeground(Tema.TEXTO);
        JPanel bloco = new JPanel(new BorderLayout());
        bloco.setBackground(Tema.FUNDO);
        bloco.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        bloco.add(lbl);
        return bloco;
    }

    /** Evita que um "<" digitado pelo usuário quebre o HTML de um JLabel. */
    protected static String html(String texto) {
        if (texto == null || texto.isBlank()) return "—";
        return texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
