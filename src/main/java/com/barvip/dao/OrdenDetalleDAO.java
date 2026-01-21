package com.barvip.dao;

import com.barvip.config.DatabaseConfig;
import com.barvip.model.venta.OrdenDetalle;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO PARA ORDEN_DETALLES
 * 100% Alineado con estructura real de BD y modelo OrdenDetalle.java
 * 
 * Ubicación: C:\BARVIP\src\main\java\com\barvip\dao\OrdenDetalleDAO.java
 */
public class OrdenDetalleDAO {
    private static final Logger logger = LoggerFactory.getLogger(OrdenDetalleDAO.class);

    // SQL QUERIES - BASADAS EN ESTRUCTURA REAL
    private static final String SQL_INSERT = 
        "INSERT INTO orden_detalles (orden_id, producto_id, cantidad, precio_unitario, " +
        "subtotal, notas, destino_preparacion, preparado) " +
        "VALUES (?, ?, ?, ?, ?, ?, ?, false) RETURNING id";

    private static final String SQL_UPDATE = 
        "UPDATE orden_detalles SET cantidad = ?, precio_unitario = ?, subtotal = ?, " +
        "notas = ? WHERE id = ?";

    private static final String SQL_DELETE = 
        "DELETE FROM orden_detalles WHERE id = ?";

    private static final String SQL_FIND_BY_ID = 
        "SELECT od.*, p.nombre as nombre_producto, p.codigo_barras, c.nombre as categoria " +
        "FROM orden_detalles od " +
        "JOIN productos p ON od.producto_id = p.id " +
        "LEFT JOIN categorias c ON p.categoria_id = c.id " +
        "WHERE od.id = ?";

    private static final String SQL_FIND_BY_ORDEN = 
        "SELECT od.*, p.nombre as nombre_producto, p.codigo_barras, c.nombre as categoria " +
        "FROM orden_detalles od " +
        "JOIN productos p ON od.producto_id = p.id " +
        "LEFT JOIN categorias c ON p.categoria_id = c.id " +
        "WHERE od.orden_id = ? " +
        "ORDER BY od.id";

    private static final String SQL_FIND_PENDIENTES_PREPARACION = 
        "SELECT od.*, p.nombre as nombre_producto, p.codigo_barras, c.nombre as categoria, " +
        "o.numero_orden, o.mesa_id, m.numero_mesa " +
        "FROM orden_detalles od " +
        "JOIN productos p ON od.producto_id = p.id " +
        "LEFT JOIN categorias c ON p.categoria_id = c.id " +
        "JOIN ordenes o ON od.orden_id = o.id " +
        "LEFT JOIN mesas m ON o.mesa_id = m.id " +
        "WHERE od.preparado = false AND od.destino_preparacion = ? " +
        "ORDER BY od.id";

    private static final String SQL_MARCAR_PREPARADO = 
        "UPDATE orden_detalles SET preparado = true, hora_preparacion = CURRENT_TIMESTAMP WHERE id = ?";

    private static final String SQL_COUNT_BY_ORDEN = 
        "SELECT COUNT(*) FROM orden_detalles WHERE orden_id = ?";

    private static final String SQL_COUNT_PREPARADOS = 
        "SELECT COUNT(*) FROM orden_detalles WHERE orden_id = ? AND preparado = true";

    /**
     * Crear nuevo detalle de orden
     */
    public OrdenDetalle crear(OrdenDetalle detalle) throws SQLException {
        logger.info("Creando detalle: {} x {}", detalle.getCantidad(), detalle.getNombreProducto());

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_INSERT)) {

            stmt.setLong(1, detalle.getOrdenId());
            stmt.setLong(2, detalle.getProductoId());
            stmt.setInt(3, detalle.getCantidad().intValue());
            stmt.setBigDecimal(4, detalle.getPrecioUnitario());
            stmt.setBigDecimal(5, detalle.getSubtotal());
            stmt.setString(6, detalle.getNotas());
            stmt.setString(7, "COCINA"); // Default destino

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                detalle.setId(rs.getLong(1));
                logger.info("✅ Detalle creado con ID: {}", detalle.getId());
                return detalle;
            }

            throw new SQLException("Error al crear detalle");

        } catch (SQLException e) {
            logger.error("❌ Error al crear detalle: {}", e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Actualizar detalle existente
     */
    public boolean actualizar(OrdenDetalle detalle) throws SQLException {
        logger.info("Actualizando detalle ID: {}", detalle.getId());

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_UPDATE)) {

            stmt.setInt(1, detalle.getCantidad().intValue());
            stmt.setBigDecimal(2, detalle.getPrecioUnitario());
            stmt.setBigDecimal(3, detalle.getSubtotal());
            stmt.setString(4, detalle.getNotas());
            stmt.setLong(5, detalle.getId());

            int rows = stmt.executeUpdate();
            if (rows > 0) {
                logger.info("✅ Detalle actualizado");
                return true;
            }
            return false;

        } catch (SQLException e) {
            logger.error("❌ Error al actualizar: {}", e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Eliminar detalle
     */
    public boolean eliminar(Long detalleId) throws SQLException {
        logger.info("Eliminando detalle ID: {}", detalleId);

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_DELETE)) {

            stmt.setLong(1, detalleId);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            logger.error("❌ Error al eliminar: {}", e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Buscar detalle por ID
     */
    public Optional<OrdenDetalle> buscarPorId(Long id) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_FIND_BY_ID)) {

            stmt.setLong(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return Optional.of(mapearDetalle(rs));
            }
            return Optional.empty();

        } catch (SQLException e) {
            logger.error("❌ Error al buscar detalle: {}", e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Obtener detalles de una orden
     */
    public List<OrdenDetalle> buscarPorOrden(Long ordenId) throws SQLException {
        logger.debug("Buscando detalles de orden: {}", ordenId);

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_FIND_BY_ORDEN)) {

            stmt.setLong(1, ordenId);
            ResultSet rs = stmt.executeQuery();

            List<OrdenDetalle> detalles = new ArrayList<>();
            while (rs.next()) {
                detalles.add(mapearDetalle(rs));
            }

            logger.debug("✅ Encontrados {} detalles", detalles.size());
            return detalles;

        } catch (SQLException e) {
            logger.error("❌ Error al buscar detalles: {}", e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Items pendientes de preparación por destino
     */
    public List<OrdenDetalle> buscarPendientesPreparacion(String destino) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_FIND_PENDIENTES_PREPARACION)) {

            stmt.setString(1, destino);
            ResultSet rs = stmt.executeQuery();

            List<OrdenDetalle> detalles = new ArrayList<>();
            while (rs.next()) {
                detalles.add(mapearDetalle(rs));
            }

            logger.debug("✅ {} items pendientes en {}", detalles.size(), destino);
            return detalles;

        } catch (SQLException e) {
            logger.error("❌ Error al buscar pendientes: {}", e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Marcar detalle como preparado
     */
    public boolean marcarPreparado(Long detalleId) throws SQLException {
        logger.info("Marcando preparado: {}", detalleId);

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_MARCAR_PREPARADO)) {

            stmt.setLong(1, detalleId);
            boolean result = stmt.executeUpdate() > 0;
            if (result) {
                logger.info("✅ Marcado como preparado");
            }
            return result;

        } catch (SQLException e) {
            logger.error("❌ Error al marcar preparado: {}", e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Verificar si todos están preparados
     */
    public boolean todosPronto(Long ordenId) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection()) {
            
            int total;
            try (PreparedStatement stmt = conn.prepareStatement(SQL_COUNT_BY_ORDEN)) {
                stmt.setLong(1, ordenId);
                ResultSet rs = stmt.executeQuery();
                total = rs.next() ? rs.getInt(1) : 0;
            }

            int preparados;
            try (PreparedStatement stmt = conn.prepareStatement(SQL_COUNT_PREPARADOS)) {
                stmt.setLong(1, ordenId);
                ResultSet rs = stmt.executeQuery();
                preparados = rs.next() ? rs.getInt(1) : 0;
            }

            return total > 0 && total == preparados;

        } catch (SQLException e) {
            logger.error("❌ Error al verificar: {}", e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Crear múltiples detalles (batch)
     */
    public void crearLote(List<OrdenDetalle> detalles) throws SQLException {
        if (detalles == null || detalles.isEmpty()) return;

        logger.info("Creando {} detalles en lote", detalles.size());

        Connection conn = null;
        try {
            conn = DatabaseConfig.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement stmt = conn.prepareStatement(SQL_INSERT)) {
                for (OrdenDetalle d : detalles) {
                    stmt.setLong(1, d.getOrdenId());
                    stmt.setLong(2, d.getProductoId());
                    stmt.setInt(3, d.getCantidad().intValue());
                    stmt.setBigDecimal(4, d.getPrecioUnitario());
                    stmt.setBigDecimal(5, d.getSubtotal());
                    stmt.setString(6, d.getNotas());
                    stmt.setString(7, "COCINA");
                    
                    ResultSet rs = stmt.executeQuery();
                    if (rs.next()) {
                        d.setId(rs.getLong(1));
                    }
                }
            }

            conn.commit();
            logger.info("✅ Lote creado exitosamente");

        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) {}
            }
            logger.error("❌ Error en lote: {}", e.getMessage(), e);
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {}
            }
        }
    }

    /**
     * Mapear ResultSet a OrdenDetalle
     */
    private OrdenDetalle mapearDetalle(ResultSet rs) throws SQLException {
        OrdenDetalle d = new OrdenDetalle();
        
        d.setId(rs.getLong("id"));
        d.setOrdenId(rs.getLong("orden_id"));
        d.setProductoId(rs.getLong("producto_id"));
        d.setCantidad(new BigDecimal(rs.getInt("cantidad")));
        d.setPrecioUnitario(rs.getBigDecimal("precio_unitario"));
        d.setSubtotal(rs.getBigDecimal("subtotal"));
        d.setNotas(rs.getString("notas"));
        
        Timestamp creado = rs.getTimestamp("creado_en");
        if (creado != null) {
            d.setFechaCreacion(creado.toLocalDateTime());
        }

        // Info del producto (JOIN)
        try {
            d.setNombreProducto(rs.getString("nombre_producto"));
            d.setCodigoBarras(rs.getString("codigo_barras"));
            d.setCategoria(rs.getString("categoria"));
        } catch (SQLException e) {
            // Campos opcionales
        }

        return d;
    }
}