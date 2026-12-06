package org.example.config;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class PruebaConexion {
    public static void main(String[] args) {

        String sql = "SELECT * FROM solicitante";

        try (
                Connection con = ConexionDB.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()
        ) {

            while (rs.next()) {

                System.out.println(rs.getString("codigo"));
                System.out.println(rs.getString("nombre"));
                System.out.println(rs.getString("correo"));
                System.out.println("--------------------");

            }

        } catch (SQLException e) {

            System.out.println("Error: " + e.getMessage());

        }
    }
}