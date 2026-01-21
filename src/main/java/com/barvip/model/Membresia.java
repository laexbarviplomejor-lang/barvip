package com.barvip.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class Membresia {
    private Integer id;
    private String numeroMembresia;
    private String codigoQR;
    private String nombreCompleto;
    private LocalDate fechaNacimiento;
    private String direccion;
    private String telefono;
    private String duiPasaporte;
    private String email;
    private TipoMembresia tipoMembresia;
    private EstadoMembresia estado;
    private LocalDate fechaInicio;
    private LocalDate fechaVencimiento;
    private BigDecimal gastoTotal;
    private Integer puntosAcumulados;
    private Integer descuentoPorcentaje;
    private String notas;
    private String fotoUrl;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;
    
    public enum TipoMembresia {
        SILVER(5, 1000),
        GOLD(10, 5000),
        PLATINUM(15, 10000),
        BLACK(20, 20000);
        
        private final int descuento;
        private final int gastoMinimo;
        
        TipoMembresia(int descuento, int gastoMinimo) {
            this.descuento = descuento;
            this.gastoMinimo = gastoMinimo;
        }
        
        public int getDescuento() { return descuento; }
        public int getGastoMinimo() { return gastoMinimo; }
    }
    
    public enum EstadoMembresia {
        ACTIVA, VENCIDA, SUSPENDIDA, CANCELADA
    }
    
    public Membresia() {
        this.estado = EstadoMembresia.ACTIVA;
        this.gastoTotal = BigDecimal.ZERO;
        this.puntosAcumulados = 0;
        this.fechaCreacion = LocalDateTime.now();
        this.fechaActualizacion = LocalDateTime.now();
    }
    
    // Getters y Setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    
    public String getNumeroMembresia() { return numeroMembresia; }
    public void setNumeroMembresia(String numeroMembresia) { this.numeroMembresia = numeroMembresia; }
    
    public String getCodigoQR() { return codigoQR; }
    public void setCodigoQR(String codigoQR) { this.codigoQR = codigoQR; }
    
    public String getNombreCompleto() { return nombreCompleto; }
    public void setNombreCompleto(String nombreCompleto) { this.nombreCompleto = nombreCompleto; }
    
    public LocalDate getFechaNacimiento() { return fechaNacimiento; }
    public void setFechaNacimiento(LocalDate fechaNacimiento) { this.fechaNacimiento = fechaNacimiento; }
    
    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }
    
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    
    public String getDuiPasaporte() { return duiPasaporte; }
    public void setDuiPasaporte(String duiPasaporte) { this.duiPasaporte = duiPasaporte; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public TipoMembresia getTipoMembresia() { return tipoMembresia; }
    public void setTipoMembresia(TipoMembresia tipoMembresia) { 
        this.tipoMembresia = tipoMembresia;
        this.descuentoPorcentaje = tipoMembresia.getDescuento();
    }
    
    public EstadoMembresia getEstado() { return estado; }
    public void setEstado(EstadoMembresia estado) { this.estado = estado; }
    
    public LocalDate getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(LocalDate fechaInicio) { this.fechaInicio = fechaInicio; }
    
    public LocalDate getFechaVencimiento() { return fechaVencimiento; }
    public void setFechaVencimiento(LocalDate fechaVencimiento) { this.fechaVencimiento = fechaVencimiento; }
    
    public BigDecimal getGastoTotal() { return gastoTotal; }
    public void setGastoTotal(BigDecimal gastoTotal) { this.gastoTotal = gastoTotal; }
    
    public Integer getPuntosAcumulados() { return puntosAcumulados; }
    public void setPuntosAcumulados(Integer puntosAcumulados) { this.puntosAcumulados = puntosAcumulados; }
    
    public Integer getDescuentoPorcentaje() { return descuentoPorcentaje; }
    public void setDescuentoPorcentaje(Integer descuentoPorcentaje) { this.descuentoPorcentaje = descuentoPorcentaje; }
    
    public String getNotas() { return notas; }
    public void setNotas(String notas) { this.notas = notas; }
    
    public String getFotoUrl() { return fotoUrl; }
    public void setFotoUrl(String fotoUrl) { this.fotoUrl = fotoUrl; }
    
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }
    
    public LocalDateTime getFechaActualizacion() { return fechaActualizacion; }
    public void setFechaActualizacion(LocalDateTime fechaActualizacion) { this.fechaActualizacion = fechaActualizacion; }
    
    public boolean isVencida() {
        return LocalDate.now().isAfter(fechaVencimiento);
    }
    
    public boolean isActiva() {
        return estado == EstadoMembresia.ACTIVA && !isVencida();
    }
    
    public void actualizarGasto(BigDecimal monto) {
        this.gastoTotal = this.gastoTotal.add(monto);
        this.puntosAcumulados += monto.intValue() / 10;
        this.fechaActualizacion = LocalDateTime.now();
    }
    
    public int getEdad() {
        if (fechaNacimiento == null) return 0;
        return LocalDate.now().getYear() - fechaNacimiento.getYear();
    }
}