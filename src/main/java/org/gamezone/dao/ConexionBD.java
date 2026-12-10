package org.gamezone.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {
    private static final String URL = "jdbc:mysql://bejb244se3wfhy3zr335-mysql.services.clever-cloud.com:3306/bejb244se3wfhy3zr335?useSSL=true&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USER = "uwu3k5kg78zl4y85";
    private static final String PASSWORD = "DTZvXjvgaUTXC1rG03E9";

    public static Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}