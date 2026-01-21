package com.barvip.model.venta;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * MODELO DE ORDEN - CORREGIDO Y OPTIMIZADO
 * 100% Alineado con PostgreSQL tabla 'ordenes'
 * Estados sincronizados con CHECK CONSTRAINT de BD
 */
public class Orden {
    
    // ===== CONSTANTES DE ESTADO (SINCRONIZADAS CON BD) =====
    public static final String ESTADO_PENDIENTE = "PENDIENTE";
    public static final String ESTADO_ABIERTA = "ABIERTA";
    public static final String ESTADO_PROCESANDO = "PROCESANDO";
    public static final String ESTADO_LISTA = "LISTA";
    public static final String ESTADO_SERVIDA = "SERVIDA";
    public static final String ESTADO_PENDIENTE_PAGO = "PENDIENTE_PAGO";
    public static final String ESTADO_PAGO_PARCIAL = "PAGO_PARCIAL";
    public static final String ESTADO_PAGADA = "PAGADA";
    public static final String ESTADO_STANDBY = "STANDBY";
    public static final String ESTADO_COMPLETADA = "COMPLETADA";
    public static final String ESTADO_CANCELADA = "CANCELADA";
    
    // ===== CAMPOS DE LA BASE DE DATOS =====
    private Long id;
    private String numeroOrden;
    private Long mesaId;
    private Integer membresiaId;
    private Integer usuarioId;
    private String estado;
    private String tipoFactura;
    
    // Totales
    private BigDecimal subtotal;
    private BigDecimal descuento;
    private BigDecimal impuesto;  // IVA en El Salvador (13%)
    private BigDecimal total;
    
    // Datos del cliente
    private String nombreCliente;
    private String duiCliente;
    private String nitCliente;
    private String direccionCliente;
    private String telefonoCliente;
    private String emailCliente;
    private BigDecimal descuentoMembresia;
    
    // Facturación MH
    private String codigoFacturaMH;
    private LocalDateTime fechaFacturacionMH;
    private Boolean facturada;
    
    // Fechas
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;
    private LocalDateTime fechaCierre;
    
    // Delivery/Entrega
    private String metodoEntrega;
    private String direccionEntrega;
    private BigDecimal costoDelivery;
    private BigDecimal propina;
    private String comentariosCliente;
    private Integer tiempoEstimado;
    private LocalDateTime horaEntregaEstimada;
    
    // Calificación
    private Integer calificacion;
    private String comentarioCalificacion;
    
    // Relaciones (no en BD directamente)
    private List<OrdenDetalle> detalles;
    private String observaciones;  // Campo temporal para UI
    
    // ===== CONSTRUCTORES =====
    
    public Orden() {
        this.estado = ESTADO_ABIERTA;
        this.subtotal = BigDecimal.ZERO;
        this.descuento = BigDecimal.ZERO;
        this.impuesto = BigDecimal.ZERO;
        this.total = BigDecimal.ZERO;
        this.costoDelivery = BigDecimal.ZERO;
        this.propina = BigDecimal.ZERO;
        this.facturada = false;
        this.detalles = new ArrayList<>();
        this.fechaCreacion = LocalDateTime.now();
        this.metodoEntrega = "MESA";
    }
    
    public Orden(Long id, String numeroOrden, Long mesaId, Integer usuarioId, String estado) {
        this();
        this.id = id;
        this.numeroOrden = numeroOrden;
        this.mesaId = mesaId;
        this.usuarioId = usuarioId;
        this.estado = estado;
    }
    
    // ===== MÉTODOS DE NEGOCIO =====
    
    /**
     * Calcular totales a partir de los detalles
     * IVA = 13% en El Salvador
     */
    public void calcularTotales() {
        if (detalles == null || detalles.isEmpty()) {
            this.subtotal = BigDecimal.ZERO;
            this.impuesto = BigDecimal.ZERO;
            this.total = BigDecimal.ZERO;
            return;
        }
        
        // Sumar subtotales de todos los detalles
        this.subtotal = detalles.stream()
            .map(OrdenDetalle::getSubtotal)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        // Calcular IVA (13% en El Salvador)
        this.impuesto = subtotal.multiply(new BigDecimal("0.13"));
        
        // Aplicar descuento si existe
        BigDecimal descuentoAplicable = descuento != null ? descuento : BigDecimal.ZERO;
        
        // Calcular total
        this.total = subtotal
            .add(impuesto)
            .subtract(descuentoAplicable)
            .add(propina != null ? propina : BigDecimal.ZERO)
            .add(costoDelivery != null ? costoDelivery : BigDecimal.ZERO);
    }
    
    /**
     * Agregar detalle a la orden
     */
    public void agregarDetalle(OrdenDetalle detalle) {
        if (this.detalles == null) {
            this.detalles = new ArrayList<>();
        }
        this.detalles.add(detalle);
        calcularTotales();
    }
    
    /**
     * Verificar si la orden está abierta/activa
     */
    public boolean estaAbierta() {
        return ESTADO_ABIERTA.equals(estado) || 
               ESTADO_PROCESANDO.equals(estado) ||
               ESTADO_LISTA.equals(estado) ||
               ESTADO_SERVIDA.equals(estado);
    }
    
    /**
     * Verificar si está pendiente de pago
     */
    public boolean estaPendientePago() {
        return ESTADO_PENDIENTE_PAGO.equals(estado) || 
               ESTADO_PAGO_PARCIAL.equals(estado);
    }
    
    /**
     * Verificar si está pagada
     */
    public boolean estaPagada() {
        return ESTADO_PAGADA.equals(estado) || ESTADO_COMPLETADA.equals(estado);
    }
    
    /**
     * Marcar como pagada
     */
    public void marcarComoPagada() {
        this.estado = ESTADO_PAGADA;
        this.fechaCierre = LocalDateTime.now();
    }
    
    /**
     * Marcar como cancelada
     */
    public void marcarComoCancelada() {
        this.estado = ESTADO_CANCELADA;
        this.fechaCierre = LocalDateTime.now();
    }
    
    // ===== GETTERS Y SETTERS =====
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getNumeroOrden() {
        return numeroOrden;
    }
    
    public void setNumeroOrden(String numeroOrden) {
        this.numeroOrden = numeroOrden;
    }
    
    public Long getMesaId() {
        return mesaId;
    }
    
    public void setMesaId(Long mesaId) {
        this.mesaId = mesaId;
    }
    
    public Integer getMembresiaId() {
        return membresiaId;
    }
    
    public void setMembresiaId(Integer membresiaId) {
        this.membresiaId = membresiaId;
    }
    
    public Integer getUsuarioId() {
        return usuarioId;
    }
    
    public void setUsuarioId(Integer usuarioId) {
        this.usuarioId = usuarioId;
    }
    
    public String getEstado() {
        return estado;
    }
    
    public void setEstado(String estado) {
        this.estado = estado;
    }
    
    public String getTipoFactura() {
        return tipoFactura;
    }
    
    public void setTipoFactura(String tipoFactura) {
        this.tipoFactura = tipoFactura;
    }
    
    public BigDecimal getSubtotal() {
        return subtotal;
    }
    
    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }
    
    public BigDecimal getDescuento() {
        return descuento != null ? descuento : BigDecimal.ZERO;
    }
    
    public void setDescuento(BigDecimal descuento) {
        this.descuento = descuento;
        calcularTotales();
    }
    
    // ===== IMPORTANTE: IVA/IMPUESTO =====
    // Mantenemos getIva/setIva por compatibilidad con código existente
    // Pero internamente usa 'impuesto' que es el nombre en BD
    
    public BigDecimal getIva() {
        return impuesto != null ? impuesto : BigDecimal.ZERO;
    }
    
    public void setIva(BigDecimal iva) {
        this.impuesto = iva;
    }
    
    public BigDecimal getImpuesto() {
        return impuesto != null ? impuesto : BigDecimal.ZERO;
    }
    
    public void setImpuesto(BigDecimal impuesto) {
        this.impuesto = impuesto;
    }
    
    public BigDecimal getTotal() {
        return total;
    }
    
    public void setTotal(BigDecimal total) {
        this.total = total;
    }
    
    public String getNombreCliente() {
        return nombreCliente;
    }
    
    public void setNombreCliente(String nombreCliente) {
        this.nombreCliente = nombreCliente;
    }
    
    public String getDuiCliente() {
        return duiCliente;
    }
    
    public void setDuiCliente(String duiCliente) {
        this.duiCliente = duiCliente;
    }
    
    public String getNitCliente() {
        return nitCliente;
    }
    
    public void setNitCliente(String nitCliente) {
        this.nitCliente = nitCliente;
    }
    
    public String getDireccionCliente() {
        return direccionCliente;
    }
    
    public void setDireccionCliente(String direccionCliente) {
        this.direccionCliente = direccionCliente;
    }
    
    public String getTelefonoCliente() {
        return telefonoCliente;
    }
    
    public void setTelefonoCliente(String telefonoCliente) {
        this.telefonoCliente = telefonoCliente;
    }
    
    public String getCodigoFacturaMH() {
        return codigoFacturaMH;
    }
    
    public void setCodigoFacturaMH(String codigoFacturaMH) {
        this.codigoFacturaMH = codigoFacturaMH;
    }
    
    public LocalDateTime getFechaFacturacionMH() {
        return fechaFacturacionMH;
    }
    
    public void setFechaFacturacionMH(LocalDateTime fechaFacturacionMH) {
        this.fechaFacturacionMH = fechaFacturacionMH;
    }
    
    public Boolean getFacturada() {
        return facturada;
    }
    
    public void setFacturada(Boolean facturada) {
        this.facturada = facturada;
    }
    
    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }
    
    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }
    
    public LocalDateTime getFechaActualizacion() {
        return fechaActualizacion;
    }
    
    public void setFechaActualizacion(LocalDateTime fechaActualizacion) {
        this.fechaActualizacion = fechaActualizacion;
    }
    
    public LocalDateTime getFechaCierre() {
        return fechaCierre;
    }
    
    public void setFechaCierre(LocalDateTime fechaCierre) {
        this.fechaCierre = fechaCierre;
    }
    
    public String getMetodoEntrega() {
        return metodoEntrega;
    }
    
    public void setMetodoEntrega(String metodoEntrega) {
        this.metodoEntrega = metodoEntrega;
    }
    
    public String getDireccionEntrega() {
        return direccionEntrega;
    }
    
    public void setDireccionEntrega(String direccionEntrega) {
        this.direccionEntrega = direccionEntrega;
    }
    
    public BigDecimal getCostoDelivery() {
        return costoDelivery != null ? costoDelivery : BigDecimal.ZERO;
    }
    
    public void setCostoDelivery(BigDecimal costoDelivery) {
        this.costoDelivery = costoDelivery;
    }
    
    public BigDecimal getPropina() {
        return propina != null ? propina : BigDecimal.ZERO;
    }
    
    public void setPropina(BigDecimal propina) {
        this.propina = propina;
        calcularTotales();
    }
    
    public String getComentariosCliente() {
        return comentariosCliente;
    }
    
    public void setComentariosCliente(String comentariosCliente) {
        this.comentariosCliente = comentariosCliente;
    }
    
    public Integer getTiempoEstimado() {
        return tiempoEstimado;
    }
    
    public void setTiempoEstimado(Integer tiempoEstimado) {
        this.tiempoEstimado = tiempoEstimado;
    }
    
    public LocalDateTime getHoraEntregaEstimada() {
        return horaEntregaEstimada;
    }
    
    public void setHoraEntregaEstimada(LocalDateTime horaEntregaEstimada) {
        this.horaEntregaEstimada = horaEntregaEstimada;
    }
    
    public Integer getCalificacion() {
        return calificacion;
    }
    
    public void setCalificacion(Integer calificacion) {
        this.calificacion = calificacion;
    }
    
    public String getComentarioCalificacion() {
        return comentarioCalificacion;
    }
    
    public void setComentarioCalificacion(String comentarioCalificacion) {
        this.comentarioCalificacion = comentarioCalificacion;
    }
    
    public List<OrdenDetalle> getDetalles() {
        return detalles;
    }
    
    public void setDetalles(List<OrdenDetalle> detalles) {
        this.detalles = detalles;
        calcularTotales();
    }
    
    public String getObservaciones() {
        return observaciones;
    }
    
    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }
    
    public String getEmailCliente() {
        return emailCliente;
    }
    
    public void setEmailCliente(String emailCliente) {
        this.emailCliente = emailCliente;
    }
    
    public BigDecimal getDescuentoMembresia() {
        return descuentoMembresia != null ? descuentoMembresia : BigDecimal.ZERO;
    }
    
    public void setDescuentoMembresia(BigDecimal descuentoMembresia) {
        this.descuentoMembresia = descuentoMembresia;
    }
    
    @Override
    public String toString() {
        return String.format("Orden{id=%d, numero='%s', mesa=%d, estado='%s', total=$%.2f}", 
            id, numeroOrden, mesaId, estado, total);
    }
}