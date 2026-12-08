package dao;

import model.ErroBancoException;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Abre conexões com o MySQL.
 *
 * Os dados de acesso ficam no arquivo "banco.properties", na pasta do projeto
 * (a mesma pasta do README), ou na pasta do .jar. Se o arquivo não existir, usa os valores padrão abaixo.
 *
 * O driver (mysql-connector-j-x.x.x.jar) precisa estar na pasta "lib" do projeto.
 */
public final class ConexaoBanco {

    private static final String ARQUIVO = "banco.properties";

    private final String url;
    private final String usuario;
    private final String senha;

    public ConexaoBanco(String url, String usuario, String senha) {
        this.url = url;
        this.usuario = usuario;
        this.senha = senha;
    }

    /** Lê o banco.properties (ou usa o padrão: localhost, usuário root, sem senha). */
    public static ConexaoBanco doArquivo() {
        Properties p = new Properties();
        Path arquivo = localizarArquivo();
        if (arquivo != null) {
            try (InputStream in = new FileInputStream(arquivo.toFile())) {
                p.load(new java.io.InputStreamReader(in, java.nio.charset.StandardCharsets.UTF_8));
            } catch (IOException e) {
                throw new ErroBancoException("Não foi possível ler o arquivo " + ARQUIVO + ".", e);
            }
        }
        return new ConexaoBanco(
                p.getProperty("url", "jdbc:mysql://localhost:3306/gerencia_alunos"
                        + "?useSSL=false&allowPublicKeyRetrieval=true"
                        + "&serverTimezone=America/Sao_Paulo&characterEncoding=UTF-8"),
                p.getProperty("usuario", "root"),
                p.getProperty("senha", ""));
    }

    /**
     * Procura o banco.properties: primeiro na pasta de onde o programa foi aberto;
     * depois na pasta do programa (classes compiladas ou .jar) e nas pastas acima dela.
     * Assim funciona tanto pelo VS Code/IntelliJ quanto pelo .jar da pasta dist.
     */
    private static Path localizarArquivo() {
        Path naPastaAtual = Path.of(ARQUIVO);
        if (Files.exists(naPastaAtual)) return naPastaAtual;
        try {
            Path pasta = Path.of(ConexaoBanco.class.getProtectionDomain().getCodeSource().getLocation().toURI())
                    .toAbsolutePath();
            for (int i = 0; pasta != null && i < 5; i++, pasta = pasta.getParent()) {
                Path candidato = pasta.resolve(ARQUIVO);
                if (Files.exists(candidato)) return candidato;
            }
        } catch (Exception ignorada) {
            // sem localização do programa: fica com os valores padrão
        }
        return null;
    }

    public Connection abrir() throws SQLException {
        return DriverManager.getConnection(url, usuario, senha);
    }

    /** Tenta conectar. Lança ErroBancoException com uma mensagem clara se não der. */
    public void testar() {
        try (Connection c = abrir()) {
            c.isValid(3);
        } catch (SQLException e) {
            throw DaoBase.traduzir(e);
        }
    }
}
