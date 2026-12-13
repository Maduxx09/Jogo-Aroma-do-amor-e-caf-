package com.mycompany.jogo.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Conexão com o PostgreSQL. Ajuste USER e PASS para os do seu computador.
 */
public class ConnectionFactory {

    private static final String URL = "jdbc:postgresql://localhost:5432/aroma_amor_cafe";
    private static final String USER = "postgres";
    private static final String PASS = "postgresql";

    public static Connection getConnection() throws SQLException {
        DriverManager.setLoginTimeout(3);
        return DriverManager.getConnection(URL, USER, PASS);
    }
}
