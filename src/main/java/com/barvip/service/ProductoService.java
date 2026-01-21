package com.barvip.service;

import com.barvip.dao.ProductoDAO;
import com.barvip.model.Producto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * SERVICIO DE PRODUCTOS
 * Lógica de negocio para manejo de productos
 */
public class ProductoService {
    private static final Logger logger = LoggerFactory.getLogger(ProductoService.class);
    private final ProductoDAO productoDAO;
    
    public ProductoService() {
        this.productoDAO = new ProductoDAO();
    }
    
    /**
     * Listar todos los productos activos
     */
    public List<Producto> listarActivos() throws SQLException {
        logger.debug("Listando productos activos");
        return productoDAO.listarActivos();
    }
    
    /**
     * Listar todos los productos (activos e inactivos)
     */
    public List<Producto> listarTodos() throws SQLException {
        logger.debug("Listando todos los productos");
        return productoDAO.listarTodos();
    }
    
    /**
     * Buscar producto por ID
     */
    public Optional<Producto> buscarPorId(Integer id) throws SQLException {
        logger.debug("Buscando producto por ID: {}", id);
        return productoDAO.buscarPorId(id);
    }
    
    /**
     * Busca un producto por código de barras
     */
    public Optional<Producto> buscarPorCodigoBarras(String codigoBarras) throws SQLException {
        logger.debug("Buscando producto por código de barras: {}", codigoBarras);
        return productoDAO.buscarPorCodigoBarras(codigoBarras);
    }
    
    /**
     * Busca productos por nombre (búsqueda parcial)
     */
    public List<Producto> buscarPorNombre(String nombre) throws SQLException {
        logger.debug("Buscando productos por nombre: {}", nombre);
        return productoDAO.buscarPorNombre(nombre);
    }
    
    /**
     * Crear nuevo producto
     */
    public Producto crear(Producto producto) throws SQLException {
        // Validaciones de negocio
        validarProducto(producto);
        
        logger.info("Creando producto: {}", producto.getNombre());
        return productoDAO.crear(producto);
    }
    
    /**
     * Actualizar producto existente
     */
    public boolean actualizar(Producto producto) throws SQLException {
        // Validaciones de negocio
        validarProducto(producto);
        
        logger.info("Actualizando producto ID: {} - {}", producto.getId(), producto.getNombre());
        Producto result = productoDAO.actualizar(producto);
        return result != null;
    }
    
    public boolean crearProducto(Producto producto) throws SQLException {
        Producto result = crear(producto);
        return result != null;
    }
    
    public boolean actualizarProducto(Producto producto) throws SQLException {
        return actualizar(producto);
    }
    
    public boolean eliminarProducto(Integer id) throws SQLException {
        return desactivar(id);
    }
    
    public List<Producto> buscar(String criterio) throws SQLException {
        return productoDAO.buscar(criterio);
    }
    
    public List<Producto> listarCategorias() throws SQLException {
        // Esto debería estar en CategoriaService, pero por compatibilidad:
        return new ArrayList<>();
    }
    
    public boolean listarBajoStock() {
        // Método de compatibilidad - devuelve falso
        return false;
    }
    
    public String generarCodigoBarrasImagen(String codigoBarras) {
        // Por ahora retorna el mismo código
        return codigoBarras;
    }
    
    public boolean generarEtiquetaProducto(Integer id) {
        // Funcionalidad futura
        return false;
    }
    
    public boolean descontarStock(int productoId, Integer cantidad) throws SQLException {
        return productoDAO.descontarStock(productoId, cantidad);
    }
    
    /**
     * Desactivar producto (borrado lógico)
     */
    public boolean desactivar(Integer id) throws SQLException {
        logger.info("Desactivando producto ID: {}", id);
        return productoDAO.desactivar(id);
    }
    
    /**
     * Activar producto
     */
    public boolean activar(Integer id) throws SQLException {
        logger.info("Activando producto ID: {}", id);
        return productoDAO.activar(id);
    }
    
    /**
     * Actualizar stock de un producto
     */
    public boolean actualizarStock(Integer id, Integer nuevoStock) throws SQLException {
        if (nuevoStock < 0) {
            throw new IllegalArgumentException("El stock no puede ser negativo");
        }
        
        logger.info("Actualizando stock del producto ID: {} a {}", id, nuevoStock);
        productoDAO.actualizarStock(id, nuevoStock);
        return true;
    }
    
    /**
     * Reducir stock (al realizar una venta)
     */
    public boolean reducirStock(Integer id, Integer cantidad) throws SQLException {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a cero");
        }
        
        // Verificar que hay suficiente stock
        Optional<Producto> productoOpt = productoDAO.buscarPorId(id);
        if (productoOpt.isEmpty()) {
            throw new SQLException("Producto no encontrado: " + id);
        }
        
        Producto producto = productoOpt.get();
        if (producto.getStockActual() < cantidad) {
            throw new IllegalStateException(
                String.format("Stock insuficiente para %s. Disponible: %d, Solicitado: %d",
                    producto.getNombre(), producto.getStockActual(), cantidad)
            );
        }
        
        int nuevoStock = producto.getStockActual() - cantidad;
        logger.info("Reduciendo stock del producto {} de {} a {}", 
            producto.getNombre(), producto.getStockActual(), nuevoStock);
        
        productoDAO.actualizarStock(id, nuevoStock);
        return true;
    }
    
    /**
     * Aumentar stock (al recibir inventario)
     */
    public boolean aumentarStock(Integer id, Integer cantidad) throws SQLException {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a cero");
        }
        
        Optional<Producto> productoOpt = productoDAO.buscarPorId(id);
        if (productoOpt.isEmpty()) {
            throw new SQLException("Producto no encontrado: " + id);
        }
        
        Producto producto = productoOpt.get();
        int nuevoStock = producto.getStockActual() + cantidad;
        
        logger.info("Aumentando stock del producto {} de {} a {}", 
            producto.getNombre(), producto.getStockActual(), nuevoStock);
        
        productoDAO.actualizarStock(id, nuevoStock);
        return true;
    }
    
    /**
     * Listar productos con stock bajo
     */
    public List<Producto> listarConStockBajo() throws SQLException {
        logger.debug("Listando productos con stock bajo");
        return productoDAO.listarConStockBajo();
    }
    
    /**
     * Listar productos por categoría
     */
    public List<Producto> listarPorCategoria(Integer categoriaId) throws SQLException {
        logger.debug("Listando productos de categoría: {}", categoriaId);
        return productoDAO.listarPorCategoria(categoriaId);
    }
    
    /**
     * Validar datos del producto
     */
    private void validarProducto(Producto producto) {
        if (producto.getNombre() == null || producto.getNombre().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del producto es requerido");
        }
        
        if (producto.getCodigoBarras() == null || producto.getCodigoBarras().trim().isEmpty()) {
            throw new IllegalArgumentException("El código de barras es requerido");
        }
        
        if (producto.getPrecioVenta() == null || producto.getPrecioVenta().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El precio de venta debe ser mayor a cero");
        }
        
        if (producto.getPrecioCosto() != null && 
            producto.getPrecioCosto().compareTo(producto.getPrecioVenta()) > 0) {
            logger.warn("ADVERTENCIA: Precio de costo mayor que precio de venta para: {}", 
                producto.getNombre());
        }
        
        if (producto.getStockActual() != null && producto.getStockActual() < 0) {
            throw new IllegalArgumentException("El stock no puede ser negativo");
        }
        
        if (producto.getStockMinimo() != null && producto.getStockMinimo() < 0) {
            throw new IllegalArgumentException("El stock mínimo no puede ser negativo");
        }
    }
    
    /**
     * Generar código de barras único
     */
    public String generarCodigoBarras() {
        // Formato: PRD + timestamp + random
        long timestamp = System.currentTimeMillis();
        int random = (int) (Math.random() * 10000);
        return String.format("PRD%d%04X", timestamp, random);
    }
    
    /**
     * Verificar si un código de barras ya existe
     */
    public boolean existeCodigoBarras(String codigoBarras) throws SQLException {
        return productoDAO.buscarPorCodigoBarras(codigoBarras).isPresent();
    }
}