package com.mycompany.jogo.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Esqueleto — configure URL, usuário e senha do PostgreSQL depois.
 */
public class ConnectionFactory {

    private static final String URL = "jdbc:postgresql://localhost:5432/aroma_cafe";
    private static final String USER = "postgres";
    private static final String PASS = "postgresql";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }
}
