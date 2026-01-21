package com.barvip.ventas.model.enums;

/**
 * Estados de una orden REAL en el sistema
 */
public enum EstadoOrden {
    PENDIENTE("Pendiente"),
    EN_PREPARACION("En Preparación"),
    LISTA("Lista para Servir"),
    ENTREGADA("Entregada"),
    PAGADA("Pagada"),
    CANCELADA("Cancelada");

    private final String descripcion;

    EstadoOrden(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }
}
