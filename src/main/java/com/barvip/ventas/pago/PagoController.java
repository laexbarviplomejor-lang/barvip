package com.barvip.ventas.pago;

import com.barvip.ventas.core.TerminalManager;
import com.barvip.ventas.core.TerminalSession;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;

public class PagoController {

    private static final Logger logger = LoggerFactory.getLogger(PagoController.class);

    @FXML private TextField txtTotal;
    @FXML private TextField txtEfectivo;
    @FXML private TextField txtTarjeta;
    @FXML private TextField txtOtros;
    @FXML private Button btnConfirmar;

    private final TerminalManager terminalManager = TerminalManager.getInstance();

    @FXML
    public void initialize() {
        btnConfirmar.setOnAction(e -> procesarPago());
    }

    private void procesarPago() {
        try {
            BigDecimal total = parse(txtTotal.getText());
            BigDecimal efectivo = parse(txtEfectivo.getText());
            BigDecimal tarjeta = parse(txtTarjeta.getText());
            BigDecimal otros = parse(txtOtros.getText());

            BigDecimal pagado = efectivo.add(tarjeta).add(otros);

            if (pagado.compareTo(total) < 0) {
                mostrarError("Pago insuficiente", "El monto recibido es menor al total");
                return;
            }

            BigDecimal cambio = pagado.subtract(total);

            // recuperar usuario caja
            TerminalSession session = terminalManager.obtenerSesion("T1");

            logger.info("💰 Pago recibido usuario={} total={} efectivo={} tarjeta={} otros={} cambio={}",
                    session.getUsuarioId(), total, efectivo, tarjeta, otros, cambio);

            mostrarExito("Pago registrado",
                    "Total pagado: $" + pagado +
                            "\nCambio: $" + cambio);

        } catch (Exception e) {
            logger.error("Error procesando pago", e);
            mostrarError("Error", e.getMessage());
        }
    }

    private BigDecimal parse(String v) {
        if (v == null || v.trim().isEmpty()) return BigDecimal.ZERO;
        return new BigDecimal(v.trim());
    }

    private void mostrarError(String t, String m) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setTitle(t);
        a.setHeaderText(null);
        a.setContentText(m);
        a.showAndWait();
    }

    private void mostrarExito(String t, String m) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle(t);
        a.setHeaderText(null);
        a.setContentText(m);
        a.showAndWait();
    }
}
