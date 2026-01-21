import org.mindrot.jbcrypt.BCrypt;

public class TestBCrypt {
    public static void main(String[] args) {
        String hash = "$2a$10$ABCDEFGHIJKLMNOPQRSTUV./a1b2c3d4e5f6g7h8i9j0k1l2m3n4o5p6";
        String password = "admin123";
        
        System.out.println("Hash: " + hash);
        System.out.println("Hash length: " + hash.length());
        System.out.println("Password: " + password);
        
        boolean result = BCrypt.checkpw(password, hash);
        System.out.println("BCrypt.checkpw result: " + result);
        
        // Genera uno nuevo
        String newHash = BCrypt.hashpw("admin123", BCrypt.gensalt());
        System.out.println("\nNew hash: " + newHash);
        System.out.println("New hash length: " + newHash.length());
    }
}