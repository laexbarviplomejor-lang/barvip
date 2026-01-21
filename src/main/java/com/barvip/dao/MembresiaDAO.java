package com.barvip.dao;

import com.barvip.config.DatabaseConfig;
import com.barvip.model.Membresia;
import com.barvip.model.Membresia.EstadoMembresia;
import com.barvip.model.Membresia.TipoMembresia;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MembresiaDAO {
    private static final Logger logger = LoggerFactory.getLogger(MembresiaDAO.class);
    
    public Membresia crear(Membresia membresia) throws SQLException {
        String sql = """
            INSERT INTO membresias (numero_membresia, codigo_qr, nombre_completo, fecha_nacimiento,
                                   direccion, telefono, dui_pasaporte, email, tipo_membresia, 
                                   estado, fecha_inicio, fecha_vencimiento, descuento_porcentaje, 
                                   notas, foto_url)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?::varchar, ?::varchar, ?, ?, ?, ?, ?)
            RETURNING id
        """;
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, membresia.getNumeroMembresia());
            stmt.setString(2, membresia.getCodigoQR());
            stmt.setString(3, membresia.getNombreCompleto());
            stmt.setDate(4, Date.valueOf(membresia.getFechaNacimiento()));
            stmt.setString(5, membresia.getDireccion());
            stmt.setString(6, membresia.getTelefono());
            stmt.setString(7, membresia.getDuiPasaporte());
            stmt.setString(8, membresia.getEmail());
            stmt.setString(9, membresia.getTipoMembresia().name());
            stmt.setString(10, membresia.getEstado().name());
            stmt.setDate(11, Date.valueOf(membresia.getFechaInicio()));
            stmt.setDate(12, Date.valueOf(membresia.getFechaVencimiento()));
            stmt.setInt(13, membresia.getDescuentoPorcentaje());
            stmt.setString(14, membresia.getNotas());
            stmt.setString(15, membresia.getFotoUrl());
            
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                membresia.setId(rs.getInt("id"));
                logger.info("MembresÃ­a creada: {} - {}", membresia.getNumeroMembresia(), membresia.getNombreCompleto());
                return membresia;
            }
            throw new SQLException("No se pudo crear la membresÃ­a");
        }
    }
    
    public Membresia actualizar(Membresia membresia) throws SQLException {
        String sql = """
            UPDATE membresias 
            SET nombre_completo = ?, fecha_nacimiento = ?, direccion = ?, telefono = ?, 
                dui_pasaporte = ?, email = ?, tipo_membresia = ?::varchar, estado = ?::varchar, 
                fecha_vencimiento = ?, descuento_porcentaje = ?, gasto_total = ?, 
                puntos_acumulados = ?, notas = ?, foto_url = ?,
                fecha_actualizacion = CURRENT_TIMESTAMP
            WHERE id = ?
        """;
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, membresia.getNombreCompleto());
            stmt.setDate(2, Date.valueOf(membresia.getFechaNacimiento()));
            stmt.setString(3, membresia.getDireccion());
            stmt.setString(4, membresia.getTelefono());
            stmt.setString(5, membresia.getDuiPasaporte());
            stmt.setString(6, membresia.getEmail());
            stmt.setString(7, membresia.getTipoMembresia().name());
            stmt.setString(8, membresia.getEstado().name());
            stmt.setDate(9, Date.valueOf(membresia.getFechaVencimiento()));
            stmt.setInt(10, membresia.getDescuentoPorcentaje());
            stmt.setBigDecimal(11, membresia.getGastoTotal());
            stmt.setInt(12, membresia.getPuntosAcumulados());
            stmt.setString(13, membresia.getNotas());
            stmt.setString(14, membresia.getFotoUrl());
            stmt.setInt(15, membresia.getId());
            
            int affected = stmt.executeUpdate();
            if (affected > 0) {
                logger.info("MembresÃ­a actualizada: {}", membresia.getId());
                return membresia;
            }
            throw new SQLException("No se pudo actualizar la membresÃ­a");
        }
    }
    
    public Optional<Membresia> buscarPorId(Integer id) throws SQLException {
        String sql = "SELECT * FROM membresias WHERE id = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return Optional.of(mapearMembresia(rs));
            }
            return Optional.empty();
        }
    }
    
    public Optional<Membresia> buscarPorNumero(String numeroMembresia) throws SQLException {
        String sql = "SELECT * FROM membresias WHERE numero_membresia = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, numeroMembresia);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return Optional.of(mapearMembresia(rs));
            }
            return Optional.empty();
        }
    }
    
    public Optional<Membresia> buscarPorQR(String codigoQR) throws SQLException {
        String sql = "SELECT * FROM membresias WHERE codigo_qr = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, codigoQR);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return Optional.of(mapearMembresia(rs));
            }
            return Optional.empty();
        }
    }
    
    public Optional<Membresia> buscarPorDUI(String duiPasaporte) throws SQLException {
        String sql = "SELECT * FROM membresias WHERE dui_pasaporte = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, duiPasaporte);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return Optional.of(mapearMembresia(rs));
            }
            return Optional.empty();
        }
    }
    
    public Optional<Membresia> buscarPorTelefono(String telefono) throws SQLException {
        String sql = "SELECT * FROM membresias WHERE telefono = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, telefono);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return Optional.of(mapearMembresia(rs));
            }
            return Optional.empty();
        }
    }
    
    public boolean existeDUI(String duiPasaporte, Integer excluirId) throws SQLException {
        String sql = excluirId == null 
            ? "SELECT COUNT(*) FROM membresias WHERE dui_pasaporte = ?"
            : "SELECT COUNT(*) FROM membresias WHERE dui_pasaporte = ? AND id != ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, duiPasaporte);
            if (excluirId != null) {
                stmt.setInt(2, excluirId);
            }
            
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            return false;
        }
    }
    
    public boolean existeTelefono(String telefono, Integer excluirId) throws SQLException {
        String sql = excluirId == null 
            ? "SELECT COUNT(*) FROM membresias WHERE telefono = ?"
            : "SELECT COUNT(*) FROM membresias WHERE telefono = ? AND id != ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, telefono);
            if (excluirId != null) {
                stmt.setInt(2, excluirId);
            }
            
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            return false;
        }
    }
    
    public String obtenerUltimoNumeroMembresia() throws SQLException {
        String sql = """
            SELECT numero_membresia 
            FROM membresias 
            WHERE numero_membresia ~ '^[0-9]+$'
            ORDER BY CAST(numero_membresia AS INTEGER) DESC 
            LIMIT 1
        """;
        
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            if (rs.next()) {
                return rs.getString("numero_membresia");
            }
            return "000";
        }
    }
    
    public List<Membresia> listarTodas() throws SQLException {
        String sql = "SELECT * FROM membresias ORDER BY fecha_creacion DESC";
        List<Membresia> membresias = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                membresias.add(mapearMembresia(rs));
            }
        }
        
        return membresias;
    }
    
    public List<Membresia> listarActivas() throws SQLException {
        String sql = """
            SELECT * FROM membresias 
            WHERE estado = 'ACTIVA'::varchar 
            AND fecha_vencimiento >= CURRENT_DATE
            ORDER BY numero_membresia
        """;
        
        List<Membresia> membresias = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                membresias.add(mapearMembresia(rs));
            }
        }
        
        return membresias;
    }
    
    public List<Membresia> buscar(String criterio) throws SQLException {
        String sql = """
            SELECT * FROM membresias 
            WHERE LOWER(nombre_completo) LIKE ? 
               OR LOWER(email) LIKE ? 
               OR codigo_qr LIKE ?
               OR numero_membresia LIKE ?
               OR dui_pasaporte LIKE ?
               OR telefono LIKE ?
            ORDER BY nombre_completo
        """;
        
        List<Membresia> membresias = new ArrayList<>();
        String pattern = "%" + criterio.toLowerCase() + "%";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            for (int i = 1; i <= 6; i++) {
                stmt.setString(i, pattern);
            }
            
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                membresias.add(mapearMembresia(rs));
            }
        }
        
        return membresias;
    }
    
    public void eliminar(Integer id) throws SQLException {
        String sql = "UPDATE membresias SET estado = 'CANCELADA'::varchar WHERE id = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            int affected = stmt.executeUpdate();
            
            if (affected > 0) {
                logger.info("MembresÃ­a cancelada: {}", id);
            }
        }
    }
    
    public void actualizarEstadosVencidos() throws SQLException {
        String sql = """
            UPDATE membresias 
            SET estado = 'VENCIDA'::varchar 
            WHERE fecha_vencimiento < CURRENT_DATE 
              AND estado = 'ACTIVA'::varchar
        """;
        
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement()) {
            
            int affected = stmt.executeUpdate(sql);
            if (affected > 0) {
                logger.info("Actualizadas {} membresÃ­as vencidas", affected);
            }
        }
    }
    
    private Membresia mapearMembresia(ResultSet rs) throws SQLException {
        Membresia m = new Membresia();
        m.setId(rs.getInt("id"));
        m.setNumeroMembresia(rs.getString("numero_membresia"));
        m.setCodigoQR(rs.getString("codigo_qr"));
        m.setNombreCompleto(rs.getString("nombre_completo"));
        
        Date fechaNac = rs.getDate("fecha_nacimiento");
        if (fechaNac != null) {
            m.setFechaNacimiento(fechaNac.toLocalDate());
        }
        
        m.setDireccion(rs.getString("direccion"));
        m.setTelefono(rs.getString("telefono"));
        m.setDuiPasaporte(rs.getString("dui_pasaporte"));
        m.setEmail(rs.getString("email"));
        m.setTipoMembresia(TipoMembresia.valueOf(rs.getString("tipo_membresia")));
        m.setEstado(EstadoMembresia.valueOf(rs.getString("estado")));
        m.setFechaInicio(rs.getDate("fecha_inicio").toLocalDate());
        m.setFechaVencimiento(rs.getDate("fecha_vencimiento").toLocalDate());
        m.setGastoTotal(rs.getBigDecimal("gasto_total"));
        m.setPuntosAcumulados(rs.getInt("puntos_acumulados"));
        m.setDescuentoPorcentaje(rs.getInt("descuento_porcentaje"));
        m.setNotas(rs.getString("notas"));
        m.setFotoUrl(rs.getString("foto_url"));
        m.setFechaCreacion(rs.getTimestamp("fecha_creacion").toLocalDateTime());
        m.setFechaActualizacion(rs.getTimestamp("fecha_actualizacion").toLocalDateTime());
        return m;
    }
/**
     /**
     * Busca una membresÃ­a por cÃ³digo QR
     */
    public Optional<Membresia> buscarPorCodigoQR(String codigoQR) throws SQLException {
        String sql = "SELECT * FROM membresias WHERE codigo_qr = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, codigoQR);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                Membresia membresia = new Membresia();
                membresia.setId(rs.getInt("id"));
                membresia.setCodigoQR(rs.getString("codigo_qr"));
                membresia.setNombreCompleto(rs.getString("nombre_completo"));
                membresia.setEmail(rs.getString("email"));
                membresia.setTelefono(rs.getString("telefono"));
                membresia.setTipoMembresia(Membresia.TipoMembresia.valueOf(rs.getString("tipo_membresia")));
                membresia.setEstado(Membresia.EstadoMembresia.valueOf(rs.getString("estado")));
                membresia.setFechaInicio(rs.getDate("fecha_inicio").toLocalDate());
                membresia.setFechaVencimiento(rs.getDate("fecha_vencimiento").toLocalDate());
                membresia.setGastoTotal(rs.getBigDecimal("gasto_total"));
                membresia.setPuntosAcumulados(rs.getInt("puntos_acumulados"));
                membresia.setDescuentoPorcentaje(rs.getInt("descuento_porcentaje"));
                membresia.setNotas(rs.getString("notas"));
                membresia.setFechaCreacion(rs.getTimestamp("fecha_creacion").toLocalDateTime());
                membresia.setFechaActualizacion(rs.getTimestamp("fecha_actualizacion").toLocalDateTime());
                
                logger.info("MembresÃ­a encontrada por QR: {}", codigoQR);
                return Optional.of(membresia);
            }
            
            return Optional.empty();
        }
    }
}  // â† ESTA LLAVE DEBE ESTAR AL FINAL DEL ARCHIVO