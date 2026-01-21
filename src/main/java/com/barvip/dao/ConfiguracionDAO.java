package com.barvip.dao;

import com.barvip.config.DatabaseConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class ConfiguracionDAO {
    private static final Logger logger = LoggerFactory.getLogger(ConfiguracionDAO.class);
    
    public Optional<String> obtenerValor(String clave) throws SQLException {
        String sql = "SELECT valor FROM configuracion WHERE clave = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, clave);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return Optional.of(rs.getString("valor"));
            }
            return Optional.empty();
        }
    }
    
    public void actualizarValor(String clave, String valor) throws SQLException {
        String sql = """
            UPDATE configuracion 
            SET valor = ?, fecha_actualizacion = CURRENT_TIMESTAMP 
            WHERE clave = ?
        """;
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, valor);
            stmt.setString(2, clave);
            stmt.executeUpdate();
            logger.info("ConfiguraciÃ³n actualizada: {} = {}", clave, valor);
        }
    }
    
    public Map<String, String> obtenerTodas() throws SQLException {
        String sql = "SELECT clave, valor FROM configuracion";
        Map<String, String> config = new HashMap<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                config.put(rs.getString("clave"), rs.getString("valor"));
            }
        }
        
        return config;
    }
    
    public int obtenerEntero(String clave, int valorPorDefecto) {
        try {
            Optional<String> valor = obtenerValor(clave);
            return valor.map(Integer::parseInt).orElse(valorPorDefecto);
        } catch (Exception e) {
            logger.warn("Error obteniendo configuraciÃ³n entera: {}", clave);
            return valorPorDefecto;
        }
    }
}