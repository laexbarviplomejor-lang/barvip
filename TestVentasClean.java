import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class TestVentasClean extends Application {
    public static void main(String[] args) {
        launch(args);
    }
    
    @Override
    public void start(Stage stage) throws Exception {
        System.out.println("=== PRUEBA DE CARGA VENTAS.FXML ===");
        
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/fxml/ventas.fxml"));
            System.out.println("EXITO! FXML cargado correctamente");
            
            Scene scene = new Scene(root, 800, 600);
            stage.setScene(scene);
            stage.setTitle("BAR VIP - Modulo Ventas (PRUEBA)");
            stage.show();
            
        } catch (Exception e) {
            System.err.println("ERROR:");
            e.printStackTrace();
            System.exit(1);
        }
    }
}