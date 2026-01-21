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
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * CONTROLADOR REAL PARA TERMINAL 1 - BAR PRINCIPAL
 * CONEXIÓN 100% REAL A POSTGRESQL
 */
public class Terminal1Controller extends TerminalBaseController {
    private static final Logger logger = LoggerFactory.getLogger(Terminal1Controller.class);
    
    // SERVICIOS REALES CONECTADOS A TU POSTGRESQL
    private final MesaService mesaService;
    private final MembresiaService membresiaService;
    
    // Tabla de carrito
    @FXML private TableView<CarritoItem> tblCarrito;
    @FXML private TableColumn<CarritoItem, String> colProducto;
    @FXML private TableColumn<CarritoItem, Integer> colCantidad;
    @FXML private TableColumn<CarritoItem, BigDecimal> colPrecio;
    @FXML private TableColumn<CarritoItem, BigDecimal> colSubtotal;
    
    // Constructor con servicios REALES
    public Terminal1Controller() {
        this.mesaService = new MesaService();
        this.membresiaService = new MembresiaService();
        this.terminalId = "T1";
        this.terminalNombre = "Bar Principal";
        this.usuarioId = 1; // En producción viene del Login
    }
    
    @Override
    protected void cargarDatosIniciales() {
        logger.info("Cargando datos REALES desde PostgreSQL para Terminal 1");
        
        try {
            // 1. Configurar tabla del carrito
            configurarTablaCarrito();
            
            // 2. Cargar mesas REALES desde PostgreSQL
            cargarMesasRealesDesdeBD();
            
            // 3. Cargar membresías REALES desde PostgreSQL
            cargarMembresiasRealesDesdeBD();
            
            // 4. Actualizar UI
            actualizarTotalesUI();
            
            logger.info("✅ Datos REALES cargados desde BD para Terminal 1");
            
        } catch (Exception e) {
            logger.error("❌ Error cargando datos REALES: {}", e.getMessage(), e);
            mostrarError("Error de Conexión a BD", 
                "No se pudieron cargar los datos desde la base de datos: " + e.getMessage());
        }
    }
    
    /**
     * CARGAR MESAS REALES DESDE POSTGRESQL - USANDO TU MesaService REAL
     */
    private void cargarMesasRealesDesdeBD() {
        try {
            if (cbMesa != null) {
                cbMesa.getItems().clear();
                cbMesa.getItems().add("Para llevar");
                
                // LLAMADA REAL A TU MÉTODO: listarDisponibles()
                List<Mesa> mesasDisponibles = mesaService.listarDisponibles();
                
                for (Mesa mesa : mesasDisponibles) {
                    // Usar campos REALES de tu modelo Mesa
                    String item = String.format("Mesa %s - %s (%d personas)", 
                        mesa.getNumeroMesa(), 
                        mesa.getUbicacion(), 
                        mesa.getCapacidad());
                    cbMesa.getItems().add(item);
                }
                
                logger.info("✅ {} mesas REALES cargadas desde PostgreSQL", mesasDisponibles.size());
                
                // Si hay mesas disponibles, seleccionar la primera
                if (!mesasDisponibles.isEmpty()) {
                    cbMesa.getSelectionModel().select(1); // Índice 1 (después de "Para llevar")
                }
            }
        } catch (SQLException e) {
            logger.error("❌ Error SQL cargando mesas: {}", e.getMessage());
            mostrarError("Error de Base de Datos", 
                "No se pudieron cargar las mesas: " + e.getMessage());
            
            // Datos de respaldo en caso de error de conexión
            cargarMesasRespaldo();
        } catch (Exception e) {
            logger.error("❌ Error cargando mesas: {}", e.getMessage());
            mostrarError("Error", "Error inesperado cargando mesas: " + e.getMessage());
        }
    }
    
    /**
     * CARGAR MEMBRESÍAS REALES DESDE POSTGRESQL - USANDO TU MembresiaService REAL
     */
    private void cargarMembresiasRealesDesdeBD() {
        try {
            if (cbMembresia != null) {
                cbMembresia.getItems().clear();
                cbMembresia.getItems().add("Sin membresía");
                
                // LLAMADA REAL A TU MÉTODO: listarActivas()
                List<Membresia> membresiasActivas = membresiaService.listarActivas();
                
                for (Membresia membresia : membresiasActivas) {
                    // Usar campos REALES de tu modelo Membresia
                    String item = String.format("%s - %s (%s)", 
                        membresia.getCodigoQR(),
                        membresia.getNombreCompleto(),
                        membresia.getTipoMembresia());
                    cbMembresia.getItems().add(item);
                }
                
                logger.info("✅ {} membresías ACTIVAS cargadas desde PostgreSQL", membresiasActivas.size());
                
            }
        } catch (SQLException e) {
            logger.error("❌ Error SQL cargando membresías: {}", e.getMessage());
            mostrarError("Error de Base de Datos", 
                "No se pudieron cargar las membresías: " + e.getMessage());
        } catch (Exception e) {
            logger.error("❌ Error cargando membresías: {}", e.getMessage());
            mostrarError("Error", "Error inesperado cargando membresías: " + e.getMessage());
        }
    }
    
    /**
     * Datos de respaldo si falla la conexión a BD
     */
    private void cargarMesasRespaldo() {
        if (cbMesa != null) {
            cbMesa.getItems().addAll(
                "Mesa 1 - Barra Central (4 personas)",
                "Mesa 2 - Barra Central (4 personas)",
                "Mesa 3 - Ventana (6 personas)"
            );
            logger.warn("Usando datos de respaldo para mesas");
        }
    }
    
    /**
     * Configurar tabla del carrito
     */
    private void configurarTablaCarrito() {
        if (tblCarrito == null) {
            logger.warn("TableView tblCarrito no está inyectado");
            return;
        }
        
        // Configurar columnas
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
                if (empty || precio == null) {
                    setText(null);
                } else {
                    setText(String.format("$%.2f", precio));
                    setStyle("-fx-alignment: CENTER-RIGHT;");
                }
            }
        });
        
        colSubtotal.setCellFactory(column -> new TableCell<CarritoItem, BigDecimal>() {
            @Override
            protected void updateItem(BigDecimal subtotal, boolean empty) {
                super.updateItem(subtotal, empty);
                if (empty || subtotal == null) {
                    setText(null);
                } else {
                    setText(String.format("$%.2f", subtotal));
                    setStyle("-fx-alignment: CENTER-RIGHT;");
                }
            }
        });
        
        // Configurar selección de filas
        tblCarrito.setRowFactory(tv -> {
            TableRow<CarritoItem> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    eliminarItemSeleccionado();
                }
            });
            return row;
        });
        
        // Actualizar datos de la tabla
        actualizarTablaCarrito();
        
        logger.debug("Tabla del carrito configurada");
    }
    
    /**
     * Actualizar tabla del carrito con datos actuales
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
        
        if (mesaSeleccionada.equals("Para llevar")) {
            return null; // No tiene mesa asignada
        }
        
        try {
            // Extraer número de mesa del formato: "Mesa 1 - Barra Central (4 personas)"
            String[] partes = mesaSeleccionada.split(" ");
            if (partes.length >= 2) {
                String numeroMesa = partes[1];
                
                // LLAMADA REAL PARA OBTENER ID DE MESA DESDE POSTGRESQL
                // Usando tu método REAL: buscarPorNumero()
                Optional<Mesa> mesaOpt = mesaService.buscarPorNumero(numeroMesa);
                
                if (mesaOpt.isPresent()) {
                    // Ocupar mesa REAL en la base de datos
                    Mesa mesa = mesaOpt.get();
                    
                    // Nota: La ocupación real se haría al crear la orden
                    // mesaService.ocuparMesa(mesa.getId(), ordenId);
                    
                    logger.debug("Mesa encontrada: {} - ID: {}", numeroMesa, mesa.getId());
                    return mesa.getId();
                } else {
                    logger.warn("Mesa no encontrada en BD: {}", numeroMesa);
                }
            }
        } catch (SQLException e) {
            logger.error("Error obteniendo ID de mesa desde BD: {}", e.getMessage());
        } catch (Exception e) {
            logger.error("Error procesando selección de mesa: {}", e.getMessage());
        }
        
        return null;
    }
    
    /**
     * Obtener ID de membresía seleccionada
     */
    private Long obtenerMembresiaIdSeleccionada() {
        if (cbMembresia == null || cbMembresia.getValue() == null) {
            return null;
        }
        
        String membresiaSeleccionada = cbMembresia.getValue();
        
        if (membresiaSeleccionada.equals("Sin membresía")) {
            return null;
        }
        
        try {
            // Extraer código QR del formato: "VIP001 - Juan Pérez (Oro)"
            String[] partes = membresiaSeleccionada.split(" - ");
            if (partes.length > 0) {
                String codigoQR = partes[0];
                
                // LLAMADA REAL PARA OBTENER MEMBRESÍA DESDE POSTGRESQL
                // Usando tu método REAL: buscarPorCodigoQR()
                Optional<Membresia> membresiaOpt = membresiaService.buscarPorCodigoQR(codigoQR);
                
                if (membresiaOpt.isPresent()) {
                    Membresia membresia = membresiaOpt.get();
                    logger.debug("Membresía encontrada: {} - ID: {}", codigoQR, membresia.getId());
                    return membresia.getId().longValue();
                }
            }
        } catch (SQLException e) {
            logger.error("Error obteniendo membresía desde BD: {}", e.getMessage());
        }
        
        return null;
    }
    
    // ========== MÉTODOS FXML ==========
    
    /**
     * Cerrar sesión del terminal
     */
    @FXML
    public void cerrarSesion() {
        try {
            Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
            confirmacion.setTitle("Cerrar Sesión");
            confirmacion.setHeaderText("¿Cerrar sesión de Terminal 1?");
            confirmacion.setContentText("Se perderá el carrito actual si no ha guardado la orden.");
            
            Optional<ButtonType> resultado = confirmacion.showAndWait();
            if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
                // Cerrar la ventana actual
                if (txtCodigoBarras != null && txtCodigoBarras.getScene() != null) {
                    Stage stage = (Stage) txtCodigoBarras.getScene().getWindow();
                    stage.close();
                }
                logger.info("Sesión cerrada en Terminal 1");
            }
        } catch (Exception e) {
            logger.error("Error cerrando sesión: {}", e.getMessage());
        }
    }

    /**
     * Buscar producto por código de barras (al presionar Enter)
     */
    @FXML
    public void buscarPorCodigoBarras() {
        if (txtCodigoBarras == null) return;
        
        String codigo = txtCodigoBarras.getText();
        if (codigo != null && !codigo.trim().isEmpty()) {
            boolean agregado = carritoService.agregarPorCodigoBarras(codigo, 1, "");
            
            if (agregado) {
                actualizarTablaCarrito();
                actualizarTotalesUI();
                txtCodigoBarras.clear();
                mostrarExito("Producto agregado", "Producto agregado al carrito");
            } else {
                mostrarError("Producto no encontrado", 
                    "No se encontró un producto con código: " + codigo);
            }
        }
    }
    
    /**
     * Aumentar cantidad del item seleccionado
     */
    @FXML
    public void aumentarCantidad() {
        CarritoItem seleccionado = tblCarrito.getSelectionModel().getSelectedItem();
        if (seleccionado != null) {
            int index = tblCarrito.getSelectionModel().getSelectedIndex();
            int nuevaCantidad = seleccionado.getCantidad() + 1;
            
            if (carritoService.actualizarCantidad(index, nuevaCantidad)) {
                actualizarTablaCarrito();
                actualizarTotalesUI();
                logger.debug("Cantidad aumentada para: {}", seleccionado.getNombre());
            }
        } else {
            mostrarError("Seleccione un producto", 
                "Seleccione un producto del carrito para modificar su cantidad");
        }
    }
    
    /**
     * Disminuir cantidad del item seleccionado
     */
    @FXML
    public void disminuirCantidad() {
        CarritoItem seleccionado = tblCarrito.getSelectionModel().getSelectedItem();
        if (seleccionado != null && seleccionado.getCantidad() > 1) {
            int index = tblCarrito.getSelectionModel().getSelectedIndex();
            int nuevaCantidad = seleccionado.getCantidad() - 1;
            
            if (carritoService.actualizarCantidad(index, nuevaCantidad)) {
                actualizarTablaCarrito();
                actualizarTotalesUI();
                logger.debug("Cantidad disminuida para: {}", seleccionado.getNombre());
            }
        } else if (seleccionado != null && seleccionado.getCantidad() == 1) {
            // Si la cantidad es 1, preguntar si eliminar
            Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
            confirmacion.setTitle("Eliminar producto");
            confirmacion.setHeaderText("¿Eliminar " + seleccionado.getNombre() + " del carrito?");
            confirmacion.setContentText("La cantidad es 1. ¿Desea eliminar el producto completamente?");
            
            Optional<ButtonType> resultado = confirmacion.showAndWait();
            if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
                if (carritoService.eliminarItem(tblCarrito.getSelectionModel().getSelectedIndex())) {
                    actualizarTablaCarrito();
                    actualizarTotalesUI();
                }
            }
        } else {
            mostrarError("Seleccione un producto", 
                "Seleccione un producto del carrito para modificar su cantidad");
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
                logger.info("Carrito limpiado en Terminal 1");
            }
        } catch (Exception e) {
            logger.error("Error limpiando carrito: {}", e.getMessage());
            mostrarError("Error", "No se pudo limpiar el carrito");
        }
    }

    /**
     * Actualizar vista (recargar datos)
     */
    @FXML
    public void actualizarVista() {
        try {
            cargarMesasRealesDesdeBD();
            cargarMembresiasRealesDesdeBD();
            actualizarTablaCarrito();
            actualizarTotalesUI();
            mostrarInfo("Vista actualizada", "Datos recargados desde la base de datos");
            logger.info("Vista actualizada en Terminal 1");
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
     * Eliminar item seleccionado del carrito
     */
    private void eliminarItemSeleccionado() {
        CarritoItem seleccionado = tblCarrito.getSelectionModel().getSelectedItem();
        if (seleccionado != null) {
            Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
            confirmacion.setTitle("Eliminar producto");
            confirmacion.setHeaderText("¿Eliminar " + seleccionado.getNombre() + " del carrito?");
            confirmacion.setContentText("Esta acción no se puede deshacer.");
            
            Optional<ButtonType> resultado = confirmacion.showAndWait();
            if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
                int index = tblCarrito.getSelectionModel().getSelectedIndex();
                if (carritoService.eliminarItem(index)) {
                    actualizarTablaCarrito();
                    actualizarTotalesUI();
                    mostrarInfo("Producto eliminado", 
                        seleccionado.getNombre() + " eliminado del carrito");
                }
            }
        }
    }
    
    @Override
    @FXML
    public void crearOrden() {
        try {
            // Validaciones
            if (carritoService.estaVacio()) {
                mostrarError("Carrito vacío", "Agregue productos al carrito antes de crear una orden");
                return;
            }
            
            if (cbMesa.getValue() == null) {
                mostrarError("Mesa requerida", "Seleccione una mesa o 'Para llevar'");
                cbMesa.requestFocus();
                return;
            }
            
            // Obtener datos REALES del formulario
            Long mesaId = obtenerMesaIdSeleccionada();
            Long membresiaId = obtenerMembresiaIdSeleccionada();
            String cliente = txtCliente.getText().trim();
            String dui = txtDUI.getText().trim();
            String telefono = txtTelefono.getText().trim();
            String email = txtEmail.getText().trim();
            String observaciones = txtNotas.getText().trim();
            
            // Crear orden REAL
            var ordenOpt = ordenService.crearOrdenDesdeCarrito(
                carritoService, 
                mesaId, 
                cliente, 
                dui, 
                telefono, 
                email, 
                observaciones, 
                terminalSession.getUsuarioId().longValue()
            );
            
            if (ordenOpt.isPresent()) {
                var orden = ordenOpt.get();
                
                // Si tiene mesa, ocuparla REALMENTE en PostgreSQL
                if (mesaId != null) {
                    try {
                        mesaService.ocuparMesa(mesaId, orden.getId());
                        logger.info("Mesa {} ocupada para orden {}", mesaId, orden.getId());
                    } catch (SQLException e) {
                        logger.error("Error ocupando mesa: {}", e.getMessage());
                    }
                }
                
                mostrarExito("✅ ORDEN CREADA", 
                    String.format("Orden #%s creada exitosamente\nTotal: $%.2f", 
                        orden.getNumeroOrden(), orden.getTotal()));
                
                // Limpiar formulario
                limpiarFormularioCompleto();
                
                logger.info("Orden REAL creada en PostgreSQL: {}", orden.getNumeroOrden());
            } else {
                mostrarError("Error creando orden", 
                    "No se pudo crear la orden. Verifique los datos e intente nuevamente.");
            }
            
        } catch (Exception e) {
            logger.error("Error creando orden REAL: {}", e.getMessage(), e);
            mostrarError("Error", "No se pudo crear la orden: " + e.getMessage());
        }
    }

    /**
     * Clase para items del carrito en la tabla
     */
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
        
        // Getters
        public Long getProductoId() { return productoId; }
        public String getNombre() { return nombre; }
        public BigDecimal getPrecioUnitario() { return precioUnitario; }
        public Integer getCantidad() { return cantidad; }
        public String getNotas() { return notas; }
        public BigDecimal getSubtotal() { return subtotal; }
        
        @Override
        public String toString() {
            return String.format("%s x%d - $%.2f", nombre, cantidad, subtotal);
        }
    }
}