package com.barvip.migration;

import com.barvip.config.DatabaseConfig;
import org.mindrot.jbcrypt.BCrypt;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

/**
 * MIGRACIÓN DE CONTRASEÑAS A BCRYPT
 * 
 * Este programa convierte todas las contraseñas de texto plano a BCrypt
 * EJECUTAR UNA SOLA VEZ antes de actualizar UsuarioDAO
 */
public class SetupPasswordsMigration {
    private static final Logger logger = LoggerFactory.getLogger(SetupPasswordsMigration.class);
    private static final int BCRYPT_ROUNDS = 12;
    
    public static void main(String[] args) {
        System.out.println("═══════════════════════════════════════════════════════════");
        System.out.println("    BAR VIP - MIGRACION DE CONTRASEÑAS A BCRYPT");
        System.out.println("═══════════════════════════════════════════════════════════\n");
        
        Scanner scanner = new Scanner(System.in);
        
        try {
            DatabaseConfig.initialize();
            logger.info("Conexion a base de datos establecida");
            
            System.out.println("Verificando estado actual de contraseñas...\n");
            verificarEstadoActual();
            
            System.out.print("\nDesea continuar con la migracion? (SI/NO): ");
            String confirmacion = scanner.nextLine().trim().toUpperCase();
            
            if (!confirmacion.equals("SI")) {
                System.out.println("Migracion cancelada por el usuario.");
                return;
            }
            
            System.out.println("\nIniciando migracion...\n");
            int migrados = migrarContraseñas();
            
            System.out.println("\nMigracion completada exitosamente!");
            System.out.println("Total de contraseñas hasheadas: " + migrados);
            
            System.out.println("\nVerificando resultado...\n");
            verificarMigracion();
            
            System.out.print("\nDesea eliminar el respaldo de contraseñas en texto plano? (SI/NO): ");
            String limpiar = scanner.nextLine().trim().toUpperCase();
            
            if (limpiar.equals("SI")) {
                limpiarRespaldo();
                System.out.println("Respaldo eliminado. Base de datos limpia.");
            } else {
                System.out.println("Respaldo conservado en columna 'password_plain_backup'");
                System.out.println("Recuerde eliminarla manualmente cuando este seguro.");
            }
            
            mostrarInstruccionesFinales();
            
        } catch (Exception e) {
            logger.error("Error durante la migracion", e);
            System.err.println("\nERROR: " + e.getMessage());
            e.printStackTrace();
        } finally {
            scanner.close();
            DatabaseConfig.shutdown();
            System.out.println("\nProceso finalizado.");
        }
    }
    
    private static void verificarEstadoActual() throws SQLException {
        String sql = "SELECT username, " +
                    "CASE " +
                    "  WHEN LENGTH(password_hash) = 60 AND password_hash LIKE '$2%' " +
                    "  THEN 'HASHEADO' " +
                    "  ELSE 'TEXTO_PLANO' " +
                    "END as estado, " +
                    "rol, activo " +
                    "FROM usuarios ORDER BY id";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            int totalUsuarios = 0;
            int yaHasheados = 0;
            int porHashear = 0;
            
            System.out.println("Usuario      | Estado        | Rol      | Activo");
            System.out.println("-------------|---------------|----------|-------");
            
            while (rs.next()) {
                totalUsuarios++;
                String username = rs.getString("username");
                String estado = rs.getString("estado");
                String rol = rs.getString("rol");
                boolean activo = rs.getBoolean("activo");
                
                if ("HASHEADO".equals(estado)) {
                    yaHasheados++;
                } else {
                    porHashear++;
                }
                
                String estadoIcon = "HASHEADO".equals(estado) ? "[OK]" : "[!!]";
                String activoIcon = activo ? "SI" : "NO";
                
                System.out.printf("%-12s | %s %-9s | %-8s | %-6s%n",
                    username, estadoIcon, estado, rol, activoIcon);
            }
            
            System.out.println("\nResumen:");
            System.out.println("  Total usuarios:     " + totalUsuarios);
            System.out.println("  Ya hasheados:       " + yaHasheados);
            System.out.println("  Por hashear:        " + porHashear);
        }
    }
    
    private static int migrarContraseñas() throws SQLException {
        String backupSql = "UPDATE usuarios SET password_plain_backup = password_hash " +
                          "WHERE password_plain_backup IS NULL " +
                          "AND (LENGTH(password_hash) != 60 OR password_hash NOT LIKE '$2%')";
        
        String selectSql = "SELECT id, username, password_hash FROM usuarios " +
                          "WHERE LENGTH(password_hash) != 60 OR password_hash NOT LIKE '$2%'";
        
        String updateSql = "UPDATE usuarios SET password_hash = ? WHERE id = ?";
        
        int migrados = 0;
        
        try (Connection conn = DatabaseConfig.getConnection()) {
            try (PreparedStatement stmt = conn.prepareStatement(backupSql)) {
                stmt.executeUpdate();
                logger.info("Respaldo de contraseñas creado");
            }
            
            try (PreparedStatement selectStmt = conn.prepareStatement(selectSql);
                 PreparedStatement updateStmt = conn.prepareStatement(updateSql);
                 ResultSet rs = selectStmt.executeQuery()) {
                
                while (rs.next()) {
                    int id = rs.getInt("id");
                    String username = rs.getString("username");
                    String passwordPlain = rs.getString("password_hash");
                    
                    String passwordHash = BCrypt.hashpw(passwordPlain, BCrypt.gensalt(BCRYPT_ROUNDS));
                    
                    updateStmt.setString(1, passwordHash);
                    updateStmt.setInt(2, id);
                    updateStmt.executeUpdate();
                    
                    migrados++;
                    System.out.printf("  [OK] Usuario '%s' migrado (ID: %d)%n", username, id);
                    logger.info("Password hasheado para usuario: {}", username);
                }
            }
        }
        
        return migrados;
    }
    
    private static void verificarMigracion() throws SQLException {
        String sql = "SELECT username, password_hash, password_plain_backup FROM usuarios";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            int exitosos = 0;
            int fallidos = 0;
            
            while (rs.next()) {
                String username = rs.getString("username");
                String passwordHash = rs.getString("password_hash");
                String passwordPlain = rs.getString("password_plain_backup");
                
                boolean valido = BCrypt.checkpw(passwordPlain, passwordHash);
                
                if (valido) {
                    exitosos++;
                    System.out.printf("  [OK] %s - Verificacion exitosa%n", username);
                } else {
                    fallidos++;
                    System.out.printf("  [ERROR] %s - ERROR en verificacion%n", username);
                }
            }
            
            System.out.println("\nResultado de verificacion:");
            System.out.println("  Exitosos: " + exitosos);
            System.out.println("  Fallidos: " + fallidos);
            
            if (fallidos > 0) {
                throw new RuntimeException("La migracion tiene errores. NO continuar.");
            }
        }
    }
    
    private static void limpiarRespaldo() throws SQLException {
        String sql = "ALTER TABLE usuarios DROP COLUMN IF EXISTS password_plain_backup";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.executeUpdate();
            logger.info("Respaldo de contraseñas eliminado");
        }
    }
    
    private static void mostrarInstruccionesFinales() {
        System.out.println("\n════════════════════════════════════════════════════════════");
        System.out.println("                 MIGRACION COMPLETADA");
        System.out.println("════════════════════════════════════════════════════════════");
        System.out.println("\nSIGUIENTES PASOS:\n");
        System.out.println("1. Actualizar UsuarioDAO.java para usar BCrypt");
        System.out.println("   - Reemplazar metodo autenticar()");
        System.out.println("   - Usar: BCrypt.checkpw(password, hash)\n");
        System.out.println("2. Recompilar el proyecto");
        System.out.println("   - mvn clean compile\n");
        System.out.println("3. Probar login con usuarios existentes\n");
        System.out.println("4. Cambiar contraseña de admin\n");
        System.out.println("════════════════════════════════════════════════════════════\n");
    }
}