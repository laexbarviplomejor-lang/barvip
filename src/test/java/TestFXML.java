import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.stage.Stage;
import java.net.URL;

public class TestFXML extends Application {
    public static void main(String[] args) {
        System.out.println("=== PRUEBA DE CARGA FXML - MÃ“DULO VENTAS ===");
        
        try {
            // 1. Verificar que el archivo existe
            URL fxmlUrl = TestFXML.class.getResource("/fxml/ventas.fxml");
            if (fxmlUrl == null) {
                System.err.println("ERROR: No se encuentra /fxml/ventas.fxml");
                System.exit(1);
            }
            System.out.println("âœ“ Archivo FXML encontrado: " + fxmlUrl);
            
            // 2. Intentar cargar el FXML
            System.out.println("Intentando cargar FXML...");
            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            
            // 3. Cargar y verificar
            Parent root = loader.load();
            System.out.println("âœ“ Â¡Ã‰XITO! FXML cargado correctamente");
            System.out.println("âœ“ Controller: " + loader.getController().getClass().getName());
            
            // 4. Verificar elementos crÃ­ticos
            Object controller = loader.getController();
            java.lang.reflect.Field[] fields = controller.getClass().getDeclaredFields();
            int fxmlFields = 0;
            for (java.lang.reflect.Field f : fields) {
                if (f.isAnnotationPresent(javafx.fxml.FXML.class)) {
                    fxmlFields++;
                }
            }
            System.out.println("âœ“ Campos @FXML en controller: " + fxmlFields);
            
            System.exit(0);
            
        } catch (Exception e) {
            System.err.println("âœ— ERROR durante la carga del FXML:");
            e.printStackTrace();
            System.exit(1);
        }
    }
    
    @Override
    public void start(Stage stage) {
        // No necesitamos mostrar la venta para esta prueba
    }
}
