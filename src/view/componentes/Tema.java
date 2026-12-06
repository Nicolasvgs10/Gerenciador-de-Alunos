package view.componentes;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.Arrays;

/**
 * Paleta de cores, fontes e configurações visuais do sistema inteiro.
 * Para mudar a "cara" do sistema, mude as cores aqui.
 */
public final class Tema {

    private Tema() { }

    // ---------------- Cores principais ----------------
    public static final Color PRIMARIA        = new Color(79, 70, 229);    // índigo
    public static final Color PRIMARIA_ESCURA = new Color(67, 56, 202);
    public static final Color PRIMARIA_CLARA  = new Color(238, 242, 255);
    public static final Color MENU_TOPO       = new Color(30, 27, 75);     // degradê do menu
    public static final Color MENU_BASE       = new Color(49, 46, 129);

    public static final Color FUNDO         = new Color(244, 246, 251);
    public static final Color CARTAO        = Color.WHITE;
    public static final Color BORDA         = new Color(226, 230, 240);
    public static final Color TEXTO         = new Color(17, 24, 39);
    public static final Color TEXTO_SUAVE   = new Color(107, 114, 128);
    public static final Color LINHA_ZEBRA   = new Color(249, 250, 253);
    public static final Color LINHA_HOVER   = new Color(243, 244, 255);

    public static final Color SUCESSO = new Color(16, 163, 107);
    public static final Color AVISO   = new Color(234, 159, 20);
    public static final Color ERRO    = new Color(225, 55, 70);
    public static final Color INFO    = new Color(59, 130, 246);
    public static final Color ROXO    = new Color(139, 92, 246);
    public static final Color CIANO   = new Color(6, 182, 212);
    public static final Color LARANJA = new Color(249, 115, 22);
    public static final Color CINZA   = new Color(148, 155, 170);

    // ---------------- Fontes ----------------
    public static final String FAMILIA = escolherFamilia();

    public static Font fonte(int estilo, int tamanho) {
        return new Font(FAMILIA, estilo, tamanho);
    }

    public static final Font TITULO_PAGINA = fonte(Font.BOLD, 26);
    public static final Font TITULO_CARTAO = fonte(Font.BOLD, 16);
    public static final Font NORMAL        = fonte(Font.PLAIN, 14);
    public static final Font NEGRITO       = fonte(Font.BOLD, 14);
    public static final Font PEQUENA       = fonte(Font.PLAIN, 12);
    public static final Font ROTULO        = fonte(Font.BOLD, 12);

    private static String escolherFamilia() {
        String[] instaladas = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
        for (String preferida : new String[]{"Segoe UI", "Inter", "Roboto", "Helvetica Neue"}) {
            if (Arrays.asList(instaladas).contains(preferida)) return preferida;
        }
        return "SansSerif";
    }

    /** Configura o Swing inteiro com o visual do sistema. Chamar uma vez no main. */
    public static void aplicar() {
        UIManager.put("swing.boldMetal", Boolean.FALSE);
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            // mantém o padrão
        }
        UIManager.put("Label.font", NORMAL);
        UIManager.put("Label.foreground", TEXTO);
        UIManager.put("CheckBox.font", NORMAL);
        UIManager.put("CheckBox.icon", new IconeCheck());
        UIManager.put("ToolTip.font", PEQUENA);
        UIManager.put("ToolTip.background", TEXTO);
        UIManager.put("ToolTip.foreground", Color.WHITE);
        UIManager.put("ToolTip.border", new EmptyBorder(6, 10, 6, 10));
        UIManager.put("OptionPane.messageFont", NORMAL);
        UIManager.put("OptionPane.buttonFont", NEGRITO);
        UIManager.put("OptionPane.background", Color.WHITE);
        UIManager.put("Panel.background", Color.WHITE);   // fundo dos diálogos do JOptionPane
        UIManager.put("Button.font", NEGRITO);
        UIManager.put("TextField.font", NORMAL);
        UIManager.put("TextArea.font", NORMAL);
        UIManager.put("List.font", NORMAL);
        UIManager.put("ComboBox.font", NORMAL);
        UIManager.put("ComboBox.background", Color.WHITE);
        UIManager.put("ComboBox.selectionBackground", PRIMARIA_CLARA);
        UIManager.put("ComboBox.selectionForeground", TEXTO);
        UIManager.put("Table.font", NORMAL);
        UIManager.put("TextField.caretForeground", PRIMARIA);
        ToolTipManager.sharedInstance().setInitialDelay(250);
    }

    /** Liga o antisserrilhado (bordas e textos suaves) nos desenhos. */
    public static Graphics2D suave(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        return g2;
    }

    /** Mistura duas cores (t=0 só a, t=1 só b). */
    public static Color misturar(Color a, Color b, double t) {
        return new Color(
                (int) (a.getRed() + (b.getRed() - a.getRed()) * t),
                (int) (a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                (int) (a.getBlue() + (b.getBlue() - a.getBlue()) * t));
    }

    public static Color comAlfa(Color c, int alfa) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), alfa);
    }

    /** Cor da "etiqueta" (badge) de acordo com o texto: Aprovado = verde etc. */
    public static Color corDaEtiqueta(String texto) {
        if (texto == null) return CINZA;
        switch (texto) {
            case "Aprovado": case "Aberta": case "Exercício": case "Sim": return SUCESSO;
            case "Recuperação": case "Amanhã": case "Manhã": return AVISO;
            case "Reprovado": case "Hoje": return ERRO;
            case "Prova": case "Noite": return ROXO;
            case "Seminário": return CIANO;
            case "Redação": return new Color(219, 39, 119);   // rosa
            case "Atividade": return INFO;
            case "Trabalho": case "Tarde": return LARANJA;
            case "Média ponderada": return PRIMARIA;
            case "Média simples": return INFO;
            case "Sem notas": case "Encerrada": case "Não": case "—": return CINZA;
            default: return INFO;
        }
    }

    /** Média com 2 casas decimais e vírgula, ex.: 7,25 (RNF07). */
    public static String media(double media) {
        return String.format(java.util.Locale.forLanguageTag("pt-BR"), "%.2f", media);
    }

    /** Cor da nota/média: verde se aprovado, amarelo se recuperação, vermelho abaixo. */
    public static Color corDaMedia(double media) {
        if (media >= 7) return SUCESSO;
        if (media >= 5) return AVISO;
        return ERRO;
    }

    /** Rótulo pequeno em negrito (fica em cima de um campo). */
    public static JLabel rotulo(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(ROTULO);
        l.setForeground(new Color(55, 65, 81));
        return l;
    }

    /** Texto cinza de explicação. */
    public static JLabel dica(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(PEQUENA);
        l.setForeground(TEXTO_SUAVE);
        return l;
    }

    /** Rótulo em cima, componente embaixo. */
    public static JPanel campo(String rotulo, JComponent componente) {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setOpaque(false);
        p.add(rotulo(rotulo), BorderLayout.NORTH);
        p.add(componente, BorderLayout.CENTER);
        return p;
    }

    /** Empilha componentes de cima para baixo, sem esticar (cada um na sua altura). */
    public static JPanel pilha(int espaco, JComponent... itens) {
        JPanel coluna = new JPanel();
        coluna.setLayout(new BoxLayout(coluna, BoxLayout.Y_AXIS));
        coluna.setOpaque(false);
        for (int i = 0; i < itens.length; i++) {
            // cada item ocupa a largura toda, mas só a altura que precisa
            // (calculada na hora: se o texto do item mudar, a altura acompanha)
            JPanel caixa = new JPanel(new BorderLayout()) {
                @Override
                public Dimension getMaximumSize() {
                    return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
                }
            };
            caixa.setOpaque(false);
            caixa.setAlignmentX(Component.LEFT_ALIGNMENT);
            caixa.add(itens[i], BorderLayout.CENTER);
            if (i > 0) coluna.add(Box.createVerticalStrut(espaco));
            coluna.add(caixa);
        }
        JPanel topo = new JPanel(new BorderLayout());
        topo.setOpaque(false);
        topo.add(coluna, BorderLayout.NORTH);
        return topo;
    }

    /** Componentes lado a lado, com a mesma largura. */
    public static JPanel ladoALado(int espaco, JComponent... itens) {
        JPanel p = new JPanel(new GridLayout(1, 0, espaco, 0));
        p.setOpaque(false);
        for (JComponent c : itens) p.add(c);
        return p;
    }

    /** Fileira de componentes (botões, filtros) alinhada à esquerda ou à direita. */
    public static JPanel fileira(int alinhamento, JComponent... itens) {
        JPanel p = new JPanel(new FlowLayout(alinhamento, 8, 0));
        p.setOpaque(false);
        for (JComponent c : itens) p.add(c);
        return p;
    }

    /** Iniciais do nome para os avatares: "Ana Beatriz Souza" -> "AS". */
    public static String iniciais(String nome) {
        String[] partes = nome.trim().split("\\s+");
        if (partes.length == 0 || partes[0].isEmpty()) return "?";
        String ini = partes[0].substring(0, 1);
        if (partes.length > 1) ini += partes[partes.length - 1].substring(0, 1);
        return ini.toUpperCase();
    }

    /** Cor fixa para cada nome (o avatar da mesma pessoa tem sempre a mesma cor). */
    public static Color corDoAvatar(String nome) {
        Color[] cores = {PRIMARIA, SUCESSO, ROXO, CIANO, LARANJA, INFO, new Color(236, 72, 153)};
        return cores[Math.floorMod(nome.hashCode(), cores.length)];   // floorMod nunca dá negativo
    }
}
