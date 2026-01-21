package com.barvip.ventas.config;

import java.sql.*;

public class SimpleVerifier {
    public static void main(String[] args) {
        System.out.println("=== VERIFICACION DE BASE DE DATOS BARVIP ===");
        
        try {
            // Intentar conexi?n
            Connection conn = DatabaseConfig.getConnection();
            System.out.println("1. Conexi?n: OK");
            
            // Obtener metadata
            DatabaseMetaData meta = conn.getMetaData();
            System.out.println("2. Database: " + meta.getDatabaseProductName());
            System.out.println("3. Version: " + meta.getDatabaseProductVersion());
            
            // Listar tablas
            System.out.println("\n4. Buscando tablas...");
            ResultSet tables = meta.getTables(null, null, "%", new String[]{"TABLE"});
            
            int count = 0;
            while (tables.next()) {
                count++;
                String tableName = tables.getString("TABLE_NAME");
                System.out.println("\n   Tabla " + count + ": " + tableName);
                
                // Mostrar columnas
                ResultSet cols = meta.getColumns(null, null, tableName, null);
                int colCount = 0;
                while (cols.next()) {
                    colCount++;
                    String colName = cols.getString("COLUMN_NAME");
                    String colType = cols.getString("TYPE_NAME");
                    int colSize = cols.getInt("COLUMN_SIZE");
                    System.out.println("      Col " + colCount + ": " + colName + " - " + colType + "(" + colSize + ")");
                }
                if (colCount == 0) {
                    System.out.println("      Sin columnas encontradas");
                }
            }
            
            if (count == 0) {
                System.out.println("   No se encontraron tablas");
            }
            
            conn.close();
            System.out.println("\n=== VERIFICACION COMPLETADA ===");
            
        } catch (Exception e) {
            System.out.println("ERROR: " + e.getClass().getName());
            System.out.println("Mensaje: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
