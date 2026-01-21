package com.barvip;

import org.mindrot.jbcrypt.BCrypt;

public class TestBCrypt {
    public static void main(String[] args) {
        // Generar un hash nuevo de "admin123"
        String hash = BCrypt.hashpw("admin123", BCrypt.gensalt());
        
        System.out.println("Nuevo hash BCrypt para 'admin123':");
        System.out.println(hash);
        System.out.println("Longitud: " + hash.length());
        
        // Verificar que funciona
        boolean check = BCrypt.checkpw("admin123", hash);
        System.out.println("Verificación exitosa: " + check);
    }
}