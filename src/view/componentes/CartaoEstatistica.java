package view.componentes;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

/**
 * Cartão com um número grande (ex.: "13 Alunos").
 * O número "conta" até o valor com uma animação, e o cartão pode ser clicável.
 */
public class CartaoEstatistica extends Cartao {

    private final JLabel lblValor = new JLabel("0");
    private final JLabel lblRotulo;
    private final JLabel lblDetalhe = Tema.dica(" ");
    private final Color cor;
    private final List<ActionListener> ouvintes = new ArrayList<>();
    private String comando;
    private int valorAtual = 0;
    private Timer animacao;

    public CartaoEstatistica(String rotulo, Icone.Tipo icone, Color cor) {
        super();
        this.cor = cor;
        setLayout(new BorderLayout(14, 0));

        JComponent bolinha = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Tema.suave(g);
                g2.setColor(Tema.comAlfa(cor, 30));
                g2.fillRoundRect(0, 0, 48, 48, 16, 16);
                new Icone(icone, 24, cor).paintIcon(this, g2, 12, 12);
                g2.dispose();
            }
        };
        bolinha.setPreferredSize(new Dimension(48, 48));
        JPanel envolve = new JPanel(new GridBagLayout());   // centraliza na vertical
        envolve.setOpaque(false);
        envolve.add(bolinha);

        lblValor.setFont(Tema.fonte(Font.BOLD, 28));
        lblValor.setForeground(Tema.TEXTO);
        lblRotulo = new JLabel(rotulo);
        lblRotulo.setFont(Tema.fonte(Font.BOLD, 13));
        lblRotulo.setForeground(Tema.TEXTO_SUAVE);

        JPanel textos = new JPanel(new GridLayout(0, 1, 0, 0));
        textos.setOpaque(false);
        textos.add(lblRotulo);
        textos.add(lblValor);
        textos.add(lblDetalhe);

        add(envolve, BorderLayout.WEST);
        add(textos, BorderLayout.CENTER);
    }

    /** Torna o cartão clicável: ao clicar, avisa os ouvintes com este comando. */
    public void setComando(String comando) {
        this.comando = comando;
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setToolTipText("Abrir " + lblRotulo.getText());
        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { setDestaque(Tema.comAlfa(cor, 160)); }
            @Override public void mouseExited(MouseEvent e) { setDestaque(null); }
            @Override
            public void mouseClicked(MouseEvent e) {
                ActionEvent ev = new ActionEvent(CartaoEstatistica.this, ActionEvent.ACTION_PERFORMED, comando);
                for (ActionListener o : ouvintes) o.actionPerformed(ev);
            }
        });
    }

    public void addActionListener(ActionListener o) { ouvintes.add(o); }

    /** Anima o número de onde está até o novo valor. */
    public void setValor(int novo) {
        if (animacao != null) animacao.stop();
        final int de = valorAtual;
        final long inicio = System.currentTimeMillis();
        animacao = new Timer(20, e -> {
            double t = Math.min(1, (System.currentTimeMillis() - inicio) / 600.0);
            double suave = 1 - Math.pow(1 - t, 3);
            valorAtual = (int) Math.round(de + (novo - de) * suave);
            lblValor.setText(String.valueOf(valorAtual));
            if (t >= 1) ((Timer) e.getSource()).stop();
        });
        animacao.start();
    }

    /** Valor em texto (ex.: média "7,5"), sem animação. */
    public void setValorTexto(String texto, Color corTexto) {
        if (animacao != null) animacao.stop();
        lblValor.setText(texto);
        lblValor.setForeground(corTexto == null ? Tema.TEXTO : corTexto);
    }

    public void setDetalhe(String texto) { lblDetalhe.setText(texto); }
}
