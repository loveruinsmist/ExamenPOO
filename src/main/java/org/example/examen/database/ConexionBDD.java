package org.example.examen.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class ConexionBDD {
    private static final String URL = "jdbc:mysql://localhost:3306/pixelverse";
    private static final String USUARIO = "root";
    private static final String CLAVE = "";

    private ConexionBDD() {
    }

    public static Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }
}