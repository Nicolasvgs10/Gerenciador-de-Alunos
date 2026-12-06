package view.componentes;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * JTable com visual moderno:
 *   - linhas altas, zebradas e destacadas ao passar o mouse
 *   - cabeçalho limpo
 *   - mensagem quando está vazia ("Nenhum aluno encontrado")
 *   - colunas especiais: "etiqueta" colorida e barra de progresso
 *
 * Os dados continuam num DefaultTableModel, como na Aula 08.
 */
public class Tabela extends JTable {

    private int linhaHover = -1;
    private String mensagemVazia = "Nenhum registro";

    public Tabela(DefaultTableModel modelo) {
        super(modelo);
        setFont(Tema.NORMAL);
        setRowHeight(42);
        setShowVerticalLines(false);
        setShowHorizontalLines(true);
        setGridColor(new Color(238, 240, 246));
        setIntercellSpacing(new Dimension(0, 1));
        setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        setFillsViewportHeight(true);
        // altura que a tabela "pede": numa janela grande ela cresce até ocupar o espaço livre
        setPreferredScrollableViewportSize(new Dimension(420, 220));
        setBackground(Color.WHITE);
        setSelectionBackground(new Color(224, 231, 255));
        setSelectionForeground(Tema.TEXTO);
        setDefaultRenderer(Object.class, new RenderizadorTexto());
        setDefaultRenderer(Integer.class, new RenderizadorTexto());
        setDefaultRenderer(Double.class, new RenderizadorTexto());

        JTableHeader cab = getTableHeader();
        cab.setReorderingAllowed(false);
        cab.setPreferredSize(new Dimension(0, 40));
        cab.setDefaultRenderer(new RenderizadorCabecalho());
        cab.setBackground(Color.WHITE);

        addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int l = rowAtPoint(e.getPoint());
                if (l != linhaHover) { linhaHover = l; repaint(); }
            }
        });
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseExited(MouseEvent e) { linhaHover = -1; repaint(); }
        });
    }

    /** Modelo de tabela em que nenhuma célula pode ser editada. */
    public static DefaultTableModel modeloSomenteLeitura(String... colunas) {
        return new DefaultTableModel(colunas, 0) {
            @Override public boolean isCellEditable(int l, int c) { return false; }
        };
    }

    /** Coloca a tabela num JScrollPane já estilizado (o scroll mostra o cabeçalho). */
    public JScrollPane comRolagem() {
        JScrollPane s = Rolagem.criar(this);
        s.setColumnHeaderView(getTableHeader());
        return s;
    }

    /** Dois cliques numa linha (ex.: abrir para editar ou ver detalhes). */
    public void addDuploCliqueListener(java.awt.event.ActionListener o) {
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && rowAtPoint(e.getPoint()) >= 0) {
                    o.actionPerformed(new java.awt.event.ActionEvent(Tabela.this,
                            java.awt.event.ActionEvent.ACTION_PERFORMED, "duploClique"));
                }
            }
        });
    }

    public void setMensagemVazia(String msg) {
        mensagemVazia = msg;
        repaint();
    }

    /**
     * Larguras preferidas das colunas. Colunas pequenas (até 130px) não encolhem
     * (datas e números não ficam cortados); as grandes absorvem a diferença.
     */
    public void setLarguras(int... larguras) {
        for (int i = 0; i < larguras.length && i < getColumnCount(); i++) {
            if (larguras[i] <= 0) continue;
            getColumnModel().getColumn(i).setPreferredWidth(larguras[i]);
            if (larguras[i] <= 130) getColumnModel().getColumn(i).setMinWidth(larguras[i]);
        }
    }

    public void esconderColuna(int col) {
        getColumnModel().getColumn(col).setMinWidth(0);
        getColumnModel().getColumn(col).setMaxWidth(0);
        getColumnModel().getColumn(col).setPreferredWidth(0);
    }

    /** A coluna vira uma "etiqueta" colorida (Aprovado, Prova, Manhã...). */
    public void setColunaEtiqueta(int col) {
        getColumnModel().getColumn(col).setCellRenderer(new RenderizadorEtiqueta());
    }

    /** A coluna (com Double de 0 a max) vira uma barrinha colorida + o número. */
    public void setColunaProgresso(int col, double max, boolean percentual) {
        getColumnModel().getColumn(col).setCellRenderer(new RenderizadorProgresso(max, percentual));
    }

    /** A coluna (com Double de 0 a 10) mostra a média colorida: verde, amarelo ou vermelho. */
    public void setColunaMedia(int col) {
        getColumnModel().getColumn(col).setCellRenderer(new RenderizadorMedia());
    }

    /** A coluna mostra um avatar redondo com as iniciais antes do nome. */
    public void setColunaAvatar(int col) {
        getColumnModel().getColumn(col).setCellRenderer(new RenderizadorAvatar());
    }

    private Color fundoDaLinha(int linha, boolean selecionada) {
        if (selecionada) return getSelectionBackground();
        if (linha == linhaHover) return Tema.LINHA_HOVER;
        return linha % 2 == 0 ? Color.WHITE : Tema.LINHA_ZEBRA;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (getRowCount() == 0) {
            Graphics2D g2 = Tema.suave(g);
            Icone ic = new Icone(Icone.Tipo.INFO, 30, new Color(196, 201, 214));
            int cx = getWidth() / 2;
            int cy = Math.max(60, getVisibleRect().height / 2 - 20);
            ic.paintIcon(this, g2, cx - 15, cy - 40);
            g2.setFont(Tema.NORMAL);
            g2.setColor(Tema.TEXTO_SUAVE);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(mensagemVazia, cx - fm.stringWidth(mensagemVazia) / 2, cy + 10);
            g2.dispose();
        }
    }

    // ------------------------------------------------------------------
    // Renderizadores (quem "desenha" cada célula)
    // ------------------------------------------------------------------

    private class RenderizadorTexto extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foco, int l, int c) {
            super.getTableCellRendererComponent(t, v, sel, false, l, c);
            setBorder(new EmptyBorder(0, 12, 0, 8));
            setBackground(fundoDaLinha(l, sel));
            setForeground(Tema.TEXTO);
            setFont(c == 0 || getColumnName(c).startsWith("Nome") ? Tema.NEGRITO : Tema.NORMAL);
            if (v instanceof Double) setText(Tema.media((Double) v));
            if (v == null || "".equals(v)) setText(v == null ? "—" : "");
            setToolTipText(v != null && v.toString().length() > 16 ? v.toString() : null);
            return this;
        }
    }

    private static class RenderizadorCabecalho extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foco, int l, int c) {
            super.getTableCellRendererComponent(t, v, false, false, l, c);
            setText(v == null ? "" : v.toString().toUpperCase());
            setFont(Tema.fonte(Font.BOLD, 11));
            setForeground(Tema.TEXTO_SUAVE);
            setBackground(new Color(248, 249, 252));
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, Tema.BORDA),
                    new EmptyBorder(0, 12, 0, 8)));
            return this;
        }
    }

    /** Desenha o texto dentro de uma "pílula" colorida. */
    private class RenderizadorEtiqueta extends JComponent implements TableCellRenderer {
        private String texto = "";
        private Color fundo = Color.WHITE;

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foco, int l, int c) {
            texto = v == null ? "" : v.toString();
            fundo = fundoDaLinha(l, sel);
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Tema.suave(g);
            g2.setColor(fundo);
            g2.fillRect(0, 0, getWidth(), getHeight());
            if (!texto.isEmpty()) {
                Color cor = Tema.corDaEtiqueta(texto);
                g2.setFont(Tema.fonte(Font.BOLD, 12));
                FontMetrics fm = g2.getFontMetrics();
                int w = fm.stringWidth(texto) + 22, h = 24;
                int x = 8, y = (getHeight() - h) / 2;
                g2.setColor(Tema.comAlfa(cor, 28));
                g2.fillRoundRect(x, y, w, h, h, h);
                g2.setColor(cor);
                g2.fillOval(x + 8, y + h / 2 - 3, 6, 6);
                g2.setColor(Tema.misturar(cor, Color.BLACK, 0.25));
                g2.drawString(texto, x + 17, y + (h - fm.getHeight()) / 2 + fm.getAscent());
            }
            g2.dispose();
        }
    }

    /** Barra de progresso colorida (verde/amarelo/vermelho) com o número ao lado. */
    private class RenderizadorProgresso extends JComponent implements TableCellRenderer {
        private final double max;
        private final boolean percentual;
        private Double valor;
        private Color fundo;

        RenderizadorProgresso(double max, boolean percentual) {
            this.max = max;
            this.percentual = percentual;
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foco, int l, int c) {
            valor = v instanceof Number ? ((Number) v).doubleValue() : null;
            fundo = fundoDaLinha(l, sel);
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Tema.suave(g);
            g2.setColor(fundo);
            g2.fillRect(0, 0, getWidth(), getHeight());
            int x = 12, larg = Math.max(40, Math.min(150, getWidth() - 80)), h = 8;
            int y = (getHeight() - h) / 2;
            g2.setColor(new Color(234, 236, 243));
            g2.fillRoundRect(x, y, larg, h, h, h);
            String texto = "—";
            if (valor != null) {
                double frac = Math.max(0, Math.min(1, valor / max));
                g2.setColor(Tema.corDaMedia(frac * 10));
                g2.fillRoundRect(x, y, (int) Math.round(larg * frac), h, h, h);
                texto = percentual ? Math.round(frac * 100) + "%" : Tema.media(valor);
            }
            g2.setFont(Tema.NEGRITO);
            g2.setColor(valor == null ? Tema.TEXTO_SUAVE : Tema.TEXTO);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(texto, x + larg + 12, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }
    }

    /** Média de 0 a 10 em negrito, com a cor da situação (ou "—" se não tem nota). */
    private class RenderizadorMedia extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foco, int l, int c) {
            super.getTableCellRendererComponent(t, v, sel, false, l, c);
            setBorder(new EmptyBorder(0, 12, 0, 8));
            setBackground(fundoDaLinha(l, sel));
            setFont(Tema.NEGRITO);
            if (v instanceof Number) {
                double m = ((Number) v).doubleValue();
                setText(Tema.media(m));
                setForeground(Tema.misturar(Tema.corDaMedia(m), Color.BLACK, 0.15));
            } else {
                setText("—");
                setForeground(Tema.TEXTO_SUAVE);
            }
            return this;
        }
    }

    /** Avatar redondo com as iniciais + o nome em negrito. */
    private class RenderizadorAvatar extends JComponent implements TableCellRenderer {
        private String nome = "";
        private Color fundo;

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foco, int l, int c) {
            nome = v == null ? "" : v.toString();
            fundo = fundoDaLinha(l, sel);
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Tema.suave(g);
            g2.setColor(fundo);
            g2.fillRect(0, 0, getWidth(), getHeight());
            Avatar.desenhar(g2, nome, 10, (getHeight() - 28) / 2, 28);
            g2.setFont(Tema.NEGRITO);
            g2.setColor(Tema.TEXTO);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(nome, 48, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }
    }
}
