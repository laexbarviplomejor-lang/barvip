package com.barvip.ventas.model;

import java.time.LocalDateTime;

/**
 * Modelo REAL de configuración de terminal
 * Mapea directamente a la tabla terminal_config en PostgreSQL
 */
public class TerminalConfig {
    private Integer id;
    private String codigo;              // 'T1', 'T2', 'T3'
    private String nombre;              // 'Restaurante', 'Bar', 'Cafetería'
    private String ubicacion;           // 'Nivel Superior', 'Nivel Bajo'
    private Boolean permiteAlcohol;
    private Integer limiteAlcoholPorCliente;  // NULL = ilimitado
    private Boolean activo;
    private LocalDateTime fechaCreacion;

    // Constructor vacío
    public TerminalConfig() {
    }

    // Constructor completo
    public TerminalConfig(Integer id, String codigo, String nombre, String ubicacion, 
                         Boolean permiteAlcohol, Integer limiteAlcoholPorCliente, 
                         Boolean activo, LocalDateTime fechaCreacion) {
        this.id = id;
        this.codigo = codigo;
        this.nombre = nombre;
        this.ubicacion = ubicacion;
        this.permiteAlcohol = permiteAlcohol;
        this.limiteAlcoholPorCliente = limiteAlcoholPorCliente;
        this.activo = activo;
        this.fechaCreacion = fechaCreacion;
    }

    // Getters y Setters
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getUbicacion() {
        return ubicacion;
    }

    public void setUbicacion(String ubicacion) {
        this.ubicacion = ubicacion;
    }

    public Boolean getPermiteAlcohol() {
        return permiteAlcohol;
    }

    public void setPermiteAlcohol(Boolean permiteAlcohol) {
        this.permiteAlcohol = permiteAlcohol;
    }

    public Integer getLimiteAlcoholPorCliente() {
        return limiteAlcoholPorCliente;
    }

    public void setLimiteAlcoholPorCliente(Integer limiteAlcoholPorCliente) {
        this.limiteAlcoholPorCliente = limiteAlcoholPorCliente;
    }

    public Boolean getActivo() {
        return activo;
    }

    public void setActivo(Boolean activo) {
        this.activo = activo;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    /**
     * Verifica si este terminal tiene límite de alcohol
     * @return true si tiene límite definido, false si es ilimitado
     */
    public boolean tieneLimiteAlcohol() {
        return permiteAlcohol && limiteAlcoholPorCliente != null;
    }

    /**
     * Obtiene el límite de alcohol o -1 si es ilimitado
     */
    public int getLimiteOIlimitado() {
        return limiteAlcoholPorCliente != null ? limiteAlcoholPorCliente : -1;
    }

    @Override
    public String toString() {
        return "TerminalConfig{" +
                "id=" + id +
                ", codigo='" + codigo + '\'' +
                ", nombre='" + nombre + '\'' +
                ", ubicacion='" + ubicacion + '\'' +
                ", permiteAlcohol=" + permiteAlcohol +
                ", limiteAlcoholPorCliente=" + limiteAlcoholPorCliente +
                ", activo=" + activo +
                '}';
    }
}
