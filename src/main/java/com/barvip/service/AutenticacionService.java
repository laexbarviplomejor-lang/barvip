package com.barvip.service;

import com.barvip.dao.UsuarioDAO;
import com.barvip.model.Usuario;
import org.mindrot.jbcrypt.BCrypt;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.util.Optional;

public class AutenticacionService {
    private static final Logger logger = LoggerFactory.getLogger(AutenticacionService.class);
    private final UsuarioDAO usuarioDAO;
    private Usuario usuarioActual;
    
    public AutenticacionService() {
        this.usuarioDAO = new UsuarioDAO();
    }
    
    public Optional<Usuario> autenticar(String username, String password) {
        try {
            Optional<Usuario> usuarioOpt = usuarioDAO.buscarPorUsername(username);
            
            if (usuarioOpt.isEmpty()) {
                logger.warn("Intento de login con usuario inexistente: {}", username);
                return Optional.empty();
            }
            
            Usuario usuario = usuarioOpt.get();
            
            if (!usuario.isActivo()) {
                logger.warn("Intento de login con usuario inactivo: {}", username);
                return Optional.empty();
            }
            
            if (BCrypt.checkpw(password, usuario.getPasswordHash())) {
                usuarioDAO.registrarAcceso(usuario.getId());
                this.usuarioActual = usuario;
                logger.info("Usuario autenticado: {}", username);
                return Optional.of(usuario);
            } else {
                logger.warn("Password incorrecto para usuario: {}", username);
                return Optional.empty();
            }
            
        } catch (SQLException e) {
            logger.error("Error al autenticar usuario", e);
            return Optional.empty();
        }
    }
    
    public void cerrarSesion() {
        if (usuarioActual != null) {
            logger.info("SesiÃ³n cerrada para usuario: {}", usuarioActual.getUsername());
            usuarioActual = null;
        }
    }
    
    public Usuario getUsuarioActual() {
        return usuarioActual;
    }
    
    public boolean estaAutenticado() {
        return usuarioActual != null;
    }
    
    public boolean tienePermiso(String permiso) {
        if (usuarioActual == null) {
            return false;
        }
        return usuarioActual.getRol().tienePermiso(permiso);
    }
    
    public String hashPassword(String password) {
        return BCrypt.hashpw(password, BCrypt.gensalt(12));
    }
    
    public boolean validarPassword(String password) {
        if (password == null || password.length() < 6) {
            return false;
        }
        
        boolean tieneLetra = password.matches(".*[a-zA-Z].*");
        boolean tieneNumero = password.matches(".*\\d.*");
        
        return tieneLetra && tieneNumero;
    }
    
    public Usuario crearUsuario(String username, String password, String nombre, 
                               String email, Usuario.Rol rol) throws SQLException {
        if (!validarPassword(password)) {
            throw new IllegalArgumentException("Password debe tener al menos 6 caracteres, letras y nÃºmeros");
        }
        
        Usuario usuario = new Usuario();
        usuario.setUsername(username);
        usuario.setPasswordHash(hashPassword(password));
        usuario.setNombre(nombre);
        usuario.setEmail(email);
        usuario.setRol(rol);
        
        return usuarioDAO.crear(usuario);
    }
}