package com.barvip.ventas.caja;

import com.barvip.ventas.core.TerminalManager;
import com.barvip.ventas.core.TerminalSession;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Timer;
import java.util.TimerTask;

public class CajaController {

    @FXML
    private Label lblTerminal;

    @FXML
    private Label lblUsuarioCaja;

    @FXML
    private Label lblEstadoCaja;

    @FXML
    private Label lblHora;

    @FXML
    private Button btnAbrirCaja;

    @FXML
    private Button btnCerrarCaja;

    private Timer actualizadorTimer;

    private final TerminalManager terminalManager = TerminalManager.getInstance();

    private String terminalId = "CAJA-01";

    @FXML
    public void initialize() {
        iniciarActualizadorAutomatico();
        cargarDatosTerminal();
    }

    private void iniciarActualizadorAutomatico() {
        actualizadorTimer = new Timer(true);
        actualizadorTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                Platform.runLater(() -> actualizarHora());
            }
        }, 0, 1000);
    }

    private void actualizarHora() {
        lblHora.setText(LocalDateTime.now().toString());
    }

    /**
     * ===============================
     *   CARGAR DATOS DE LA TERMINAL
     * ===============================
     */
    private void cargarDatosTerminal() {

        lblTerminal.setText(terminalId);

        TerminalSession session = null;

        try {
            session = terminalManager.obtenerSesion(terminalId);
        } catch (Exception e) {
            session = null;
        }

        if (session != null) {

            lblUsuarioCaja.setText("Usuario: " + session.getUsuarioId());
            lblEstadoCaja.setText("ACTIVA");

            btnAbrirCaja.setDisable(true);
            btnCerrarCaja.setDisable(false);

        } else {

            lblUsuarioCaja.setText("Sin sesión");
            lblEstadoCaja.setText("CERRADA");

            btnAbrirCaja.setDisable(false);
            btnCerrarCaja.setDisable(true);
        }
    }

    /**
     * ===================================
     *   ABRIR CAJA / INICIAR SESIÓN
     * ===================================
     */
    @FXML
    private void abrirCaja() {

        try {

            TerminalSession session = terminalManager.iniciarSesion(terminalId, 1);

            session.setFondoInicialCaja(0.0);
            session.setFondoActualCaja(0.0);

            mostrarExito("Caja abierta", "Sesión iniciada exitosamente");

            cargarDatosTerminal();

        } catch (Exception e) {
            mostrarError("Error al abrir caja", e.getMessage());
        }
    }

    /**
     * ===================================
     *   CERRAR CAJA / TERMINAR SESIÓN
     * ===================================
     */
    @FXML
    private void cerrarCaja() {

        try {

            terminalManager.cerrarSesion(terminalId);

            mostrarExito("Caja cerrada", "Sesión finalizada correctamente");

            cargarDatosTerminal();

        } catch (Exception e) {
            mostrarError("Error al cerrar caja", e.getMessage());
        }
    }

    /**
     * ============================================================
     *  MÉTODOS AUXILIARES - NO ELIMINAN NINGUNA FUNCIONALIDAD
     * ============================================================
     */

    private void mostrarError(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    private void mostrarExito(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    private BigDecimal parseBigDecimal(String value) {
        if (value == null || value.trim().isEmpty()) {
            return BigDecimal.ZERO;
        }
        try {
            return new BigDecimal(value.trim());
        } catch (Exception e) {
            return BigDecimal.ZERO;
        }
    }
}
