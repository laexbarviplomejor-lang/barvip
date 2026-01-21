package com.barvip.ventas;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * EJECUTAR TERMINAL 1 DIRECTAMENTE - MODO DE PRUEBA
 * 
 * Este archivo te permite probar Terminal 1 sin pasar por Login ni Dashboard
 * 
 * PARA EJECUTAR:
 * 1. Desde terminal: mvn javafx:run -Djavafx.mainClass=com.barvip.ventas.TestTerminal1
 * 2. Desde IDE: Run this file directly
 */
public class TestTerminal1 extends Application {
    private static final Logger logger = LoggerFactory.getLogger(TestTerminal1.class);
    
    @Override
    public void start(Stage primaryStage) {
        try {
            logger.info("🚀 Iniciando Terminal 1 en MODO DE PRUEBA");
            
            // Cargar FXML de Terminal 1
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/fxml/ventas/terminal1/terminal1.fxml")
            );
            
            Parent root = loader.load();
            
            // Configurar Scene
            Scene scene = new Scene(root, 1400, 900);
            
            // Cargar CSS si existe
            try {
                scene.getStylesheets().add(
                    getClass().getResource("/css/style.css").toExternalForm()
                );
            } catch (Exception e) {
                logger.warn("No se pudo cargar CSS: {}", e.getMessage());
            }
            
            // Configurar Stage
            primaryStage.setTitle("🖥️ TERMINAL 1 - BAR PRINCIPAL | BARVIP 2.0");
            primaryStage.setScene(scene);
            primaryStage.setMaximized(true); // Pantalla completa
            primaryStage.show();
            
            logger.info("✅ Terminal 1 cargado correctamente");
            logger.info("📊 Resolución de pantalla: {}x{}", 
                primaryStage.getWidth(), primaryStage.getHeight());
            
        } catch (Exception e) {
            logger.error("❌ ERROR CRÍTICO cargando Terminal 1: {}", e.getMessage(), e);
            e.printStackTrace();
            System.exit(1);
        }
    }
    
    @Override
    public void stop() {
        logger.info("🛑 Cerrando Terminal 1...");
        
        // Aquí puedes agregar lógica de cierre (cerrar sesión, etc.)
        
        logger.info("👋 Terminal 1 cerrado correctamente");
    }
    
    /**
     * MÉTODO MAIN - PUNTO DE ENTRADA
     */
    public static void main(String[] args) {
        System.out.println("════════════════════════════════════════════════════════");
        System.out.println("  🖥️  TERMINAL 1 - BAR PRINCIPAL");
        System.out.println("  📦  BARVIP 2.0 - Sistema Multiterminal");
        System.out.println("  🔧  MODO DE PRUEBA / DESARROLLO");
        System.out.println("════════════════════════════════════════════════════════");
        System.out.println();
        
        launch(args);
    }
}
