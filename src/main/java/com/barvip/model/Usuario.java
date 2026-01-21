package com.barvip.model;

import java.time.LocalDateTime;

public class Usuario {
    // ID como Integer (coincide con BD PostgreSQL con SERIAL)
    private Integer id;
    private String email;
    private String passwordHash;
    private String fullName;
    private Rol rol;
    private Boolean activo;
    private LocalDateTime fechaCreacion;
    private LocalDateTime ultimoAcceso;

    public enum Rol {
        ADMIN("Administrador del sistema"),
        MESERO("Mesero - toma pedidos"),
        CAJERO("Cajero - procesa pagos"),
        COCINERO("Cocinero - prepara comida"),
        BARTENDER("Bartender - prepara bebidas"),
        GERENTE("Gerente - supervision general");

        private final String descripcion;

        Rol(String descripcion) {
            this.descripcion = descripcion;
        }

        public String getDescripcion() {
            return descripcion;
        }

        public boolean tienePermiso(String permiso) {
            if (this == ADMIN || this == GERENTE) {
                return true;
            }

            switch (this) {
                case CAJERO:
                    return permiso.contains("PAGO") || permiso.contains("VENTA");
                case MESERO:
                    return permiso.contains("ORDEN") || permiso.contains("MESA");
                case COCINERO:
                    return permiso.contains("COCINA") || permiso.contains("PREPARACION");
                case BARTENDER:
                    return permiso.contains("BAR") || permiso.contains("BEBIDA");
                default:
                    return false;
            }
        }
    }

    public Usuario() {}

    public Usuario(String email, String fullName, Rol rol) {
        this.email = email;
        this.fullName = fullName;
        this.rol = rol;
        this.activo = true;
        this.fechaCreacion = LocalDateTime.now();
    }

    // GETTERS Y SETTERS
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    // Metodos de compatibilidad para transicion
    public Long getIdAsLong() {
        return id != null ? id.longValue() : null;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    // Metodos de compatibilidad (username -> email)
    public String getUsername() {
        return email;
    }

    public void setUsername(String username) {
        this.email = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    // Metodo de compatibilidad (nombre -> fullName)
    public String getNombre() {
        return fullName;
    }

    public void setNombre(String nombre) {
        this.fullName = nombre;
    }

    public Rol getRol() {
        return rol;
    }

    public void setRol(Rol rol) {
        this.rol = rol;
    }

    public Boolean getActivo() {
        return activo;
    }

    // Metodo de compatibilidad para codigo existente
    public Boolean isActivo() {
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

    public LocalDateTime getUltimoAcceso() {
        return ultimoAcceso;
    }

    public void setUltimoAcceso(LocalDateTime ultimoAcceso) {
        this.ultimoAcceso = ultimoAcceso;
    }

    @Override
    public String toString() {
        return "Usuario{id=" + id + ", email='" + email + "', nombre='" + fullName + "', rol=" + rol + "}";
    }
}