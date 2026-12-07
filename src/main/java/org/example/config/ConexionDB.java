package org.example.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionDB {
    private static final String URL = "jdbc:mysql://localhost:3306/tecnorescate";
    private static final String USUARIO = "tecnorescate_app";

    private ConexionDB() {
    }

    public static Connection obtenerConexion() throws SQLException {
        String contrasena = System.getenv("DB_PASSWORD");
        if (contrasena == null || contrasena.isEmpty()) {
            throw new SQLException("La variable de entorno DB_PASSWORD no está configurada.");
        }
        return DriverManager.getConnection(URL, USUARIO, contrasena);
    }

    public static void cerrarConexion(Connection conexion)
            throws SQLException {

        if (conexion != null && !conexion.isClosed()) {
            conexion.close();
        }
    }

}
