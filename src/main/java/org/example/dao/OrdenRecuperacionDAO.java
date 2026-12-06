package org.example.dao;

import org.example.model.OrdenRecuperacion;

import java.sql.SQLException;
import java.util.List;

public interface OrdenRecuperacionDAO {
    void registrar(OrdenRecuperacion orden) throws SQLException;

    List<OrdenRecuperacion> listar() throws SQLException;

    void actualizar(OrdenRecuperacion orden) throws SQLException;

    void eliminar(String codigo) throws SQLException;

    boolean existeCodigo(String codigo) throws SQLException;

    int contarPorSolicitante(String codigoSolicitante) throws SQLException;
}
