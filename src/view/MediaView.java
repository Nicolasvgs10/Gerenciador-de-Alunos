package view;

import view.componentes.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.List;

/**
 * Médias (UC012 calcular, UC013 consultar).
 * A View só mostra: quem calcula a média é o Model, pela regra da disciplina (RN004).
 */
public class MediaView extends Pagina {

    private final Combo<Opcao> comboTurma = new Combo<>();
    private final Combo<Opcao> comboDisciplina = new Combo<>();
    private final JLabel lblRegra = Tema.dica(" ");

    private final CartaoEstatistica cMedia = new CartaoEstatistica("Média da turma", Icone.Tipo.MEDIAS, Tema.PRIMARIA);
    private final CartaoEstatistica cAprovados = new CartaoEstatistica("Aprovados", Icone.Tipo.CHECK, Tema.SUCESSO);
    private final CartaoEstatistica cRecuperacao = new CartaoEstatistica("Recuperação", Icone.Tipo.ALERTA, Tema.AVISO);
    private final CartaoEstatistica cReprovados = new CartaoEstatistica("Reprovados", Icone.Tipo.ALERTA, Tema.ERRO);

    private final DefaultTableModel modelo = Tabela.modeloSomenteLeitura("Aluno", "Média", "Situação", "Atividades com nota");
    private final Tabela tabela = new Tabela(modelo);

    public MediaView() {
        super("Médias", "Calculadas automaticamente a partir das notas, pela regra de cada disciplina");

        lblRegra.setIcon(new Icone(Icone.Tipo.INFO, 15, Tema.TEXTO_SUAVE));
        lblRegra.setIconTextGap(8);
        Cartao filtros = new Cartao();
        filtros.add(new GradeResponsiva(240, 14, Tema.campo("Turma", comboTurma), Tema.campo("Disciplina", comboDisciplina)),
                BorderLayout.CENTER);
        filtros.add(lblRegra, BorderLayout.SOUTH);

        JPanel numeros = new GradeResponsiva(200, 18, cMedia, cAprovados, cRecuperacao, cReprovados);

        tabela.setColunaAvatar(0);
        tabela.setColunaProgresso(1, 10, false);
        tabela.setColunaEtiqueta(2);
        tabela.setLarguras(280, 220, 140, 150);
        tabela.setMensagemVazia("Nenhum aluno nesta turma");
        Cartao cartaoTabela = new Cartao("Médias dos alunos", "Aprovado: 7 ou mais  •  Recuperação: de 5 a 6,99  •  Reprovado: abaixo de 5");
        cartaoTabela.add(tabela.comRolagem(), BorderLayout.CENTER);

        JPanel topo = new JPanel(new BorderLayout(0, 18));
        topo.setOpaque(false);
        topo.add(filtros, BorderLayout.NORTH);
        topo.add(numeros, BorderLayout.CENTER);

        JPanel corpo = new JPanel(new BorderLayout(0, 18));
        corpo.setOpaque(false);
        corpo.add(topo, BorderLayout.NORTH);
        corpo.add(cartaoTabela, BorderLayout.CENTER);
        setConteudo(corpo);
    }

    // ===== O Controller LÊ =====
    public int getIdTurma() { return comboTurma.getIdSelecionado(); }
    public int getIdDisciplina() { return comboDisciplina.getIdSelecionado(); }

    // ===== O Controller OUVE =====
    public void addTurmaAlteradaListener(ActionListener o) { comboTurma.aoMudar(o); }
    public void addDisciplinaAlteradaListener(ActionListener o) { comboDisciplina.aoMudar(o); }

    // ===== O Controller ATUALIZA =====
    public void carregarTurmas(List<Opcao> l) { comboTurma.setItens(l); }
    public void carregarDisciplinas(List<Opcao> l) { comboDisciplina.setItens(l); }
    public void setRegra(String texto) { lblRegra.setText(texto); }

    /** mediaTurma: null quando ainda não há notas (FA01). */
    public void setResumo(Double mediaTurma, int aprovados, int recuperacao, int reprovados, int semNotas) {
        if (mediaTurma == null) {
            cMedia.setValorTexto("—", Tema.TEXTO_SUAVE);
            cMedia.setDetalhe("ainda sem notas");
        } else {
            cMedia.setValorTexto(Tema.media(mediaTurma), Tema.corDaMedia(mediaTurma));
            cMedia.setDetalhe(semNotas > 0 ? semNotas + " aluno(s) sem notas" : "todos com nota");
        }
        cAprovados.setValor(aprovados);
        cRecuperacao.setValor(recuperacao);
        cReprovados.setValor(reprovados);
    }

    public void limparTabela() { modelo.setRowCount(0); }

    public void adicionarAluno(String nome, Double media, String situacao, String atividadesComNota) {
        modelo.addRow(new Object[]{nome, media, situacao, atividadesComNota});
    }
}
