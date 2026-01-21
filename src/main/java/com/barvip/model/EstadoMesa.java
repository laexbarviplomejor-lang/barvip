package com.barvip.model;

/**
 * Enum que representa los posibles estados de una mesa en el bar.
 * 
 * Estados:
 * - DISPONIBLE: Mesa libre, lista para ser ocupada
 * - OCUPADA: Mesa con clientes actualmente
 * - RESERVADA: Mesa reservada para un horario especÃ­fico
 * - LIMPIEZA: Mesa en proceso de limpieza despuÃ©s de uso
 * - MANTENIMIENTO: Mesa fuera de servicio por reparaciÃ³n
 * 
 * @author Bar VIP System
 * @version 1.0
 */
public enum EstadoMesa {
    
    DISPONIBLE("Disponible", "#2ecc71"),      // Verde
    OCUPADA("Ocupada", "#e74c3c"),            // Rojo
    RESERVADA("Reservada", "#f39c12"),        // Amarillo/Naranja
    LIMPIEZA("En Limpieza", "#95a5a6"),       // Gris
    MANTENIMIENTO("Mantenimiento", "#34495e"); // Gris oscuro
    
    private final String descripcion;
    private final String colorHex;
    
    /**
     * Constructor del enum
     * @param descripcion Texto descriptivo del estado
     * @param colorHex Color en formato hexadecimal para UI
     */
    EstadoMesa(String descripcion, String colorHex) {
        this.descripcion = descripcion;
        this.colorHex = colorHex;
    }
    
    /**
     * Obtiene la descripciÃ³n legible del estado
     * @return DescripciÃ³n del estado
     */
    public String getDescripcion() {
        return descripcion;
    }
    
    /**
     * Obtiene el color asociado al estado para representaciÃ³n visual
     * @return Color en formato hexadecimal (#RRGGBB)
     */
    public String getColorHex() {
        return colorHex;
    }
    
    /**
     * Convierte el color hex a formato CSS para JavaFX
     * @return String con formato CSS: -fx-background-color: #RRGGBB;
     */
    public String getCssStyle() {
        return "-fx-background-color: " + colorHex + ";";
    }
    
    /**
     * Verifica si la mesa estÃ¡ disponible para ser ocupada
     * @return true si el estado es DISPONIBLE
     */
    public boolean isDisponible() {
        return this == DISPONIBLE;
    }
    
    /**
     * Verifica si la mesa estÃ¡ actualmente ocupada
     * @return true si el estado es OCUPADA
     */
    public boolean isOcupada() {
        return this == OCUPADA;
    }
    
    /**
     * Verifica si la mesa puede recibir una orden
     * Solo las mesas DISPONIBLES y RESERVADAS pueden recibir Ã³rdenes
     * @return true si se puede asignar una orden
     */
    public boolean puedeRecibirOrden() {
        return this == DISPONIBLE || this == RESERVADA;
    }
    
    /**
     * Verifica si la mesa puede ser liberada
     * Solo las mesas OCUPADAS pueden ser liberadas
     * @return true si se puede liberar
     */
    public boolean puedeLiberarse() {
        return this == OCUPADA;
    }
    
    /**
     * Obtiene el estado desde su nombre (case-insensitive)
     * @param nombre Nombre del estado
     * @return EstadoMesa correspondiente o null si no existe
     */
    public static EstadoMesa fromString(String nombre) {
        if (nombre == null) {
            return null;
        }
        
        for (EstadoMesa estado : EstadoMesa.values()) {
            if (estado.name().equalsIgnoreCase(nombre) || 
                estado.descripcion.equalsIgnoreCase(nombre)) {
                return estado;
            }
        }
        
        return null;
    }
    
    @Override
    public String toString() {
        return descripcion;
    }
}