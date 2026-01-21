package com.barvip.ventas.terminal;

import com.barvip.service.MembresiaService;
import com.barvip.model.Membresia;
import com.barvip.model.Producto;
import com.barvip.ventas.shared.CarritoService;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * CONTROLADOR PARA TERMINAL 3 - DELIVERY Y PARA LLEVAR
 * Especializado en órdenes para delivery y take-away
 * 
 * @author BARVIP System
 * @version 2.0
 */
public class Terminal3Controller extends TerminalBaseController {
    private static final Logger logger = LoggerFactory.getLogger(Terminal3Controller.class);
    
    // SERVICIOS
    private final MembresiaService membresiaService;
    
    // Tabla de carrito
    @FXML private TableView<CarritoItem> tblCarrito;
    @FXML private TableColumn<CarritoItem, String> colProducto;
    @FXML private TableColumn<CarritoItem, Integer> colCantidad;
    @FXML private TableColumn<CarritoItem, BigDecimal> colPrecio;
    @FXML private TableColumn<CarritoItem, BigDecimal> colSubtotal;
    
    // Campos adicionales para delivery
    @FXML private TextField txtDireccionEntrega;
    @FXML private TextField txtReferencias;
    @FXML private ComboBox<String> cbZonaEntrega;
    @FXML private TextField txtCostoEnvio;
    
    // Constructor
    public Terminal3Controller() {
        this.membresiaService = new MembresiaService();
        this.terminalId = "T3";
        this.terminalNombre = "Delivery";
        this.usuarioId = 1;
    }
    
    @Override
    protected void cargarDatosIniciales() {
        logger.info("Cargando datos para Terminal 3 - Delivery");
        
        try {
            configurarTablaCarrito();
            cargarZonasEntrega();
            cargarMembresiasRealesDesdeBD();
            actualizarTotalesUI();
            
            // Para delivery, siempre es "Para llevar"
            if (cbMesa != null) {
                cbMesa.getItems().clear();
                cbMesa.getItems().add("Para llevar / Delivery");
                cbMesa.getSelectionModel().select(0);
                cbMesa.setDisable(true); // No se puede cambiar
            }
            
            logger.info("✅ Datos cargados para Terminal 3");
            
        } catch (Exception e) {
            logger.error("❌ Error cargando datos: {}", e.getMessage(), e);
            mostrarError("Error de Conexión", e.getMessage());
        }
    }
    
    /**
     * Cargar zonas de entrega disponibles
     */
    private void cargarZonasEntrega() {
        if (cbZonaEntrega != null) {
            cbZonaEntrega.getItems().addAll(
                "Centro ($2.00)",
                "Santa Elena ($3.00)",
                "Escalón ($3.50)",
                "San Benito ($4.00)",
                "Zona Rosa ($4.50)",
                "Fuera de zona ($5.00)"
            );
            
            cbZonaEntrega.setOnAction(e -> calcularCostoEnvio());
        }
    }
    
    /**
     * Calcular costo de envío según zona
     */
    private void calcularCostoEnvio() {
        if (cbZonaEntrega != null && txtCostoEnvio != null) {
            String zona = cbZonaEntrega.getValue();
            if (zona != null) {
                // Extraer costo de la zona
                String costoStr = zona.substring(zona.indexOf("$") + 1, zona.indexOf(")"));
                txtCostoEnvio.setText(costoStr);
                actualizarTotalesConEnvio();
            }
        }
    }
    
    /**
     * Actualizar totales incluyendo costo de envío
     */
    private void actualizarTotalesConEnvio() {
        actualizarTotalesUI();
        
        // Agregar costo de envío al total
        if (txtCostoEnvio != null && !txtCostoEnvio.getText().isEmpty()) {
            try {
                double costoEnvio = Double.parseDouble(txtCostoEnvio.getText());
                
                if (lblTotal != null) {
                    String totalActual = lblTotal.getText().replace("$", "");
                    double total = Double.parseDouble(totalActual);
                    lblTotal.setText(String.format("$%.2f", total + costoEnvio));
                }
            } catch (NumberFormatException e) {
                logger.warn("Error parseando costo de envío");
            }
        }
    }
    
    /**
     * Cargar membresías activas
     */
    private void cargarMembresiasRealesDesdeBD() {
        try {
            if (cbMembresia != null) {
                cbMembresia.getItems().clear();
                cbMembresia.getItems().add("Sin membresía");
                
                List<Membresia> membresiasActivas = membresiaService.listarActivas();
                
                for (Membresia membresia : membresiasActivas) {
                    String item = String.format("%s - %s (%s)", 
                        membresia.getCodigoQR(),
                        membresia.getNombreCompleto(),
                        membresia.getTipoMembresia());
                    cbMembresia.getItems().add(item);
                }
                
                logger.info("✅ {} membresías cargadas", membresiasActivas.size());
            }
        } catch (SQLException e) {
            logger.error("❌ Error cargando membresías: {}", e.getMessage());
        }
    }
    
    /**
     * Configurar tabla del carrito
     */
    private void configurarTablaCarrito() {
        if (tblCarrito == null) return;
        
        colProducto.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(cellData.getValue().getNombre()));
        colCantidad.setCellValueFactory(new PropertyValueFactory<>("cantidad"));
        colPrecio.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleObjectProperty<>(cellData.getValue().getPrecioUnitario()));
        colSubtotal.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleObjectProperty<>(cellData.getValue().getSubtotal()));
        
        colPrecio.setCellFactory(column -> new TableCell<CarritoItem, BigDecimal>() {
            @Override
            protected void updateItem(BigDecimal precio, boolean empty) {
                super.updateItem(precio, empty);
                setText(empty || precio == null ? null : String.format("$%.2f", precio));
                if (!empty) setStyle("-fx-alignment: CENTER-RIGHT;");
            }
        });
        
        colSubtotal.setCellFactory(column -> new TableCell<CarritoItem, BigDecimal>() {
            @Override
            protected void updateItem(BigDecimal subtotal, boolean empty) {
                super.updateItem(subtotal, empty);
                setText(empty || subtotal == null ? null : String.format("$%.2f", subtotal));
                if (!empty) setStyle("-fx-alignment: CENTER-RIGHT;");
            }
        });
        
        tblCarrito.setRowFactory(tv -> {
            TableRow<CarritoItem> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    eliminarItemSeleccionado();
                }
            });
            return row;
        });
        
        actualizarTablaCarrito();
    }
    
    /**
     * Actualizar tabla del carrito
     */
    private void actualizarTablaCarrito() {
        if (tblCarrito != null && carritoService != null) {
            List<CarritoItem> items = new ArrayList<>();
            
            for (CarritoService.CarritoItem item : carritoService.getItems()) {
                items.add(new CarritoItem(
                    item.getProductoId(),
                    item.getNombre(),
                    item.getPrecioUnitario(),
                    item.getCantidad(),
                    item.getNotas()
                ));
            }
            
            tblCarrito.setItems(FXCollections.observableArrayList(items));
        }
    }
    
    @Override
    protected Long obtenerMesaIdSeleccionada() {
        // Delivery no usa mesas
        return null;
    }
    
    @Override
    @FXML
    public void buscarProductos(String busqueda) {
        try {
            if (busqueda == null || busqueda.trim().length() < 2) {
                return;
            }
            
            List<Producto> productos = carritoService.buscarProductos(busqueda);
            
            if (productos.isEmpty()) {
                return;
            }
            
            Dialog<Producto> dialog = new Dialog<>();
            dialog.setTitle("Seleccionar Producto");
            dialog.setHeaderText(productos.size() + " productos encontrados");
            
            ListView<Producto> listView = new ListView<>();
            listView.setItems(FXCollections.observableArrayList(productos));
            listView.setCellFactory(lv -> new ListCell<Producto>() {
                @Override
                protected void updateItem(Producto item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText(null);
                    } else {
                        setText(String.format("%s - $%.2f (Stock: %d)", 
                            item.getNombre(), item.getPrecioVenta(), item.getStockActual()));
                    }
                }
            });
            
            dialog.getDialogPane().setContent(listView);
            dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
            
            dialog.setResultConverter(buttonType -> {
                if (buttonType == ButtonType.OK) {
                    return listView.getSelectionModel().getSelectedItem();
                }
                return null;
            });
            
            Optional<Producto> resultado = dialog.showAndWait();
            resultado.ifPresent(producto -> {
                if (carritoService.agregarPorCodigoBarras(producto.getCodigoBarras(), 1, "")) {
                    actualizarTablaCarrito();
                    actualizarTotalesConEnvio();
                    txtBuscarProducto.clear();
                    mostrarExito("Producto agregado", producto.getNombre());
                }
            });
            
        } catch (Exception e) {
            logger.error("Error buscando productos: {}", e.getMessage());
        }
    }
    
    @Override
    @FXML
    public void aumentarCantidad() {
        CarritoItem seleccionado = tblCarrito.getSelectionModel().getSelectedItem();
        if (seleccionado != null) {
            int index = tblCarrito.getSelectionModel().getSelectedIndex();
            if (carritoService.actualizarCantidad(index, seleccionado.getCantidad() + 1)) {
                actualizarTablaCarrito();
                actualizarTotalesConEnvio();
            }
        } else {
            mostrarError("Seleccione un producto", "Debe seleccionar un producto del carrito");
        }
    }
    
    @Override
    @FXML
    public void disminuirCantidad() {
        CarritoItem seleccionado = tblCarrito.getSelectionModel().getSelectedItem();
        if (seleccionado != null) {
            int index = tblCarrito.getSelectionModel().getSelectedIndex();
            
            if (seleccionado.getCantidad() > 1) {
                if (carritoService.actualizarCantidad(index, seleccionado.getCantidad() - 1)) {
                    actualizarTablaCarrito();
                    actualizarTotalesConEnvio();
                }
            } else {
                eliminarItemSeleccionado();
            }
        } else {
            mostrarError("Seleccione un producto", "Debe seleccionar un producto del carrito");
        }
    }
    
    private void eliminarItemSeleccionado() {
        CarritoItem seleccionado = tblCarrito.getSelectionModel().getSelectedItem();
        if (seleccionado != null) {
            Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
            confirmacion.setTitle("Eliminar producto");
            confirmacion.setHeaderText("¿Eliminar " + seleccionado.getNombre() + "?");
            
            Optional<ButtonType> resultado = confirmacion.showAndWait();
            if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
                int index = tblCarrito.getSelectionModel().getSelectedIndex();
                if (carritoService.eliminarItem(index)) {
                    actualizarTablaCarrito();
                    actualizarTotalesConEnvio();
                }
            }
        }
    }
    
    @Override
    @FXML
    public void crearOrden() {
        try {
            // Validaciones específicas de delivery
            if (carritoService.estaVacio()) {
                mostrarError("Carrito vacío", "Agregue productos antes de crear la orden");
                return;
            }
            
            if (txtCliente.getText().trim().isEmpty()) {
                mostrarError("Cliente requerido", "Ingrese el nombre del cliente");
                txtCliente.requestFocus();
                return;
            }
            
            if (txtTelefono.getText().trim().isEmpty()) {
                mostrarError("Teléfono requerido", "Ingrese el teléfono del cliente");
                txtTelefono.requestFocus();
                return;
            }
            
            if (txtDireccionEntrega != null && txtDireccionEntrega.getText().trim().isEmpty()) {
                mostrarError("Dirección requerida", "Ingrese la dirección de entrega");
                txtDireccionEntrega.requestFocus();
                return;
            }
            
            if (cbZonaEntrega != null && cbZonaEntrega.getValue() == null) {
                mostrarError("Zona requerida", "Seleccione la zona de entrega");
                cbZonaEntrega.requestFocus();
                return;
            }
            
            String cliente = txtCliente.getText().trim();
            String dui = txtDUI.getText().trim();
            String telefono = txtTelefono.getText().trim();
            String email = txtEmail.getText().trim();
            
            // Construir observaciones con datos de delivery
            StringBuilder observaciones = new StringBuilder();
            observaciones.append("🚚 DELIVERY\n");
            observaciones.append("Dirección: ").append(txtDireccionEntrega.getText().trim()).append("\n");
            observaciones.append("Zona: ").append(cbZonaEntrega.getValue()).append("\n");
            
            if (txtReferencias != null && !txtReferencias.getText().trim().isEmpty()) {
                observaciones.append("Referencias: ").append(txtReferencias.getText().trim()).append("\n");
            }
            
            if (txtNotas != null && !txtNotas.getText().trim().isEmpty()) {
                observaciones.append("Notas: ").append(txtNotas.getText().trim());
            }
            
            var ordenOpt = ordenService.crearOrdenDesdeCarrito(
                carritoService, null, cliente, dui, telefono, 
                email, observaciones.toString(), terminalSession.getUsuarioId().longValue()
            );
            
            if (ordenOpt.isPresent()) {
                var orden = ordenOpt.get();
                
                mostrarExito("✅ ORDEN DE DELIVERY CREADA", 
                    String.format("Orden #%s creada\nTotal: $%.2f\n\nEntregar en:\n%s", 
                        orden.getNumeroOrden(), orden.getTotal(), 
                        txtDireccionEntrega.getText()));
                
                limpiarFormularioDelivery();
            } else {
                mostrarError("Error", "No se pudo crear la orden");
            }
            
        } catch (Exception e) {
            logger.error("Error creando orden de delivery: {}", e.getMessage(), e);
            mostrarError("Error", "Error: " + e.getMessage());
        }
    }
    
    /**
     * Limpiar formulario de delivery
     */
    private void limpiarFormularioDelivery() {
        limpiarFormularioCompleto();
        
        if (txtDireccionEntrega != null) txtDireccionEntrega.clear();
        if (txtReferencias != null) txtReferencias.clear();
        if (cbZonaEntrega != null) cbZonaEntrega.getSelectionModel().clearSelection();
        if (txtCostoEnvio != null) txtCostoEnvio.clear();
    }
    
    // Clase interna para items del carrito
    public static class CarritoItem {
        private Long productoId;
        private String nombre;
        private BigDecimal precioUnitario;
        private Integer cantidad;
        private String notas;
        private BigDecimal subtotal;
        
        public CarritoItem(Long productoId, String nombre, BigDecimal precioUnitario, 
                          Integer cantidad, String notas) {
            this.productoId = productoId;
            this.nombre = nombre;
            this.precioUnitario = precioUnitario;
            this.cantidad = cantidad;
            this.notas = notas;
            calcularSubtotal();
        }
        
        public void calcularSubtotal() {
            if (precioUnitario != null && cantidad != null) {
                this.subtotal = precioUnitario.multiply(new BigDecimal(cantidad));
            }
        }
        
        public Long getProductoId() { return productoId; }
        public String getNombre() { return nombre; }
        public BigDecimal getPrecioUnitario() { return precioUnitario; }
        public Integer getCantidad() { return cantidad; }
        public String getNotas() { return notas; }
        public BigDecimal getSubtotal() { return subtotal; }
    }
}
