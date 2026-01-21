package com.barvip.model;

import java.time.LocalDateTime;

/**
 * Modelo que representa una mesa en el bar.
 * Incluye informaciÃ³n de ubicaciÃ³n, capacidad, estado y gestiÃ³n de Ã³rdenes.
 * 
 * @author Bar VIP System
 * @version 1.0
 */
public class Mesa {
    
    private Long id;
    private String numeroMesa;           // Ej: "M1", "M2", "B1" (Barra), "T1" (Terraza)
    private String ubicacion;            // "Interior", "Terraza", "Barra", "VIP"
    private Integer capacidad;           // NÃºmero de personas
    private EstadoMesa estado;
    private LocalDateTime horaOcupacion; // Cuando fue ocupada
    private Long ordenActualId;          // ID de la orden actual (si estÃ¡ ocupada)
    private String nombreReserva;        // Nombre para reservaciones
    private LocalDateTime horaReserva;   // Hora de la reserva
    private String notasReserva;         // Notas adicionales de la reserva
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;
    
    // Constructores
    
    /**
     * Constructor vacÃ­o
     */
    public Mesa() {
        this.estado = EstadoMesa.DISPONIBLE;
        this.fechaCreacion = LocalDateTime.now();
        this.fechaActualizacion = LocalDateTime.now();
    }
    
    /**
     * Constructor con campos principales
     */
    public Mesa(String numeroMesa, String ubicacion, Integer capacidad) {
        this();
        this.numeroMesa = numeroMesa;
        this.ubicacion = ubicacion;
        this.capacidad = capacidad;
    }
    
    /**
     * Constructor completo para recuperaciÃ³n de BD
     */
    public Mesa(Long id, String numeroMesa, String ubicacion, Integer capacidad,
                EstadoMesa estado, LocalDateTime horaOcupacion, Long ordenActualId,
                String nombreReserva, LocalDateTime horaReserva, String notasReserva,
                LocalDateTime fechaCreacion, LocalDateTime fechaActualizacion) {
        this.id = id;
        this.numeroMesa = numeroMesa;
        this.ubicacion = ubicacion;
        this.capacidad = capacidad;
        this.estado = estado;
        this.horaOcupacion = horaOcupacion;
        this.ordenActualId = ordenActualId;
        this.nombreReserva = nombreReserva;
        this.horaReserva = horaReserva;
        this.notasReserva = notasReserva;
        this.fechaCreacion = fechaCreacion;
        this.fechaActualizacion = fechaActualizacion;
    }
    
    // MÃ©todos de negocio
    
    /**
     * Verifica si la mesa estÃ¡ disponible para ser ocupada
     */
    public boolean estaDisponible() {
        return estado != null && estado.isDisponible();
    }
    
    /**
     * Verifica si la mesa estÃ¡ ocupada actualmente
     */
    public boolean estaOcupada() {
        return estado != null && estado.isOcupada();
    }
    
    /**
     * Verifica si la mesa estÃ¡ reservada
     */
    public boolean estaReservada() {
        return estado == EstadoMesa.RESERVADA;
    }
    
    /**
     * Verifica si la mesa puede recibir una orden
     */
    public boolean puedeRecibirOrden() {
        return estado != null && estado.puedeRecibirOrden();
    }
    /**
     * Verifica si la mesa puede ser liberada
     */
    public boolean puedeLiberarse() {
        return estado != null && estado.puedeLiberarse();
    }
    
    /**
     * Verifica si tiene una orden activa
     */
    public boolean tieneOrdenActiva() {
        return ordenActualId != null && estaOcupada();
    }

    /**
     * Ocupa la mesa con una orden
     */
    public void ocupar(Long ordenId) {
        this.estado = EstadoMesa.OCUPADA;
        this.ordenActualId = ordenId;
        this.horaOcupacion = LocalDateTime.now();
        this.fechaActualizacion = LocalDateTime.now();
    }
    
    /**
     * Libera la mesa (la deja disponible)
     */
    public void liberar() {
        this.estado = EstadoMesa.DISPONIBLE;
        this.ordenActualId = null;
        this.horaOcupacion = null;
        this.nombreReserva = null;
        this.horaReserva = null;
        this.notasReserva = null;
        this.fechaActualizacion = LocalDateTime.now();
    }
    
    /**
     * Reserva la mesa
     */
    public void reservar(String nombreCliente, LocalDateTime horaReserva, String notas) {
        this.estado = EstadoMesa.RESERVADA;
        this.nombreReserva = nombreCliente;
        this.horaReserva = horaReserva;
        this.notasReserva = notas;
        this.fechaActualizacion = LocalDateTime.now();
    }
    
    /**
     * Cambia el estado de la mesa
     */
    public void cambiarEstado(EstadoMesa nuevoEstado) {
        this.estado = nuevoEstado;
        this.fechaActualizacion = LocalDateTime.now();
        
        // Si el nuevo estado es DISPONIBLE, limpiar datos de ocupaciÃ³n
        if (nuevoEstado == EstadoMesa.DISPONIBLE) {
            liberar();
        }
    }
    
    /**
     * Calcula el tiempo que lleva ocupada la mesa (en minutos)
     */
    public long tiempoOcupacionMinutos() {
        if (horaOcupacion == null) {
            return 0;
        }
        return java.time.Duration.between(horaOcupacion, LocalDateTime.now()).toMinutes();
    }
    
    /**
     * Obtiene una representaciÃ³n visual del identificador de la mesa
     * Ej: "M1 - Interior (4 personas)"
     */
    public String getIdentificadorCompleto() {
        return String.format("%s - %s (%d personas)", 
            numeroMesa != null ? numeroMesa : "SIN NÃšMERO",
            ubicacion != null ? ubicacion : "SIN UBICACIÃ“N",
            capacidad != null ? capacidad : 0
        );
    }
    
    // Getters y Setters
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getNumeroMesa() {
        return numeroMesa;
    }
    
    public void setNumeroMesa(String numeroMesa) {
        this.numeroMesa = numeroMesa;
        this.fechaActualizacion = LocalDateTime.now();
    }
    
    public String getUbicacion() {
        return ubicacion;
    }
    
    public void setUbicacion(String ubicacion) {
        this.ubicacion = ubicacion;
        this.fechaActualizacion = LocalDateTime.now();
    }
    
    public Integer getCapacidad() {
        return capacidad;
    }
    
    public void setCapacidad(Integer capacidad) {
        this.capacidad = capacidad;
        this.fechaActualizacion = LocalDateTime.now();
    }
    
    public EstadoMesa getEstado() {
        return estado;
    }
    
    public void setEstado(EstadoMesa estado) {
        this.estado = estado;
        this.fechaActualizacion = LocalDateTime.now();
    }
    
    public LocalDateTime getHoraOcupacion() {
        return horaOcupacion;
    }
    
    public void setHoraOcupacion(LocalDateTime horaOcupacion) {
        this.horaOcupacion = horaOcupacion;
    }
    
    public Long getOrdenActualId() {
        return ordenActualId;
    }
    
    public void setOrdenActualId(Long ordenActualId) {
        this.ordenActualId = ordenActualId;
        this.fechaActualizacion = LocalDateTime.now();
    }
    
    public String getNombreReserva() {
        return nombreReserva;
    }
    
    public void setNombreReserva(String nombreReserva) {
        this.nombreReserva = nombreReserva;
    }
    
    public LocalDateTime getHoraReserva() {
        return horaReserva;
    }
    
    public void setHoraReserva(LocalDateTime horaReserva) {
        this.horaReserva = horaReserva;
    }
    
    public String getNotasReserva() {
        return notasReserva;
    }
    
    public void setNotasReserva(String notasReserva) {
        this.notasReserva = notasReserva;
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
    
    @Override
    public String toString() {
        return "Mesa{" +
                "id=" + id +
                ", numeroMesa='" + numeroMesa + '\'' +
                ", ubicacion='" + ubicacion + '\'' +
                ", capacidad=" + capacidad +
                ", estado=" + estado +
                ", ordenActualId=" + ordenActualId +
                '}';
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Mesa mesa = (Mesa) o;
        return id != null && id.equals(mesa.id);
    }
    
    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}