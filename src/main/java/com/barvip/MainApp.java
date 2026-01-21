package com.barvip;

import com.barvip.config.DatabaseConfig;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MainApp extends Application {
    private static final Logger logger = LoggerFactory.getLogger(MainApp.class);
    private static Stage primaryStage;
    
    public static void main(String[] args) {
        launch(args);
    }
    
    @Override
    public void start(Stage stage) {
        try {
            primaryStage = stage;
            
            DatabaseConfig.initialize();
            
            mostrarLogin();
            
            primaryStage.setTitle("Bar VIP - Sistema de Gestión");
            primaryStage.setOnCloseRequest(event -> cerrarAplicacion());
            primaryStage.show();
            
            logger.info("Aplicación iniciada correctamente");
            
        } catch (Exception e) {
            logger.error("Error al iniciar la aplicación", e);
            System.exit(1);
        }
    }
    
    public static void mostrarLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(
                MainApp.class.getResource("/fxml/login.fxml"));
            Scene scene = new Scene(loader.load(), 400, 500);
            scene.getStylesheets().add(
                MainApp.class.getResource("/css/style.css").toExternalForm());
            
            primaryStage.setScene(scene);
            primaryStage.setTitle("Bar VIP - Iniciar Sesión");
            primaryStage.setResizable(false);
            primaryStage.centerOnScreen();
            
            logger.info("Pantalla de login mostrada");
            
        } catch (Exception e) {
            logger.error("Error al mostrar pantalla de login", e);
            e.printStackTrace();
        }
    }
    
    public static void mostrarDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(
                MainApp.class.getResource("/fxml/dashboard.fxml"));
            Scene scene = new Scene(loader.load(), 1200, 800);
            scene.getStylesheets().add(
                MainApp.class.getResource("/css/style.css").toExternalForm());
            
            primaryStage.setScene(scene);
            primaryStage.setTitle("Bar VIP - Sistema de Gestión");
            primaryStage.setMaximized(true);
            primaryStage.setResizable(true);
            primaryStage.centerOnScreen();
            
            logger.info("Dashboard mostrado correctamente");
            
        } catch (Exception e) {
            logger.error("Error al mostrar dashboard", e);
            e.printStackTrace();
        }
    }
    
    public static Stage getPrimaryStage() {
        return primaryStage;
    }
    
    private void cerrarAplicacion() {
        logger.info("Cerrando aplicación...");
        DatabaseConfig.shutdown();
        System.exit(0);
    }
}