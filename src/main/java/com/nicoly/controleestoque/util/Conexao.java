package com.nicoly.controleestoque.util;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class Conexao {

    private static final String URL_PADRAO = "jdbc:postgresql://localhost:5432/controle_estoque";
    private static final Properties arquivo = carregarArquivo();

    private static Properties carregarArquivo() {
        Properties props = new Properties();
        Path caminho = Paths.get(System.getProperty("user.home"), ".controle-estoque.properties");
        if (Files.exists(caminho)) {
            try (InputStream in = Files.newInputStream(caminho)) {
                props.load(in);
            } catch (IOException e) {
                throw new IllegalStateException("Não foi possível ler o arquivo " + caminho, e);
            }
        }
        return props;
    }

    private static String config(String nome, String padrao) {
        String valor = System.getenv(nome);
        if (valor == null || valor.isBlank()) {
            valor = arquivo.getProperty(nome);
        }
        return (valor == null || valor.isBlank()) ? padrao : valor;
    }

    public static Connection abrir() throws SQLException {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver do PostgreSQL não encontrado.", e);
        }

        String url = config("DB_URL", URL_PADRAO);
        String usuario = config("DB_USER", null);
        String senha = config("DB_PASSWORD", null);

        if (usuario == null || senha == null) {
            throw new SQLException("Configure DB_USER e DB_PASSWORD no arquivo "
                    + "~/.controle-estoque.properties ou como variáveis de ambiente.");
        }
        return DriverManager.getConnection(url, usuario, senha);
    }
}