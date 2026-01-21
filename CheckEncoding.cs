using System;
using System.IO;
using System.Text;

public class CheckEncoding {
    public static void Main(string[] args) {
        string filePath = @"C:\BARVIP\src\main\resources\fxml\ventas.fxml";
        
        Console.WriteLine("=== ANALISIS DE ENCODING ===");
        Console.WriteLine("Archivo: " + filePath);
        
        if (!File.Exists(filePath)) {
            Console.WriteLine("? Archivo no existe");
            return;
        }
        
        byte[] bytes = File.ReadAllBytes(filePath);
        Console.WriteLine("Tama?o: " + bytes.Length + " bytes");
        
        // Verificar BOM
        if (bytes.Length >= 3 && bytes[0] == 0xEF && bytes[1] == 0xBB && bytes[2] == 0xBF) {
            Console.WriteLine("? TIENE BOM (EF BB BF)");
        } else {
            Console.WriteLine("? Sin BOM");
        }
        
        // Mostrar primeros bytes
        Console.WriteLine("\nPrimeros 20 bytes (hex):");
        for (int i = 0; i < Math.Min(20, bytes.Length); i++) {
            Console.Write(bytes[i].ToString("X2") + " ");
        }
        
        Console.WriteLine("\n\nPrimeros 20 bytes (ASCII):");
        for (int i = 0; i < Math.Min(20, bytes.Length); i++) {
            if (bytes[i] >= 32 && bytes[i] <= 126) {
                Console.Write((char)bytes[i] + " ");
            } else {
                Console.Write(". ");
            }
        }
        
        Console.WriteLine("\n\nPrimeras lineas como texto:");
        try {
            string content = File.ReadAllText(filePath, Encoding.UTF8);
            string[] lines = content.Split('\n');
            for (int i = 0; i < Math.Min(5, lines.Length); i++) {
                Console.WriteLine("[" + i + "] " + lines[i].Trim());
            }
        } catch (Exception ex) {
            Console.WriteLine("Error leyendo como UTF-8: " + ex.Message);
        }
    }
}
