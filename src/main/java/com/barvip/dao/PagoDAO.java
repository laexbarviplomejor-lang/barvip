package com.barvip.dao;

import com.barvip.config.DatabaseConfig;
import com.barvip.model.venta.Pago;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO PARA PAGOS
 * 100% Alineado con modelo Pago.java real
 * 
 * Ubicación: C:\BARVIP\src\main\java\com\barvip\dao\PagoDAO.java
 */
public class PagoDAO {
    private static final Logger logger = LoggerFactory.getLogger(PagoDAO.class);

    // SQL QUERIES
    private static final String SQL_INSERT = 
        "INSERT INTO pagos (orden_id, metodo_pago, monto, referencia, codigo_autorizacion, " +
        "fecha_creacion) VALUES (?, ?, ?, ?, ?, CURRENT_TIMESTAMP) RETURNING id";

    private static final String SQL_UPDATE = 
        "UPDATE pagos SET metodo_pago = ?, monto = ?, referencia = ?, " +
        "codigo_autorizacion = ? WHERE id = ?";

    private static final String SQL_DELETE = 
        "DELETE FROM pagos WHERE id = ?";

    private static final String SQL_FIND_BY_ID = 
        "SELECT p.*, o.numero_orden " +
        "FROM pagos p " +
        "JOIN ordenes o ON p.orden_id = o.id " +
        "WHERE p.id = ?";

    private static final String SQL_FIND_BY_ORDEN = 
        "SELECT p.*, o.numero_orden " +
        "FROM pagos p " +
        "JOIN ordenes o ON p.orden_id = o.id " +
        "WHERE p.orden_id = ? " +
        "ORDER BY p.fecha_creacion";

    private static final String SQL_FIND_HOY = 
        "SELECT p.*, o.numero_orden " +
        "FROM pagos p " +
        "JOIN ordenes o ON p.orden_id = o.id " +
        "WHERE DATE(p.fecha_creacion) = CURRENT_DATE " +
        "ORDER BY p.fecha_creacion DESC";

    private static final String SQL_TOTAL_PAGADO_ORDEN = 
        "SELECT COALESCE(SUM(monto), 0) FROM pagos WHERE orden_id = ?";

    private static final String SQL_TOTAL_DIA = 
        "SELECT COALESCE(SUM(monto), 0) FROM pagos " +
        "WHERE DATE(fecha_creacion) = CURRENT_DATE";

    private static final String SQL_TOTAL_POR_METODO = 
        "SELECT metodo_pago, COALESCE(SUM(monto), 0) as total " +
        "FROM pagos " +
        "WHERE DATE(fecha_creacion) = CURRENT_DATE " +
        "GROUP BY metodo_pago";

    /**
     * Registrar nuevo pago
     */
    public Pago crear(Pago pago) throws SQLException {
        logger.info("Registrando pago: {} - ${}", pago.getMetodoPago(), pago.getMonto());

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_INSERT)) {

            stmt.setLong(1, pago.getOrdenId().longValue());
            stmt.setString(2, pago.getMetodoPago());
            stmt.setBigDecimal(3, pago.getMonto());
            stmt.setString(4, pago.getReferencia());
            stmt.setString(5, pago.getAutorizacion());

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                pago.setId(rs.getInt(1));
                pago.setFechaPago(LocalDateTime.now());
                logger.info("✅ Pago registrado con ID: {}", pago.getId());
                return pago;
            }

            throw new SQLException("Error al registrar pago");

        } catch (SQLException e) {
            logger.error("❌ Error al registrar pago: {}", e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Actualizar pago
     */
    public boolean actualizar(Pago pago) throws SQLException {
        logger.info("Actualizando pago ID: {}", pago.getId());

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_UPDATE)) {

            stmt.setString(1, pago.getMetodoPago());
            stmt.setBigDecimal(2, pago.getMonto());
            stmt.setString(3, pago.getReferencia());
            stmt.setString(4, pago.getAutorizacion());
            stmt.setInt(5, pago.getId());

            int rows = stmt.executeUpdate();
            if (rows > 0) {
                logger.info("✅ Pago actualizado");
                return true;
            }
            return false;

        } catch (SQLException e) {
            logger.error("❌ Error al actualizar pago: {}", e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Eliminar pago
     */
    public boolean eliminar(Integer pagoId) throws SQLException {
        logger.info("Eliminando pago ID: {}", pagoId);

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_DELETE)) {

            stmt.setInt(1, pagoId);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            logger.error("❌ Error al eliminar pago: {}", e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Buscar pago por ID
     */
    public Optional<Pago> buscarPorId(Integer id) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_FIND_BY_ID)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return Optional.of(mapearPago(rs));
            }
            return Optional.empty();

        } catch (SQLException e) {
            logger.error("❌ Error al buscar pago: {}", e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Obtener pagos de una orden
     */
    public List<Pago> buscarPorOrden(Long ordenId) throws SQLException {
        logger.debug("Buscando pagos de orden: {}", ordenId);

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_FIND_BY_ORDEN)) {

            stmt.setLong(1, ordenId);
            ResultSet rs = stmt.executeQuery();

            List<Pago> pagos = new ArrayList<>();
            while (rs.next()) {
                pagos.add(mapearPago(rs));
            }

            logger.debug("✅ Encontrados {} pagos", pagos.size());
            return pagos;

        } catch (SQLException e) {
            logger.error("❌ Error al buscar pagos: {}", e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Obtener pagos del día
     */
    public List<Pago> obtenerPagosHoy() throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(SQL_FIND_HOY)) {

            List<Pago> pagos = new ArrayList<>();
            while (rs.next()) {
                pagos.add(mapearPago(rs));
            }

            logger.debug("✅ {} pagos hoy", pagos.size());
            return pagos;

        } catch (SQLException e) {
            logger.error("❌ Error al obtener pagos de hoy: {}", e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Calcular total pagado de una orden
     */
    public BigDecimal calcularTotalPagado(Long ordenId) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_TOTAL_PAGADO_ORDEN)) {

            stmt.setLong(1, ordenId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                BigDecimal total = rs.getBigDecimal(1);
                return total != null ? total : BigDecimal.ZERO;
            }
            return BigDecimal.ZERO;

        } catch (SQLException e) {
            logger.error("❌ Error al calcular total pagado: {}", e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Calcular total vendido hoy
     */
    public BigDecimal calcularTotalDia() throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(SQL_TOTAL_DIA)) {

            if (rs.next()) {
                BigDecimal total = rs.getBigDecimal(1);
                logger.info("Total vendido hoy: ${}", total);
                return total != null ? total : BigDecimal.ZERO;
            }
            return BigDecimal.ZERO;

        } catch (SQLException e) {
            logger.error("❌ Error al calcular total del día: {}", e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Totales por método de pago
     */
    public List<ResumenPago> obtenerTotalesPorMetodo() throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(SQL_TOTAL_POR_METODO)) {

            List<ResumenPago> resumen = new ArrayList<>();
            while (rs.next()) {
                ResumenPago item = new ResumenPago();
                item.setMetodoPago(rs.getString("metodo_pago"));
                item.setTotal(rs.getBigDecimal("total"));
                resumen.add(item);
            }

            return resumen;

        } catch (SQLException e) {
            logger.error("❌ Error al obtener totales por método: {}", e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Registrar pago mixto (múltiples pagos)
     */
    public void registrarPagoMixto(List<Pago> pagos) throws SQLException {
        if (pagos == null || pagos.isEmpty()) return;

        logger.info("Registrando {} pagos mixtos", pagos.size());

        Connection conn = null;
        try {
            conn = DatabaseConfig.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement stmt = conn.prepareStatement(SQL_INSERT)) {
                for (Pago p : pagos) {
                    stmt.setLong(1, p.getOrdenId().longValue());
                    stmt.setString(2, p.getMetodoPago());
                    stmt.setBigDecimal(3, p.getMonto());
                    stmt.setString(4, p.getReferencia());
                    stmt.setString(5, p.getAutorizacion());
                    
                    ResultSet rs = stmt.executeQuery();
                    if (rs.next()) {
                        p.setId(rs.getInt(1));
                    }
                }
            }

            conn.commit();
            logger.info("✅ Pago mixto registrado");

        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) {}
            }
            logger.error("❌ Error en pago mixto: {}", e.getMessage(), e);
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
     * Mapear ResultSet a Pago
     */
    private Pago mapearPago(ResultSet rs) throws SQLException {
        Pago p = new Pago();
        
        p.setId(rs.getInt("id"));
        p.setOrdenId(rs.getInt("orden_id"));
        p.setMetodoPago(rs.getString("metodo_pago"));
        p.setMonto(rs.getBigDecimal("monto"));
        p.setReferencia(rs.getString("referencia"));
        p.setAutorizacion(rs.getString("codigo_autorizacion"));
        
        Timestamp fecha = rs.getTimestamp("fecha_creacion");
        if (fecha != null) {
            p.setFechaPago(fecha.toLocalDateTime());
        }

        return p;
    }

    /**
     * Clase para resumen de pagos
     */
    public static class ResumenPago {
        private String metodoPago;
        private BigDecimal total;

        public String getMetodoPago() { return metodoPago; }
        public void setMetodoPago(String metodoPago) { this.metodoPago = metodoPago; }
        
        public BigDecimal getTotal() { return total; }
        public void setTotal(BigDecimal total) { this.total = total; }

        @Override
        public String toString() {
            return metodoPago + ": $" + total;
        }
    }
}