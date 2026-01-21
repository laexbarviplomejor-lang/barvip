package com.barvip.ventas.core;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * GESTOR DE TERMINALES - Singleton thread-safe
 * Controla todas las terminales activas en el sistema
 */
public class TerminalManager {
    private static final Logger logger = LoggerFactory.getLogger(TerminalManager.class);
    private static TerminalManager instance;
    
    private final Map<String, TerminalSession> terminalesActivas;
    
    private TerminalManager() {
        this.terminalesActivas = new ConcurrentHashMap<>();
        logger.info("✅ TerminalManager inicializado");
    }
    
    public static synchronized TerminalManager getInstance() {
        if (instance == null) {
            instance = new TerminalManager();
        }
        return instance;
    }
    
    /**
     * Iniciar sesión en una terminal
     */
    public TerminalSession iniciarSesion(String terminalId, Integer usuarioId) {
        try {
            TerminalSession session = TerminalSession.builder()
                .sessionId(generarSessionId())
                .terminalId(terminalId)
                .usuarioId(usuarioId)
                .inicioSesion(LocalDateTime.now())
                .ultimaActividad(LocalDateTime.now())
                .estado(TerminalSession.EstadoTerminal.ACTIVA)
                .fondoInicialCaja(0.0)
                .fondoActualCaja(0.0)
                .totalOrdenesProcesadas(0)
                .build();
            
            terminalesActivas.put(terminalId, session);
            
            logger.info("✅ Sesión iniciada - Terminal: {}, Usuario: {}", terminalId, usuarioId);
            return session;
            
        } catch (Exception e) {
            logger.error("❌ Error iniciando sesión: {}", e.getMessage());
            throw new RuntimeException("No se pudo iniciar sesión en terminal " + terminalId, e);
        }
    }
    
    /**
     * Obtener sesión activa de una terminal
     */
    public TerminalSession obtenerSesion(String terminalId) {
        TerminalSession session = terminalesActivas.get(terminalId);
        if (session == null) {
            throw new IllegalStateException("No hay sesión activa para terminal: " + terminalId);
        }
        return session;
    }
    
    /**
     * Actualizar actividad de terminal
     */
    public void actualizarActividad(String terminalId) {
        TerminalSession session = terminalesActivas.get(terminalId);
        if (session != null) {
            session.setUltimaActividad(LocalDateTime.now());
            logger.debug("🔄 Actividad actualizada - Terminal: {}", terminalId);
        }
    }
    
    /**
     * Cerrar sesión de terminal
     */
    public void cerrarSesion(String terminalId) {
        try {
            TerminalSession session = terminalesActivas.remove(terminalId);
            if (session != null) {
                session.setEstado(TerminalSession.EstadoTerminal.CERRADA);
                logger.info("✅ Sesión cerrada - Terminal: {}, Ordenes: {}", 
                    terminalId, session.getTotalOrdenesProcesadas());
            }
        } catch (Exception e) {
            logger.error("❌ Error cerrando sesión: {}", e.getMessage());
        }
    }
    
    /**
     * Obtener todas las terminales activas
     */
    public Map<String, TerminalSession> getTerminalesActivas() {
        return new ConcurrentHashMap<>(terminalesActivas);
    }
    
    /**
     * Verificar estado de terminal
     */
    public boolean terminalEstaActiva(String terminalId) {
        TerminalSession session = terminalesActivas.get(terminalId);
        return session != null && session.getEstado() == TerminalSession.EstadoTerminal.ACTIVA;
    }
    
    /**
     * Incrementar contador de órdenes
     */
    public void incrementarOrdenProcesada(String terminalId) {
        TerminalSession session = terminalesActivas.get(terminalId);
        if (session != null) {
            session.setTotalOrdenesProcesadas(session.getTotalOrdenesProcesadas() + 1);
            logger.debug("📊 Orden procesada - Terminal: {}, Total: {}", 
                terminalId, session.getTotalOrdenesProcesadas());
        }
    }
    
    /**
     * Generar ID de sesión único
     */
    private String generarSessionId() {
        return "SESS-" + System.currentTimeMillis() + "-" + 
               (int)(Math.random() * 1000);
    }
    
    /**
     * Obtener estadísticas del sistema
     */
    public Map<String, Object> getEstadisticasSistema() {
        Map<String, Object> stats = new ConcurrentHashMap<>();
        
        stats.put("totalTerminalesActivas", terminalesActivas.size());
        stats.put("terminales", terminalesActivas.keySet());
        
        int totalOrdenes = terminalesActivas.values().stream()
            .mapToInt(TerminalSession::getTotalOrdenesProcesadas)
            .sum();
        stats.put("totalOrdenesProcesadas", totalOrdenes);
        
        double fondoTotal = terminalesActivas.values().stream()
            .mapToDouble(s -> s.getFondoActualCaja() != null ? s.getFondoActualCaja() : 0.0)
            .sum();
        stats.put("fondoTotalCajas", fondoTotal);
        
        return stats;
    }
    
    /**
     * Método para debug - muestra estado actual
     */
    public void mostrarEstado() {
        logger.info("=== ESTADO TERMINALES ===");
        terminalesActivas.forEach((id, session) -> {
            logger.info("Terminal {}: Estado={}, Ordenes={}, Activo desde={}",
                id, session.getEstado(), session.getTotalOrdenesProcesadas(),
                session.getInicioSesion());
        });
        logger.info("=========================");
    }
}