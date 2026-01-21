package com.barvip.ventas.model.enums;

/**
 * Tipos de movimiento de inventario REAL
 */
public enum TipoMovimientoInventario {
    VENTA("VENTA", "Venta de producto"),
    COMPRA("COMPRA", "Compra/Entrada de inventario"),
    AJUSTE("AJUSTE", "Ajuste manual"),
    MERMA("MERMA", "Producto vencido o dañado"),
    DEVOLUCION("DEVOLUCION", "Devolución de cliente");

    private final String codigo;
    private final String descripcion;

    TipoMovimientoInventario(String codigo, String descripcion) {
        this.codigo = codigo;
        this.descripcion = descripcion;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }
}
