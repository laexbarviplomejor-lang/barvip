package com.barvip.model.venta;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * MODELO DE PAGO - CORREGIDO Y OPTIMIZADO
 * 100% Alineado con PostgreSQL tabla 'pagos'
 * 
 * Ubicación: C:\BARVIP\src\main\java\com\barvip\model\venta\Pago.java
 */
public class Pago {
    
    // ===== CONSTANTES DE MÉTODOS DE PAGO =====
    public static final String METODO_EFECTIVO = "EFECTIVO";
    public static final String METODO_TARJETA_DEBITO = "TARJETA_DEBITO";
    public static final String METODO_TARJETA_CREDITO = "TARJETA_CREDITO";
    public static final String METODO_TRANSFERENCIA = "TRANSFERENCIA";
    public static final String METODO_CHEQUE = "CHEQUE";
    public static final String METODO_MIXTO = "MIXTO";
    
    // ===== CAMPOS DE LA BASE DE DATOS =====
    private Integer id;
    private Long ordenId;
    private String metodoPago;
    private BigDecimal monto;
    private String referencia;
    private String banco;
    private String ultimosDigitos;
    private String codigoAutorizacion;
    private BigDecimal montoRecibido;
    private BigDecimal cambio;
    private Boolean confirmado;
    private LocalDateTime fechaConfirmacion;
    private LocalDateTime fechaCreacion;
    
    // ===== CONSTRUCTORES =====
    
    public Pago() {
        this.confirmado = false;
        this.fechaCreacion = LocalDateTime.now();
    }
    
    public Pago(Long ordenId, String metodoPago, BigDecimal monto) {
        this();
        this.ordenId = ordenId;
        this.metodoPago = metodoPago;
        this.monto = monto;
    }
    
    public Pago(Integer id, Long ordenId, String metodoPago, BigDecimal monto, 
                String referencia, String codigoAutorizacion, 
                LocalDateTime fechaCreacion, String usuarioRegistro) {
        this();
        this.id = id;
        this.ordenId = ordenId;
        this.metodoPago = metodoPago;
        this.monto = monto;
        this.referencia = referencia;
        this.codigoAutorizacion = codigoAutorizacion;
        this.fechaCreacion = fechaCreacion;
    }
    
    // ===== MÉTODOS DE NEGOCIO =====
    
    /**
     * Calcular cambio automáticamente
     */
    public void calcularCambio() {
        if (montoRecibido != null && monto != null) {
            this.cambio = montoRecibido.subtract(monto);
            if (this.cambio.compareTo(BigDecimal.ZERO) < 0) {
                this.cambio = BigDecimal.ZERO;
            }
        }
    }
    
    /**
     * Verificar si es pago en efectivo
     */
    public boolean esEfectivo() {
        return METODO_EFECTIVO.equals(metodoPago);
    }
    
    /**
     * Verificar si requiere autorización
     */
    public boolean requiereAutorizacion() {
        return METODO_TARJETA_CREDITO.equals(metodoPago) || 
               METODO_TARJETA_DEBITO.equals(metodoPago);
    }
    
    /**
     * Confirmar pago
     */
    public void confirmar() {
        this.confirmado = true;
        this.fechaConfirmacion = LocalDateTime.now();
    }
    
    // ===== GETTERS Y SETTERS =====
    
    public Integer getId() {
        return id;
    }
    
    public void setId(Integer id) {
        this.id = id;
    }
    
    public Long getOrdenId() {
        return ordenId;
    }
    
    public void setOrdenId(Long ordenId) {
        this.ordenId = ordenId;
    }
    
    // IMPORTANTE: Compatibilidad con código existente
    public void setOrdenId(Integer ordenId) {
        this.ordenId = ordenId != null ? ordenId.longValue() : null;
    }
    
    public String getMetodoPago() {
        return metodoPago;
    }
    
    public void setMetodoPago(String metodoPago) {
        this.metodoPago = metodoPago;
    }
    
    public BigDecimal getMonto() {
        return monto;
    }
    
    public void setMonto(BigDecimal monto) {
        this.monto = monto;
        calcularCambio();
    }
    
    public String getReferencia() {
        return referencia;
    }
    
    public void setReferencia(String referencia) {
        this.referencia = referencia;
    }
    
    public String getBanco() {
        return banco;
    }
    
    public void setBanco(String banco) {
        this.banco = banco;
    }
    
    public String getUltimosDigitos() {
        return ultimosDigitos;
    }
    
    public void setUltimosDigitos(String ultimosDigitos) {
        this.ultimosDigitos = ultimosDigitos;
    }
    
    public String getCodigoAutorizacion() {
        return codigoAutorizacion;
    }
    
    public void setCodigoAutorizacion(String codigoAutorizacion) {
        this.codigoAutorizacion = codigoAutorizacion;
    }
    
    // IMPORTANTE: Compatibilidad con nombre alternativo
    public String getAutorizacion() {
        return codigoAutorizacion;
    }
    
    public void setAutorizacion(String autorizacion) {
        this.codigoAutorizacion = autorizacion;
    }
    
    public BigDecimal getMontoRecibido() {
        return montoRecibido;
    }
    
    public void setMontoRecibido(BigDecimal montoRecibido) {
        this.montoRecibido = montoRecibido;
        calcularCambio();
    }
    
    public BigDecimal getCambio() {
        return cambio != null ? cambio : BigDecimal.ZERO;
    }
    
    public void setCambio(BigDecimal cambio) {
        this.cambio = cambio;
    }
    
    public Boolean getConfirmado() {
        return confirmado;
    }
    
    public void setConfirmado(Boolean confirmado) {
        this.confirmado = confirmado;
    }
    
    public LocalDateTime getFechaConfirmacion() {
        return fechaConfirmacion;
    }
    
    public void setFechaConfirmacion(LocalDateTime fechaConfirmacion) {
        this.fechaConfirmacion = fechaConfirmacion;
    }
    
    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }
    
    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }
    
    // IMPORTANTE: Compatibilidad con nombre alternativo
    public LocalDateTime getFechaPago() {
        return fechaCreacion;
    }
    
    public void setFechaPago(LocalDateTime fechaPago) {
        this.fechaCreacion = fechaPago;
    }
    
    // Campo legacy - mantenido por compatibilidad
    private String usuarioRegistro;
    
    public String getUsuarioRegistro() {
        return usuarioRegistro;
    }
    
    public void setUsuarioRegistro(String usuarioRegistro) {
        this.usuarioRegistro = usuarioRegistro;
    }
    
    @Override
    public String toString() {
        return String.format("Pago{id=%d, ordenId=%d, metodo='%s', monto=$%.2f, confirmado=%s}",
            id, ordenId, metodoPago, monto, confirmado);
    }
}