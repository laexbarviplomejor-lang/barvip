package com.barvip.ventas.shared;

import com.barvip.service.venta.VentaService;
import com.barvip.model.Producto;
import com.barvip.model.venta.Orden;
import com.barvip.model.venta.OrdenDetalle;
import com.barvip.service.ProductoService;
import com.barvip.ventas.core.TerminalManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * SERVICIO DE GESTIÓN DE ÓRDENES - VERSIÓN 100% REAL
 * Usa VentaService REAL que conecta a PostgreSQL
 */
public class OrdenService {
    private static final Logger logger = LoggerFactory.getLogger(OrdenService.class);
    
    private final VentaService ventaService;
    private final ProductoService productoService;
    private final String terminalId;
    
    public OrdenService(String terminalId) {
        this.ventaService = new VentaService();
        this.productoService = new ProductoService();
        this.terminalId = terminalId;
        logger.info("✅ OrdenService REAL creado para terminal: {}", terminalId);
    }
    
    /**
     * Crear una nueva orden REAL desde el carrito
     */
    public Optional<Orden> crearOrdenDesdeCarrito(CarritoService carrito, Long mesaId, 
                                                  String cliente, String dui, String telefono, 
                                                  String email, String observaciones, 
                                                  Long usuarioId) {
        try {
            // Validaciones básicas
            if (carrito.estaVacio()) {
                logger.error("No se puede crear orden: carrito vacío");
                return Optional.empty();
            }
            
            // 1. Crear objeto Orden REAL
            Orden orden = new Orden();
            
            // Usar usuarioId como Integer
            orden.setUsuarioId(usuarioId != null ? usuarioId.intValue() : 1);
            
            // Mesa y cliente
            orden.setMesaId(mesaId);
            orden.setNombreCliente(cliente);
            orden.setDuiCliente(dui);
            orden.setTelefonoCliente(telefono);
            orden.setEmailCliente(email);
            orden.setObservaciones(observaciones);
            
            // Estado inicial (usa constantes de tu modelo Orden)
            orden.setEstado(Orden.ESTADO_ABIERTA);
            
            // 2. Convertir items del carrito a detalles de orden REALES
            List<OrdenDetalle> detalles = new ArrayList<>();
            for (CarritoService.CarritoItem item : carrito.getItems()) {
                OrdenDetalle detalle = new OrdenDetalle(
                    item.getProductoId(),
                    item.getNombre(),
                    item.getPrecioUnitario(),
                    item.getCantidad()
                );
                
                detalle.setCodigoBarras(item.getCodigoBarras());
                detalle.setCategoria(item.getCategoria());
                detalle.setNotas(item.getNotas());
                detalle.calcularSubtotal();
                
                detalles.add(detalle);
                
                // Actualizar stock REAL usando ProductoService
                // El stock se descuenta en VentaService, no aquí
            }
            
            // 3. Crear orden COMPLETA usando VentaService REAL
            // Método: crearOrdenCompleta(Orden orden, List<OrdenDetalle> detalles, Long usuarioId)
            Orden ordenCreada = ventaService.crearOrdenCompleta(orden, detalles, usuarioId);
            
            if (ordenCreada != null && ordenCreada.getId() != null) {
                // 4. Actualizar estadísticas del terminal
                TerminalManager.getInstance().incrementarOrdenProcesada(terminalId);
                
                // 5. Limpiar carrito después de éxito
                carrito.limpiar();
                
                logger.info("✅ Orden REAL creada en PostgreSQL: {} - Total: ${} - Items: {}", 
                    ordenCreada.getNumeroOrden(), ordenCreada.getTotal(), detalles.size());
                
                return Optional.of(ordenCreada);
            }
            
            logger.error("VentaService no devolvió orden válida");
            return Optional.empty();
            
        } catch (SQLException e) {
            logger.error("❌ Error SQL creando orden REAL: {}", e.getMessage(), e);
            mostrarError("Error de Base de Datos", 
                "No se pudo crear la orden en PostgreSQL: " + e.getMessage());
            
            // Revertir stock en caso de error
            revertirStock(carrito);
            
            return Optional.empty();
        } catch (Exception e) {
            logger.error("❌ Error inesperado creando orden REAL: {}", e.getMessage(), e);
            mostrarError("Error", "Error inesperado: " + e.getMessage());
            
            revertirStock(carrito);
            return Optional.empty();
        }
    }
    
    /**
     * Obtener órdenes abiertas REALES desde PostgreSQL
     */
    public List<Orden> obtenerOrdenesAbiertas() {
        try {
            return ventaService.obtenerOrdenesAbiertas();
        } catch (SQLException e) {
            logger.error("Error obteniendo órdenes abiertas REALES: {}", e.getMessage());
            return new ArrayList<>();
        }
    }
    
    /**
     * Obtener detalles de orden REAL desde PostgreSQL
     */
    public List<OrdenDetalle> obtenerDetallesOrden(Long ordenId) {
        try {
            return ventaService.obtenerDetallesOrden(ordenId);
        } catch (SQLException e) {
            logger.error("Error obteniendo detalles orden REAL {}: {}", ordenId, e.getMessage());
            return new ArrayList<>();
        }
    }
    
    /**
     * Cancelar orden REAL en PostgreSQL
     */
    public boolean cancelarOrden(Long ordenId, String motivo, Long usuarioId) {
        try {
            return ventaService.cancelarOrdenConMotivo(ordenId, motivo);
        } catch (SQLException e) {
            logger.error("Error cancelando orden REAL {}: {}", ordenId, e.getMessage());
            return false;
        }
    }
    
    /**
     * Buscar orden REAL por número
     */
    public Optional<Orden> buscarOrdenPorNumero(String numeroOrden) {
        try {
            // Necesitarías agregar este método a VentaService si no existe
            // Por ahora, buscar en la lista de abiertas
            return obtenerOrdenesAbiertas().stream()
                .filter(o -> numeroOrden.equals(o.getNumeroOrden()))
                .findFirst();
        } catch (Exception e) {
            logger.error("Error buscando orden {}: {}", numeroOrden, e.getMessage());
            return Optional.empty();
        }
    }
    
    /**
     * Obtener órdenes pendientes de pago REALES
     */
    public List<Orden> obtenerOrdenesPendientesPago() {
        try {
            List<Orden> pendientes = ventaService.obtenerOrdenesPorEstado("PENDIENTE_PAGO");
            pendientes.addAll(ventaService.obtenerOrdenesPorEstado("PAGO_PARCIAL"));
            return pendientes;
        } catch (SQLException e) {
            logger.error("Error obteniendo órdenes pendientes pago REALES: {}", e.getMessage());
            return new ArrayList<>();
        }
    }
    
    /**
     * Revertir stock en caso de error
     */
    private void revertirStock(CarritoService carrito) {
        logger.info("Revertiendo stock por error en creación de orden");
        
        for (CarritoService.CarritoItem item : carrito.getItems()) {
            try {
                // Aumentar stock (cantidad negativa = incrementar)
                productoService.descontarStock(item.getProductoId().intValue(), -item.getCantidad());
            } catch (Exception e) {
                logger.error("Error revirtiendo stock producto {}: {}", 
                    item.getProductoId(), e.getMessage());
            }
        }
    }
    
    /**
     * Mostrar error (método temporal, debería estar en UI)
     */
    private void mostrarError(String titulo, String mensaje) {
        // Este método debería ser parte de un controlador UI
        // Por ahora solo log
        logger.error("{}: {}", titulo, mensaje);
    }
    
    /**
     * Obtener estadísticas REALES
     */
    public EstadisticasOrdenes obtenerEstadisticas() {
        EstadisticasOrdenes stats = new EstadisticasOrdenes();
        
        try {
            // Estos métodos necesitarían ser agregados a VentaService
            // Por ahora valores temporales
            List<Orden> ordenesHoy = obtenerOrdenesAbiertas();
            stats.totalOrdenesHoy = ordenesHoy.size();
            stats.ordenesAbiertas = ordenesHoy.size();
            stats.ordenesPendientesPago = obtenerOrdenesPendientesPago().size();
            
            // Calcular ventas hoy
            stats.ventasHoy = ordenesHoy.stream()
                .map(Orden::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
                
        } catch (Exception e) {
            logger.error("Error obteniendo estadísticas REALES: {}", e.getMessage());
        }
        
        return stats;
    }
    
    /**
     * Clase para estadísticas
     */
    public static class EstadisticasOrdenes {
        public int totalOrdenesHoy;
        public BigDecimal ventasHoy;
        public int ordenesAbiertas;
        public int ordenesPendientesPago;
        
        @Override
        public String toString() {
            return String.format("Órdenes hoy: %d, Ventas: $%s, Abiertas: %d, Pendientes pago: %d",
                totalOrdenesHoy, ventasHoy != null ? ventasHoy.toString() : "0",
                ordenesAbiertas, ordenesPendientesPago);
        }
    }
}