import org.mindrot.jbcrypt.BCrypt;

/**
 * Genera hash BCrypt para una contraseña
 */
public class GenerarHashPassword {
    public static void main(String[] args) {
        String password = "Admin!123";
        
        // Generar hash con BCrypt (12 rounds como en el sistema)
        String hash = BCrypt.hashpw(password, BCrypt.gensalt(12));
        
        System.out.println("===========================================");
        System.out.println("  GENERADOR DE HASH BCRYPT");
        System.out.println("===========================================");
        System.out.println();
        System.out.println("Contraseña: " + password);
        System.out.println("Hash BCrypt: " + hash);
        System.out.println("Longitud: " + hash.length() + " caracteres");
        System.out.println();
        
        // Verificar que el hash funciona
        boolean valido = BCrypt.checkpw(password, hash);
        System.out.println("Verificación: " + (valido ? "✓ VÁLIDO" : "✗ INVÁLIDO"));
        System.out.println();
        System.out.println("===========================================");
        System.out.println("  COMANDO SQL PARA ACTUALIZAR");
        System.out.println("===========================================");
        System.out.println();
        System.out.println("UPDATE usuarios SET password_hash = '" + hash + "' WHERE username = 'admin';");
        System.out.println();
    }
}
