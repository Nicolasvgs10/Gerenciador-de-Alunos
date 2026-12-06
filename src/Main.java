import controller.LoginController;
import dao.ConexaoBanco;
import dao.PersistenciaMySQL;
import model.DadosExemplo;
import model.ErroBancoException;
import model.Persistencia;
import model.SistemaModel;
import model.UserProfessor;
import view.componentes.Tema;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/**
 * Ponto de partida do sistema: liga Model, View e Controller (Aula 09).
 *
 * Banco de dados: tenta conectar ao MySQL (dados de acesso no arquivo banco.properties).
 * Se não conseguir, avisa e abre o sistema só na memória, como antes.
 *
 * Login de teste: usuário "jorge", senha "1234". Na primeira vez que o sistema
 * roda com um banco vazio, o professor jorge é criado com os dados de exemplo.
 */
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Tema.aplicar();                                   // visual do sistema (sempre primeiro)

            Persistencia banco = conectarAoBanco();
            SistemaModel model = new SistemaModel(banco);     // back-end

            try {
                if (!model.existeProfessor("jorge")) {
                    UserProfessor prof = model.cadastrarProfessor("jorge", "1234");
                    DadosExemplo.carregar(prof);              // tire esta linha para começar vazio
                }
            } catch (ErroBancoException ex) {
                JOptionPane.showMessageDialog(null, "Erro ao preparar os dados de exemplo:\n" + ex.getMessage(),
                        "Banco de dados", JOptionPane.ERROR_MESSAGE);
            }

            String onde = model.isUsandoBanco() ? "banco MySQL" : "só memória";
            LoginController.abrir(model, "Teste: usuário jorge · senha 1234 · " + onde);
        });
    }

    /** MySQL se conectar; senão, só memória (com aviso). */
    private static Persistencia conectarAoBanco() {
        try {
            PersistenciaMySQL mysql = new PersistenciaMySQL(ConexaoBanco.doArquivo());
            mysql.testarConexao();
            return mysql;
        } catch (ErroBancoException ex) {
            JOptionPane.showMessageDialog(null,
                    ex.getMessage() + "\n\nO sistema vai abrir só na memória: os dados somem ao fechar.",
                    "Banco de dados", JOptionPane.WARNING_MESSAGE);
            return Persistencia.MEMORIA;
        }
    }
}
