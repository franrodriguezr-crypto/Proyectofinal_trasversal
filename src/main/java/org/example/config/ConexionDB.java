package org.example.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionDB {
    private static final String URL="jdbc:mysql://localhost:3306/tecnorescate";
    private static final String USER="tecnorescate_app";
    private static final String CONTRASENA= System.getenv("DB_PASSWORD");

    private ConexionDB(){
    }
    public static Connection obtenerConexion() throws SQLException{
        return DriverManager.getConnection(URL, USER, CONTRASENA);
    }
}
