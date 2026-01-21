package com.barvip.dao;

import com.barvip.config.DatabaseConfig;
import com.barvip.model.venta.Orden;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO COMPLETO PARA ÓRDENES DE VENTA
 * 100% Integrado con PostgreSQL tabla 'ordenes'
 * ACTUALIZADO para coincidir con estructura real de BD
 * 
 * Ubicación: C:\BARVIP\src\main\java\com\barvip\dao\OrdenDAO.java
 */
public class OrdenDAO {
    private static final Logger logger = LoggerFactory.getLogger(OrdenDAO.class);

    // SQL QUERIES - ADAPTADAS A LA ESTRUCTURA REAL
    private static final String SQL_INSERT = 
        "INSERT INTO ordenes (numero_orden, mesa_id, membresia_id, usuario_id, estado, " +
        "subtotal, impuesto, descuento, propina, total, nombre_cliente, dui_cliente, " +
        "telefono_cliente, fecha_creacion) " +
        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP) RETURNING id";

    private static final String SQL_UPDATE = 
        "UPDATE ordenes SET estado = ?, subtotal = ?, impuesto = ?, descuento = ?, " +
        "propina = ?, total = ?, nombre_cliente = ?, dui_cliente = ?, telefono_cliente = ?, " +
        "nit_cliente = ?, direccion_cliente = ?, comentarios_cliente = ?, " +
        "fecha_actualizacion = CURRENT_TIMESTAMP WHERE id = ?";

    private static final String SQL_FIND_BY_ID = 
        "SELECT o.*, m.numero_mesa, u.nombre as nombre_usuario " +
        "FROM ordenes o " +
        "LEFT JOIN mesas m ON o.mesa_id = m.id " +
        "LEFT JOIN usuarios u ON o.usuario_id = u.id " +
        "WHERE o.id = ?";

    private static final String SQL_FIND_ALL_ABIERTAS = 
        "SELECT o.*, m.numero_mesa, u.nombre as nombre_usuario " +
        "FROM ordenes o " +
        "LEFT JOIN mesas m ON o.mesa_id = m.id " +
        "LEFT JOIN usuarios u ON o.usuario_id = u.id " +
        "WHERE o.estado IN ('PENDIENTE', 'EN_PROCESO', 'ABIERTA') " +
        "ORDER BY o.fecha_creacion DESC";

    private static final String SQL_FIND_BY_MESA = 
        "SELECT o.*, m.numero_mesa, u.nombre as nombre_usuario " +
        "FROM ordenes o " +
        "LEFT JOIN mesas m ON o.mesa_id = m.id " +
        "LEFT JOIN usuarios u ON o.usuario_id = u.id " +
        "WHERE o.mesa_id = ? AND o.estado IN ('PENDIENTE', 'EN_PROCESO', 'ABIERTA') " +
        "ORDER BY o.fecha_creacion DESC";

    private static final String SQL_FIND_BY_NUMERO = 
        "SELECT o.*, m.numero_mesa, u.nombre as nombre_usuario " +
        "FROM ordenes o " +
        "LEFT JOIN mesas m ON o.mesa_id = m.id " +
        "LEFT JOIN usuarios u ON o.usuario_id = u.id " +
        "WHERE o.numero_orden = ?";

    private static final String SQL_CERRAR_ORDEN = 
        "UPDATE ordenes SET estado = 'COMPLETADA', fecha_cierre = CURRENT_TIMESTAMP, " +
        "fecha_actualizacion = CURRENT_TIMESTAMP WHERE id = ?";

    private static final String SQL_CANCELAR_ORDEN = 
        "UPDATE ordenes SET estado = 'CANCELADA', fecha_cierre = CURRENT_TIMESTAMP, " +
        "fecha_actualizacion = CURRENT_TIMESTAMP WHERE id = ?";

    private static final String SQL_GENERAR_NUMERO_ORDEN = 
        "SELECT 'ORD-' || TO_CHAR(CURRENT_DATE, 'YYYYMMDD') || '-' || " +
        "LPAD(COALESCE(MAX(CAST(SUBSTRING(numero_orden FROM 15) AS INTEGER)), 0) + 1, 4, '0') " +
        "FROM ordenes WHERE numero_orden LIKE 'ORD-' || TO_CHAR(CURRENT_DATE, 'YYYYMMDD') || '%'";

    private static final String SQL_FIND_ORDENES_HOY = 
        "SELECT o.*, m.numero_mesa, u.nombre as nombre_usuario " +
        "FROM ordenes o " +
        "LEFT JOIN mesas m ON o.mesa_id = m.id " +
        "LEFT JOIN usuarios u ON o.usuario_id = u.id " +
        "WHERE DATE(o.fecha_creacion) = CURRENT_DATE " +
        "ORDER BY o.fecha_creacion DESC";

    private static final String SQL_UPDATE_TOTALES = 
        "UPDATE ordenes SET subtotal = ?, impuesto = ?, total = ?, " +
        "fecha_actualizacion = CURRENT_TIMESTAMP WHERE id = ?";

    /**
     * Crear nueva orden en la base de datos
     */
    public Orden crear(Orden orden) throws SQLException {
        logger.info("Creando orden en BD: {}", orden.getNumeroOrden());

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_INSERT)) {

            // Generar número de orden si no existe
            if (orden.getNumeroOrden() == null || orden.getNumeroOrden().isEmpty()) {
                orden.setNumeroOrden(generarNumeroOrden());
            }

            stmt.setString(1, orden.getNumeroOrden());
            stmt.setObject(2, orden.getMesaId());
            stmt.setObject(3, orden.getMembresiaId());
            stmt.setObject(4, orden.getUsuarioId());
            stmt.setString(5, orden.getEstado() != null ? orden.getEstado() : "PENDIENTE");
            stmt.setBigDecimal(6, orden.getSubtotal() != null ? orden.getSubtotal() : BigDecimal.ZERO);
            stmt.setBigDecimal(7, orden.getIva() != null ? orden.getIva() : BigDecimal.ZERO);
            stmt.setBigDecimal(8, orden.getDescuento() != null ? orden.getDescuento() : BigDecimal.ZERO);
            stmt.setBigDecimal(9, orden.getPropina() != null ? orden.getPropina() : BigDecimal.ZERO);
            stmt.setBigDecimal(10, orden.getTotal() != null ? orden.getTotal() : BigDecimal.ZERO);
            stmt.setString(11, orden.getNombreCliente());
            stmt.setString(12, orden.getDuiCliente());
            stmt.setString(13, orden.getTelefonoCliente());

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                orden.setId(rs.getLong(1));
                orden.setFechaCreacion(LocalDateTime.now());
                logger.info("✅ Orden creada exitosamente con ID: {}", orden.getId());
                return orden;
            }

            throw new SQLException("Error al crear orden: no se obtuvo ID");

        } catch (SQLException e) {
            logger.error("❌ Error al crear orden en BD: {}", e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Actualizar orden existente
     */
    public boolean actualizar(Orden orden) throws SQLException {
        logger.info("Actualizando orden ID: {}", orden.getId());

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_UPDATE)) {

            stmt.setString(1, orden.getEstado());
            stmt.setBigDecimal(2, orden.getSubtotal());
            stmt.setBigDecimal(3, orden.getIva());
            stmt.setBigDecimal(4, orden.getDescuento());
            stmt.setBigDecimal(5, orden.getPropina());
            stmt.setBigDecimal(6, orden.getTotal());
            stmt.setString(7, orden.getNombreCliente());
            stmt.setString(8, orden.getDuiCliente());
            stmt.setString(9, orden.getTelefonoCliente());
            stmt.setString(10, orden.getNitCliente());
            stmt.setString(11, orden.getDireccionCliente());
            stmt.setString(12, orden.getObservaciones());
            stmt.setLong(13, orden.getId());

            int rowsAffected = stmt.executeUpdate();
            boolean success = rowsAffected > 0;

            if (success) {
                logger.info("✅ Orden actualizada exitosamente");
            } else {
                logger.warn("⚠️ No se actualizó ninguna orden con ID: {}", orden.getId());
            }

            return success;

        } catch (SQLException e) {
            logger.error("❌ Error al actualizar orden: {}", e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Buscar orden por ID
     */
    public Optional<Orden> buscarPorId(Long id) throws SQLException {
        logger.debug("Buscando orden por ID: {}", id);

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_FIND_BY_ID)) {

            stmt.setLong(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                Orden orden = mapearOrden(rs);
                logger.debug("✅ Orden encontrada: {}", orden.getNumeroOrden());
                return Optional.of(orden);
            }

            logger.debug("⚠️ No se encontró orden con ID: {}", id);
            return Optional.empty();

        } catch (SQLException e) {
            logger.error("❌ Error al buscar orden por ID: {}", e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Obtener todas las órdenes abiertas
     */
    public List<Orden> obtenerOrdenesAbiertas() throws SQLException {
        logger.debug("Obteniendo órdenes abiertas");
        return ejecutarConsulta(SQL_FIND_ALL_ABIERTAS);
    }

    /**
     * Obtener órdenes pendientes de pago
     * (Para el módulo de pagos)
     */
    public List<Orden> obtenerOrdenesPendientes() throws SQLException {
        logger.debug("Obteniendo órdenes pendientes de pago");
        return ejecutarConsulta(SQL_FIND_ALL_ABIERTAS);
    }

    /**
     * Obtener orden por ID con detalles completos
     */
    public Orden obtenerPorId(Long id) throws SQLException {
        Optional<Orden> orden = buscarPorId(id);
        if (orden.isPresent()) {
            // Cargar detalles
            Orden ordenCompleta = orden.get();
            OrdenDetalleDAO detalleDAO = new OrdenDetalleDAO();
            List<com.barvip.model.venta.OrdenDetalle> detalles = detalleDAO.buscarPorOrden(id);
            ordenCompleta.setDetalles(detalles);
            return ordenCompleta;
        }
        return null;
    }

    /**
     * Buscar órdenes por mesa
     */
    public List<Orden> buscarPorMesa(Long mesaId) throws SQLException {
        logger.debug("Buscando órdenes de mesa ID: {}", mesaId);

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_FIND_BY_MESA)) {

            stmt.setLong(1, mesaId);
            return ejecutarConsultaConStatement(stmt);

        } catch (SQLException e) {
            logger.error("❌ Error al buscar órdenes por mesa: {}", e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Buscar orden por número
     */
    public Optional<Orden> buscarPorNumero(String numeroOrden) throws SQLException {
        logger.debug("Buscando orden por número: {}", numeroOrden);

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_FIND_BY_NUMERO)) {

            stmt.setString(1, numeroOrden);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return Optional.of(mapearOrden(rs));
            }

            return Optional.empty();

        } catch (SQLException e) {
            logger.error("❌ Error al buscar orden por número: {}", e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Obtener órdenes del día
     */
    public List<Orden> obtenerOrdenesHoy() throws SQLException {
        logger.debug("Obteniendo órdenes de hoy");
        return ejecutarConsulta(SQL_FIND_ORDENES_HOY);
    }

    /**
     * Cerrar orden (marcar como completada)
     */
    public boolean cerrarOrden(Long ordenId) throws SQLException {
        logger.info("Cerrando orden ID: {}", ordenId);
        return ejecutarActualizacion(SQL_CERRAR_ORDEN, ordenId);
    }

    /**
     * Cancelar orden
     */
    public boolean cancelarOrden(Long ordenId) throws SQLException {
        logger.info("Cancelando orden ID: {}", ordenId);
        return ejecutarActualizacion(SQL_CANCELAR_ORDEN, ordenId);
    }

    /**
     * Actualizar totales de la orden
     */
    public boolean actualizarTotales(Long ordenId, BigDecimal subtotal, 
                                    BigDecimal impuesto, BigDecimal total) throws SQLException {
        logger.debug("Actualizando totales de orden ID: {}", ordenId);

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_UPDATE_TOTALES)) {

            stmt.setBigDecimal(1, subtotal);
            stmt.setBigDecimal(2, impuesto);
            stmt.setBigDecimal(3, total);
            stmt.setLong(4, ordenId);

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            logger.error("❌ Error al actualizar totales: {}", e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Generar número de orden único
     */
    public String generarNumeroOrden() throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(SQL_GENERAR_NUMERO_ORDEN)) {

            if (rs.next()) {
                String numero = rs.getString(1);
                logger.debug("Número de orden generado: {}", numero);
                return numero;
            }

            throw new SQLException("No se pudo generar número de orden");

        } catch (SQLException e) {
            logger.error("❌ Error al generar número de orden: {}", e.getMessage(), e);
            throw e;
        }
    }

    // ==================== MÉTODOS AUXILIARES ====================

    private List<Orden> ejecutarConsulta(String sql) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            return mapearResultSet(rs);

        } catch (SQLException e) {
            logger.error("❌ Error en consulta: {}", e.getMessage(), e);
            throw e;
        }
    }

    private List<Orden> ejecutarConsultaConStatement(PreparedStatement stmt) throws SQLException {
        try (ResultSet rs = stmt.executeQuery()) {
            return mapearResultSet(rs);
        }
    }

    private List<Orden> mapearResultSet(ResultSet rs) throws SQLException {
        List<Orden> ordenes = new ArrayList<>();
        while (rs.next()) {
            ordenes.add(mapearOrden(rs));
        }
        return ordenes;
    }

    private boolean ejecutarActualizacion(String sql, Long id) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, id);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            logger.error("❌ Error en actualización: {}", e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Mapear ResultSet a objeto Orden
     */
    private Orden mapearOrden(ResultSet rs) throws SQLException {
        Orden orden = new Orden();
        
        orden.setId(rs.getLong("id"));
        orden.setNumeroOrden(rs.getString("numero_orden"));
        orden.setMesaId((Long) rs.getObject("mesa_id"));
        orden.setMembresiaId((Integer) rs.getObject("membresia_id"));
        orden.setUsuarioId((Integer) rs.getObject("usuario_id"));
        orden.setEstado(rs.getString("estado"));
        orden.setSubtotal(rs.getBigDecimal("subtotal"));
        orden.setIva(rs.getBigDecimal("impuesto")); // NOTA: columna es 'impuesto'
        orden.setDescuento(rs.getBigDecimal("descuento"));
        orden.setPropina(rs.getBigDecimal("propina"));
        orden.setTotal(rs.getBigDecimal("total"));
        orden.setNombreCliente(rs.getString("nombre_cliente"));
        orden.setDuiCliente(rs.getString("dui_cliente"));
        orden.setTelefonoCliente(rs.getString("telefono_cliente"));
        orden.setNitCliente(rs.getString("nit_cliente"));
        orden.setDireccionCliente(rs.getString("direccion_cliente"));
        orden.setObservaciones(rs.getString("comentarios_cliente"));
        
        Timestamp fechaCreacion = rs.getTimestamp("fecha_creacion");
        if (fechaCreacion != null) {
            orden.setFechaCreacion(fechaCreacion.toLocalDateTime());
        }
        
        Timestamp fechaActualizacion = rs.getTimestamp("fecha_actualizacion");
        if (fechaActualizacion != null) {
            orden.setFechaActualizacion(fechaActualizacion.toLocalDateTime());
        }
        
        Timestamp fechaCierre = rs.getTimestamp("fecha_cierre");
        if (fechaCierre != null) {
            orden.setFechaCierre(fechaCierre.toLocalDateTime());
        }

        // Campos extra del JOIN (si existen)
        try {
            String numeroMesa = rs.getString("numero_mesa");
            if (numeroMesa != null && orden.getObservaciones() == null) {
                orden.setObservaciones("Mesa: " + numeroMesa);
            }
        } catch (SQLException e) {
            // Campo no existe en este ResultSet, ignorar
        }

        return orden;
    }
}