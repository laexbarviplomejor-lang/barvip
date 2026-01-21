package com.barvip.service;

import com.barvip.dao.MesaDAO;
import com.barvip.model.EstadoMesa;
import com.barvip.model.Mesa;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Servicio para gestiÃ³n de mesas.
 * Implementa la lÃ³gica de negocio para operaciones con mesas.
 * 
 * @author Bar VIP System
 * @version 1.0
 */
public class MesaService {
    
    private static final Logger logger = LoggerFactory.getLogger(MesaService.class);
    private final MesaDAO mesaDAO;
    
    public MesaService() {
        this.mesaDAO = new MesaDAO();
    }
    
    /**
     * Crea una nueva mesa
     */
    public Mesa crearMesa(String numeroMesa, String ubicacion, Integer capacidad) throws SQLException {
        // Validaciones
        if (numeroMesa == null || numeroMesa.trim().isEmpty()) {
            throw new IllegalArgumentException("El nÃºmero de mesa es obligatorio");
        }
        
        if (ubicacion == null || ubicacion.trim().isEmpty()) {
            throw new IllegalArgumentException("La ubicaciÃ³n es obligatoria");
        }
        
        if (capacidad == null || capacidad < 1) {
            throw new IllegalArgumentException("La capacidad debe ser al menos 1 persona");
        }
        
        if (capacidad > 20) {
            throw new IllegalArgumentException("La capacidad mÃ¡xima es 20 personas");
        }
        
        // Verificar que no exista una mesa con el mismo nÃºmero
        Optional<Mesa> existente = mesaDAO.buscarPorNumero(numeroMesa.trim().toUpperCase());
        if (existente.isPresent()) {
            throw new IllegalArgumentException("Ya existe una mesa con el nÃºmero: " + numeroMesa);
        }
        
        // Crear mesa
        Mesa mesa = new Mesa();
        mesa.setNumeroMesa(numeroMesa.trim().toUpperCase());
        mesa.setUbicacion(ubicacion.trim());
        mesa.setCapacidad(capacidad);
        mesa.setEstado(EstadoMesa.DISPONIBLE);
        mesa.setFechaCreacion(LocalDateTime.now());
        mesa.setFechaActualizacion(LocalDateTime.now());
        
        Mesa mesaCreada = mesaDAO.crear(mesa);
        logger.info("Mesa creada: {} - {}", mesaCreada.getNumeroMesa(), mesaCreada.getUbicacion());
        
        return mesaCreada;
    }
    
    /**
     * Actualiza una mesa existente
     */
    public Mesa actualizarMesa(Long id, String numeroMesa, String ubicacion, Integer capacidad) throws SQLException {
        // Validar que la mesa existe
        Optional<Mesa> mesaOpt = mesaDAO.buscarPorId(id);
        if (mesaOpt.isEmpty()) {
            throw new IllegalArgumentException("Mesa no encontrada con ID: " + id);
        }
        
        Mesa mesa = mesaOpt.get();
        
        // Validaciones
        if (numeroMesa != null && !numeroMesa.trim().isEmpty()) {
            String numeroNormalizado = numeroMesa.trim().toUpperCase();
            // Verificar que no exista otra mesa con el mismo nÃºmero
            Optional<Mesa> existente = mesaDAO.buscarPorNumero(numeroNormalizado);
            if (existente.isPresent() && !existente.get().getId().equals(id)) {
                throw new IllegalArgumentException("Ya existe otra mesa con el nÃºmero: " + numeroMesa);
            }
            mesa.setNumeroMesa(numeroNormalizado);
        }
        
        if (ubicacion != null && !ubicacion.trim().isEmpty()) {
            mesa.setUbicacion(ubicacion.trim());
        }
        
        if (capacidad != null) {
            if (capacidad < 1 || capacidad > 20) {
                throw new IllegalArgumentException("La capacidad debe estar entre 1 y 20 personas");
            }
            mesa.setCapacidad(capacidad);
        }
        
        mesa.setFechaActualizacion(LocalDateTime.now());
        mesaDAO.actualizar(mesa);
        
        logger.info("Mesa actualizada: {}", mesa.getNumeroMesa());
        return mesa;
    }
    
    /**
     * Busca una mesa por ID
     */
    public Optional<Mesa> buscarPorId(Long id) throws SQLException {
        return mesaDAO.buscarPorId(id);
    }
    
    /**
     * Busca una mesa por nÃºmero
     */
    public Optional<Mesa> buscarPorNumero(String numeroMesa) throws SQLException {
        if (numeroMesa == null || numeroMesa.trim().isEmpty()) {
            return Optional.empty();
        }
        return mesaDAO.buscarPorNumero(numeroMesa.trim().toUpperCase());
    }
    
    /**
     * Lista todas las mesas
     */
    public List<Mesa> listarTodas() throws SQLException {
        return mesaDAO.listarTodas();
    }
    
    /**
     * Lista mesas por estado
     */
    public List<Mesa> listarPorEstado(EstadoMesa estado) throws SQLException {
        return mesaDAO.listarPorEstado(estado);
    }
    
    /**
     * Lista solo mesas disponibles
     */
    public List<Mesa> listarDisponibles() throws SQLException {
        return mesaDAO.listarDisponibles();
    }
    
    /**
     * Lista mesas ocupadas
     */
    public List<Mesa> listarOcupadas() throws SQLException {
        return mesaDAO.listarOcupadas();
    }
    
    /**
     * Lista mesas por ubicaciÃ³n
     */
    public List<Mesa> listarPorUbicacion(String ubicacion) throws SQLException {
        return mesaDAO.listarPorUbicacion(ubicacion);
    }
    
    /**
     * Obtiene todas las ubicaciones Ãºnicas
     */
    public List<String> listarUbicaciones() throws SQLException {
        return mesaDAO.listarTodas().stream()
                .map(Mesa::getUbicacion)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }
    
    /**
     * Ocupa una mesa con una orden
     */
    public void ocuparMesa(Long mesaId, Long ordenId) throws SQLException {
        Optional<Mesa> mesaOpt = mesaDAO.buscarPorId(mesaId);
        if (mesaOpt.isEmpty()) {
            throw new IllegalArgumentException("Mesa no encontrada con ID: " + mesaId);
        }
        
        Mesa mesa = mesaOpt.get();
        
        // Validar que la mesa pueda recibir una orden
        if (!mesa.puedeRecibirOrden()) {
            throw new IllegalStateException("La mesa " + mesa.getNumeroMesa() + 
                    " no puede recibir Ã³rdenes en estado: " + mesa.getEstado().getDescripcion());
        }
        
        // Ocupar la mesa
        boolean resultado = mesaDAO.ocuparMesa(mesaId, ordenId);
        if (!resultado) {
            throw new SQLException("No se pudo ocupar la mesa");
        }
        
        logger.info("Mesa {} ocupada con orden {}", mesa.getNumeroMesa(), ordenId);
    }
    
    /**
     * Libera una mesa (la deja disponible)
     */
    public void liberarMesa(Long mesaId) throws SQLException {
        Optional<Mesa> mesaOpt = mesaDAO.buscarPorId(mesaId);
        if (mesaOpt.isEmpty()) {
            throw new IllegalArgumentException("Mesa no encontrada con ID: " + mesaId);
        }
        
        Mesa mesa = mesaOpt.get();
        
        // Validar que la mesa pueda ser liberada
        if (!mesa.puedeLiberarse()) {
            throw new IllegalStateException("La mesa " + mesa.getNumeroMesa() + 
                    " no puede ser liberada en estado: " + mesa.getEstado().getDescripcion());
        }
        
        boolean resultado = mesaDAO.liberarMesa(mesaId);
        if (!resultado) {
            throw new SQLException("No se pudo liberar la mesa");
        }
        
        logger.info("Mesa {} liberada", mesa.getNumeroMesa());
    }
    
    /**
     * Reserva una mesa
     */
    public void reservarMesa(Long mesaId, String nombreCliente, LocalDateTime horaReserva, String notas) throws SQLException {
        // Validaciones
        if (nombreCliente == null || nombreCliente.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del cliente es obligatorio para reservas");
        }
        
        if (horaReserva == null) {
            throw new IllegalArgumentException("La hora de reserva es obligatoria");
        }
        
        if (horaReserva.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("No se puede reservar para una fecha/hora pasada");
        }
        
        Optional<Mesa> mesaOpt = mesaDAO.buscarPorId(mesaId);
        if (mesaOpt.isEmpty()) {
            throw new IllegalArgumentException("Mesa no encontrada con ID: " + mesaId);
        }
        
        Mesa mesa = mesaOpt.get();
        
        // Validar que la mesa estÃ© disponible
        if (!mesa.estaDisponible()) {
            throw new IllegalStateException("La mesa " + mesa.getNumeroMesa() + 
                    " no estÃ¡ disponible para reservas. Estado actual: " + mesa.getEstado().getDescripcion());
        }
        
        boolean resultado = mesaDAO.reservarMesa(mesaId, nombreCliente.trim(), horaReserva, notas);
        if (!resultado) {
            throw new SQLException("No se pudo reservar la mesa");
        }
        
        logger.info("Mesa {} reservada para {} a las {}", mesa.getNumeroMesa(), nombreCliente, horaReserva);
    }
    
    /**
     * Cambia el estado de una mesa
     */
    public void cambiarEstado(Long mesaId, EstadoMesa nuevoEstado) throws SQLException {
        Optional<Mesa> mesaOpt = mesaDAO.buscarPorId(mesaId);
        if (mesaOpt.isEmpty()) {
            throw new IllegalArgumentException("Mesa no encontrada con ID: " + mesaId);
        }
        
        Mesa mesa = mesaOpt.get();
        EstadoMesa estadoAnterior = mesa.getEstado();
        
        // Si el nuevo estado es DISPONIBLE, liberar la mesa completamente
        if (nuevoEstado == EstadoMesa.DISPONIBLE) {
            mesaDAO.liberarMesa(mesaId);
        } else {
            mesaDAO.cambiarEstado(mesaId, nuevoEstado);
        }
        
        logger.info("Estado de mesa {} cambiado de {} a {}", 
                mesa.getNumeroMesa(), estadoAnterior.getDescripcion(), nuevoEstado.getDescripcion());
    }
    
    /**
     * Transfiere una orden de una mesa a otra
     */
    public void transferirOrden(Long mesaOrigenId, Long mesaDestinoId) throws SQLException {
        // Validar mesa origen
        Optional<Mesa> mesaOrigenOpt = mesaDAO.buscarPorId(mesaOrigenId);
        if (mesaOrigenOpt.isEmpty()) {
            throw new IllegalArgumentException("Mesa origen no encontrada con ID: " + mesaOrigenId);
        }
        
        Mesa mesaOrigen = mesaOrigenOpt.get();
        
        if (!mesaOrigen.estaOcupada()) {
            throw new IllegalStateException("La mesa " + mesaOrigen.getNumeroMesa() + " no tiene ninguna orden activa");
        }
        
        if (mesaOrigen.getOrdenActualId() == null) {
            throw new IllegalStateException("La mesa " + mesaOrigen.getNumeroMesa() + " no tiene orden asignada");
        }
        
        // Validar mesa destino
        Optional<Mesa> mesaDestinoOpt = mesaDAO.buscarPorId(mesaDestinoId);
        if (mesaDestinoOpt.isEmpty()) {
            throw new IllegalArgumentException("Mesa destino no encontrada con ID: " + mesaDestinoId);
        }
        
        Mesa mesaDestino = mesaDestinoOpt.get();
        
        if (!mesaDestino.puedeRecibirOrden()) {
            throw new IllegalStateException("La mesa destino " + mesaDestino.getNumeroMesa() + 
                    " no puede recibir Ã³rdenes en estado: " + mesaDestino.getEstado().getDescripcion());
        }
        
        // Transferir
        Long ordenId = mesaOrigen.getOrdenActualId();
        mesaDAO.liberarMesa(mesaOrigenId);
        mesaDAO.ocuparMesa(mesaDestinoId, ordenId);
        
        logger.info("Orden {} transferida de mesa {} a mesa {}", 
                ordenId, mesaOrigen.getNumeroMesa(), mesaDestino.getNumeroMesa());
    }
    
    /**
     * Elimina una mesa (uso con precauciÃ³n)
     */
    public void eliminarMesa(Long mesaId) throws SQLException {
        Optional<Mesa> mesaOpt = mesaDAO.buscarPorId(mesaId);
        if (mesaOpt.isEmpty()) {
            throw new IllegalArgumentException("Mesa no encontrada con ID: " + mesaId);
        }
        
        Mesa mesa = mesaOpt.get();
        
        // No permitir eliminar mesas ocupadas
        if (mesa.estaOcupada()) {
            throw new IllegalStateException("No se puede eliminar la mesa " + mesa.getNumeroMesa() + 
                    " porque estÃ¡ ocupada. LibÃ©rala primero.");
        }
        
        boolean resultado = mesaDAO.eliminar(mesaId);
        if (!resultado) {
            throw new SQLException("No se pudo eliminar la mesa");
        }
        
        logger.warn("Mesa {} eliminada", mesa.getNumeroMesa());
    }
    
    /**
     * Obtiene estadÃ­sticas de mesas
     */
    public EstadisticasMesas obtenerEstadisticas() throws SQLException {
        int total = mesaDAO.contarMesas();
        int disponibles = mesaDAO.contarPorEstado(EstadoMesa.DISPONIBLE);
        int ocupadas = mesaDAO.contarPorEstado(EstadoMesa.OCUPADA);
        int reservadas = mesaDAO.contarPorEstado(EstadoMesa.RESERVADA);
        int limpieza = mesaDAO.contarPorEstado(EstadoMesa.LIMPIEZA);
        int mantenimiento = mesaDAO.contarPorEstado(EstadoMesa.MANTENIMIENTO);
        
        return new EstadisticasMesas(total, disponibles, ocupadas, reservadas, limpieza, mantenimiento);
    }
    
    /**
     * Clase interna para estadÃ­sticas de mesas
     */
    public static class EstadisticasMesas {
        private final int total;
        private final int disponibles;
        private final int ocupadas;
        private final int reservadas;
        private final int limpieza;
        private final int mantenimiento;
        
        public EstadisticasMesas(int total, int disponibles, int ocupadas, 
                                int reservadas, int limpieza, int mantenimiento) {
            this.total = total;
            this.disponibles = disponibles;
            this.ocupadas = ocupadas;
            this.reservadas = reservadas;
            this.limpieza = limpieza;
            this.mantenimiento = mantenimiento;
        }
        
        public int getTotal() { return total; }
        public int getDisponibles() { return disponibles; }
        public int getOcupadas() { return ocupadas; }
        public int getReservadas() { return reservadas; }
        public int getLimpieza() { return limpieza; }
        public int getMantenimiento() { return mantenimiento; }
        
        public double getPorcentajeOcupacion() {
            return total > 0 ? (ocupadas * 100.0 / total) : 0;
        }
        
        @Override
        public String toString() {
            return String.format("EstadÃ­sticas: Total=%d, Disponibles=%d, Ocupadas=%d (%.1f%%), " +
                    "Reservadas=%d, Limpieza=%d, Mantenimiento=%d",
                    total, disponibles, ocupadas, getPorcentajeOcupacion(), 
                    reservadas, limpieza, mantenimiento);
        }
    }
}