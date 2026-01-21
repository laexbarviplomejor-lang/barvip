package com.barvip.dao;

import com.barvip.config.DatabaseConfig;
import com.barvip.model.Producto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ProductoDAO {
    private static final Logger logger = LoggerFactory.getLogger(ProductoDAO.class);
    
    public Producto crear(Producto producto) throws SQLException {
        String sql = """
            INSERT INTO productos (codigo_barras, nombre, descripcion, categoria_id, 
                                  precio_venta, precio_costo, stock_actual, stock_minimo, 
                                  unidad_medida, activo, imagen_url)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            RETURNING id
        """;
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, producto.getCodigoBarras());
            stmt.setString(2, producto.getNombre());
            stmt.setString(3, producto.getDescripcion());
            stmt.setInt(4, producto.getCategoriaId());
            stmt.setBigDecimal(5, producto.getPrecioVenta());
            stmt.setBigDecimal(6, producto.getPrecioCosto());
            stmt.setInt(7, producto.getStockActual());
            stmt.setInt(8, producto.getStockMinimo());
            stmt.setString(9, producto.getUnidadMedida());
            stmt.setBoolean(10, producto.isActivo());
            stmt.setString(11, producto.getImagenUrl());
            
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                producto.setId(rs.getInt("id"));
                logger.info("Producto creado: {}", producto.getNombre());
                return producto;
            }
            throw new SQLException("No se pudo crear el producto");
        }
    }
    
    public Producto actualizar(Producto producto) throws SQLException {
        String sql = """
            UPDATE productos 
            SET nombre = ?, descripcion = ?, categoria_id = ?, 
                precio_venta = ?, precio_costo = ?, stock_actual = ?, 
                stock_minimo = ?, unidad_medida = ?, activo = ?, 
                imagen_url = ?, fecha_actualizacion = CURRENT_TIMESTAMP
            WHERE id = ?
        """;
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, producto.getNombre());
            stmt.setString(2, producto.getDescripcion());
            stmt.setInt(3, producto.getCategoriaId());
            stmt.setBigDecimal(4, producto.getPrecioVenta());
            stmt.setBigDecimal(5, producto.getPrecioCosto());
            stmt.setInt(6, producto.getStockActual());
            stmt.setInt(7, producto.getStockMinimo());
            stmt.setString(8, producto.getUnidadMedida());
            stmt.setBoolean(9, producto.isActivo());
            stmt.setString(10, producto.getImagenUrl());
            stmt.setInt(11, producto.getId());
            
            int affected = stmt.executeUpdate();
            if (affected > 0) {
                logger.info("Producto actualizado: {}", producto.getId());
                return producto;
            }
            throw new SQLException("No se pudo actualizar el producto");
        }
    }
    
    public Optional<Producto> buscarPorId(Integer id) throws SQLException {
        String sql = """
            SELECT p.*, c.nombre as categoria_nombre
            FROM productos p
            LEFT JOIN categorias c ON p.categoria_id = c.id
            WHERE p.id = ?
        """;
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return Optional.of(mapearProducto(rs));
            }
            return Optional.empty();
        }
    }
    
    public Optional<Producto> buscarPorCodigoBarras(String codigoBarras) throws SQLException {
        String sql = """
            SELECT p.*, c.nombre as categoria_nombre
            FROM productos p
            LEFT JOIN categorias c ON p.categoria_id = c.id
            WHERE p.codigo_barras = ?
        """;
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, codigoBarras);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return Optional.of(mapearProducto(rs));
            }
            return Optional.empty();
        }
    }
    
    public List<Producto> listarActivos() throws SQLException {
        String sql = """
            SELECT p.*, c.nombre as categoria_nombre
            FROM productos p
            LEFT JOIN categorias c ON p.categoria_id = c.id
            WHERE p.activo = true
            ORDER BY p.nombre
        """;        
        List<Producto> productos = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                productos.add(mapearProducto(rs));
            }
        }
        
        return productos;
    }
    
    public List<Producto> listarTodos() throws SQLException {
        String sql = """
            SELECT p.*, c.nombre as categoria_nombre
            FROM productos p
            LEFT JOIN categorias c ON p.categoria_id = c.id
            ORDER BY p.nombre
        """;
        
        List<Producto> productos = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                productos.add(mapearProducto(rs));
            }
        }
        
        return productos;
    }
    
    public List<Producto> buscar(String criterio) throws SQLException {
        String sql = """
            SELECT p.*, c.nombre as categoria_nombre
            FROM productos p
            LEFT JOIN categorias c ON p.categoria_id = c.id
            WHERE (LOWER(p.nombre) LIKE ? OR LOWER(p.codigo_barras) LIKE ?)
              AND p.activo = true
            ORDER BY p.nombre
        """;
        
        List<Producto> productos = new ArrayList<>();
        String pattern = "%" + criterio.toLowerCase() + "%";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, pattern);
            stmt.setString(2, pattern);
            
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                productos.add(mapearProducto(rs));
            }
        }
        
        return productos;
    }
    
    public List<Producto> listarPorCategoria(Integer categoriaId) throws SQLException {
        return buscarPorCategoria(categoriaId);
    }
    
    public List<Producto> buscarPorCategoria(Integer categoriaId) throws SQLException {
        String sql = """
            SELECT p.*, c.nombre as categoria_nombre
            FROM productos p
            LEFT JOIN categorias c ON p.categoria_id = c.id
            WHERE p.categoria_id = ? AND p.activo = true
            ORDER BY p.nombre
        """;
        
        List<Producto> productos = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, categoriaId);
            
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                productos.add(mapearProducto(rs));
            }
        }
        
        return productos;
    }
    
    public List<Producto> listarConStockBajo() throws SQLException {
        return listarBajoStock();
    }
    
    public List<Producto> listarBajoStock() throws SQLException {
        String sql = """
            SELECT p.*, c.nombre as categoria_nombre
            FROM productos p
            LEFT JOIN categorias c ON p.categoria_id = c.id
            WHERE p.stock_actual <= p.stock_minimo AND p.activo = true
            ORDER BY (p.stock_minimo - p.stock_actual) DESC
        """;
        
        List<Producto> productos = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                productos.add(mapearProducto(rs));
            }
        }
        
        return productos;
    }
    
    public void actualizarStock(Integer productoId, Integer cantidad) throws SQLException {
        String sql = """
            UPDATE productos 
            SET stock_actual = stock_actual + ?,
                fecha_actualizacion = CURRENT_TIMESTAMP
            WHERE id = ?
        """;
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, cantidad);
            stmt.setInt(2, productoId);
            
            int affected = stmt.executeUpdate();
            if (affected > 0) {
                logger.info("Stock actualizado para producto: {}", productoId);
            }
        }
    }
    
    // ═══════════════════════════════════════════════════════════════════
    // MÉTODOS CRÍTICOS PARA TRANSACCIONES - CORRECCIÓN DE AUDITORÍA
    // ═══════════════════════════════════════════════════════════════════
    
    /**
     * CRÍTICO: Consultar stock disponible
     * Usado para validación ANTES de iniciar transacciones
     */
    public Optional<Integer> consultarStock(Long productoId) throws SQLException {
        String sql = "SELECT stock_actual FROM productos WHERE id = ? AND activo = true";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, productoId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                int stock = rs.getInt("stock_actual");
                logger.debug("Stock consultado: Producto {} = {}", productoId, stock);
                return Optional.of(stock);
            }
            
            logger.warn("Producto no encontrado: {}", productoId);
            return Optional.empty();
        }
    }
    
    /**
     * CRÍTICO: Descontar stock ATÓMICAMENTE dentro de transacción
     * 
     * IMPORTANTE: Este método usa UPDATE con validación en WHERE clause
     * para evitar race conditions en ambientes concurrentes.
     * 
     * La condición "WHERE stock_actual >= ?" asegura que:
     * 1. Solo actualiza si hay stock suficiente
     * 2. Evita stock negativo
     * 3. Es atómico (una sola operación SQL)
     * 
     * @param productoId ID del producto
     * @param cantidad Cantidad a descontar
     * @param conn Conexión de la transacción activa
     * @return Número de filas actualizadas (0 si no hay stock)
     * @throws SQLException Si hay error de BD
     */
    public int descontarStockAtomico(Long productoId, Integer cantidad, Connection conn) 
            throws SQLException {
        
        String sql = """
            UPDATE productos 
            SET stock_actual = stock_actual - ?,
                fecha_actualizacion = CURRENT_TIMESTAMP
            WHERE id = ? 
            AND stock_actual >= ?
            AND activo = true
        """;
        
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, cantidad);
            stmt.setLong(2, productoId);
            stmt.setInt(3, cantidad); // Validación atómica: solo actualiza si hay stock
            
            int filasActualizadas = stmt.executeUpdate();
            
            if (filasActualizadas == 0) {
                // Verificar por qué falló
                Optional<Integer> stockOpt = consultarStock(productoId);
                if (stockOpt.isEmpty()) {
                    throw new SQLException("Producto no existe: " + productoId);
                } else if (stockOpt.get() < cantidad) {
                    throw new SQLException(
                        String.format("Stock insuficiente para producto %d. Disponible: %d, Requerido: %d", 
                            productoId, stockOpt.get(), cantidad)
                    );
                } else {
                    // Producto existe y tiene stock, pero está inactivo
                    throw new SQLException("Producto inactivo: " + productoId);
                }
            }
            
            logger.debug("Stock descontado: Producto {} - Cantidad {}", productoId, cantidad);
            return filasActualizadas;
        }
    }
    
    /**
     * CRÍTICO: Incrementar stock ATÓMICAMENTE (para cancelaciones/devoluciones)
     * 
     * Usado cuando se cancela una orden o se devuelve un producto.
     * Revierte el descuento de stock hecho previamente.
     * 
     * @param productoId ID del producto
     * @param cantidad Cantidad a incrementar
     * @param conn Conexión de la transacción activa
     * @return Número de filas actualizadas
     * @throws SQLException Si hay error de BD
     */
    public int incrementarStockAtomico(Long productoId, Integer cantidad, Connection conn) 
            throws SQLException {
        
        String sql = """
            UPDATE productos 
            SET stock_actual = stock_actual + ?,
                fecha_actualizacion = CURRENT_TIMESTAMP
            WHERE id = ? 
            AND activo = true
        """;
        
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, cantidad);
            stmt.setLong(2, productoId);
            
            int filasActualizadas = stmt.executeUpdate();
            
            if (filasActualizadas == 0) {
                throw new SQLException(
                    String.format("No se pudo revertir stock para producto %d (puede estar inactivo)", 
                        productoId)
                );
            }
            
            logger.debug("Stock incrementado: Producto {} + Cantidad {}", productoId, cantidad);
            return filasActualizadas;
        }
    }
    
    /**
     * SOBRECARGA: Buscar producto por ID usando conexión existente
     * Usado dentro de transacciones para mantener consistencia
     */
    public Optional<Producto> buscarPorId(Long productoId, Connection conn) throws SQLException {
        String sql = """
            SELECT p.*, c.nombre as categoria_nombre
            FROM productos p
            LEFT JOIN categorias c ON p.categoria_id = c.id
            WHERE p.id = ?
        """;
        
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, productoId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return Optional.of(mapearProducto(rs));
            }
            return Optional.empty();
        }
    }
    
    /**
     * VALIDACIÓN: Verificar si producto tiene stock suficiente
     * Método auxiliar para validaciones rápidas
     */
    public boolean tieneStockSuficiente(Long productoId, Integer cantidadRequerida) 
            throws SQLException {
        
        Optional<Integer> stockOpt = consultarStock(productoId);
        if (stockOpt.isEmpty()) {
            return false;
        }
        
        return stockOpt.get() >= cantidadRequerida;
    }
    
    /**
     * CONSULTA: Obtener stock actual de múltiples productos
     * Útil para validación de carritos/órdenes completas
     */
    public java.util.Map<Long, Integer> consultarStockMultiple(List<Long> productoIds) 
            throws SQLException {
        
        if (productoIds == null || productoIds.isEmpty()) {
            return new java.util.HashMap<>();
        }
        
        // Construir placeholders para IN clause
        String placeholders = String.join(",", java.util.Collections.nCopies(productoIds.size(), "?"));
        String sql = String.format(
            "SELECT id, stock_actual FROM productos WHERE id IN (%s) AND activo = true",
            placeholders
        );
        
        java.util.Map<Long, Integer> stockMap = new java.util.HashMap<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            for (int i = 0; i < productoIds.size(); i++) {
                stmt.setLong(i + 1, productoIds.get(i));
            }
            
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                stockMap.put(rs.getLong("id"), rs.getInt("stock_actual"));
            }
        }
        
        logger.debug("Stock consultado para {} productos", stockMap.size());
        return stockMap;
    }
    
    // ═══════════════════════════════════════════════════════════════════
    // FIN DE MÉTODOS CRÍTICOS
    // ═══════════════════════════════════════════════════════════════════
    
    public boolean desactivar(Integer id) throws SQLException {
        String sql = "UPDATE productos SET activo = false, fecha_actualizacion = CURRENT_TIMESTAMP WHERE id = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            int affected = stmt.executeUpdate();
            
            if (affected > 0) {
                logger.info("Producto desactivado: {}", id);
                return true;
            }
            return false;
        }
    }
    
    public boolean activar(Integer id) throws SQLException {
        String sql = "UPDATE productos SET activo = true, fecha_actualizacion = CURRENT_TIMESTAMP WHERE id = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            int affected = stmt.executeUpdate();
            
            if (affected > 0) {
                logger.info("Producto activado: {}", id);
                return true;
            }
            return false;
        }
    }
    
    public void eliminar(Integer id) throws SQLException {
        desactivar(id);
    }
    
    public boolean descontarStock(int productoId, Integer cantidad) throws SQLException {
        String sql = """
            UPDATE productos 
            SET stock_actual = stock_actual - ?,
                fecha_actualizacion = CURRENT_TIMESTAMP
            WHERE id = ? 
            AND stock_actual >= ?
            AND activo = true
        """;
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, cantidad);
            stmt.setInt(2, productoId);
            stmt.setInt(3, cantidad);
            
            int affected = stmt.executeUpdate();
            if (affected > 0) {
                logger.info("Stock descontado: Producto {} - Cantidad {}", productoId, cantidad);
                return true;
            }
            return false;
        }
    }
    
    private Producto mapearProducto(ResultSet rs) throws SQLException {
        Producto p = new Producto();
        p.setId(rs.getInt("id"));
        p.setCodigoBarras(rs.getString("codigo_barras"));
        p.setNombre(rs.getString("nombre"));
        p.setDescripcion(rs.getString("descripcion"));
        p.setCategoriaId(rs.getInt("categoria_id"));
        p.setCategoriaNombre(rs.getString("categoria_nombre"));
        p.setPrecioVenta(rs.getBigDecimal("precio_venta"));
        p.setPrecioCosto(rs.getBigDecimal("precio_costo"));
        p.setStockActual(rs.getInt("stock_actual"));
        p.setStockMinimo(rs.getInt("stock_minimo"));
        p.setUnidadMedida(rs.getString("unidad_medida"));
        p.setActivo(rs.getBoolean("activo"));
        p.setImagenUrl(rs.getString("imagen_url"));
        p.setFechaCreacion(rs.getTimestamp("fecha_creacion").toLocalDateTime());
        p.setFechaActualizacion(rs.getTimestamp("fecha_actualizacion").toLocalDateTime());
        return p;
    }
/**
     * Busca productos por nombre (bÃºsqueda parcial)
     */
    public List<Producto> buscarPorNombre(String nombre) throws SQLException {
        List<Producto> productos = new ArrayList<>();
        String sql = "SELECT p.*, c.nombre as categoria_nombre FROM productos p " +
                    "LEFT JOIN categorias c ON p.categoria_id = c.id " +
                    "WHERE LOWER(p.nombre) LIKE LOWER(?) AND p.activo = true " +
                    "ORDER BY p.nombre LIMIT 20";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, "%" + nombre + "%");
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                productos.add(mapearProducto(rs));
            }
        }
        
        logger.info("Encontrados {} productos con nombre: {}", productos.size(), nombre);
        return productos;
    }
}