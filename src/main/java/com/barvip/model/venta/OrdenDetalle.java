package com.barvip.model.venta;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * MODELO DE DETALLE DE ORDEN
 * Representa un item/producto dentro de una orden
 * Conectado 100% a PostgreSQL tabla 'orden_detalles'
 */
public class OrdenDetalle {
    // CONSTANTES DE ESTADO
    public static final String ESTADO_PENDIENTE = "PENDIENTE";
    public static final String ESTADO_PREPARACION = "PREPARACION";
    public static final String ESTADO_LISTO = "LISTO";
    public static final String ESTADO_ENTREGADO = "ENTREGADO";
    public static final String ESTADO_CANCELADO = "CANCELADO";
    
    // Campos de la base de datos
    private Long id;
    private Long ordenId;
    private Long productoId;
    private BigDecimal cantidad;
    private BigDecimal precioUnitario;
    private BigDecimal subtotal;
    private BigDecimal iva;
    private BigDecimal total;
    private String estado;
    private String notas;
    private LocalDateTime fechaCreacion;
    
    // Campos adicionales (no en BD directamente)
    private String nombreProducto;
    private String codigoBarras;
    private String categoria;
    
    // Constructores
    
    public OrdenDetalle() {
        this.estado = ESTADO_PENDIENTE;
        this.cantidad = BigDecimal.ONE;
        this.subtotal = BigDecimal.ZERO;
        this.iva = BigDecimal.ZERO;
        this.total = BigDecimal.ZERO;
        this.fechaCreacion = LocalDateTime.now();
    }
    
    public OrdenDetalle(Long productoId, String nombreProducto, BigDecimal precioUnitario, Integer cantidad) {
        this();
        this.productoId = productoId;
        this.nombreProducto = nombreProducto;
        this.precioUnitario = precioUnitario;
        this.cantidad = new BigDecimal(cantidad);
        calcularSubtotal();
    }
    
    public OrdenDetalle(Long productoId, BigDecimal cantidad, BigDecimal precioUnitario) {
        this();
        this.productoId = productoId;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
        calcularSubtotal();
    }
    
    // Métodos de negocio
    
    /**
     * Calcular subtotal, IVA y total del detalle
     */
    public void calcularSubtotal() {
        if (cantidad == null || precioUnitario == null) {
            this.subtotal = BigDecimal.ZERO;
            this.iva = BigDecimal.ZERO;
            this.total = BigDecimal.ZERO;
            return;
        }
        
        // Calcular subtotal
        this.subtotal = precioUnitario.multiply(cantidad);
        
        // Calcular IVA (13%)
        this.iva = subtotal.multiply(new BigDecimal("0.13"));
        
        // Calcular total
        this.total = subtotal.add(iva);
    }
    
    /**
     * Verificar si está pendiente de preparar
     */
    public boolean estaPendiente() {
        return ESTADO_PENDIENTE.equals(estado);
    }
    
    /**
     * Verificar si está en preparación
     */
    public boolean estaEnPreparacion() {
        return ESTADO_PREPARACION.equals(estado);
    }
    
    /**
     * Verificar si está listo
     */
    public boolean estaListo() {
        return ESTADO_LISTO.equals(estado);
    }
    
    /**
     * Marcar como en preparación
     */
    public void marcarEnPreparacion() {
        this.estado = ESTADO_PREPARACION;
    }
    
    /**
     * Marcar como listo
     */
    public void marcarComoListo() {
        this.estado = ESTADO_LISTO;
    }
    
    /**
     * Marcar como entregado
     */
    public void marcarComoEntregado() {
        this.estado = ESTADO_ENTREGADO;
    }
    
    /**
     * Cancelar item
     */
    public void cancelar() {
        this.estado = ESTADO_CANCELADO;
    }
    
    // Getters y Setters
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Long getOrdenId() {
        return ordenId;
    }
    
    public void setOrdenId(Long ordenId) {
        this.ordenId = ordenId;
    }
    
    public Long getProductoId() {
        return productoId;
    }
    
    public void setProductoId(Long productoId) {
        this.productoId = productoId;
    }
    
    public BigDecimal getCantidad() {
        return cantidad;
    }
    
    public void setCantidad(BigDecimal cantidad) {
        this.cantidad = cantidad;
        calcularSubtotal();
    }
    
    public BigDecimal getPrecioUnitario() {
        return precioUnitario;
    }
    
    public void setPrecioUnitario(BigDecimal precioUnitario) {
        this.precioUnitario = precioUnitario;
        calcularSubtotal();
    }
    
    public BigDecimal getSubtotal() {
        return subtotal;
    }
    
    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }
    
    public BigDecimal getIva() {
        return iva;
    }
    
    public void setIva(BigDecimal iva) {
        this.iva = iva;
    }
    
    public BigDecimal getTotal() {
        return total;
    }
    
    public void setTotal(BigDecimal total) {
        this.total = total;
    }
    
    public String getEstado() {
        return estado;
    }
    
    public void setEstado(String estado) {
        this.estado = estado;
    }
    
    public String getNotas() {
        return notas;
    }
    
    public void setNotas(String notas) {
        this.notas = notas;
    }
    
    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }
    
    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }
    
    public String getNombreProducto() {
        return nombreProducto;
    }
    
    public void setNombreProducto(String nombreProducto) {
        this.nombreProducto = nombreProducto;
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
    
    @Override
    public String toString() {
        return String.format("OrdenDetalle{id=%d, producto=%d (%s), cantidad=%.2f, precio=$%.2f, subtotal=$%.2f}", 
            id, productoId, nombreProducto, cantidad, precioUnitario, subtotal);
    }
}
