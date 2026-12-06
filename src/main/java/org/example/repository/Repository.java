package org.example.repository;

import org.example.dao.OrdenRecuperacionDAO;
import org.example.dao.SolicitanteDAO;
import org.example.model.OrdenRecuperacion;
import org.example.model.Solicitante;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class Repository {
    private final SolicitanteDAO solicitanteDAO;
    private final OrdenRecuperacionDAO ordenDAO;

    public Repository(SolicitanteDAO solicitanteDAO, OrdenRecuperacionDAO ordenDAO) {
        this.solicitanteDAO = solicitanteDAO;
        this.ordenDAO = ordenDAO;
    }

    public void registrarSolicitante(Solicitante solicitante) throws SQLException {
        if (buscarSolicitante(solicitante.getCodigo()) != null) {
            throw new IllegalArgumentException("Ya existe el solicitante " + solicitante.getCodigo() + ".");
        }
        try {
            solicitanteDAO.registrar(solicitante);
        } catch (SQLIntegrityConstraintViolationException error) {
            if (error.getErrorCode() == 1062) {
                throw new IllegalArgumentException("Ya existe el solicitante " + solicitante.getCodigo() + ".", error);
            }
            throw error;
        }
    }

    public Solicitante buscarSolicitante(String codigo) throws SQLException {
        return solicitanteDAO.buscarPorCodigo(codigo);
    }

    public List<Solicitante> listarSolicitantes() throws SQLException {
        return solicitanteDAO.listar();
    }

    public void registrarOrden(OrdenRecuperacion orden) throws SQLException {
        registrarOrden(orden, false);
    }

    public void registrarOrden(OrdenRecuperacion orden, boolean solicitanteNuevo) throws SQLException {
        if (existeCodigoOrden(orden.getCodigo())) {
            throw new IllegalArgumentException("Ya existe la orden " + orden.getCodigo() + ".");
        }
        try {
            ordenDAO.registrar(orden, solicitanteNuevo);
        } catch (SQLIntegrityConstraintViolationException error) {
            if (error.getErrorCode() == 1062) {
                throw new IllegalArgumentException("Ya existe la orden " + orden.getCodigo() + ".", error);
            }
            throw error;
        }
    }

    public List<OrdenRecuperacion> listarOrdenes() throws SQLException {
        return ordenDAO.listar();
    }

    public List<OrdenRecuperacion> listarOrdenes(String texto) throws SQLException {
        return buscarOrdenes(listarOrdenes(), texto);
    }

    public List<OrdenRecuperacion> buscarOrdenes(List<OrdenRecuperacion> ordenes, String texto) {
        if (texto == null || texto.isBlank()) {
            return ordenes;
        }

        String filtro = texto.strip().toLowerCase(Locale.ROOT);
        List<OrdenRecuperacion> coincidencias = new ArrayList<>();
        for (OrdenRecuperacion orden : ordenes) {
            String codigo = orden.getCodigo().toLowerCase(Locale.ROOT);
            String nombre = orden.getSolicitante().getNombre().toLowerCase(Locale.ROOT);
            if (codigo.contains(filtro) || nombre.contains(filtro)) {
                coincidencias.add(orden);
            }
        }
        return coincidencias;
    }

    public void actualizarOrden(OrdenRecuperacion orden) throws SQLException {
        actualizarOrden(orden, false);
    }

    public void actualizarOrden(OrdenRecuperacion orden, boolean solicitanteNuevo) throws SQLException {
        ordenDAO.actualizar(orden, solicitanteNuevo);
    }

    public void eliminarOrden(String codigo) throws SQLException {
        ordenDAO.eliminar(codigo);
    }

    public boolean existeCodigoOrden(String codigo) throws SQLException {
        return ordenDAO.existeCodigo(codigo);
    }

    public int contarOrdenesPorSolicitante(String codigoSolicitante) throws SQLException {
        return ordenDAO.contarPorSolicitante(codigoSolicitante);
    }
}
