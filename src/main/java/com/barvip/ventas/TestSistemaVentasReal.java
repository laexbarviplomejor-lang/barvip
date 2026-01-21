package com.barvip.ventas;

import com.barvip.ventas.config.DatabaseConfig;  // ← CAMBIA ESTA LÍNEA
import com.barvip.ventas.dao.TerminalConfigDAO;
import com.barvip.ventas.model.TerminalConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.util.List;
import java.util.Optional;

public class TestSistemaVentasReal {
    private static final Logger logger = LoggerFactory.getLogger(TestSistemaVentasReal.class);
    
    private static boolean testDatabaseConnection() {
        try {
            Connection connection = DatabaseConfig.getConnection();
            if (connection != null && !connection.isClosed()) {
                // Hacer una consulta simple para verificar
                var stmt = connection.createStatement();
                var rs = stmt.executeQuery("SELECT 1");
                rs.close();
                stmt.close();
                connection.close();
                return true;
            }
            return false;
        } catch (Exception e) {
            logger.error("Error probando conexion: " + e.getMessage());
            return false;
        }
    }

    public static void main(String[] args) {
        logger.info("===========================================================");
        logger.info("  PRUEBA REAL DEL SISTEMA DE VENTAS");
        logger.info("===========================================================");
        
        try {
            // Probar conexión a base de datos
            logger.info("\n[TEST 1] Probando conexion a base de datos...");
            boolean conexionExitosa = testDatabaseConnection();
            
            if (!conexionExitosa) {
                logger.error("ERROR: No se pudo conectar a PostgreSQL");
                logger.error("\nVerifica:");
                logger.error("  1. PostgreSQL esta corriendo");
                logger.error("  2. Base de datos 'barvip' existe");
                logger.error("  3. Usuario 'postgres' tiene acceso");
                System.exit(1);
            }
            
            logger.info("OK Conexion a PostgreSQL exitosa");
            
            // El resto del código sigue igual...
            logger.info("\n[TEST 2] Probando TerminalConfigDAO...");
            TerminalConfigDAO terminalDAO = new TerminalConfigDAO();
            
            logger.info("\n[TEST 3] Listando terminales activos...");
            List<TerminalConfig> terminales = terminalDAO.listarActivos();
            
            if (terminales.isEmpty()) {
                logger.error("ERROR: No se encontraron terminales. Ejecutaste la migracion?");
                System.exit(1);
            }
            
            logger.info("OK Terminales encontrados: {}", terminales.size());
            for (TerminalConfig terminal : terminales) {
                logger.info("  - {}: {} ({})", 
                    terminal.getCodigo(), 
                    terminal.getNombre(), 
                    terminal.getUbicacion());
                logger.info("    Permite alcohol: {}, Limite: {}", 
                    terminal.getPermiteAlcohol(),
                    terminal.getLimiteAlcoholPorCliente() != null 
                        ? terminal.getLimiteAlcoholPorCliente() + " bebidas"
                        : "ILIMITADO");
            }
            
            // ... resto del código original sin cambiar ...
            
        } catch (Exception e) {
            logger.error("\nERROR EN PRUEBAS", e);
            logger.error("\nVerifica:");
            logger.error("  1. PostgreSQL esta corriendo");
            logger.error("  2. Base de datos 'barvip' existe");
            logger.error("  3. Ejecutaste EJECUTAR_MIGRACION_PRODUCCION.bat");
            System.exit(1);
        }
    }
}