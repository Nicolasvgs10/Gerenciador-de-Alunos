package view.componentes;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * JButton arredondado, com cor que muda ao passar o mouse e ao clicar.
 * Continua sendo um JButton: addActionListener funciona igual à Aula 08.
 */
public class Botao extends JButton {

    public enum Estilo { PRIMARIO, SECUNDARIO, PERIGO, SUCESSO }

    private final Estilo estilo;

    public Botao(String texto, Estilo estilo) {
        this(texto, null, estilo);
    }

    public Botao(String texto, Icone.Tipo icone, Estilo estilo) {
        super(texto);
        this.estilo = estilo;
        setFont(Tema.NEGRITO);
        setForeground(estilo == Estilo.SECUNDARIO ? Tema.TEXTO : Color.WHITE);
        if (icone != null) {
            setIcon(new Icone(icone, 16, getForeground()));
            setIconTextGap(8);
        }
        setContentAreaFilled(false);   // quem pinta o fundo é o paintComponent
        setBorderPainted(false);
        setFocusPainted(false);
        setRolloverEnabled(true);
        setOpaque(false);
        setBorder(new EmptyBorder(10, 18, 10, 18));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    /** Troca o ícone do botão (ex.: "+" vira "✓" no modo de edição). null = sem ícone. */
    public void setIcone(Icone.Tipo tipo) {
        setIcon(tipo == null ? null : new Icone(tipo, 16, getForeground()));
        setIconTextGap(8);
    }

    private Color corBase() {
        switch (estilo) {
            case PERIGO:  return Tema.ERRO;
            case SUCESSO: return Tema.SUCESSO;
            case SECUNDARIO: return Color.WHITE;
            default: return Tema.PRIMARIA;
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Tema.suave(g);
        Color cor = corBase();
        ButtonModel m = getModel();
        if (!isEnabled()) {
            cor = new Color(209, 213, 219);
        } else if (m.isPressed()) {
            cor = estilo == Estilo.SECUNDARIO ? new Color(229, 231, 240) : Tema.misturar(cor, Color.BLACK, 0.18);
        } else if (m.isRollover()) {
            cor = estilo == Estilo.SECUNDARIO ? new Color(243, 244, 250) : Tema.misturar(cor, Color.BLACK, 0.09);
        }
        int w = getWidth(), h = getHeight();
        if (isEnabled() && estilo != Estilo.SECUNDARIO) {   // sombra colorida embaixo
            g2.setColor(Tema.comAlfa(corBase(), m.isRollover() ? 70 : 40));
            g2.fillRoundRect(1, 3, w - 2, h - 2, 12, 12);
        }
        g2.setColor(cor);
        g2.fillRoundRect(0, 0, w, h - 2, 12, 12);
        if (estilo == Estilo.SECUNDARIO) {
            g2.setColor(m.isRollover() ? Tema.PRIMARIA : Tema.BORDA);
            g2.drawRoundRect(0, 0, w - 1, h - 3, 12, 12);
        }
        g2.dispose();
        super.paintComponent(g);   // desenha texto e ícone por cima
    }
}
