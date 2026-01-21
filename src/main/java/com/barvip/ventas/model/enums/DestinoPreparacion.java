package com.barvip.ventas.model.enums;

/**
 * Destinos de preparación REALES conectados a PostgreSQL
 * Coinciden exactamente con la tabla destinos_preparacion
 */
public enum DestinoPreparacion {
    COCINA("Cocina Principal", "COCINA"),
    COCINA_BAR("Cocina de Bar", "COCINA_BAR"),
    CAFETERIA("Cafetería", "CAFETERIA");

    private final String nombre;
    private final String codigo;

    DestinoPreparacion(String nombre, String codigo) {
        this.nombre = nombre;
        this.codigo = codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public String getCodigo() {
        return codigo;
    }

    public static DestinoPreparacion fromCodigo(String codigo) {
        for (DestinoPreparacion destino : values()) {
            if (destino.codigo.equals(codigo)) {
                return destino;
            }
        }
        throw new IllegalArgumentException("Destino no válido: " + codigo);
    }
}
