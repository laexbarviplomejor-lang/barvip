package com.barvip.ventas.caja;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * MODELO RESUMEN DE ORDEN PARA TABLA DE CAJA
 */
public class OrdenResumen {

    private String numeroOrden;
    private LocalDateTime fechaHora;
    private String tipoOrden;
    private BigDecimal monto;
    private String estado;

    public OrdenResumen() {
    }

    public OrdenResumen(String numeroOrden,
                        LocalDateTime fechaHora,
                        String tipoOrden,
                        BigDecimal monto,
                        String estado) {
        this.numeroOrden = numeroOrden;
        this.fechaHora = fechaHora;
        this.tipoOrden = tipoOrden;
        this.monto = monto;
        this.estado = estado;
    }

    public String getNumeroOrden() {
        return numeroOrden;
    }

    public void setNumeroOrden(String numeroOrden) {
        this.numeroOrden = numeroOrden;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(LocalDateTime fechaHora) {
        this.fechaHora = fechaHora;
    }

    public String getTipoOrden() {
        return tipoOrden;
    }

    public void setTipoOrden(String tipoOrden) {
        this.tipoOrden = tipoOrden;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public void setMonto(BigDecimal monto) {
        this.monto = monto;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}
