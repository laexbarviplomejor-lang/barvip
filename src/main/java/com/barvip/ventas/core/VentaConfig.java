package com.barvip.ventas.core;

/**
 * CONFIGURACIÓN DE TERMINAL DE VENTAS
 * Almacena todas las configuraciones específicas por terminal
 */
public class VentaConfig {
    private String terminalId;           // T1, T2, T3
    private String nombre;              // "Bar Principal", "Terraza", etc.
    private String ubicacion;           // Ubicación física
    private String impresoraTicket;     // Impresora de tickets
    private String impresoraCocina;     // Impresora para cocina
    private String impresoraBar;        // Impresora para bar
    private Double fondoCajaInicial;    // Fondo inicial de caja
    private boolean modoOffline;        // Si funciona sin conexión
    private int tiempoSyncSegundos;     // Tiempo entre sincronizaciones
    
    // Constructor privado para usar Builder
    private VentaConfig(Builder builder) {
        this.terminalId = builder.terminalId;
        this.nombre = builder.nombre;
        this.ubicacion = builder.ubicacion;
        this.impresoraTicket = builder.impresoraTicket;
        this.impresoraCocina = builder.impresoraCocina;
        this.impresoraBar = builder.impresoraBar;
        this.fondoCajaInicial = builder.fondoCajaInicial;
        this.modoOffline = builder.modoOffline;
        this.tiempoSyncSegundos = builder.tiempoSyncSegundos;
    }
    
    // Getters
    public String getTerminalId() { return terminalId; }
    public String getNombre() { return nombre; }
    public String getUbicacion() { return ubicacion; }
    public String getImpresoraTicket() { return impresoraTicket; }
    public String getImpresoraCocina() { return impresoraCocina; }
    public String getImpresoraBar() { return impresoraBar; }
    public Double getFondoCajaInicial() { return fondoCajaInicial; }
    public boolean isModoOffline() { return modoOffline; }
    public int getTiempoSyncSegundos() { return tiempoSyncSegundos; }
    
    // Builder pattern
    public static Builder builder() {
        return new Builder();
    }
    
    public static class Builder {
        private String terminalId;
        private String nombre;
        private String ubicacion;
        private String impresoraTicket;
        private String impresoraCocina;
        private String impresoraBar;
        private Double fondoCajaInicial = 0.0;
        private boolean modoOffline = true;
        private int tiempoSyncSegundos = 5;
        
        public Builder terminalId(String terminalId) {
            this.terminalId = terminalId;
            return this;
        }
        
        public Builder nombre(String nombre) {
            this.nombre = nombre;
            return this;
        }
        
        public Builder ubicacion(String ubicacion) {
            this.ubicacion = ubicacion;
            return this;
        }
        
        public Builder impresoraTicket(String impresoraTicket) {
            this.impresoraTicket = impresoraTicket;
            return this;
        }
        
        public Builder impresoraCocina(String impresoraCocina) {
            this.impresoraCocina = impresoraCocina;
            return this;
        }
        
        public Builder impresoraBar(String impresoraBar) {
            this.impresoraBar = impresoraBar;
            return this;
        }
        
        public Builder fondoCajaInicial(Double fondoCajaInicial) {
            this.fondoCajaInicial = fondoCajaInicial;
            return this;
        }
        
        public Builder modoOffline(boolean modoOffline) {
            this.modoOffline = modoOffline;
            return this;
        }
        
        public Builder tiempoSyncSegundos(int tiempoSyncSegundos) {
            this.tiempoSyncSegundos = tiempoSyncSegundos;
            return this;
        }
        
        public VentaConfig build() {
            // Validaciones
            if (terminalId == null || terminalId.trim().isEmpty()) {
                throw new IllegalArgumentException("terminalId es requerido");
            }
            if (nombre == null || nombre.trim().isEmpty()) {
                throw new IllegalArgumentException("nombre es requerido");
            }
            return new VentaConfig(this);
        }
    }
    
    // Métodos de utilidad
    public boolean tieneImpresoraCocina() {
        return impresoraCocina != null && !impresoraCocina.trim().isEmpty();
    }
    
    public boolean tieneImpresoraBar() {
        return impresoraBar != null && !impresoraBar.trim().isEmpty();
    }
    
    @Override
    public String toString() {
        return String.format("VentaConfig{terminalId='%s', nombre='%s', ubicacion='%s', offline=%s}",
            terminalId, nombre, ubicacion, modoOffline);
    }
    
    // Configuraciones predefinidas por terminal
    public static VentaConfig crearTerminal1() {
        return VentaConfig.builder()
            .terminalId("T1")
            .nombre("Bar Principal")
            .ubicacion("Planta Baja - Barra Central")
            .impresoraTicket("EPSON-TM-T88V")
            .impresoraCocina("EPSON-TM-U220")
            .impresoraBar("EPSON-TM-U220-BAR")
            .fondoCajaInicial(500.00)
            .modoOffline(true)
            .tiempoSyncSegundos(5)
            .build();
    }
    
    public static VentaConfig crearTerminal2() {
        return VentaConfig.builder()
            .terminalId("T2")
            .nombre("Terraza")
            .ubicacion("Área Exterior - Terraza")
            .impresoraTicket("EPSON-TM-T20")
            .impresoraCocina("EPSON-TM-U220")
            .impresoraBar("EPSON-TM-U220-BAR")
            .fondoCajaInicial(300.00)
            .modoOffline(true)
            .tiempoSyncSegundos(10)
            .build();
    }
    
    public static VentaConfig crearTerminal3() {
        return VentaConfig.builder()
            .terminalId("T3")
            .nombre("Sala VIP")
            .ubicacion("Segundo Piso - Sala Privada")
            .impresoraTicket("STAR-TSP143")
            .impresoraCocina("EPSON-TM-U220")
            .impresoraBar("EPSON-TM-U220-VIP")
            .fondoCajaInicial(1000.00)
            .modoOffline(false)
            .tiempoSyncSegundos(3)
            .build();
    }
}