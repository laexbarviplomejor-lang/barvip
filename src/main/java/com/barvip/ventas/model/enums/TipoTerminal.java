package com.barvip.ventas.model.enums;

/**
 * Tipos de terminal del sistema REAL
 */
public enum TipoTerminal {
    RESTAURANTE("T1", "Restaurante", "Nivel Superior"),
    BAR("T2", "Bar", "Nivel Bajo"),
    CAFETERIA("T3", "Cafetería", "Nivel Superior");

    private final String codigo;
    private final String nombre;
    private final String ubicacion;

    TipoTerminal(String codigo, String nombre, String ubicacion) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.ubicacion = ubicacion;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public String getUbicacion() {
        return ubicacion;
    }

    public static TipoTerminal fromCodigo(String codigo) {
        for (TipoTerminal tipo : values()) {
            if (tipo.codigo.equals(codigo)) {
                return tipo;
            }
        }
        throw new IllegalArgumentException("Terminal no válido: " + codigo);
    }
}
