package com.barvip.ventas;

import java.sql.Connection;
import java.sql.DriverManager;

public class TestConnection {
    public static void main(String[] args) {
        try {
            // Este test usará las dependencias de Maven
            System.out.println("Test de conexión PostgreSQL");
            
            // Si Maven tiene la dependencia, esto debería funcionar
            Class.forName("org.postgresql.Driver");
            System.out.println("✅ Driver PostgreSQL cargado");
            
            // Intentar conexión (pedirá credenciales)
            java.io.Console console = System.console();
            if (console == null) {
                System.out.println("Por favor ejecuta desde consola: mvn exec:java -Dexec.mainClass='com.barvip.ventas.TestConnection'");
                return;
            }
            
            System.out.print("Usuario: ");
            String user = console.readLine();
            
            System.out.print("Password: ");
            char[] password = console.readPassword();
            
            String url = "jdbc:postgresql://localhost:5432/barvip";
            Connection conn = DriverManager.getConnection(url, user, new String(password));
            
            // Limpiar password
            java.util.Arrays.fill(password, ' ');
            
            System.out.println("✅ Conexión exitosa a: " + conn.getMetaData().getDatabaseProductName());
            conn.close();
            
        } catch (ClassNotFoundException e) {
            System.out.println("❌ Driver no encontrado");
            System.out.println("Agrega en pom.xml:");
            System.out.println("<dependency>");
            System.out.println("    <groupId>org.postgresql</groupId>");
            System.out.println("    <artifactId>postgresql</artifactId>");
            System.out.println("    <version>42.7.1</version>");
            System.out.println("</dependency>");
        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
        }
    }
}
