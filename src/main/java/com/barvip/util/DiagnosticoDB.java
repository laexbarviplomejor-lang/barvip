package com.barvip.util;

import com.barvip.config.DatabaseConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;

/**
 * Script de diagnóstico completo de Base de Datos
 * Verifica: Conexión, Tablas, Datos, Usuarios
 */
public class DiagnosticoDB {
    private static final Logger logger = LoggerFactory.getLogger(DiagnosticoDB.class);
    
    public static void main(String[] args) {
        System.out.println("╔════════════════════════════════════════════════════════╗");
        System.out.println("║     DIAGNÓSTICO COMPLETO - BASE DE DATOS BARVIP       ║");
        System.out.println("╚════════════════════════════════════════════════════════╝\n");
        
        try {
            // 1. INICIALIZAR CONEXIÓN
            System.out.println("📡 [1/7] Inicializando conexión a base de datos...");
            DatabaseConfig.initialize();
            System.out.println("✅ Conexión establecida correctamente\n");
            
            // 2. VERIFICAR INFORMACIÓN DE CONEXIÓN
            verificarInfoConexion();
            
            // 3. LISTAR TODAS LAS TABLAS
            listarTablas();
            
            // 4. VERIFICAR DATOS EN CADA TABLA
            verificarDatosTablas();
            
            // 5. VERIFICAR USUARIO ADMIN
            verificarUsuarioAdmin();
            
            // 6. VERIFICAR CATEGORÍAS
            verificarCategorias();
            
            // 7. VERIFICAR PRODUCTOS
            verificarProductos();
            
            // 8. VERIFICAR MESAS
            verificarMesas();
            
            System.out.println("\n╔════════════════════════════════════════════════════════╗");
            System.out.println("║              DIAGNÓSTICO COMPLETADO                    ║");
            System.out.println("╚════════════════════════════════════════════════════════╝");
            
        } catch (Exception e) {
            System.err.println("\n❌ ERROR CRÍTICO:");
            e.printStackTrace();
        } finally {
            DatabaseConfig.shutdown();
        }
    }
    
    // ═══════════════════════════════════════════════════════════════
    // MÉTODO 1: Información de Conexión
    // ═══════════════════════════════════════════════════════════════
    private static void verificarInfoConexion() {
        System.out.println("🔗 [2/7] INFORMACIÓN DE CONEXIÓN:");
        System.out.println("─────────────────────────────────────────────────────");
        
        try (Connection conn = DatabaseConfig.getConnection()) {
            DatabaseMetaData metaData = conn.getMetaData();
            
            System.out.println("   Database Product: " + metaData.getDatabaseProductName());
            System.out.println("   Database Version: " + metaData.getDatabaseProductVersion());
            System.out.println("   Driver Name: " + metaData.getDriverName());
            System.out.println("   Driver Version: " + metaData.getDriverVersion());
            System.out.println("   URL: " + metaData.getURL());
            System.out.println("   User: " + metaData.getUserName());
            System.out.println("   Catalog: " + conn.getCatalog());
            System.out.println("   Schema: " + conn.getSchema());
            
            System.out.println("✅ Información de conexión obtenida\n");
            
        } catch (SQLException e) {
            System.err.println("❌ Error obteniendo información de conexión");
            e.printStackTrace();
        }
    }
    
    // ═══════════════════════════════════════════════════════════════
    // MÉTODO 2: Listar Todas las Tablas
    // ═══════════════════════════════════════════════════════════════
    private static void listarTablas() {
        System.out.println("📋 [3/7] TABLAS EN LA BASE DE DATOS:");
        System.out.println("─────────────────────────────────────────────────────");
        
        try (Connection conn = DatabaseConfig.getConnection()) {
            DatabaseMetaData metaData = conn.getMetaData();
            
            // Obtener tablas del esquema público
            ResultSet tables = metaData.getTables(null, "public", "%", new String[]{"TABLE"});
            
            int tableCount = 0;
            while (tables.next()) {
                String tableName = tables.getString("TABLE_NAME");
                System.out.println("   ✓ " + tableName);
                tableCount++;
            }
            
            if (tableCount == 0) {
                System.out.println("   ⚠️  NO SE ENCONTRARON TABLAS");
                System.out.println("   💡 La base de datos está VACÍA o no se crearon las tablas");
            } else {
                System.out.println("\n   Total de tablas: " + tableCount);
                System.out.println("✅ Tablas listadas correctamente\n");
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error listando tablas");
            e.printStackTrace();
        }
    }
    
    // ═══════════════════════════════════════════════════════════════
    // MÉTODO 3: Verificar Datos en Tablas Principales
    // ═══════════════════════════════════════════════════════════════
    private static void verificarDatosTablas() {
        System.out.println("📊 [4/7] CONTEO DE REGISTROS POR TABLA:");
        System.out.println("─────────────────────────────────────────────────────");
        
        String[] tablas = {
            "usuarios",
            "categorias", 
            "productos",
            "mesas",
            "membresias",
            "ordenes",
            "orden_detalles",
            "pagos",
            "inventario_movimientos",
            "auditoria"
        };
        
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement()) {
            
            for (String tabla : tablas) {
                try {
                    String sql = "SELECT COUNT(*) as total FROM " + tabla;
                    ResultSet rs = stmt.executeQuery(sql);
                    
                    if (rs.next()) {
                        int count = rs.getInt("total");
                        String status = count > 0 ? "✅" : "⚠️ ";
                        System.out.printf("   %s %-25s: %d registros\n", status, tabla, count);
                    }
                    
                } catch (SQLException e) {
                    System.out.printf("   ❌ %-25s: Tabla no existe o error\n", tabla);
                }
            }
            
            System.out.println("\n✅ Verificación de datos completada\n");
            
        } catch (SQLException e) {
            System.err.println("❌ Error verificando datos");
            e.printStackTrace();
        }
    }
    
    // ═══════════════════════════════════════════════════════════════
    // MÉTODO 4: Verificar Usuario Admin
    // ═══════════════════════════════════════════════════════════════
    private static void verificarUsuarioAdmin() {
        System.out.println("👤 [5/7] VERIFICACIÓN DE USUARIO ADMIN:");
        System.out.println("─────────────────────────────────────────────────────");
        
        String sql = "SELECT id, username, nombre, email, rol, activo, fecha_creacion " +
                     "FROM usuarios WHERE username = 'admin'";
        
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            if (rs.next()) {
                System.out.println("   ✅ Usuario ADMIN encontrado:");
                System.out.println("      • ID: " + rs.getInt("id"));
                System.out.println("      • Username: " + rs.getString("username"));
                System.out.println("      • Nombre: " + rs.getString("nombre"));
                System.out.println("      • Email: " + rs.getString("email"));
                System.out.println("      • Rol: " + rs.getString("rol"));
                System.out.println("      • Activo: " + rs.getBoolean("activo"));
                System.out.println("      • Fecha Creación: " + rs.getTimestamp("fecha_creacion"));
                System.out.println("\n   🔑 Puedes usar: admin / admin123");
            } else {
                System.out.println("   ⚠️  Usuario ADMIN NO ENCONTRADO");
                System.out.println("   💡 Necesitas ejecutar: SetupUsuarios.java");
            }
            
            System.out.println("\n✅ Verificación de admin completada\n");
            
        } catch (SQLException e) {
            System.err.println("❌ Error verificando usuario admin");
            e.printStackTrace();
        }
    }
    
    // ═══════════════════════════════════════════════════════════════
    // MÉTODO 5: Verificar Categorías
    // ═══════════════════════════════════════════════════════════════
    private static void verificarCategorias() {
        System.out.println("📁 [6/7] CATEGORÍAS DISPONIBLES:");
        System.out.println("─────────────────────────────────────────────────────");
        
        String sql = "SELECT id, nombre, descripcion, activo FROM categorias ORDER BY id";
        
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            int count = 0;
            while (rs.next()) {
                count++;
                String activo = rs.getBoolean("activo") ? "✅" : "❌";
                System.out.printf("   %s [%d] %s - %s\n", 
                    activo,
                    rs.getInt("id"),
                    rs.getString("nombre"),
                    rs.getString("descripcion"));
            }
            
            if (count == 0) {
                System.out.println("   ⚠️  NO hay categorías");
                System.out.println("   💡 DatabaseConfig debería crearlas automáticamente");
            } else {
                System.out.println("\n   Total categorías: " + count);
            }
            
            System.out.println("\n✅ Verificación de categorías completada\n");
            
        } catch (SQLException e) {
            System.err.println("❌ Error verificando categorías");
            e.printStackTrace();
        }
    }
    
    // ═══════════════════════════════════════════════════════════════
    // MÉTODO 6: Verificar Productos
    // ═══════════════════════════════════════════════════════════════
    private static void verificarProductos() {
        System.out.println("📦 [7/7] PRODUCTOS DE PRUEBA:");
        System.out.println("─────────────────────────────────────────────────────");
        
        String sql = "SELECT id, codigo_barras, nombre, precio_venta, stock_actual, activo " +
                     "FROM productos ORDER BY id LIMIT 10";
        
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            int count = 0;
            while (rs.next()) {
                count++;
                String activo = rs.getBoolean("activo") ? "✅" : "❌";
                System.out.printf("   %s [%s] %s - $%.2f (Stock: %d)\n",
                    activo,
                    rs.getString("codigo_barras"),
                    rs.getString("nombre"),
                    rs.getBigDecimal("precio_venta"),
                    rs.getInt("stock_actual"));
            }
            
            if (count == 0) {
                System.out.println("   ⚠️  NO hay productos");
                System.out.println("   💡 DatabaseConfig debería crear productos de prueba");
            } else {
                System.out.println("\n   Total productos mostrados: " + count);
            }
            
            System.out.println("\n✅ Verificación de productos completada\n");
            
        } catch (SQLException e) {
            System.err.println("❌ Error verificando productos");
            e.printStackTrace();
        }
    }
    
    // ═══════════════════════════════════════════════════════════════
    // MÉTODO 7: Verificar Mesas
    // ═══════════════════════════════════════════════════════════════
    private static void verificarMesas() {
        System.out.println("🪑 [8/7] MESAS DISPONIBLES:");
        System.out.println("─────────────────────────────────────────────────────");
        
        String sql = "SELECT numero_mesa, ubicacion, capacidad, estado FROM mesas ORDER BY numero_mesa";
        
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            int count = 0;
            while (rs.next()) {
                count++;
                System.out.printf("   Mesa %s - %s (Cap: %d) - Estado: %s\n",
                    rs.getString("numero_mesa"),
                    rs.getString("ubicacion"),
                    rs.getInt("capacidad"),
                    rs.getString("estado"));
            }
            
            if (count == 0) {
                System.out.println("   ⚠️  NO hay mesas");
                System.out.println("   💡 DatabaseConfig debería crear mesas automáticamente");
            } else {
                System.out.println("\n   Total mesas: " + count);
            }
            
            System.out.println("\n✅ Verificación de mesas completada\n");
            
        } catch (SQLException e) {
            System.err.println("❌ Error verificando mesas");
            e.printStackTrace();
        }
    }
}