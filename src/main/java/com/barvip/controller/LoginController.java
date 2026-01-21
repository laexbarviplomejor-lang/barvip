package com.barvip.controller;

import com.barvip.dao.UsuarioDAO;
import com.barvip.model.Usuario;
import com.barvip.util.SessionManager;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URL;
import java.sql.SQLException;
import java.util.Optional;
import java.util.ResourceBundle;

public class LoginController implements Initializable {

    private UsuarioDAO usuarioDAO = new UsuarioDAO();
    private static final Logger logger = LoggerFactory.getLogger(LoginController.class);

    // CORRESPONDENCIA EXACTA CON FXML (fx:id)
    @FXML private TextField usernameField;      // fx:id="usernameField"
    @FXML private PasswordField passwordField;  // fx:id="passwordField"
    @FXML private Button loginButton;          // fx:id="loginButton"
    @FXML private Label errorLabel;            // fx:id="errorLabel"
    @FXML private ProgressIndicator loadingIndicator; // fx:id="loadingIndicator"

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        logger.info("Inicializando LoginController - MODO PRODUCCION");

        // Configurar eventos
        passwordField.setOnAction(this::handleLogin);
        loginButton.setOnAction(this::handleLogin);

        // UI inicial
        loadingIndicator.setVisible(false);
        errorLabel.setVisible(false);
        usernameField.requestFocus();

        // Auto-seleccionar texto
        usernameField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && !newVal.isEmpty()) {
                usernameField.selectAll();
            }
        });
    }

    @FXML
    private void handleLogin(ActionEvent event) {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        // Validaciones de produccion
        if (username.isEmpty() || password.isEmpty()) {
            showError("Usuario y contraseña son requeridos");
            return;
        }

        if (username.length() < 3) {
            showError("Usuario debe tener al menos 3 caracteres");
            return;
        }

        if (password.length() < 6) {
            showError("Contraseña debe tener al menos 6 caracteres");
            return;
        }

        try {
            // UI loading state
            setLoadingState(true);

            Optional<Usuario> usuarioOpt = usuarioDAO.autenticar(username, password);

            if (usuarioOpt.isPresent()) {
                Usuario usuario = usuarioOpt.get();

                // Verificar usuario activo
                if (!usuario.isActivo()) {
                    showError("Usuario desactivado. Contacte al administrador.");
                    setLoadingState(false);
                    return;
                }

                // Crear sesion - usar getIdAsLong() para compatibilidad
                SessionManager.Usuario usuarioSesion = new SessionManager.Usuario(
                    usuario.getIdAsLong(),
                    usuario.getNombre(),
                    usuario.getUsername(),
                    usuario.getRol().name()
                );

                SessionManager.setUsuarioActual(usuarioSesion);

                // Log de auditoria
                logger.info("LOGIN EXITOSO - Produccion: {} ({}), Rol: {}, ID: {}", 
                    usuario.getNombre(), 
                    usuario.getUsername(),
                    usuario.getRol(),
                    usuario.getId());

                // UI success
                showSuccess("Acceso autorizado. Redirigiendo...");

                // Limpiar datos sensibles
                passwordField.clear();
                
                // Abrir dashboard principal (esto cambiará la escena automáticamente)
                com.barvip.MainApp.mostrarDashboard();
                
            } else {
                // Log de intento fallido
                logger.warn("LOGIN FALLIDO - Credenciales incorrectas: {}", username);
                showError("Credenciales incorrectas. Verifique usuario y contraseña.");
                
                // UI feedback
                passwordField.clear();
                passwordField.requestFocus();
                setLoadingState(false);
            }

        } catch (SQLException e) {
            logger.error("ERROR BD LOGIN - Usuario: {}, Error: {}", username, e.getMessage(), e);
            showError("Error del sistema de autenticacion. Contacte soporte.");
            setLoadingState(false);
        } catch (Exception e) {
            logger.error("ERROR INESPERADO LOGIN - Usuario: {}, Error: {}", username, e.getMessage(), e);
            showError("Error inesperado. Intente nuevamente o contacte soporte.");
            setLoadingState(false);
        }
    }

    private void setLoadingState(boolean loading) {
        loadingIndicator.setVisible(loading);
        loginButton.setDisable(loading);
        usernameField.setDisable(loading);
        passwordField.setDisable(loading);
    }

    private void showError(String mensaje) {
        errorLabel.setText(mensaje);
        errorLabel.setStyle("-fx-text-fill: #d32f2f; -fx-font-weight: bold;");
        errorLabel.setVisible(true);
        
        // Efecto visual de error
        usernameField.setStyle("-fx-border-color: #d32f2f; -fx-border-width: 2px;");
        passwordField.setStyle("-fx-border-color: #d32f2f; -fx-border-width: 2px;");
        
        // Auto-limpiar estilos despues de 3 segundos
        new Thread(() -> {
            try {
                Thread.sleep(3000);
                javafx.application.Platform.runLater(() -> {
                    usernameField.setStyle("");
                    passwordField.setStyle("");
                });
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }).start();
    }

    private void showSuccess(String mensaje) {
        errorLabel.setText(mensaje);
        errorLabel.setStyle("-fx-text-fill: #388e3c; -fx-font-weight: bold;");
        errorLabel.setVisible(true);
    }
}