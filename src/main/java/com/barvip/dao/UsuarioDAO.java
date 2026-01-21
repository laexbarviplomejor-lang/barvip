package com.barvip.dao;

import com.barvip.config.DatabaseConfig;
import com.barvip.model.Usuario;
import com.barvip.model.Usuario.Rol;
import org.mindrot.jbcrypt.BCrypt;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO de Usuario - PRODUCTION READY con BCrypt
 */
public class UsuarioDAO {
    private static final Logger logger = LoggerFactory.getLogger(UsuarioDAO.class);
    private static final int BCRYPT_ROUNDS = 12;
    
    // ==================== AUTENTICACIÓN ====================
    
    public Optional<Usuario> autenticar(String username, String password) throws SQLException {
        Optional<Usuario> usuarioOpt = buscarPorUsername(username);
        
        if (usuarioOpt.isEmpty()) {
            logger.warn("Intento de login - Usuario no encontrado: {}", username);
            return Optional.empty();
        }
        
        Usuario usuario = usuarioOpt.get();
        
        if (!usuario.isActivo()) {
            logger.warn("Intento de login - Usuario inactivo: {}", username);
            return Optional.empty();
        }
        
        try {
            boolean passwordValido = BCrypt.checkpw(password, usuario.getPasswordHash());
            
            if (passwordValido) {
                registrarAcceso(usuario.getId());
                logger.info("Login exitoso: {} (Rol: {})", username, usuario.getRol());
                return Optional.of(usuario);
            } else {
                logger.warn("Login fallido - Password incorrecto: {}", username);
                return Optional.empty();
            }
        } catch (Exception e) {
            logger.error("Error al verificar password para: {}", username, e);
            return Optional.empty();
        }
    }
    
    public static boolean validarPassword(String password) {
        if (password == null || password.length() < 8) {
            return false;
        }
        
        boolean tieneLetra = password.matches(".*[a-zA-Z].*");
        boolean tieneNumero = password.matches(".*\\d.*");
        
        return tieneLetra && tieneNumero;
    }
    
    public static String hashPassword(String password) {
        if (!validarPassword(password)) {
            throw new IllegalArgumentException(
                "Password debe tener al menos 8 caracteres, letras y numeros"
            );
        }
        return BCrypt.hashpw(password, BCrypt.gensalt(BCRYPT_ROUNDS));
    }
    
    // ==================== CRUD BÁSICO ====================
    
    public Usuario crear(Usuario usuario) throws SQLException {
        if (usuario.getPasswordHash() == null || usuario.getPasswordHash().isEmpty()) {
            throw new IllegalArgumentException("Password hash es requerido");
        }
        
        if (existeUsername(usuario.getUsername())) {
            throw new SQLException("Ya existe un usuario con ese username: " + usuario.getUsername());
        }
        
        String sql = """
            INSERT INTO usuarios (username, password_hash, nombre, email, rol, activo)
            VALUES (?, ?, ?, ?, ?::varchar, ?)
            RETURNING id
        """;
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, usuario.getUsername());
            stmt.setString(2, usuario.getPasswordHash());
            stmt.setString(3, usuario.getNombre());
            stmt.setString(4, usuario.getEmail());
            stmt.setString(5, usuario.getRol().name());
            stmt.setBoolean(6, usuario.isActivo());
            
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                usuario.setId(rs.getInt("id"));
                logger.info("Usuario creado: {} ({})", usuario.getUsername(), usuario.getRol());
                return usuario;
            }
            throw new SQLException("No se pudo crear el usuario");
        }
    }
    
    public Usuario actualizar(Usuario usuario) throws SQLException {
        String sql = """
            UPDATE usuarios 
            SET nombre = ?, email = ?, rol = ?::varchar, activo = ?
            WHERE id = ?
        """;
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, usuario.getNombre());
            stmt.setString(2, usuario.getEmail());
            stmt.setString(3, usuario.getRol().name());
            stmt.setBoolean(4, usuario.isActivo());
            stmt.setInt(5, usuario.getId());
            
            int affected = stmt.executeUpdate();
            if (affected > 0) {
                logger.info("Usuario actualizado: {}", usuario.getId());
                return usuario;
            }
            throw new SQLException("No se pudo actualizar el usuario");
        }
    }
    
    public void cambiarPassword(Integer usuarioId, String passwordAntiguo, String passwordNuevo) 
            throws SQLException {
        
        if (!validarPassword(passwordNuevo)) {
            throw new IllegalArgumentException(
                "El nuevo password debe tener al menos 8 caracteres, letras y numeros"
            );
        }
        
        Optional<Usuario> usuarioOpt = buscarPorId(usuarioId);
        if (usuarioOpt.isEmpty()) {
            throw new SQLException("Usuario no encontrado");
        }
        
        Usuario usuario = usuarioOpt.get();
        
        if (!BCrypt.checkpw(passwordAntiguo, usuario.getPasswordHash())) {
            logger.warn("Intento de cambio de password con password antiguo incorrecto: {}", 
                usuario.getUsername());
            throw new SQLException("Password antiguo incorrecto");
        }
        
        String nuevoHash = hashPassword(passwordNuevo);
        actualizarPassword(usuarioId, nuevoHash);
        
        logger.info("Password cambiado exitosamente para usuario: {}", usuario.getUsername());
    }
    
    public void actualizarPassword(Integer usuarioId, String nuevoHash) throws SQLException {
        String sql = "UPDATE usuarios SET password_hash = ? WHERE id = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, nuevoHash);
            stmt.setInt(2, usuarioId);
            stmt.executeUpdate();
            logger.info("Password actualizado para usuario ID: {}", usuarioId);
        }
    }
    
    public void registrarAcceso(Integer usuarioId) throws SQLException {
        String sql = "UPDATE usuarios SET ultimo_acceso = CURRENT_TIMESTAMP WHERE id = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, usuarioId);
            stmt.executeUpdate();
        }
    }
    
    // ==================== CONSULTAS ====================
    
    public Optional<Usuario> buscarPorUsername(String username) throws SQLException {
        String sql = "SELECT * FROM usuarios WHERE username = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return Optional.of(mapearUsuario(rs));
            }
            return Optional.empty();
        }
    }
    
    public Optional<Usuario> buscarPorId(Integer id) throws SQLException {
        String sql = "SELECT * FROM usuarios WHERE id = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return Optional.of(mapearUsuario(rs));
            }
            return Optional.empty();
        }
    }
    
    public List<Usuario> listarTodos() throws SQLException {
        String sql = "SELECT * FROM usuarios ORDER BY nombre";
        List<Usuario> usuarios = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                usuarios.add(mapearUsuario(rs));
            }
        }
        
        return usuarios;
    }
    
    public List<Usuario> listarActivos() throws SQLException {
        String sql = "SELECT * FROM usuarios WHERE activo = true ORDER BY nombre";
        List<Usuario> usuarios = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                usuarios.add(mapearUsuario(rs));
            }
        }
        
        return usuarios;
    }
    
    public void desactivarUsuario(Integer usuarioId) throws SQLException {
        String sql = "UPDATE usuarios SET activo = false WHERE id = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, usuarioId);
            stmt.executeUpdate();
            logger.info("Usuario desactivado: {}", usuarioId);
        }
    }
    
    public void activarUsuario(Integer usuarioId) throws SQLException {
        String sql = "UPDATE usuarios SET activo = true WHERE id = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, usuarioId);
            stmt.executeUpdate();
            logger.info("Usuario activado: {}", usuarioId);
        }
    }
    
    public boolean existeUsername(String username) throws SQLException {
        String sql = "SELECT COUNT(*) FROM usuarios WHERE username = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            return false;
        }
    }
    
    public boolean existeEmail(String email) throws SQLException {
        String sql = "SELECT COUNT(*) FROM usuarios WHERE email = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            return false;
        }
    }
    
    public List<Usuario> buscarPorRol(Rol rol) throws SQLException {
        String sql = "SELECT * FROM usuarios WHERE rol = ?::varchar ORDER BY nombre";
        List<Usuario> usuarios = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, rol.name());
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                usuarios.add(mapearUsuario(rs));
            }
        }
        
        return usuarios;
    }
    
    public int contarUsuariosActivos() throws SQLException {
        String sql = "SELECT COUNT(*) FROM usuarios WHERE activo = true";
        
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        }
    }
    
    // ==================== MAPEO ====================
    
    private Usuario mapearUsuario(ResultSet rs) throws SQLException {
        Usuario u = new Usuario();
        u.setId(rs.getInt("id"));
        u.setUsername(rs.getString("username"));
        u.setPasswordHash(rs.getString("password_hash"));
        u.setNombre(rs.getString("nombre"));
        u.setEmail(rs.getString("email"));
        u.setRol(Rol.valueOf(rs.getString("rol")));
        u.setActivo(rs.getBoolean("activo"));
        u.setFechaCreacion(rs.getTimestamp("fecha_creacion").toLocalDateTime());
        
        Timestamp ultimoAcceso = rs.getTimestamp("ultimo_acceso");
        if (ultimoAcceso != null) {
            u.setUltimoAcceso(ultimoAcceso.toLocalDateTime());
        }
        
        return u;
    }
}