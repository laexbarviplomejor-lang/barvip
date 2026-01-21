package com.barvip.model;

public class Categoria {
    private Integer id;
    private String nombre;
    private String descripcion;
    private boolean activo;
    
    public Categoria() {
        this.activo = true;
    }
    
    public Categoria(Integer id, String nombre) {
        this.id = id;
        this.nombre = nombre;
        this.activo = true;
    }
    
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
    
    @Override
    public String toString() {
        return nombre;
    }
}