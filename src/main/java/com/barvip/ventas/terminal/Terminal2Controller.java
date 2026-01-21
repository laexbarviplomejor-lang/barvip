package com.barvip.ventas.terminal;

import com.barvip.service.MesaService;
import com.barvip.service.MembresiaService;
import com.barvip.model.Mesa;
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
 * CONTROLADOR PARA TERMINAL 2 - RESTAURANTE
 * Especializado en gestión de mesas de restaurante y comandas completas
 * 
 * @author BARVIP System
 * @version 2.0
 */
public class Terminal2Controller extends TerminalBaseController {
    private static final Logger logger = LoggerFactory.getLogger(Terminal2Controller.class);
    
    // SERVICIOS REALES
    private final MesaService mesaService;
    private final MembresiaService membresiaService;
    
    // Tabla de carrito
    @FXML private TableView<CarritoItem> tblCarrito;
    @FXML private TableColumn<CarritoItem, String> colProducto;
    @FXML private TableColumn<CarritoItem, Integer> colCantidad;
    @FXML private TableColumn<CarritoItem, BigDecimal> colPrecio;
    @FXML private TableColumn<CarritoItem, BigDecimal> colSubtotal;
    
    // Constructor
    public Terminal2Controller() {
        this.mesaService = new MesaService();
        this.membresiaService = new MembresiaService();
        this.terminalId = "T2";
        this.terminalNombre = "Restaurante";
        this.usuarioId = 1; // En producción viene del Login
    }
    
    @Override
    protected void cargarDatosIniciales() {
        logger.info("Cargando datos para Terminal 2 - Restaurante");
        
        try {
            configurarTablaCarrito();
            cargarMesasRestauranteDesdeBD();
            cargarMembresiasRealesDesdeBD();
            actualizarTotalesUI();
            
            logger.info("✅ Datos cargados para Terminal 2");
            
        } catch (Exception e) {
            logger.error("❌ Error cargando datos: {}", e.getMessage(), e);
            mostrarError("Error de Conexión", e.getMessage());
        }
    }
    
    /**
     * Cargar mesas del área de restaurante
     */
    private void cargarMesasRestauranteDesdeBD() {
        try {
            if (cbMesa != null) {
                cbMesa.getItems().clear();
                
                // CARGAR SOLO MESAS DEL RESTAURANTE
                List<Mesa> mesasRestaurante = mesaService.listarDisponibles();
                
                // Filtrar solo mesas del restaurante
                for (Mesa mesa : mesasRestaurante) {
                    if (mesa.getUbicacion() != null && 
                        mesa.getUbicacion().toLowerCase().contains("restaurante")) {
                        String item = String.format("Mesa %s - %s (%d personas)", 
                            mesa.getNumeroMesa(), 
                            mesa.getUbicacion(), 
                            mesa.getCapacidad());
                        cbMesa.getItems().add(item);
                    }
                }
                
                logger.info("✅ Mesas de restaurante cargadas desde PostgreSQL");
                
                if (!cbMesa.getItems().isEmpty()) {
                    cbMesa.getSelectionModel().select(0);
                }
            }
        } catch (SQLException e) {
            logger.error("❌ Error cargando mesas: {}", e.getMessage());
            mostrarError("Error de Base de Datos", e.getMessage());
            cargarMesasRespaldo();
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
            mostrarError("Error de Base de Datos", e.getMessage());
        }
    }
    
    /**
     * Datos de respaldo
     */
    private void cargarMesasRespaldo() {
        if (cbMesa != null) {
            cbMesa.getItems().addAll(
                "Mesa 10 - Restaurante Principal (4 personas)",
                "Mesa 11 - Restaurante Principal (6 personas)",
                "Mesa 12 - Restaurante VIP (8 personas)"
            );
            logger.warn("Usando datos de respaldo para mesas");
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
        
        // Formatear columnas de moneda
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
        
        // Doble clic para eliminar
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
        if (cbMesa == null || cbMesa.getValue() == null) {
            return null;
        }
        
        String mesaSeleccionada = cbMesa.getValue();
        
        try {
            String[] partes = mesaSeleccionada.split(" ");
            if (partes.length >= 2) {
                String numeroMesa = partes[1];
                Optional<Mesa> mesaOpt = mesaService.buscarPorNumero(numeroMesa);
                
                if (mesaOpt.isPresent()) {
                    Mesa mesa = mesaOpt.get();
                    logger.debug("Mesa seleccionada: {} - ID: {}", numeroMesa, mesa.getId());
                    return mesa.getId();
                }
            }
        } catch (SQLException e) {
            logger.error("Error obteniendo mesa: {}", e.getMessage());
        }
        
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
                    actualizarTotalesUI();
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
                actualizarTotalesUI();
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
                    actualizarTotalesUI();
                }
            } else {
                Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
                confirmacion.setTitle("Eliminar producto");
                confirmacion.setHeaderText("¿Eliminar " + seleccionado.getNombre() + "?");
                
                Optional<ButtonType> resultado = confirmacion.showAndWait();
                if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
                    if (carritoService.eliminarItem(index)) {
                        actualizarTablaCarrito();
                        actualizarTotalesUI();
                    }
                }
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
                    actualizarTotalesUI();
                }
            }
        }
    }
    
    @Override
    @FXML
    public void crearOrden() {
        try {
            if (carritoService.estaVacio()) {
                mostrarError("Carrito vacío", "Agregue productos antes de crear la orden");
                return;
            }
            
            if (cbMesa.getValue() == null) {
                mostrarError("Mesa requerida", "Seleccione una mesa");
                cbMesa.requestFocus();
                return;
            }
            
            Long mesaId = obtenerMesaIdSeleccionada();
            String cliente = txtCliente.getText().trim();
            String dui = txtDUI.getText().trim();
            String telefono = txtTelefono.getText().trim();
            String email = txtEmail.getText().trim();
            String observaciones = txtNotas.getText().trim();
            
            var ordenOpt = ordenService.crearOrdenDesdeCarrito(
                carritoService, mesaId, cliente, dui, telefono, 
                email, observaciones, terminalSession.getUsuarioId().longValue()
            );
            
            if (ordenOpt.isPresent()) {
                var orden = ordenOpt.get();
                
                if (mesaId != null) {
                    try {
                        mesaService.ocuparMesa(mesaId, orden.getId());
                    } catch (SQLException e) {
                        logger.error("Error ocupando mesa: {}", e.getMessage());
                    }
                }
                
                mostrarExito("✅ ORDEN CREADA", 
                    String.format("Orden #%s creada\nTotal: $%.2f", 
                        orden.getNumeroOrden(), orden.getTotal()));
                
                limpiarFormularioCompleto();
            } else {
                mostrarError("Error", "No se pudo crear la orden");
            }
            
        } catch (Exception e) {
            logger.error("Error creando orden: {}", e.getMessage(), e);
            mostrarError("Error", "Error: " + e.getMessage());
        }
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
// ========== MÉTODOS FXML FALTANTES ==========
    
    /**
     * Cerrar sesión del terminal
     */
    @FXML
    public void cerrarSesion() {
        try {
            Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
            confirmacion.setTitle("Cerrar Sesión");
            confirmacion.setHeaderText("¿Cerrar sesión de Terminal 2?");
            confirmacion.setContentText("Se perderá el carrito actual si no ha guardado la orden.");
            
            Optional<ButtonType> resultado = confirmacion.showAndWait();
            if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
                if (txtBuscarProducto != null && txtBuscarProducto.getScene() != null) {
                    javafx.stage.Stage stage = (javafx.stage.Stage) txtBuscarProducto.getScene().getWindow();
                    stage.close();
                }
                logger.info("Sesión cerrada en Terminal 2");
            }
        } catch (Exception e) {
            logger.error("Error cerrando sesión: {}", e.getMessage());
        }
    }

    /**
     * Buscar producto por código de barras
     */
    @FXML
    public void buscarPorCodigoBarras() {
        if (txtBuscarProducto == null) return;
        
        String codigo = txtBuscarProducto.getText();
        if (codigo != null && !codigo.trim().isEmpty()) {
            boolean agregado = carritoService.agregarPorCodigoBarras(codigo, 1, "");
            
            if (agregado) {
                actualizarTablaCarrito();
                actualizarTotalesUI();
                txtBuscarProducto.clear();
                mostrarExito("Producto agregado", "Producto agregado al carrito");
            } else {
                mostrarError("Producto no encontrado", 
                    "No se encontró un producto con código: " + codigo);
            }
        }
    }

    /**
     * Limpiar todo el carrito
     */
    @FXML
    public void limpiarCarrito() {
        try {
            if (carritoService.estaVacio()) {
                mostrarInfo("Carrito vacío", "No hay productos en el carrito");
                return;
            }
            
            Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
            confirmacion.setTitle("Limpiar Carrito");
            confirmacion.setHeaderText("¿Vaciar el carrito completo?");
            confirmacion.setContentText("Se eliminarán todos los productos del carrito.");
            
            Optional<ButtonType> resultado = confirmacion.showAndWait();
            if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
                carritoService.limpiar();
                actualizarTablaCarrito();
                actualizarTotalesUI();
                mostrarInfo("Carrito limpiado", "Se eliminaron todos los productos");
                logger.info("Carrito limpiado en Terminal 2");
            }
        } catch (Exception e) {
            logger.error("Error limpiando carrito: {}", e.getMessage());
            mostrarError("Error", "No se pudo limpiar el carrito");
        }
    }

    /**
     * Actualizar vista
     */
    @FXML
    public void actualizarVista() {
        try {
            cargarMesasRestauranteDesdeBD();
            cargarMembresiasRealesDesdeBD();
            actualizarTablaCarrito();
            actualizarTotalesUI();
            mostrarInfo("Vista actualizada", "Datos recargados desde la base de datos");
            logger.info("Vista actualizada en Terminal 2");
        } catch (Exception e) {
            logger.error("Error actualizando vista: {}", e.getMessage());
            mostrarError("Error", "No se pudo actualizar la vista");
        }
    }

    /**
     * Ver órdenes creadas
     */
    @FXML
    public void verOrdenes() {
        try {
            var ordenes = ordenService.obtenerOrdenesAbiertas();
            
            if (ordenes.isEmpty()) {
                mostrarInfo("Sin órdenes", "No hay órdenes abiertas actualmente");
                return;
            }
            
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Órdenes Abiertas");
            alert.setHeaderText("Órdenes del día: " + ordenes.size());
            
            StringBuilder contenido = new StringBuilder();
            for (var orden : ordenes) {
                contenido.append(String.format("Orden: %s - Mesa: %s - Total: $%.2f\n", 
                    orden.getNumeroOrden(),
                    orden.getMesaId() != null ? "Mesa " + orden.getMesaId() : "Para llevar",
                    orden.getTotal()));
            }
            
            alert.setContentText(contenido.toString());
            alert.showAndWait();
            
        } catch (Exception e) {
            logger.error("Error viendo órdenes: {}", e.getMessage());
            mostrarError("Error", "No se pudieron cargar las órdenes");
        }
    }
/**
     * Iniciar arqueo de caja
     */
    @FXML
    public void iniciarArqueo() {
        try {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Arqueo de Caja");
            alert.setHeaderText("Iniciando arqueo...");
            alert.setContentText("Funcionalidad en desarrollo.\n\nPróximamente: Conteo de efectivo, validación de ventas, y generación de reporte.");
            alert.showAndWait();
        } catch (Exception e) {
            mostrarError("Error", "Error al iniciar arqueo: " + e.getMessage());
        }
    }

    /**
     * Cerrar caja
     */
    @FXML
    public void cerrarCaja() {
        try {
            Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
            confirmacion.setTitle("Cerrar Caja");
            confirmacion.setHeaderText("¿Cerrar caja y finalizar turno?");
            confirmacion.setContentText("Se generará el reporte de cierre.");
            
            var resultado = confirmacion.showAndWait();
            if (resultado.isPresent() && resultado.get() == javafx.scene.control.ButtonType.OK) {
                Alert info = new Alert(Alert.AlertType.INFORMATION);
                info.setTitle("Caja Cerrada");
                info.setHeaderText("Turno finalizado");
                info.setContentText("Funcionalidad en desarrollo.\n\nPróximamente: Cierre automático, reporte detallado, y backup.");
                info.showAndWait();
            }
        } catch (Exception e) {
            mostrarError("Error", "Error al cerrar caja: " + e.getMessage());
        }
    }

    /**
     * Imprimir arqueo
     */
    @FXML
    public void imprimirArqueo() {
        try {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Imprimir Arqueo");
            alert.setHeaderText("Generando reporte...");
            alert.setContentText("Funcionalidad en desarrollo.\n\nPróximamente: Impresión de arqueo con detalles de ventas, efectivo, y resumen.");
            alert.showAndWait();
        } catch (Exception e) {
            mostrarError("Error", "Error al imprimir: " + e.getMessage());
        }
    }

    /**
     * Cancelar arqueo
     */
    @FXML
    public void cancelarArqueo() {
        try {
            Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
            confirmacion.setTitle("Cancelar Arqueo");
            confirmacion.setHeaderText("¿Cancelar el arqueo actual?");
            confirmacion.setContentText("Los datos ingresados se perderán.");
            
            var resultado = confirmacion.showAndWait();
            if (resultado.isPresent() && resultado.get() == javafx.scene.control.ButtonType.OK) {
                Alert info = new Alert(Alert.AlertType.INFORMATION);
                info.setTitle("Arqueo Cancelado");
                info.setContentText("El arqueo ha sido cancelado.");
                info.showAndWait();
            }
        } catch (Exception e) {
            mostrarError("Error", "Error al cancelar: " + e.getMessage());
        }
    }
}
