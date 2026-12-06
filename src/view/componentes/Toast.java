package view.componentes;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Notificação que aparece no canto da janela e some sozinha
 * (não trava a tela como o JOptionPane).
 */
public final class Toast {

    public enum Tipo { SUCESSO, ERRO, INFO }

    private static JWindow atual;
    private static Timer timerAtual;

    private Toast() { }

    public static void mostrar(Component origem, String mensagem, Tipo tipo) {
        Window dona = origem instanceof Window ? (Window) origem : SwingUtilities.getWindowAncestor(origem);
        if (dona == null || !dona.isShowing()) return;
        if (atual != null) { atual.dispose(); timerAtual.stop(); }

        Color cor = tipo == Tipo.SUCESSO ? Tema.SUCESSO : tipo == Tipo.ERRO ? Tema.ERRO : Tema.PRIMARIA;
        Icone.Tipo icone = tipo == Tipo.SUCESSO ? Icone.Tipo.CHECK : tipo == Tipo.ERRO ? Icone.Tipo.ALERTA : Icone.Tipo.INFO;

        JPanel painel = new JPanel(new BorderLayout(12, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Tema.suave(g);
                g2.setColor(new Color(0, 0, 0, 30));
                g2.fillRoundRect(2, 4, getWidth() - 4, getHeight() - 4, 16, 16);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth() - 4, getHeight() - 6, 16, 16);
                g2.setColor(cor);
                g2.fillRoundRect(0, 0, 6, getHeight() - 6, 6, 6);
                g2.dispose();
            }
        };
        painel.setOpaque(false);
        painel.setBorder(new EmptyBorder(14, 20, 18, 22));

        JLabel bolinha = new JLabel(new Icone(icone, 20, cor));
        JLabel texto = new JLabel("<html><div style='width:260px'>" + mensagem + "</div></html>");
        texto.setFont(Tema.NORMAL);
        texto.setForeground(Tema.TEXTO);
        painel.add(bolinha, BorderLayout.WEST);
        painel.add(texto, BorderLayout.CENTER);

        JWindow janela = new JWindow(dona);
        try {
            janela.setBackground(new Color(0, 0, 0, 0));   // janela transparente (só o cartão aparece)
        } catch (Exception e) {
            painel.setOpaque(true);                        // sistema sem transparência: fundo branco
            painel.setBackground(Color.WHITE);
        }
        janela.setContentPane(painel);
        janela.pack();
        int x = dona.getX() + dona.getWidth() - janela.getWidth() - 28;
        int yFinal = dona.getY() + dona.getHeight() - janela.getHeight() - 28;
        janela.setLocation(x, yFinal + 20);
        try { janela.setOpacity(0f); } catch (Exception e) { /* sem transparência no sistema */ }
        janela.setVisible(true);
        atual = janela;

        // animação: sobe e aparece, espera, depois desaparece
        final long inicio = System.currentTimeMillis();
        final int duracao = tipo == Tipo.ERRO ? 4200 : 3000;
        timerAtual = new Timer(15, null);
        timerAtual.addActionListener(e -> {
            long t = System.currentTimeMillis() - inicio;
            float opacidade;
            int desloc;
            if (t < 220) {
                double p = t / 220.0;
                opacidade = (float) p;
                desloc = (int) (20 * (1 - p) * (1 - p));
            } else if (t < duracao) {
                opacidade = 1f;
                desloc = 0;
            } else if (t < duracao + 300) {
                opacidade = 1f - (t - duracao) / 300f;
                desloc = 0;
            } else {
                ((Timer) e.getSource()).stop();
                janela.dispose();
                return;
            }
            try { janela.setOpacity(Math.max(0f, Math.min(1f, opacidade))); } catch (Exception ex) { /* ignora */ }
            janela.setLocation(x, yFinal + desloc);
        });
        timerAtual.start();
    }
}
