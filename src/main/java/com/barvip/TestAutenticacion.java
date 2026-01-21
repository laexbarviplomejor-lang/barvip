package com.barvip;

import com.barvip.config.DatabaseConfig;
import com.barvip.model.Usuario;
import com.barvip.service.AutenticacionService;

import java.util.Optional;

/**
 * Test de autenticación PARA PRODUCCIÓN
 * - Solo prueba funcionalidad básica
 * - No modifica datos
 * - Logging apropiado para diagnóstico
 */
public class TestAutenticacion {

    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("TEST DE AUTENTICACIÓN - BARVIP PRODUCCIÓN");
        System.out.println("========================================\n");

        boolean testExitoso = true;
        
        try {
            // 1. Inicializar BD
            System.out.println("[1/3] Inicializando base de datos...");
            DatabaseConfig.initialize();
            System.out.println("✅ Base de datos inicializada\n");

            AutenticacionService authService = new AutenticacionService();

            // 2. Test autenticación exitosa (si existe admin)
            System.out.println("[2/3] Probando autenticación...");
            System.out.println("Usuario: admin");
            System.out.println("Password: admin123");
            
            Optional<Usuario> resultado = authService.autenticar("admin", "admin123");

            if (resultado.isPresent()) {
                Usuario usuario = resultado.get();
                System.out.println("\n✅ AUTENTICACIÓN EXITOSA");
                System.out.println("   ID: " + usuario.getId());
                System.out.println("   Usuario: " + usuario.getUsername());
                System.out.println("   Nombre: " + usuario.getNombre());
                System.out.println("   Rol: " + usuario.getRol().name());
                System.out.println("   Activo: " + usuario.isActivo());
            } else {
                System.out.println("\n⚠️  Autenticación fallida (admin puede no existir)");
                System.out.println("   Esto es NORMAL si no hay usuario 'admin' en la BD");
                testExitoso = false; // No es error crítico
            }

            // 3. Test autenticación fallida
            System.out.println("\n[3/3] Probando autenticación con credenciales inválidas...");
            Optional<Usuario> resultadoFallo = authService.autenticar("usuario_inexistente", "password_falso");
            
            if (!resultadoFallo.isPresent()) {
                System.out.println("✅ Autenticación rechazada correctamente (comportamiento esperado)");
            } else {
                System.out.println("❌ ERROR: Autenticación aceptó credenciales falsas");
                testExitoso = false;
            }

        } catch (Exception e) {
            System.err.println("\n❌ ERROR CRÍTICO DURANTE EL TEST:");
            e.printStackTrace();
            testExitoso = false;
        }

        // RESUMEN
        System.out.println("\n" + "=".repeat(40));
        if (testExitoso) {
            System.out.println("✅ TEST COMPLETADO EXITOSAMENTE");
            System.out.println("Sistema listo para producción");
        } else {
            System.out.println("⚠️  TEST CON OBSERVACIONES");
            System.out.println("Revisar configuración de base de datos");
        }
        System.out.println("=".repeat(40));
        
        // Código de salida para scripts automatizados
        System.exit(testExitoso ? 0 : 1);
    }
}