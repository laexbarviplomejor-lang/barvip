package com.barvip.dao;

import com.barvip.config.DatabaseConfig;
import com.barvip.model.Categoria;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CategoriaDAO {
    private static final Logger logger = LoggerFactory.getLogger(CategoriaDAO.class);
    
    public Categoria crear(Categoria categoria) throws SQLException {
        String sql = "INSERT INTO categorias (nombre, descripcion, activo) VALUES (?, ?, ?) RETURNING id";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, categoria.getNombre());
            stmt.setString(2, categoria.getDescripcion());
            stmt.setBoolean(3, categoria.isActivo());
            
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                categoria.setId(rs.getInt("id"));
                logger.info("CategorÃ­a creada: {}", categoria.getNombre());
                return categoria;
            }
            throw new SQLException("No se pudo crear la categorÃ­a");
        }
    }
    
    public Categoria actualizar(Categoria categoria) throws SQLException {
        String sql = "UPDATE categorias SET nombre = ?, descripcion = ?, activo = ? WHERE id = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, categoria.getNombre());
            stmt.setString(2, categoria.getDescripcion());
            stmt.setBoolean(3, categoria.isActivo());
            stmt.setInt(4, categoria.getId());
            
            int affected = stmt.executeUpdate();
            if (affected > 0) {
                logger.info("CategorÃ­a actualizada: {}", categoria.getId());
                return categoria;
            }
            throw new SQLException("No se pudo actualizar la categorÃ­a");
        }
    }
    
    public Optional<Categoria> buscarPorId(Integer id) throws SQLException {
        String sql = "SELECT * FROM categorias WHERE id = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return Optional.of(mapearCategoria(rs));
            }
            return Optional.empty();
        }
    }
    
    public List<Categoria> listarTodas() throws SQLException {
        String sql = "SELECT * FROM categorias WHERE activo = true ORDER BY nombre";
        List<Categoria> categorias = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                categorias.add(mapearCategoria(rs));
            }
        }
        
        return categorias;
    }
    
    public void eliminar(Integer id) throws SQLException {
        String sql = "UPDATE categorias SET activo = false WHERE id = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            stmt.executeUpdate();
            logger.info("CategorÃ­a desactivada: {}", id);
        }
    }
    
    private Categoria mapearCategoria(ResultSet rs) throws SQLException {
        Categoria c = new Categoria();
        c.setId(rs.getInt("id"));
        c.setNombre(rs.getString("nombre"));
        c.setDescripcion(rs.getString("descripcion"));
        c.setActivo(rs.getBoolean("activo"));
        return c;
    }
}