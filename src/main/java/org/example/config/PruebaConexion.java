package org.example.config;

import java.sql.Connection;
import java.sql.SQLException;


public class PruebaConexion {
    public static void main(String[] args) {

        try (Connection con = ConexionDB.obtenerConexion()) {

            System.out.println("Conexion abierta: " + !con.isClosed());

            ConexionDB.cerrarConexion(con);

            System.out.println("Conexion cerrada: " + con.isClosed());

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}