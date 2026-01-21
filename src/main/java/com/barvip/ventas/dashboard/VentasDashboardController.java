package com.barvip.ventas.dashboard;

import com.barvip.ventas.core.TerminalManager;
import com.barvip.ventas.core.TerminalSession;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ResourceBundle;
import java.util.Timer;
import java.util.TimerTask;

/**
 * DASHBOARD PRINCIPAL DEL MÓDULO DE VENTAS
 */
public class VentasDashboardController implements Initializable {

    private static final Logger logger = LoggerFactory.getLogger(VentasDashboardController.class);
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");

    // -------- UI --------
    @FXML private Label lblVentasHoy;
    @FXML private Label lblOrdenesHoy;
    @FXML private Label lblPromedioVenta;
    @FXML private Label lblOrdenesPendientes;

    @FXML private Label lblTerminal1Estado;
    @FXML private Label lblTerminal2Estado;
    @FXML private Label lblTerminal3Estado;

    @FXML private Label lblTerminal1Usuario;
    @FXML private Label lblTerminal2Usuario;
    @FXML private Label lblTerminal3Usuario;

    @FXML private Button btnTerminal1;
    @FXML private Button btnTerminal2;
    @FXML private Button btnTerminal3;
    @FXML private Button btnCaja;
    @FXML private Button btnCocina;

    @FXML private Label lblUsuarioActual;
    @FXML private Label lblHoraActual;

    @FXML private GridPane gridTerminales;

    // -------- VARIABLES --------
    private Timer actualizadorTimer;
    private TerminalManager terminalManager;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        logger.info("Inicializando Dashboard Ventas...");

        try {
            terminalManager = TerminalManager.getInstance();

            configurarUI();
            cargarEstadisticas();
            actualizarEstadosTerminales();
            iniciarActualizadorAutomatico();

            logger.info("✅ Dashboard Ventas Listo");

        } catch (Exception e) {
            logger.error("❌ Error inicializando Dashboard: {}", e.getMessage(), e);
            mostrarError("Error de Inicialización", "No se pudo cargar el dashboard");
        }
    }

    private void configurarUI() {
        actualizarHora();

        if (btnTerminal1 != null)
            btnTerminal1.setOnAction(e -> abrirTerminal("T1", "Terminal 1 - Bar Principal",
                    "/fxml/ventas/terminal1/terminal1.fxml"));

        if (btnTerminal2 != null)
            btnTerminal2.setOnAction(e -> abrirTerminal("T2", "Terminal 2 - Restaurante",
                    "/fxml/ventas/terminal2/terminal2.fxml"));

        if (btnTerminal3 != null)
            btnTerminal3.setOnAction(e -> abrirTerminal("T3", "Terminal 3 - Delivery",
                    "/fxml/ventas/terminal3/terminal3.fxml"));

        if (btnCaja != null)
            btnCaja.setOnAction(e -> abrirCaja());

        if (btnCocina != null)
            btnCocina.setOnAction(e -> abrirCocina());
    }

    // ---------- ESTADÍSTICAS ----------
    private void cargarEstadisticas() {
        try {
            lblVentasHoy.setText("$0.00");
            lblOrdenesHoy.setText("0");
            lblPromedioVenta.setText("$0.00");
            lblOrdenesPendientes.setText("0");

        } catch (Exception e) {
            logger.error("Error cargando estadísticas: {}", e.getMessage());
        }
    }

    // ---------- TERMINALES ----------
    private void actualizarEstadosTerminales() {
        actualizarEstadoTerminal("T1", lblTerminal1Estado, lblTerminal1Usuario, btnTerminal1);
        actualizarEstadoTerminal("T2", lblTerminal2Estado, lblTerminal2Usuario, btnTerminal2);
        actualizarEstadoTerminal("T3", lblTerminal3Estado, lblTerminal3Usuario, btnTerminal3);
    }

    private void actualizarEstadoTerminal(
            String terminalId,
            Label lblEstado,
            Label lblUsuario,
            Button btnTerminal) {

        try {
            TerminalSession session = null;

            try {
                session = terminalManager.obtenerSesion(terminalId);
            } catch (Exception ignored) {
            }

            if (session != null) {

                if (lblEstado != null) {
                    lblEstado.setText(getEstadoTexto(session.getEstado()));
                    lblEstado.setStyle("-fx-text-fill:" + getEstadoColor(session.getEstado()) +
                            "; -fx-font-weight: bold;");
                }

                if (lblUsuario != null)
                    lblUsuario.setText("Usuario ID: " + session.getUsuarioId());

                if (btnTerminal != null) {
                    if (session.getEstado() == TerminalSession.EstadoTerminal.ACTIVA) {
                        btnTerminal.setStyle("-fx-background-color:#f39c12;");
                        btnTerminal.setText("🔄 Retomar Sesión");
                    } else {
                        btnTerminal.setStyle("-fx-background-color:#27ae60;");
                        btnTerminal.setText("▶️ Iniciar");
                    }
                }

            } else {
                if (lblEstado != null) {
                    lblEstado.setText("⚪ DISPONIBLE");
                    lblEstado.setStyle("-fx-text-fill:#95a5a6;");
                }

                if (lblUsuario != null)
                    lblUsuario.setText("Sin usuario asignado");

                if (btnTerminal != null) {
                    btnTerminal.setStyle("-fx-background-color:#27ae60;");
                    btnTerminal.setText("▶️ Iniciar");
                }
            }

        } catch (Exception e) {
            logger.error("Error estado terminal {}: {}", terminalId, e.getMessage());
        }
    }

    private String getEstadoTexto(TerminalSession.EstadoTerminal estado) {
        switch (estado) {
            case ACTIVA: return "🟢 ACTIVA";
            case PAUSADA: return "🟡 PAUSADA";
            case CERRADA: return "🔴 CERRADA";
            case OFFLINE: return "⚫ OFFLINE";
            case SINCRONIZANDO: return "🔄 SYNC";
            case ERROR: return "❌ ERROR";
            default: return "⚪ DESCONOCIDO";
        }
    }

    private String getEstadoColor(TerminalSession.EstadoTerminal estado) {
        switch (estado) {
            case ACTIVA: return "#2ecc71";
            case PAUSADA: return "#f1c40f";
            case CERRADA: return "#e74c3c";
            case OFFLINE: return "#34495e";
            case SINCRONIZANDO: return "#3498db";
            case ERROR: return "#c0392b";
            default: return "#95a5a6";
        }
    }

    // ---------- AUTO UPDATE ----------
    private void actualizarHora() {
        if (lblHoraActual != null)
            lblHoraActual.setText(LocalDateTime.now().format(TIME_FORMATTER));
    }

    private void iniciarActualizadorAutomatico() {
        actualizadorTimer = new Timer(true);

        actualizadorTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                Platform.runLater(() -> {
                    actualizarHora();
                    actualizarEstadosTerminales();
                });
            }
        }, 0, 5000);
    }

    // ---------- ACCIONES ----------
    private void abrirTerminal(String terminalId, String titulo, String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle(titulo);
            stage.setScene(new Scene(root));
            stage.setMaximized(true);
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();

            actualizarEstadosTerminales();
            cargarEstadisticas();

        } catch (IOException e) {
            logger.error("Error abriendo terminal {}: {}", terminalId, e.getMessage());
            mostrarError("Error", "No se pudo abrir la terminal");
        }
    }

    @FXML
    private void abrirCaja() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/ventas/caja/caja.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Caja - Arqueo y Cierre");
            stage.setScene(new Scene(root));
            stage.setMaximized(true);
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();

            cargarEstadisticas();

        } catch (IOException e) {
            logger.error("Error abriendo Caja: {}", e.getMessage());
            mostrarError("Error", "No se pudo abrir Caja");
        }
    }

    @FXML
    private void abrirCocina() {
        try {
            FXMLLoader loader =
                    new FXMLLoader(getClass().getResource("/fxml/ventas/preparacion/cocina.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Cocina - Preparación");
            stage.setScene(new Scene(root));
            stage.setMaximized(true);
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();

        } catch (IOException e) {
            logger.error("Error abriendo Cocina: {}", e.getMessage());
            mostrarError("Error", "No se pudo abrir Cocina");
        }
    }

    // ---------- UTILIDADES ----------
    private void mostrarError(String titulo, String mensaje) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setTitle(titulo);
        a.setHeaderText(null);
        a.setContentText(mensaje);
        a.showAndWait();
    }

    private void mostrarExito(String titulo, String mensaje) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle(titulo);
        a.setHeaderText(null);
        a.setContentText(mensaje);
        a.showAndWait();
    }

    public void detenerActualizador() {
        if (actualizadorTimer != null)
            actualizadorTimer.cancel();
    }
    
    /**
     * Actualizar dashboard manualmente
     */
    @FXML
    private void actualizarDashboard() {
        logger.info("Actualizando dashboard manualmente...");
        actualizarHora();
        actualizarEstadosTerminales();
        cargarEstadisticas();
        mostrarExito("Dashboard Actualizado", "Información actualizada correctamente");
    }
    
    /**
     * Ver reportes de ventas
     */
    @FXML
    private void verReporteVentas() {
        // TODO: Implementar módulo de reportes
        mostrarInfo("Reportes", "El módulo de reportes está en desarrollo.\nEstará disponible próximamente.");
    }
    
    /**
     * Mostrar mensaje informativo
     */
    private void mostrarInfo(String titulo, String mensaje) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle(titulo);
        a.setHeaderText(null);
        a.setContentText(mensaje);
        a.showAndWait();
    }
}
