package com.barvip.util;

import com.barvip.config.DatabaseConfig;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;

public class SetupUsuarios {
    
    public static void main(String[] args) {
        System.out.println("=================================================");
        System.out.println("    BAR VIP - ACTUALIZAR CONTRASEÃ‘A ADMIN");
        System.out.println("=================================================\n");
        
        Scanner scanner = new Scanner(System.in);
        
        try {
            DatabaseConfig.initialize();
            
            System.out.print("Ingrese nueva contraseÃ±a para admin: ");
            String password = scanner.nextLine().trim();
            
            if (password.length() < 6) {
                System.out.println("ERROR: La contraseÃ±a debe tener al menos 6 caracteres.");
                return;
            }
            
            System.out.print("Confirme contraseÃ±a: ");
            String passwordConfirm = scanner.nextLine().trim();
            
            if (!password.equals(passwordConfirm)) {
                System.out.println("ERROR: Las contraseÃ±as no coinciden.");
                return;
            }
            
            // Generar hash
            String passwordHash = BCrypt.hashpw(password, BCrypt.gensalt());
            System.out.println("\nHash generado: " + passwordHash);
            
            // Actualizar en base de datos
            String sql = "UPDATE usuarios SET password_hash = ? WHERE username = 'admin'";
            
            try (Connection conn = DatabaseConfig.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                
                stmt.setString(1, passwordHash);
                int updated = stmt.executeUpdate();
                
                if (updated > 0) {
                    System.out.println("\nâœ… ContraseÃ±a actualizada exitosamente!");
                    System.out.println("   Usuario: admin");
                    System.out.println("   Nueva contraseÃ±a: " + password);
                    System.out.println("\nYa puede iniciar sesiÃ³n en la aplicaciÃ³n.");
                } else {
                    System.out.println("ERROR: No se encontrÃ³ el usuario admin.");
                }
            }
            
            // Verificar
            System.out.println("\nVerificando contraseÃ±a...");
            sql = "SELECT password_hash FROM usuarios WHERE username = 'admin'";
            
            try (Connection conn = DatabaseConfig.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql);
                 ResultSet rs = stmt.executeQuery()) {
                
                if (rs.next()) {
                    String storedHash = rs.getString("password_hash");
                    boolean valid = BCrypt.checkpw(password, storedHash);
                    
                    if (valid) {
                        System.out.println("âœ… VerificaciÃ³n exitosa - La contraseÃ±a funciona correctamente");
                    } else {
                        System.out.println("âŒ ERROR - La verificaciÃ³n fallÃ³");
                    }
                }
            }
            
        } catch (Exception e) {
            System.err.println("ERROR: " + e.getMessage());
            e.printStackTrace();
        } finally {
            scanner.close();
            DatabaseConfig.shutdown();
        }
    }
}