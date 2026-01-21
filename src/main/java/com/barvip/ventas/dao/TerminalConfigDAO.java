package com.barvip.ventas.dao;

import com.barvip.config.DatabaseConfig;
import com.barvip.ventas.model.TerminalConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO REAL para TerminalConfig
 * Conectado directamente a PostgreSQL
 */
public class TerminalConfigDAO {
    private static final Logger logger = LoggerFactory.getLogger(TerminalConfigDAO.class);

    /**
     * Obtener terminal por código
     * @param codigo Código del terminal (T1, T2, T3)
     * @return Optional con el terminal o empty si no existe
     */
    public Optional<TerminalConfig> obtenerPorCodigo(String codigo) {
        String sql = "SELECT id, codigo, nombre, ubicacion, permite_alcohol, " +
                    "limite_alcohol_por_cliente, activo, fecha_creacion " +
                    "FROM terminal_config WHERE codigo = ? AND activo = true";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, codigo);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    TerminalConfig terminal = mapearResultSet(rs);
                    logger.info("Terminal encontrado: {} - {}", codigo, terminal.getNombre());
                    return Optional.of(terminal);
                }
            }
            
        } catch (SQLException e) {
            logger.error("Error al obtener terminal por código: {}", codigo, e);
        }
        
        return Optional.empty();
    }

    /**
     * Listar todos los terminales activos
     * @return Lista de terminales
     */
    public List<TerminalConfig> listarActivos() {
        List<TerminalConfig> terminales = new ArrayList<>();
        String sql = "SELECT id, codigo, nombre, ubicacion, permite_alcohol, " +
                    "limite_alcohol_por_cliente, activo, fecha_creacion " +
                    "FROM terminal_config WHERE activo = true ORDER BY codigo";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                terminales.add(mapearResultSet(rs));
            }
            
            logger.info("Terminales activos encontrados: {}", terminales.size());
            
        } catch (SQLException e) {
            logger.error("Error al listar terminales activos", e);
        }
        
        return terminales;
    }

    /**
     * Actualizar límite de alcohol para un terminal
     * @param codigo Código del terminal
     * @param nuevoLimite Nuevo límite (null para ilimitado)
     * @return true si se actualizó correctamente
     */
    public boolean actualizarLimiteAlcohol(String codigo, Integer nuevoLimite) {
        String sql = "UPDATE terminal_config " +
                    "SET limite_alcohol_por_cliente = ? " +
                    "WHERE codigo = ? AND activo = true";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            if (nuevoLimite == null) {
                stmt.setNull(1, Types.INTEGER);
            } else {
                stmt.setInt(1, nuevoLimite);
            }
            stmt.setString(2, codigo);
            
            int filasActualizadas = stmt.executeUpdate();
            
            if (filasActualizadas > 0) {
                logger.info("Límite de alcohol actualizado para terminal {}: {}", 
                           codigo, nuevoLimite != null ? nuevoLimite : "ILIMITADO");
                return true;
            }
            
        } catch (SQLException e) {
            logger.error("Error al actualizar límite de alcohol para terminal: {}", codigo, e);
        }
        
        return false;
    }

    /**
     * Verificar si un terminal permite venta de alcohol
     * @param codigo Código del terminal
     * @return true si permite alcohol
     */
    public boolean permiteAlcohol(String codigo) {
        String sql = "SELECT permite_alcohol FROM terminal_config " +
                    "WHERE codigo = ? AND activo = true";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, codigo);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getBoolean("permite_alcohol");
                }
            }
            
        } catch (SQLException e) {
            logger.error("Error al verificar si terminal permite alcohol: {}", codigo, e);
        }
        
        return false;
    }

    /**
     * Obtener el límite de alcohol de un terminal
     * @param codigo Código del terminal
     * @return Límite de alcohol o null si es ilimitado
     */
    public Integer obtenerLimiteAlcohol(String codigo) {
        String sql = "SELECT limite_alcohol_por_cliente FROM terminal_config " +
                    "WHERE codigo = ? AND activo = true";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, codigo);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    int limite = rs.getInt("limite_alcohol_por_cliente");
                    return rs.wasNull() ? null : limite;
                }
            }
            
        } catch (SQLException e) {
            logger.error("Error al obtener límite de alcohol para terminal: {}", codigo, e);
        }
        
        return null;
    }

    /**
     * Mapear ResultSet a objeto TerminalConfig
     */
    private TerminalConfig mapearResultSet(ResultSet rs) throws SQLException {
        TerminalConfig terminal = new TerminalConfig();
        terminal.setId(rs.getInt("id"));
        terminal.setCodigo(rs.getString("codigo"));
        terminal.setNombre(rs.getString("nombre"));
        terminal.setUbicacion(rs.getString("ubicacion"));
        terminal.setPermiteAlcohol(rs.getBoolean("permite_alcohol"));
        
        int limite = rs.getInt("limite_alcohol_por_cliente");
        terminal.setLimiteAlcoholPorCliente(rs.wasNull() ? null : limite);
        
        terminal.setActivo(rs.getBoolean("activo"));
        
        Timestamp timestamp = rs.getTimestamp("fecha_creacion");
        if (timestamp != null) {
            terminal.setFechaCreacion(timestamp.toLocalDateTime());
        }
        
        return terminal;
    }
}
