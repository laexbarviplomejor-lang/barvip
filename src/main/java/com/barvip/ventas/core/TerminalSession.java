package com.barvip.ventas.core;

import java.time.LocalDateTime;

/**
 * SESIÓN DE TERMINAL - Representa una terminal activa
 */
public class TerminalSession {
    private String sessionId;
    private String terminalId;
    private Integer usuarioId;
    private LocalDateTime inicioSesion;
    private LocalDateTime ultimaActividad;
    private EstadoTerminal estado;
    private Double fondoInicialCaja;
    private Double fondoActualCaja;
    private Integer totalOrdenesProcesadas;
    
    public enum EstadoTerminal {
        ACTIVA, 
        PAUSADA, 
        CERRADA, 
        OFFLINE,
        SINCRONIZANDO,
        ERROR
    }
    
    // Constructor vacío
    public TerminalSession() {}
    
    // Constructor con builder pattern
    private TerminalSession(Builder builder) {
        this.sessionId = builder.sessionId;
        this.terminalId = builder.terminalId;
        this.usuarioId = builder.usuarioId;
        this.inicioSesion = builder.inicioSesion;
        this.ultimaActividad = builder.ultimaActividad;
        this.estado = builder.estado;
        this.fondoInicialCaja = builder.fondoInicialCaja;
        this.fondoActualCaja = builder.fondoActualCaja;
        this.totalOrdenesProcesadas = builder.totalOrdenesProcesadas;
    }
    
    // Getters y Setters
    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }
    
    public String getTerminalId() { return terminalId; }
    public void setTerminalId(String terminalId) { this.terminalId = terminalId; }
    
    public Integer getUsuarioId() { return usuarioId; }
    public void setUsuarioId(Integer usuarioId) { this.usuarioId = usuarioId; }
    
    public LocalDateTime getInicioSesion() { return inicioSesion; }
    public void setInicioSesion(LocalDateTime inicioSesion) { this.inicioSesion = inicioSesion; }
    
    public LocalDateTime getUltimaActividad() { return ultimaActividad; }
    public void setUltimaActividad(LocalDateTime ultimaActividad) { this.ultimaActividad = ultimaActividad; }
    
    public EstadoTerminal getEstado() { return estado; }
    public void setEstado(EstadoTerminal estado) { this.estado = estado; }
    
    public Double getFondoInicialCaja() { return fondoInicialCaja; }
    public void setFondoInicialCaja(Double fondoInicialCaja) { this.fondoInicialCaja = fondoInicialCaja; }
    
    public Double getFondoActualCaja() { return fondoActualCaja; }
    public void setFondoActualCaja(Double fondoActualCaja) { this.fondoActualCaja = fondoActualCaja; }
    
    public Integer getTotalOrdenesProcesadas() { return totalOrdenesProcesadas; }
    public void setTotalOrdenesProcesadas(Integer totalOrdenesProcesadas) { 
        this.totalOrdenesProcesadas = totalOrdenesProcesadas; 
    }
    
    public boolean estaActiva() {
        return estado == EstadoTerminal.ACTIVA;
    }
    
    public boolean requiereSincronizacion() {
        return ultimaActividad.isBefore(LocalDateTime.now().minusSeconds(30));
    }
    
    // Builder pattern
    public static Builder builder() {
        return new Builder();
    }
    
    public static class Builder {
        private String sessionId;
        private String terminalId;
        private Integer usuarioId;
        private LocalDateTime inicioSesion;
        private LocalDateTime ultimaActividad;
        private EstadoTerminal estado;
        private Double fondoInicialCaja;
        private Double fondoActualCaja;
        private Integer totalOrdenesProcesadas;
        
        public Builder sessionId(String sessionId) {
            this.sessionId = sessionId;
            return this;
        }
        
        public Builder terminalId(String terminalId) {
            this.terminalId = terminalId;
            return this;
        }
        
        public Builder usuarioId(Integer usuarioId) {
            this.usuarioId = usuarioId;
            return this;
        }
        
        public Builder inicioSesion(LocalDateTime inicioSesion) {
            this.inicioSesion = inicioSesion;
            return this;
        }
        
        public Builder ultimaActividad(LocalDateTime ultimaActividad) {
            this.ultimaActividad = ultimaActividad;
            return this;
        }
        
        public Builder estado(EstadoTerminal estado) {
            this.estado = estado;
            return this;
        }
        
        public Builder fondoInicialCaja(Double fondoInicialCaja) {
            this.fondoInicialCaja = fondoInicialCaja;
            return this;
        }
        
        public Builder fondoActualCaja(Double fondoActualCaja) {
            this.fondoActualCaja = fondoActualCaja;
            return this;
        }
        
        public Builder totalOrdenesProcesadas(Integer totalOrdenesProcesadas) {
            this.totalOrdenesProcesadas = totalOrdenesProcesadas;
            return this;
        }
        
        public TerminalSession build() {
            return new TerminalSession(this);
        }
    }
}