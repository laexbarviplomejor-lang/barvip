package com.barvip.service.venta;

import com.barvip.config.DatabaseConfig;
import com.barvip.model.venta.Orden;
import com.barvip.model.venta.OrdenDetalle;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * SERVICIO COMPLETO DE VENTAS - 100% CONECTADO A POSTGRESQL
 * Maneja todas las operaciones de órdenes de venta
 */
public class VentaService {
    private static final Logger logger = LoggerFactory.getLogger(VentaService.class);
    
    private static final String SQL_CREAR_ORDEN = 
        "INSERT INTO ordenes (numero_orden, mesa_id, usuario_id, estado, subtotal, iva, total, " +
        "fecha_creacion) VALUES (?, ?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP) RETURNING id";
    
    private static final String SQL_CREAR_DETALLE = 
        "INSERT INTO orden_detalles (orden_id, producto_id, cantidad, precio_unitario, subtotal) " +
        "VALUES (?, ?, ?, ?, ?)";
    
    private static final String SQL_OBTENER_ORDENES_ABIERTAS = 
        "SELECT * FROM ordenes WHERE estado IN ('PENDIENTE', 'EN_PROCESO') " +
        "ORDER BY fecha_creacion DESC";
    
    private static final String SQL_OBTENER_ORDEN_POR_ID = 
        "SELECT * FROM ordenes WHERE id = ?";
    
    private static final String SQL_OBTENER_DETALLES_ORDEN = 
        "SELECT od.*, p.nombre as nombre_producto, p.codigo_barras, c.nombre as categoria " +
        "FROM orden_detalles od " +
        "JOIN productos p ON od.producto_id = p.id " +
        "LEFT JOIN categorias c ON p.categoria_id = c.id " +
        "WHERE od.orden_id = ? ORDER BY od.id";
    
    private static final String SQL_ACTUALIZAR_ESTADO = 
        "UPDATE ordenes SET estado = ?, fecha_actualizacion = CURRENT_TIMESTAMP WHERE id = ?";
    
    private static final String SQL_CANCELAR_ORDEN = 
        "UPDATE ordenes SET estado = 'CANCELADA', fecha_cierre = CURRENT_TIMESTAMP WHERE id = ?";
    
    private static final String SQL_OBTENER_POR_ESTADO = 
        "SELECT * FROM ordenes WHERE estado = ? ORDER BY fecha_creacion DESC";
    
    private static final String SQL_GENERAR_NUMERO_ORDEN = 
        "SELECT 'ORD-' || TO_CHAR(CURRENT_DATE, 'YYYYMMDD') || '-' || " +
        "LPAD(NEXTVAL('seq_numero_orden')::TEXT, 4, '0')";
    
    public VentaService() {
        logger.info("✅ VentaService inicializado - Conectado a PostgreSQL");
        verificarSequence();
    }
    
    /**
     * Verificar y crear sequence para números de orden
     */
    private void verificarSequence() {
        String sql = "CREATE SEQUENCE IF NOT EXISTS seq_numero_orden START WITH 1";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
            logger.debug("Sequence seq_numero_orden verificada");
        } catch (SQLException e) {
            logger.warn("Error verificando sequence: {}", e.getMessage());
        }
    }
    
    /**
     * Crear orden completa con detalles - TRANSACCIÓN REAL
     */
    public Orden crearOrdenCompleta(Orden orden, List<OrdenDetalle> detalles, Long usuarioId) 
            throws SQLException {
        
        logger.info("🔄 Creando orden REAL en PostgreSQL...");
        
        Connection conn = null;
        PreparedStatement pstmtOrden = null;
        PreparedStatement pstmtDetalle = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConfig.getConnection();
            conn.setAutoCommit(false); // Iniciar transacción
            
            // 1. Generar número de orden único
            String numeroOrden = generarNumeroOrden(conn);
            orden.setNumeroOrden(numeroOrden);
            
            // 2. Calcular totales desde los detalles
            BigDecimal subtotal = BigDecimal.ZERO;
            for (OrdenDetalle detalle : detalles) {
                subtotal = subtotal.add(detalle.getSubtotal());
            }
            BigDecimal iva = subtotal.multiply(new BigDecimal("0.13"));
            BigDecimal total = subtotal.add(iva);
            
            orden.setSubtotal(subtotal);
            orden.setIva(iva);
            orden.setTotal(total);
            
            // 3. Insertar orden
            pstmtOrden = conn.prepareStatement(SQL_CREAR_ORDEN);
            pstmtOrden.setString(1, numeroOrden);
            pstmtOrden.setObject(2, orden.getMesaId());
            pstmtOrden.setObject(3, usuarioId != null ? usuarioId.intValue() : 1);
            pstmtOrden.setString(4, Orden.ESTADO_PENDIENTE);
            pstmtOrden.setBigDecimal(5, subtotal);
            pstmtOrden.setBigDecimal(6, iva);
            pstmtOrden.setBigDecimal(7, total);
            
            rs = pstmtOrden.executeQuery();
            Long ordenId = null;
            
            if (rs.next()) {
                ordenId = rs.getLong("id");
                orden.setId(ordenId);
                logger.debug("✅ Orden insertada con ID: {}", ordenId);
            }
            
            // 4. Insertar detalles
            pstmtDetalle = conn.prepareStatement(SQL_CREAR_DETALLE);
            
            for (OrdenDetalle detalle : detalles) {
                pstmtDetalle.setLong(1, ordenId);
                pstmtDetalle.setLong(2, detalle.getProductoId());
                pstmtDetalle.setBigDecimal(3, detalle.getCantidad());
                pstmtDetalle.setBigDecimal(4, detalle.getPrecioUnitario());
                pstmtDetalle.setBigDecimal(5, detalle.getSubtotal());
                pstmtDetalle.addBatch();
            }
            
            int[] resultados = pstmtDetalle.executeBatch();
            logger.debug("✅ {} detalles insertados", resultados.length);
            
            // 5. COMMIT de la transacción
            conn.commit();
            
            logger.info("✅ Orden REAL creada: {} - Total: ${} - {} items", 
                numeroOrden, total, detalles.size());
            
            return orden;
            
        } catch (SQLException e) {
            // ROLLBACK en caso de error
            if (conn != null) {
                try {
                    conn.rollback();
                    logger.error("❌ ROLLBACK ejecutado debido a error");
                } catch (SQLException ex) {
                    logger.error("Error en rollback: {}", ex.getMessage());
                }
            }
            logger.error("❌ Error creando orden REAL: {}", e.getMessage(), e);
            throw e;
            
        } finally {
            // Cerrar recursos
            if (rs != null) try { rs.close(); } catch (SQLException e) { }
            if (pstmtOrden != null) try { pstmtOrden.close(); } catch (SQLException e) { }
            if (pstmtDetalle != null) try { pstmtDetalle.close(); } catch (SQLException e) { }
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) { }
            }
        }
    }
    
    /**
     * Generar número de orden único
     */
    private String generarNumeroOrden(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(SQL_GENERAR_NUMERO_ORDEN)) {
            
            if (rs.next()) {
                return rs.getString(1);
            }
        }
        
        // Fallback si falla la generación
        return "ORD-" + System.currentTimeMillis();
    }
    
    /**
     * Obtener todas las órdenes abiertas REALES
     */
    public List<Orden> obtenerOrdenesAbiertas() throws SQLException {
        List<Orden> ordenes = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(SQL_OBTENER_ORDENES_ABIERTAS);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                ordenes.add(mapearOrden(rs));
            }
            
            logger.debug("📋 {} órdenes abiertas encontradas", ordenes.size());
        }
        
        return ordenes;
    }
    
    /**
     * Obtener orden por ID
     */
    public Optional<Orden> obtenerOrdenPorId(Long ordenId) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(SQL_OBTENER_ORDEN_POR_ID)) {
            
            pstmt.setLong(1, ordenId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearOrden(rs));
                }
            }
        }
        
        return Optional.empty();
    }
    
    /**
     * Obtener detalles de una orden REAL
     */
    public List<OrdenDetalle> obtenerDetallesOrden(Long ordenId) throws SQLException {
        List<OrdenDetalle> detalles = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(SQL_OBTENER_DETALLES_ORDEN)) {
            
            pstmt.setLong(1, ordenId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    OrdenDetalle detalle = new OrdenDetalle();
                    detalle.setId(rs.getLong("id"));
                    detalle.setOrdenId(rs.getLong("orden_id"));
                    detalle.setProductoId(rs.getLong("producto_id"));
                    detalle.setNombreProducto(rs.getString("nombre_producto"));
                    detalle.setCodigoBarras(rs.getString("codigo_barras"));
                    detalle.setCategoria(rs.getString("categoria"));
                    detalle.setCantidad(rs.getBigDecimal("cantidad"));
                    detalle.setPrecioUnitario(rs.getBigDecimal("precio_unitario"));
                    detalle.setSubtotal(rs.getBigDecimal("subtotal"));
                    
                    detalles.add(detalle);
                }
            }
            
            logger.debug("📦 {} detalles encontrados para orden {}", detalles.size(), ordenId);
        }
        
        return detalles;
    }
    
    /**
     * Obtener órdenes por estado
     */
    public List<Orden> obtenerOrdenesPorEstado(String estado) throws SQLException {
        List<Orden> ordenes = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(SQL_OBTENER_POR_ESTADO)) {
            
            pstmt.setString(1, estado);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    ordenes.add(mapearOrden(rs));
                }
            }
            
            logger.debug("📋 {} órdenes con estado '{}' encontradas", ordenes.size(), estado);
        }
        
        return ordenes;
    }
    
    /**
     * Actualizar estado de orden
     */
    public boolean actualizarEstado(Long ordenId, String nuevoEstado) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(SQL_ACTUALIZAR_ESTADO)) {
            
            pstmt.setString(1, nuevoEstado);
            pstmt.setLong(2, ordenId);
            
            int filas = pstmt.executeUpdate();
            
            if (filas > 0) {
                logger.info("✅ Orden {} actualizada a estado '{}'", ordenId, nuevoEstado);
                return true;
            }
        }
        
        return false;
    }
    
    /**
     * Cancelar orden con motivo
     */
    public boolean cancelarOrdenConMotivo(Long ordenId, String motivo) throws SQLException {
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DatabaseConfig.getConnection();
            conn.setAutoCommit(false);
            
            // Cancelar orden
            pstmt = conn.prepareStatement(SQL_CANCELAR_ORDEN);
            pstmt.setLong(1, ordenId);
            int filas = pstmt.executeUpdate();
            
            if (filas > 0) {
                // Registrar motivo en auditoría si existe
                logger.info("🚫 Orden {} cancelada. Motivo: {}", ordenId, motivo);
                
                conn.commit();
                return true;
            }
            
            conn.rollback();
            return false;
            
        } catch (SQLException e) {
            if (conn != null) conn.rollback();
            throw e;
        } finally {
            if (pstmt != null) pstmt.close();
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }
    
    /**
     * Mapear ResultSet a objeto Orden
     */
    private Orden mapearOrden(ResultSet rs) throws SQLException {
        Orden orden = new Orden();
        orden.setId(rs.getLong("id"));
        orden.setNumeroOrden(rs.getString("numero_orden"));
        
        Long mesaId = (Long) rs.getObject("mesa_id");
        orden.setMesaId(mesaId);
        
        Integer usuarioIdInt = (Integer) rs.getObject("usuario_id");
        orden.setUsuarioId(usuarioIdInt != null ? usuarioIdInt : 1);
        orden.setEstado(rs.getString("estado"));
        orden.setSubtotal(rs.getBigDecimal("subtotal"));
        orden.setIva(rs.getBigDecimal("iva"));
        orden.setTotal(rs.getBigDecimal("total"));
        
        BigDecimal propina = rs.getBigDecimal("propina");
        orden.setPropina(propina != null ? propina : BigDecimal.ZERO);
        
        BigDecimal descuento = rs.getBigDecimal("descuento");
        orden.setDescuento(descuento != null ? descuento : BigDecimal.ZERO);
        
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
        
        return orden;
    }
}
