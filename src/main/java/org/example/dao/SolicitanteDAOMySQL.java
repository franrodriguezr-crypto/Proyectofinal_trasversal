package org.example.dao;

import org.example.config.ConexionDB;
import org.example.model.Solicitante;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SolicitanteDAOMySQL implements SolicitanteDAO {
    @Override
    public void registrar(Solicitante solicitante) throws SQLException {
        try (Connection conexion = ConexionDB.obtenerConexion()) {
            registrar(conexion, solicitante);
        }
    }

    static void registrar(Connection conexion, Solicitante solicitante) throws SQLException {
        String sql = "INSERT INTO solicitante (codigo, nombre, correo) VALUES (?, ?, ?)";
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, solicitante.getCodigo());
            sentencia.setString(2, solicitante.getNombre());
            sentencia.setString(3, solicitante.getCorreo());

            if (sentencia.executeUpdate() != 1) {
                throw new SQLException("No se pudo registrar el solicitante.");
            }
        }
    }

    @Override
    public Solicitante buscarPorCodigo(String codigo) throws SQLException {
        String sql = "SELECT codigo, nombre, correo FROM solicitante WHERE codigo = ?";
        try (Connection conexion = ConexionDB.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, codigo);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    return leerSolicitante(resultado);
                }
                return null;
            }
        }
    }

    @Override
    public List<Solicitante> listar() throws SQLException {
        String sql = "SELECT codigo, nombre, correo FROM solicitante ORDER BY codigo";
        List<Solicitante> solicitantes = new ArrayList<>();
        try (Connection conexion = ConexionDB.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                solicitantes.add(leerSolicitante(resultado));
            }
        }
        return solicitantes;
    }

    private Solicitante leerSolicitante(ResultSet resultado) throws SQLException {
        String codigo = resultado.getString("codigo");
        try {
            return new Solicitante(codigo, resultado.getString("nombre"), resultado.getString("correo"));
        } catch (IllegalArgumentException error) {
            throw new SQLException("Datos inválidos en el solicitante " + codigo + ".", error);
        }
    }
}
