package org.example.dao;

import org.example.config.ConexionDB;
import org.example.model.OrdenRecuperacion;
import org.example.model.RecuperacionDisco;
import org.example.model.RecuperacionMemoria;
import org.example.model.Solicitante;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;

public class OrdenRecuperacionDAOMySQL implements OrdenRecuperacionDAO {
    private static final int MAXIMO_ORDENES = 5;
    private static final String DISCO = "RecuperacionDisco";
    private static final String MEMORIA = "RecuperacionMemoria";
    private static final String CONSULTAR_ORDEN_PARA_MODIFICAR =
            "SELECT tipo, solicitante_codigo FROM OrdenRecuperacion WHERE codigo = ? FOR UPDATE";

    @Override
    public void registrar(OrdenRecuperacion orden) throws SQLException {
        registrar(orden, false);
    }

    @Override
    public void registrar(OrdenRecuperacion orden, boolean solicitanteNuevo) throws SQLException {
        String tipo = obtenerTipo(orden);
        String sql = """
                INSERT INTO OrdenRecuperacion
                (descripcion, cantidad_equipos, estado, tipo, solicitante_codigo, codigo)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (Connection conexion = ConexionDB.obtenerConexion()) {
            conexion.setAutoCommit(false);
            try {
                if (solicitanteNuevo) {
                    registrarSolicitante(conexion, orden.getSolicitante());
                }
                verificarCupo(conexion, orden.getSolicitante().getCodigo());
                guardarDatosComunes(conexion, sql, orden, tipo, "Pendiente");
                guardarDetalle(conexion, orden, true);
                conexion.commit();
            } catch (SQLException | RuntimeException error) {
                revertir(conexion, error);
                throw error;
            }
        }
    }

    @Override
    public List<OrdenRecuperacion> listar() throws SQLException {
        String sql = """
                SELECT o.codigo, o.descripcion, o.cantidad_equipos, o.estado, o.tipo,
                       s.codigo AS solicitante_codigo, s.nombre, s.correo,
                       d.gigabytes, d.prioridad, m.medio, m.entrega
                FROM OrdenRecuperacion o
                JOIN solicitante s ON s.codigo = o.solicitante_codigo
                LEFT JOIN recuperacion_disco d ON d.codigo = o.codigo
                LEFT JOIN recuperacion_memoria m ON m.codigo = o.codigo
                ORDER BY o.codigo
                """;
        List<OrdenRecuperacion> ordenes = new ArrayList<>();
        try (Connection conexion = ConexionDB.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                ordenes.add(leerOrden(resultado));
            }
        }
        return ordenes;
    }

    @Override
    public void actualizar(OrdenRecuperacion orden) throws SQLException {
        actualizar(orden, false);
    }

    @Override
    public void actualizar(OrdenRecuperacion orden, boolean solicitanteNuevo) throws SQLException {
        String tipo = obtenerTipo(orden);
        String sql = """
                UPDATE OrdenRecuperacion
                SET descripcion = ?, cantidad_equipos = ?, estado = ?, tipo = ?, solicitante_codigo = ?
                WHERE codigo = ?
                """;
        try (Connection conexion = ConexionDB.obtenerConexion()) {
            conexion.setAutoCommit(false);
            try (PreparedStatement consulta = conexion.prepareStatement(CONSULTAR_ORDEN_PARA_MODIFICAR)) {
                consulta.setString(1, orden.getCodigo());
                String tipoAnterior;
                String codigoAnterior;
                try (ResultSet resultado = consulta.executeQuery()) {
                    verificarOrdenExistente(resultado, orden.getCodigo());
                    tipoAnterior = resultado.getString("tipo");
                    codigoAnterior = resultado.getString("solicitante_codigo");
                }

                if (solicitanteNuevo) {
                    registrarSolicitante(conexion, orden.getSolicitante());
                }
                String codigoDestino = orden.getSolicitante().getCodigo();
                if (!codigoDestino.equals(codigoAnterior)) {
                    verificarCupo(conexion, codigoDestino);
                }

                guardarDatosComunes(conexion, sql, orden, tipo, orden.getEstado());
                boolean cambioTipo = !tipo.equals(tipoAnterior);
                if (cambioTipo) {
                    eliminarDetalle(conexion, orden.getCodigo(), tipoAnterior);
                }
                guardarDetalle(conexion, orden, cambioTipo);
            } catch (SQLException | RuntimeException error) {
                revertir(conexion, error);
                throw error;
            }
            confirmar(conexion);
        }
    }

    @Override
    public void eliminar(String codigo) throws SQLException {
        String sql = "DELETE FROM OrdenRecuperacion WHERE codigo = ?";
        try (Connection conexion = ConexionDB.obtenerConexion()) {
            conexion.setAutoCommit(false);
            try (PreparedStatement consulta = conexion.prepareStatement(CONSULTAR_ORDEN_PARA_MODIFICAR)) {
                consulta.setString(1, codigo);
                String tipo;
                try (ResultSet resultado = consulta.executeQuery()) {
                    verificarOrdenExistente(resultado, codigo);
                    tipo = resultado.getString("tipo");
                }
                eliminarDetalle(conexion, codigo, tipo);

                try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
                    sentencia.setString(1, codigo);
                    ejecutarCambio(sentencia, "eliminar la orden");
                }
            } catch (SQLException | RuntimeException error) {
                revertir(conexion, error);
                throw error;
            }
            confirmar(conexion);
        }
    }

    @Override
    public boolean existeCodigo(String codigo) throws SQLException {
        String sql = "SELECT codigo FROM OrdenRecuperacion WHERE codigo = ?";
        try (Connection conexion = ConexionDB.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, codigo);
            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next();
            }
        }
    }

    @Override
    public int contarPorSolicitante(String codigoSolicitante) throws SQLException {
        try (Connection conexion = ConexionDB.obtenerConexion()) {
            return contarPorSolicitante(conexion, codigoSolicitante);
        }
    }

    private int contarPorSolicitante(Connection conexion, String codigoSolicitante) throws SQLException {
        String sql = "SELECT COUNT(*) FROM OrdenRecuperacion WHERE solicitante_codigo = ?";
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, codigoSolicitante);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    return resultado.getInt(1);
                }
                throw new SQLException("No se pudo contar las órdenes del solicitante.");
            }
        }
    }

    private void registrarSolicitante(Connection conexion, Solicitante solicitante) throws SQLException {
        try {
            SolicitanteDAOMySQL.registrar(conexion, solicitante);
        } catch (SQLIntegrityConstraintViolationException error) {
            if (error.getErrorCode() == 1062) {
                throw new IllegalArgumentException("Ya existe el solicitante " + solicitante.getCodigo() + ".", error);
            }
            throw error;
        }
    }

    private void verificarCupo(Connection conexion, String codigoSolicitante) throws SQLException {
        // El bloqueo se mantiene hasta el commit o rollback de la orden.
        String sql = "SELECT codigo FROM solicitante WHERE codigo = ? FOR UPDATE";
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, codigoSolicitante);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (!resultado.next()) {
                    throw new IllegalArgumentException("No existe el solicitante " + codigoSolicitante + ".");
                }
            }
        }

        if (contarPorSolicitante(conexion, codigoSolicitante) >= MAXIMO_ORDENES) {
            throw new IllegalArgumentException("El solicitante " + codigoSolicitante + " ya tiene cinco órdenes. R2 permite hasta cinco, contando todos los estados.");
        }
    }

    private void verificarOrdenExistente(ResultSet resultado, String codigo) throws SQLException {
        if (!resultado.next()) {
            throw new IllegalArgumentException("No existe la orden " + codigo + ".");
        }
    }

    private void guardarDatosComunes(Connection conexion, String sql, OrdenRecuperacion orden,
                                    String tipo, String estado) throws SQLException {
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, orden.getDescripcion());
            sentencia.setInt(2, orden.getCantidadEquipos());
            sentencia.setString(3, estado);
            sentencia.setString(4, tipo);
            sentencia.setString(5, orden.getSolicitante().getCodigo());
            sentencia.setString(6, orden.getCodigo());
            ejecutarCambio(sentencia, "guardar los datos de la orden");
        }
    }

    private void guardarDetalle(Connection conexion, OrdenRecuperacion orden, boolean registrar) throws SQLException {
        String sql;
        if (orden instanceof RecuperacionDisco disco) {
            if (registrar) {
                sql = "INSERT INTO recuperacion_disco (gigabytes, prioridad, codigo) VALUES (?, ?, ?)";
            } else {
                sql = "UPDATE recuperacion_disco SET gigabytes = ?, prioridad = ? WHERE codigo = ?";
            }
            try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
                sentencia.setInt(1, disco.getGigabytes());
                sentencia.setString(2, disco.getPrioridad());
                sentencia.setString(3, orden.getCodigo());
                ejecutarCambio(sentencia, "guardar el detalle de disco");
            }
        } else if (orden instanceof RecuperacionMemoria memoria) {
            if (registrar) {
                sql = "INSERT INTO recuperacion_memoria (medio, entrega, codigo) VALUES (?, ?, ?)";
            } else {
                sql = "UPDATE recuperacion_memoria SET medio = ?, entrega = ? WHERE codigo = ?";
            }
            try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
                sentencia.setString(1, memoria.getMedio());
                sentencia.setString(2, memoria.getEntrega());
                sentencia.setString(3, orden.getCodigo());
                ejecutarCambio(sentencia, "guardar el detalle de memoria");
            }
        }
    }

    private void eliminarDetalle(Connection conexion, String codigo, String tipo) throws SQLException {
        String sql;
        if (DISCO.equals(tipo)) {
            sql = "DELETE FROM recuperacion_disco WHERE codigo = ?";
        } else if (MEMORIA.equals(tipo)) {
            sql = "DELETE FROM recuperacion_memoria WHERE codigo = ?";
        } else {
            throw new SQLException("Tipo desconocido para la orden " + codigo + ".");
        }

        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, codigo);
            ejecutarCambio(sentencia, "eliminar el detalle de la orden");
        }
    }

    private OrdenRecuperacion leerOrden(ResultSet resultado) throws SQLException {
        String codigo = resultado.getString("codigo");
        String descripcion = resultado.getString("descripcion");
        int cantidad = resultado.getInt("cantidad_equipos");
        String estado = resultado.getString("estado");
        String tipo = resultado.getString("tipo");
        try {
            Solicitante solicitante = new Solicitante(resultado.getString("solicitante_codigo"),
                    resultado.getString("nombre"), resultado.getString("correo"));
            if (DISCO.equals(tipo)) {
                return new RecuperacionDisco(codigo, descripcion, cantidad, estado, solicitante,
                        resultado.getInt("gigabytes"), resultado.getString("prioridad"));
            }
            if (MEMORIA.equals(tipo)) {
                return new RecuperacionMemoria(codigo, descripcion, cantidad, estado, solicitante,
                        resultado.getString("medio"), resultado.getString("entrega"));
            }
            throw new SQLException("Tipo desconocido para la orden " + codigo + ".");
        } catch (IllegalArgumentException error) {
            throw new SQLException("Datos inválidos en la orden " + codigo + ".", error);
        }
    }

    private String obtenerTipo(OrdenRecuperacion orden) {
        if (orden instanceof RecuperacionDisco) {
            return DISCO;
        }
        if (orden instanceof RecuperacionMemoria) {
            return MEMORIA;
        }
        throw new IllegalArgumentException("El tipo de recuperación no es válido.");
    }

    private void ejecutarCambio(PreparedStatement sentencia, String operacion) throws SQLException {
        if (sentencia.executeUpdate() != 1) {
            throw new SQLException("No se pudo " + operacion + ".");
        }
    }

    private void confirmar(Connection conexion) throws SQLException {
        try {
            conexion.commit();
        } catch (SQLException error) {
            revertir(conexion, error);
            throw error;
        }
    }

    private void revertir(Connection conexion, Exception error) {
        try {
            conexion.rollback();
        } catch (SQLException errorRollback) {
            error.addSuppressed(errorRollback);
        }
    }
}
