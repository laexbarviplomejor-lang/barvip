package com.barvip.ventas.shared;

import com.barvip.dao.ProductoDAO;
import com.barvip.model.Producto;
import com.barvip.service.ProductoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * SERVICIO DE CARRITO DE COMPRAS
 * Maneja los items del carrito para cada terminal
 */
public class CarritoService {
    private static final Logger logger = LoggerFactory.getLogger(CarritoService.class);
    private static final BigDecimal IVA_RATE = new BigDecimal("0.13");
    
    private final String terminalId;
    private final List<CarritoItem> items;
    private final ProductoDAO productoDAO;
    private final ProductoService productoService;
    
    /**
     * Constructor
     */
    public CarritoService(String terminalId) {
        this.terminalId = terminalId;
        this.items = new ArrayList<>();
        this.productoDAO = new ProductoDAO();
        this.productoService = new ProductoService();
    }
    
    /**
     * Agregar producto al carrito por código de barras
     */
    public boolean agregarPorCodigoBarras(String codigoBarras, int cantidad, String notas) {
        try {
            var productoOpt = productoDAO.buscarPorCodigoBarras(codigoBarras);
            
            if (productoOpt.isEmpty()) {
                logger.warn("Producto no encontrado: {}", codigoBarras);
                return false;
            }
            
            Producto producto = productoOpt.get();
            
            // Verificar stock
            if (producto.getStockActual() < cantidad) {
                logger.warn("Stock insuficiente para {}: disponible={}, solicitado={}", 
                    producto.getNombre(), producto.getStockActual(), cantidad);
                return false;
            }
            
            // Verificar si ya existe en el carrito
            for (CarritoItem item : items) {
                if (item.getProductoId().equals(producto.getId().longValue())) {
                    item.setCantidad(item.getCantidad() + cantidad);
                    logger.info("Cantidad actualizada en carrito: {} x{}", 
                        producto.getNombre(), item.getCantidad());
                    return true;
                }
            }
            
            // Agregar nuevo item
            CarritoItem nuevoItem = new CarritoItem(
                producto.getId().longValue(),
                producto.getNombre(),
                producto.getPrecioVenta(),
                cantidad,
                notas
            );
            
            items.add(nuevoItem);
            logger.info("Producto agregado al carrito: {} x{} - ${}", 
                producto.getNombre(), cantidad, producto.getPrecioVenta());
            
            return true;
            
        } catch (SQLException e) {
            logger.error("Error agregando producto al carrito: {}", e.getMessage());
            return false;
        }
    }
    
    /**
     * Actualizar cantidad de un item
     */
    public boolean actualizarCantidad(int index, int nuevaCantidad) {
        if (index < 0 || index >= items.size()) {
            logger.warn("Índice inválido: {}", index);
            return false;
        }
        
        if (nuevaCantidad <= 0) {
            logger.warn("Cantidad inválida: {}", nuevaCantidad);
            return false;
        }
        
        CarritoItem item = items.get(index);
        item.setCantidad(nuevaCantidad);
        
        logger.debug("Cantidad actualizada: {} = {}", item.getNombre(), nuevaCantidad);
        return true;
    }
    
    /**
     * Eliminar item del carrito
     */
    public boolean eliminarItem(int index) {
        if (index < 0 || index >= items.size()) {
            logger.warn("Índice inválido para eliminar: {}", index);
            return false;
        }
        
        CarritoItem item = items.remove(index);
        logger.info("Producto eliminado del carrito: {}", item.getNombre());
        return true;
    }
    
    /**
     * Limpiar todo el carrito
     */
    public void limpiar() {
        items.clear();
        logger.info("Carrito limpiado - Terminal: {}", terminalId);
    }
    
    /**
     * Verificar si el carrito está vacío
     */
    public boolean estaVacio() {
        return items.isEmpty();
    }
    
    /**
     * Obtener todos los items del carrito
     */
    public List<CarritoItem> getItems() {
        return new ArrayList<>(items);
    }
    
    /**
     * Calcular subtotal (sin IVA)
     */
    public BigDecimal getSubtotal() {
        BigDecimal subtotal = BigDecimal.ZERO;
        
        for (CarritoItem item : items) {
            BigDecimal itemSubtotal = item.getPrecioUnitario()
                .multiply(new BigDecimal(item.getCantidad()));
            subtotal = subtotal.add(itemSubtotal);
        }
        
        return subtotal.setScale(2, RoundingMode.HALF_UP);
    }
    
    /**
     * Calcular IVA (13%)
     */
    public BigDecimal getIva() {
        BigDecimal subtotal = getSubtotal();
        BigDecimal iva = subtotal.multiply(IVA_RATE);
        return iva.setScale(2, RoundingMode.HALF_UP);
    }
    
    /**
     * Calcular total (subtotal + IVA)
     */
    public BigDecimal getTotal() {
        return getSubtotal().add(getIva());
    }
    
    /**
     * Obtener cantidad total de items
     */
    public int getCantidadTotal() {
        int total = 0;
        for (CarritoItem item : items) {
            total += item.getCantidad();
        }
        return total;
    }
    
    /**
     * Buscar productos por nombre para agregar al carrito
     */
    public List<Producto> buscarProductos(String busqueda) {
        try {
            return productoService.buscarPorNombre(busqueda);
        } catch (SQLException e) {
            logger.error("Error buscando productos: {}", e.getMessage());
            return new ArrayList<>();
        }
    }
    
    /**
     * Clase interna para representar un item del carrito
     */
    public static class CarritoItem {
        private Long productoId;
        private String nombre;
        private String codigoBarras;
        private String categoria;
        private BigDecimal precioUnitario;
        private Integer cantidad;
        private String notas;
        
        public CarritoItem(Long productoId, String nombre, BigDecimal precioUnitario, 
                          Integer cantidad, String notas) {
            this.productoId = productoId;
            this.nombre = nombre;
            this.precioUnitario = precioUnitario;
            this.cantidad = cantidad;
            this.notas = notas;
        }
        
        // Getters y Setters
        public Long getProductoId() {
            return productoId;
        }
        
        public void setProductoId(Long productoId) {
            this.productoId = productoId;
        }
        
        public String getNombre() {
            return nombre;
        }
        
        public void setNombre(String nombre) {
            this.nombre = nombre;
        }
        
        public BigDecimal getPrecioUnitario() {
            return precioUnitario;
        }
        
        public void setPrecioUnitario(BigDecimal precioUnitario) {
            this.precioUnitario = precioUnitario;
        }
        
        public Integer getCantidad() {
            return cantidad;
        }
        
        public void setCantidad(Integer cantidad) {
            this.cantidad = cantidad;
        }
        
        public String getNotas() {
            return notas;
        }
        
        public void setNotas(String notas) {
            this.notas = notas;
        }
        
        public String getCodigoBarras() {
            return codigoBarras;
        }
        
        public void setCodigoBarras(String codigoBarras) {
            this.codigoBarras = codigoBarras;
        }
        
        public String getCategoria() {
            return categoria;
        }
        
        public void setCategoria(String categoria) {
            this.categoria = categoria;
        }
        
        public BigDecimal getSubtotal() {
            return precioUnitario.multiply(new BigDecimal(cantidad))
                .setScale(2, RoundingMode.HALF_UP);
        }
        
        @Override
        public String toString() {
            return String.format("%s x%d - $%.2f", nombre, cantidad, getSubtotal());
        }
    }
}