package org.example.dao;

import org.example.model.Solicitante;

import java.sql.SQLException;
import java.util.List;

public interface SolicitanteDAO {
    void registrar(Solicitante solicitante) throws SQLException;

    Solicitante buscarPorCodigo(String codigo) throws SQLException;

    List<Solicitante> listar() throws SQLException;
}
