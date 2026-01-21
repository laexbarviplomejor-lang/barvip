package com.barvip.ventas.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Resumen compacto de una orden para mostrarse en UI (caja / cocina / dashboard)
 */
public class OrdenResumen {

    private Long id;
    private String numeroOrden;
    private String mesa;
    private String tipo; // BAR / BOQUITA / TAPA / BEBIDA / DELIVERY
    private String estado; // ABIERTA / PREPARANDO / LISTA / CERRADA / ANULADA
    private BigDecimal total;
    private LocalDateTime fechaHora;

    public OrdenResumen() {}

    public OrdenResumen(Long id, String numeroOrden, String mesa, String tipo,
                        String estado, BigDecimal total, LocalDateTime fechaHora) {
        this.id = id;
        this.numeroOrden = numeroOrden;
        this.mesa = mesa;
        this.tipo = tipo;
        this.estado = estado;
        this.total = total;
        this.fechaHora = fechaHora;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNumeroOrden() { return numeroOrden; }
    public void setNumeroOrden(String numeroOrden) { this.numeroOrden = numeroOrden; }

    public String getMesa() { return mesa; }
    public void setMesa(String mesa) { this.mesa = mesa; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }

    public LocalDateTime getFechaHora() { return fechaHora; }
    public void setFechaHora(LocalDateTime fechaHora) { this.fechaHora = fechaHora; }
}
