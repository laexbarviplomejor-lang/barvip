package com.barvip.dao;

import com.barvip.config.DatabaseConfig;
import com.barvip.model.EstadoMesa;
import com.barvip.model.Mesa;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO para gestiÃ³n de mesas en la base de datos.
 * Maneja todas las operaciones CRUD y consultas especializadas.
 * 
 * @author Bar VIP System
 * @version 1.0
 */
public class MesaDAO {
    
    private static final Logger logger = LoggerFactory.getLogger(MesaDAO.class);
    
    // SQL Queries
    private static final String INSERT_MESA = 
        "INSERT INTO mesas (numero_mesa, ubicacion, capacidad, estado, fecha_creacion, fecha_actualizacion) " +
        "VALUES (?, ?, ?, ?::estado_mesa, ?, ?)";
    
    private static final String UPDATE_MESA = 
        "UPDATE mesas SET numero_mesa = ?, ubicacion = ?, capacidad = ?, estado = ?::estado_mesa, " +
        "hora_ocupacion = ?, orden_actual_id = ?, nombre_reserva = ?, hora_reserva = ?, " +
        "notas_reserva = ?, fecha_actualizacion = ? WHERE id = ?";
    
    private static final String SELECT_BY_ID = 
        "SELECT * FROM mesas WHERE id = ?";
    
    private static final String SELECT_ALL = 
        "SELECT * FROM mesas ORDER BY numero_mesa";
    
    private static final String SELECT_BY_ESTADO = 
        "SELECT * FROM mesas WHERE estado = ?::estado_mesa ORDER BY numero_mesa";
    
    private static final String SELECT_DISPONIBLES = 
        "SELECT * FROM mesas WHERE estado = 'DISPONIBLE' ORDER BY numero_mesa";
    
    private static final String SELECT_OCUPADAS = 
        "SELECT * FROM mesas WHERE estado = 'OCUPADA' ORDER BY numero_mesa";
    
    private static final String SELECT_BY_NUMERO = 
        "SELECT * FROM mesas WHERE numero_mesa = ?";
    
    private static final String SELECT_BY_UBICACION = 
        "SELECT * FROM mesas WHERE ubicacion = ? ORDER BY numero_mesa";
    
    private static final String CAMBIAR_ESTADO = 
        "UPDATE mesas SET estado = ?::estado_mesa, fecha_actualizacion = ? WHERE id = ?";
    
    private static final String OCUPAR_MESA = 
        "UPDATE mesas SET estado = 'OCUPADA', orden_actual_id = ?, hora_ocupacion = ?, " +
        "fecha_actualizacion = ? WHERE id = ?";
    
    private static final String LIBERAR_MESA = 
        "UPDATE mesas SET estado = 'DISPONIBLE', orden_actual_id = NULL, hora_ocupacion = NULL, " +
        "nombre_reserva = NULL, hora_reserva = NULL, notas_reserva = NULL, " +
        "fecha_actualizacion = ? WHERE id = ?";
    
    private static final String RESERVAR_MESA = 
        "UPDATE mesas SET estado = 'RESERVADA', nombre_reserva = ?, hora_reserva = ?, " +
        "notas_reserva = ?, fecha_actualizacion = ? WHERE id = ?";
    
    private static final String DELETE_MESA = 
        "DELETE FROM mesas WHERE id = ?";
    
    private static final String COUNT_MESAS = 
        "SELECT COUNT(*) FROM mesas";
    
    private static final String COUNT_BY_ESTADO = 
        "SELECT COUNT(*) FROM mesas WHERE estado = ?::estado_mesa";
    
    /**
     * Crea una nueva mesa en la base de datos
     */
    public Mesa crear(Mesa mesa) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(INSERT_MESA, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, mesa.getNumeroMesa());
            stmt.setString(2, mesa.getUbicacion());
            stmt.setInt(3, mesa.getCapacidad());
            stmt.setString(4, mesa.getEstado().name());
            stmt.setTimestamp(5, Timestamp.valueOf(mesa.getFechaCreacion()));
            stmt.setTimestamp(6, Timestamp.valueOf(mesa.getFechaActualizacion()));
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows == 0) {
                throw new SQLException("Error al crear mesa, no se afectaron filas");
            }
            
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    mesa.setId(generatedKeys.getLong(1));
                    logger.info("Mesa creada exitosamente: {}", mesa.getNumeroMesa());
                    return mesa;
                } else {
                    throw new SQLException("Error al crear mesa, no se obtuvo ID");
                }
            }
        }
    }
    
    /**
     * Actualiza una mesa existente
     */
    public boolean actualizar(Mesa mesa) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(UPDATE_MESA)) {
            
            stmt.setString(1, mesa.getNumeroMesa());
            stmt.setString(2, mesa.getUbicacion());
            stmt.setInt(3, mesa.getCapacidad());
            stmt.setString(4, mesa.getEstado().name());
            
            if (mesa.getHoraOcupacion() != null) {
                stmt.setTimestamp(5, Timestamp.valueOf(mesa.getHoraOcupacion()));
            } else {
                stmt.setNull(5, Types.TIMESTAMP);
            }
            
            if (mesa.getOrdenActualId() != null) {
                stmt.setLong(6, mesa.getOrdenActualId());
            } else {
                stmt.setNull(6, Types.BIGINT);
            }
            
            stmt.setString(7, mesa.getNombreReserva());
            
            if (mesa.getHoraReserva() != null) {
                stmt.setTimestamp(8, Timestamp.valueOf(mesa.getHoraReserva()));
            } else {
                stmt.setNull(8, Types.TIMESTAMP);
            }
            
            stmt.setString(9, mesa.getNotasReserva());
            stmt.setTimestamp(10, Timestamp.valueOf(LocalDateTime.now()));
            stmt.setLong(11, mesa.getId());
            
            int affectedRows = stmt.executeUpdate();
            logger.info("Mesa actualizada: {}", mesa.getNumeroMesa());
            return affectedRows > 0;
        }
    }
    
    /**
     * Busca una mesa por ID
     */
    public Optional<Mesa> buscarPorId(Long id) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_BY_ID)) {
            
            stmt.setLong(1, id);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return Optional.of(mapearMesa(rs));
            }
            return Optional.empty();
        }
    }
    
    /**
     * Lista todas las mesas
     */
    public List<Mesa> listarTodas() throws SQLException {
        List<Mesa> mesas = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(SELECT_ALL)) {
            
            while (rs.next()) {
                mesas.add(mapearMesa(rs));
            }
        }
        
        logger.info("Listadas {} mesas", mesas.size());
        return mesas;
    }
    
    /**
     * Lista mesas por estado
     */
    public List<Mesa> listarPorEstado(EstadoMesa estado) throws SQLException {
        List<Mesa> mesas = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_BY_ESTADO)) {
            
            stmt.setString(1, estado.name());
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                mesas.add(mapearMesa(rs));
            }
        }
        
        return mesas;
    }
    
    /**
     * Lista solo mesas disponibles
     */
    public List<Mesa> listarDisponibles() throws SQLException {
        List<Mesa> mesas = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(SELECT_DISPONIBLES)) {
            
            while (rs.next()) {
                mesas.add(mapearMesa(rs));
            }
        }
        
        return mesas;
    }
    
    /**
     * Lista mesas ocupadas
     */
    public List<Mesa> listarOcupadas() throws SQLException {
        List<Mesa> mesas = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(SELECT_OCUPADAS)) {
            
            while (rs.next()) {
                mesas.add(mapearMesa(rs));
            }
        }
        
        return mesas;
    }
    
    /**
     * Busca mesa por nÃºmero
     */
    public Optional<Mesa> buscarPorNumero(String numeroMesa) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_BY_NUMERO)) {
            
            stmt.setString(1, numeroMesa);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return Optional.of(mapearMesa(rs));
            }
            return Optional.empty();
        }
    }
    
    /**
     * Lista mesas por ubicaciÃ³n
     */
    public List<Mesa> listarPorUbicacion(String ubicacion) throws SQLException {
        List<Mesa> mesas = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_BY_UBICACION)) {
            
            stmt.setString(1, ubicacion);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                mesas.add(mapearMesa(rs));
            }
        }
        
        return mesas;
    }
    
    /**
     * Cambia el estado de una mesa
     */
    public boolean cambiarEstado(Long mesaId, EstadoMesa nuevoEstado) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(CAMBIAR_ESTADO)) {
            
            stmt.setString(1, nuevoEstado.name());
            stmt.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
            stmt.setLong(3, mesaId);
            
            int affectedRows = stmt.executeUpdate();
            logger.info("Estado de mesa {} cambiado a {}", mesaId, nuevoEstado);
            return affectedRows > 0;
        }
    }
    
    /**
     * Ocupa una mesa con una orden
     */
    public boolean ocuparMesa(Long mesaId, Long ordenId) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(OCUPAR_MESA)) {
            
            stmt.setLong(1, ordenId);
            stmt.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
            stmt.setTimestamp(3, Timestamp.valueOf(LocalDateTime.now()));
            stmt.setLong(4, mesaId);
            
            int affectedRows = stmt.executeUpdate();
            logger.info("Mesa {} ocupada con orden {}", mesaId, ordenId);
            return affectedRows > 0;
        }
    }
    
    /**
     * Libera una mesa (la deja disponible)
     */
    public boolean liberarMesa(Long mesaId) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(LIBERAR_MESA)) {
            
            stmt.setTimestamp(1, Timestamp.valueOf(LocalDateTime.now()));
            stmt.setLong(2, mesaId);
            
            int affectedRows = stmt.executeUpdate();
            logger.info("Mesa {} liberada", mesaId);
            return affectedRows > 0;
        }
    }
    
    /**
     * Reserva una mesa
     */
    public boolean reservarMesa(Long mesaId, String nombreCliente, LocalDateTime horaReserva, String notas) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(RESERVAR_MESA)) {
            
            stmt.setString(1, nombreCliente);
            stmt.setTimestamp(2, Timestamp.valueOf(horaReserva));
            stmt.setString(3, notas);
            stmt.setTimestamp(4, Timestamp.valueOf(LocalDateTime.now()));
            stmt.setLong(5, mesaId);
            
            int affectedRows = stmt.executeUpdate();
            logger.info("Mesa {} reservada para {}", mesaId, nombreCliente);
            return affectedRows > 0;
        }
    }
    
    /**
     * Elimina una mesa (uso con precauciÃ³n)
     */
    public boolean eliminar(Long id) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(DELETE_MESA)) {
            
            stmt.setLong(1, id);
            int affectedRows = stmt.executeUpdate();
            logger.warn("Mesa {} eliminada", id);
            return affectedRows > 0;
        }
    }
    
    /**
     * Cuenta el total de mesas
     */
    public int contarMesas() throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(COUNT_MESAS)) {
            
            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        }
    }
    
    /**
     * Cuenta mesas por estado
     */
    public int contarPorEstado(EstadoMesa estado) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(COUNT_BY_ESTADO)) {
            
            stmt.setString(1, estado.name());
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        }
    }
    
    /**
     * Mapea un ResultSet a objeto Mesa
     */
    private Mesa mapearMesa(ResultSet rs) throws SQLException {
        Mesa mesa = new Mesa();
        mesa.setId(rs.getLong("id"));
        mesa.setNumeroMesa(rs.getString("numero_mesa"));
        mesa.setUbicacion(rs.getString("ubicacion"));
        mesa.setCapacidad(rs.getInt("capacidad"));
        mesa.setEstado(EstadoMesa.valueOf(rs.getString("estado")));
        
        Timestamp horaOcupacion = rs.getTimestamp("hora_ocupacion");
        if (horaOcupacion != null) {
            mesa.setHoraOcupacion(horaOcupacion.toLocalDateTime());
        }
        
        Long ordenId = rs.getLong("orden_actual_id");
        if (!rs.wasNull()) {
            mesa.setOrdenActualId(ordenId);
        }
        
        mesa.setNombreReserva(rs.getString("nombre_reserva"));
        
        Timestamp horaReserva = rs.getTimestamp("hora_reserva");
        if (horaReserva != null) {
            mesa.setHoraReserva(horaReserva.toLocalDateTime());
        }
        
        mesa.setNotasReserva(rs.getString("notas_reserva"));
        mesa.setFechaCreacion(rs.getTimestamp("fecha_creacion").toLocalDateTime());
        mesa.setFechaActualizacion(rs.getTimestamp("fecha_actualizacion").toLocalDateTime());
        
        return mesa;
    }
}