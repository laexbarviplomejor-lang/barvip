package com.barvip.ventas.pos;

import com.barvip.model.venta.Orden;
import com.barvip.model.venta.OrdenDetalle;
import com.barvip.service.venta.VentaService;
import com.barvip.ventas.core.TerminalManager;
import com.barvip.ventas.core.TerminalSession;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class OrdenPosController {

    private static final Logger logger = LoggerFactory.getLogger(OrdenPosController.class);

    @FXML private TableView<Map<String,Object>> tablaProductos;
    @FXML private TextField txtTotal;
    @FXML private Button btnConfirmar;

    private final VentaService ventaService = new VentaService();
    private final TerminalManager terminalManager = TerminalManager.getInstance();

    @FXML
    public void initialize() {
        btnConfirmar.setOnAction(e -> confirmarOrden());
    }

    private void confirmarOrden() {
        try {
            if (tablaProductos.getItems().isEmpty()) {
                mostrarError("No hay productos", "Debe agregar productos a la orden");
                return;
            }

            TerminalSession session = terminalManager.obtenerSesion("T1");
            Long usuarioId = null;

Object raw = session.getUsuarioId();

if (raw instanceof Integer) {
    usuarioId = ((Integer) raw).longValue();
} else if (raw instanceof Long) {
    usuarioId = (Long) raw;
} else {
    usuarioId = Long.parseLong(raw.toString());
}


            List<OrdenDetalle> detalles = new ArrayList<>();

            for (Map<String,Object> p : tablaProductos.getItems()) {

                OrdenDetalle d = new OrdenDetalle();

                // --------- 🔥 CORRECCIÓN IMPORTANTE ---------
                Object rawId = p.get("id");
                Long productoId;

                if (rawId instanceof Integer) {
                    productoId = ((Integer) rawId).longValue();
                } else if (rawId instanceof Long) {
                    productoId = (Long) rawId;
                } else {
                    productoId = Long.parseLong(rawId.toString());
                }

                d.setProductoId(productoId);
                // ---------------------------------------------

                BigDecimal precio = new BigDecimal(p.get("precio").toString());
                d.setCantidad(BigDecimal.ONE);
                d.setPrecioUnitario(precio);
                d.setSubtotal(precio);

                detalles.add(d);
            }

            Orden orden = new Orden();
            orden.setEstado(Orden.ESTADO_PENDIENTE);
            orden.setMesaId(null);

            Orden creada = ventaService.crearOrdenCompleta(orden, detalles, usuarioId);

            mostrarExito("Orden creada",
                    "Número de orden: " + creada.getNumeroOrden() +
                            "\nTotal: $" + creada.getTotal());
        } catch (SQLException ex) {
            logger.error("Error BD", ex);
            mostrarError("Base de datos", ex.getMessage());
        } catch (Exception ex) {
            logger.error("Error general", ex);
            mostrarError("Error", ex.getMessage());
        }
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
