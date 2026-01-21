package com.barvip.ventas;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;

public class TestConnection {
    public static void main(String[] args) {
        System.out.println("=== TEST DE CONEXION BARVIP ===");
        
        try {
            // 1. Cargar driver PostgreSQL
            Class.forName("org.postgresql.Driver");
            System.out.println("Driver PostgreSQL cargado");
            
            // 2. Pedir credenciales
            java.io.Console console = System.console();
            if (console == null) {
                System.out.println("Ejecuta desde linea de comandos (no IDE)");
                return;
            }
            
            System.out.print("Usuario PostgreSQL [postgres]: ");
            String user = console.readLine();
            if (user == null || user.trim().isEmpty()) {
                user = "postgres";
            }
            
            System.out.print("Password: ");
            char[] password = console.readPassword();
            
            // 3. Conectar
            String url = "jdbc:postgresql://localhost:5432/barvip";
            System.out.println("Conectando a: " + url);
            
            Connection conn = DriverManager.getConnection(url, user, new String(password));
            
            // Limpiar password de memoria
            java.util.Arrays.fill(password, ' ');
            
            // 4. Obtener informacion
            DatabaseMetaData meta = conn.getMetaData();
            System.out.println("\nCONEXION EXITOSA");
            System.out.println("Base de datos: " + meta.getDatabaseProductName());
            System.out.println("Version BD: " + meta.getDatabaseProductVersion());
            
            // 5. Listar TABLAS
            System.out.println("\nTABLAS EN LA BASE DE DATOS:");
            ResultSet tables = meta.getTables(null, null, "%", new String[]{"TABLE"});
            
            int tableCount = 0;
            while (tables.next()) {
                tableCount++;
                String tableName = tables.getString("TABLE_NAME");
                System.out.println("\n" + tableCount + ". TABLA: " + tableName);
                
                // Listar columnas
                ResultSet columns = meta.getColumns(null, null, tableName, null);
                int colCount = 0;
                while (columns.next()) {
                    colCount++;
                    String colName = columns.getString("COLUMN_NAME");
                    String colType = columns.getString("TYPE_NAME");
                    int colSize = columns.getInt("COLUMN_SIZE");
                    System.out.println("   " + colCount + ". " + colName + " | " + colType + "(" + colSize + ")");
                }
                System.out.println("   Total columnas: " + colCount);
            }
            
            System.out.println("\nTOTAL TABLAS: " + tableCount);
            
            // 6. Cerrar conexion
            conn.close();
            System.out.println("\nTEST COMPLETADO");
            
        } catch (ClassNotFoundException e) {
            System.out.println("ERROR: Driver PostgreSQL no encontrado");
        } catch (Exception e) {
            System.out.println("ERROR: " + e.getMessage());
            e.printStackTrace();
        }
    }
}