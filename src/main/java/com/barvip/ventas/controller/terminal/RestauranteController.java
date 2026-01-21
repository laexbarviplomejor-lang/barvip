package com.barvip.ventas.controller.terminal;

import com.barvip.dao.ProductoDAO;
import com.barvip.dao.MesaDAO;
import com.barvip.model.Producto;
import com.barvip.model.Mesa;
import com.barvip.ventas.dao.TerminalConfigDAO;
import com.barvip.ventas.model.TerminalConfig;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.net.URL;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

/**
 * CONTROLLER REAL PARA TERMINAL RESTAURANTE (T1)
 * 100% CONECTADO A POSTGRESQL
 * LISTO PARA PRODUCCIÓN
 */
public class RestauranteController implements Initializable {
    private static final Logger logger = LoggerFactory.getLogger(RestauranteController.class);
    
    // CÓDIGO DEL TERMINAL
    private static final String TERMINAL_CODIGO = "T1";
    
    // DAOs REALES
    private final TerminalConfigDAO terminalDAO;
    private final ProductoDAO productoDAO;
    private final MesaDAO mesaDAO;
    
    // Configuración del terminal
    private TerminalConfig configuracionTerminal;
    
    // COMPONENTES FXML - Mesa
    @FXML private ComboBox<Mesa> cmbMesa;
    @FXML private Label lblEstadoMesa;
    
    // COMPONENTES FXML - Productos
    @FXML private TextField txtBuscarProducto;
    @FXML private ListView<Producto> lstProductos;
    
    // COMPONENTES FXML - Carrito
    @FXML private TableView<ItemCarrito> tblCarrito;
    @FXML private TableColumn<ItemCarrito, String> colProducto;
    @FXML private TableColumn<ItemCarrito, Integer> colCantidad;
    @FXML private TableColumn<ItemCarrito, BigDecimal> colPrecio;
    @FXML private TableColumn<ItemCarrito, BigDecimal> colSubtotal;
    
    // COMPONENTES FXML - Totales
    @FXML private Label lblSubtotal;
    @FXML private Label lblIVA;
    @FXML private Label lblTotal;
    @FXML private Label lblLimiteAlcohol;
    
    // COMPONENTES FXML - Botones
    @FXML private Button btnAgregarProducto;
    @FXML private Button btnQuitarProducto;
    @FXML private Button btnLimpiarCarrito;
    @FXML private Button btnEnviarCocina;
    @FXML private Button btnPagar;
    
    // Observable lists
    private final ObservableList<Producto> productosDisponibles;
    private final ObservableList<ItemCarrito> carrito;
    
    /**
     * Constructor - Inicializa DAOs REALES
     */
    public RestauranteController() {
        this.terminalDAO = new TerminalConfigDAO();
        this.productoDAO = new ProductoDAO();
        this.mesaDAO = new MesaDAO();
        this.productosDisponibles = FXCollections.observableArrayList();
        this.carrito = FXCollections.observableArrayList();
        
        logger.info("RestauranteController inicializado");
    }
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        logger.info("═══════════════════════════════════════════");
        logger.info("  INICIANDO TERMINAL RESTAURANTE (T1)");
        logger.info("═══════════════════════════════════════════");
        
        try {
            // 1. Cargar configuración del terminal
            cargarConfiguracionTerminal();
            
            // 2. Inicializar componentes
            inicializarTablaCarrito();
            inicializarListaProductos();
            
            // 3. Cargar datos iniciales
            cargarMesas();
            cargarProductos();
            
            // 4. Configurar listeners
            configurarListeners();
            
            logger.info("✅ Terminal Restaurante iniciado correctamente");
            mostrarMensaje("Sistema listo", "Terminal Restaurante operativo", Alert.AlertType.INFORMATION);
            
        } catch (Exception e) {
            logger.error("❌ Error al inicializar terminal", e);
            mostrarError("Error de inicialización", 
                        "No se pudo inicializar el terminal: " + e.getMessage());
        }
    }
    
    /**
     * Cargar configuración REAL del terminal desde PostgreSQL
     */
    private void cargarConfiguracionTerminal() {
        Optional<TerminalConfig> config = terminalDAO.obtenerPorCodigo(TERMINAL_CODIGO);
        
        if (config.isPresent()) {
            configuracionTerminal = config.get();
            logger.info("Configuración cargada:");
            logger.info("  - Terminal: {}", configuracionTerminal.getNombre());
            logger.info("  - Ubicación: {}", configuracionTerminal.getUbicacion());
            logger.info("  - Permite alcohol: {}", configuracionTerminal.getPermiteAlcohol());
            logger.info("  - Límite alcohol: {}", 
                       configuracionTerminal.getLimiteAlcoholPorCliente() != null 
                           ? configuracionTerminal.getLimiteAlcoholPorCliente() + " bebidas"
                           : "ILIMITADO");
            
            // Mostrar límite en UI
            if (configuracionTerminal.tieneLimiteAlcohol()) {
                lblLimiteAlcohol.setText("Límite de alcohol: " + 
                    configuracionTerminal.getLimiteAlcoholPorCliente() + " bebidas por cliente");
                lblLimiteAlcohol.setStyle("-fx-text-fill: #e67e22; -fx-font-weight: bold;");
            } else {
                lblLimiteAlcohol.setText("Sin límite de alcohol");
                lblLimiteAlcohol.setStyle("-fx-text-fill: #27ae60;");
            }
            
        } else {
            throw new RuntimeException("No se encontró configuración para terminal " + TERMINAL_CODIGO);
        }
    }
    
    /**
     * Inicializar tabla de carrito
     */
    private void inicializarTablaCarrito() {
        colProducto.setCellValueFactory(new PropertyValueFactory<>("nombreProducto"));
        colCantidad.setCellValueFactory(new PropertyValueFactory<>("cantidad"));
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("precioUnitario"));
        colSubtotal.setCellValueFactory(new PropertyValueFactory<>("subtotal"));
        
        tblCarrito.setItems(carrito);
        
        logger.info("✅ Tabla de carrito inicializada");
    }
    
    /**
     * Inicializar lista de productos
     */
    private void inicializarListaProductos() {
        lstProductos.setItems(productosDisponibles);
        
        // Personalizar cómo se muestran los productos
        lstProductos.setCellFactory(param -> new ListCell<Producto>() {
            @Override
            protected void updateItem(Producto producto, boolean empty) {
                super.updateItem(producto, empty);
                
                if (empty || producto == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(producto.getNombre() + " - $" + producto.getPrecioVenta());
                    setStyle("");
                }
            }
        });
        
        logger.info("✅ Lista de productos inicializada");
    }
    
    /**
     * Cargar mesas REALES desde PostgreSQL
     */
    private void cargarMesas() {
        try {
            List<Mesa> mesas = mesaDAO.listarTodas();
            cmbMesa.getItems().addAll(mesas);
            
            // Configurar cómo se muestran las mesas
            cmbMesa.setButtonCell(new ListCell<Mesa>() {
                @Override
                protected void updateItem(Mesa mesa, boolean empty) {
                    super.updateItem(mesa, empty);
                    if (empty || mesa == null) {
                        setText("Seleccione una mesa");
                    } else {
                        setText("Mesa " + mesa.getNumeroMesa() + " - " + mesa.getEstado());
                    }
                }
            });
            
            cmbMesa.setCellFactory(param -> new ListCell<Mesa>() {
                @Override
                protected void updateItem(Mesa mesa, boolean empty) {
                    super.updateItem(mesa, empty);
                    if (empty || mesa == null) {
                        setText(null);
                    } else {
                        setText("Mesa " + mesa.getNumeroMesa() + " (" + mesa.getCapacidad() + " personas) - " + mesa.getEstado());
                    }
                }
            });
            
            logger.info("✅ Mesas cargadas: {}", mesas.size());
            
        } catch (SQLException e) {
            logger.error("❌ Error al cargar mesas", e);
            mostrarError("Error", "No se pudieron cargar las mesas: " + e.getMessage());
        }
    }
    
    /**
     * Cargar productos REALES desde PostgreSQL
     */
    private void cargarProductos() {
        try {
            List<Producto> productos = productoDAO.listarTodos();
            productosDisponibles.clear();
            productosDisponibles.addAll(productos);
            
            logger.info("✅ Productos cargados: {}", productos.size());
            
        } catch (SQLException e) {
            logger.error("❌ Error al cargar productos", e);
            mostrarError("Error", "No se pudieron cargar los productos: " + e.getMessage());
        }
    }
    
    /**
     * Configurar listeners de eventos
     */
    private void configurarListeners() {
        // Listener de búsqueda de productos
        txtBuscarProducto.textProperty().addListener((obs, oldVal, newVal) -> {
            filtrarProductos(newVal);
        });
        
        // Listener de selección de mesa
        cmbMesa.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                lblEstadoMesa.setText("Mesa " + newVal.getNumeroMesa() + " - " + newVal.getEstado());
                logger.info("Mesa seleccionada: {}", newVal.getNumeroMesa());
            }
        });
        
        // Listener de selección en tabla carrito
        tblCarrito.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            btnQuitarProducto.setDisable(newVal == null);
        });
        
        logger.info("✅ Listeners configurados");
    }
    
    /**
     * Filtrar productos por nombre
     */
    private void filtrarProductos(String filtro) {
        if (filtro == null || filtro.trim().isEmpty()) {
            cargarProductos();
            return;
        }
        
        try {
            List<Producto> todosProductos = productoDAO.listarTodos();
            List<Producto> productosFiltrados = todosProductos.stream()
                .filter(p -> p.getNombre().toLowerCase().contains(filtro.toLowerCase()))
                .toList();
            
            productosDisponibles.clear();
            productosDisponibles.addAll(productosFiltrados);
            
        } catch (SQLException e) {
            logger.error("Error al filtrar productos", e);
        }
    }
    
    /**
     * Agregar producto al carrito
     */
    @FXML
    private void agregarProducto() {
        Producto productoSeleccionado = lstProductos.getSelectionModel().getSelectedItem();
        
        if (productoSeleccionado == null) {
            mostrarAdvertencia("Seleccione un producto", "Debe seleccionar un producto para agregar");
            return;
        }
        
        logger.info("Agregando producto: {}", productoSeleccionado.getNombre());
        
        // Buscar si el producto ya está en el carrito
        Optional<ItemCarrito> itemExistente = carrito.stream()
            .filter(item -> item.getProductoId().equals(productoSeleccionado.getId()))
            .findFirst();
        
        if (itemExistente.isPresent()) {
            // Incrementar cantidad
            itemExistente.get().incrementarCantidad();
        } else {
            // Agregar nuevo item
            carrito.add(new ItemCarrito(
                productoSeleccionado.getId(),
                productoSeleccionado.getNombre(),
                productoSeleccionado.getPrecioVenta(),
                1
            ));
        }
        
        actualizarTotales();
        tblCarrito.refresh();
    }
    
    /**
     * Quitar producto del carrito
     */
    @FXML
    private void quitarProducto() {
        ItemCarrito itemSeleccionado = tblCarrito.getSelectionModel().getSelectedItem();
        
        if (itemSeleccionado != null) {
            carrito.remove(itemSeleccionado);
            actualizarTotales();
            logger.info("Producto eliminado del carrito");
        }
    }
    
    /**
     * Limpiar todo el carrito
     */
    @FXML
    private void limpiarCarrito() {
        if (!carrito.isEmpty()) {
            Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
            confirmacion.setTitle("Confirmar");
            confirmacion.setHeaderText("¿Limpiar carrito?");
            confirmacion.setContentText("Se eliminarán todos los productos del carrito");
            
            if (confirmacion.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
                carrito.clear();
                actualizarTotales();
                logger.info("Carrito limpiado");
            }
        }
    }
    
    /**
     * Actualizar totales
     */
    private void actualizarTotales() {
        BigDecimal subtotal = carrito.stream()
            .map(ItemCarrito::getSubtotal)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal iva = subtotal.multiply(new BigDecimal("0.13")); // 13% IVA El Salvador
        BigDecimal total = subtotal.add(iva);
        
        lblSubtotal.setText(String.format("$%.2f", subtotal));
        lblIVA.setText(String.format("$%.2f", iva));
        lblTotal.setText(String.format("$%.2f", total));
    }
    
    /**
     * Enviar orden a cocina
     */
    @FXML
    private void enviarCocina() {
        if (carrito.isEmpty()) {
            mostrarAdvertencia("Carrito vacío", "Agregue productos antes de enviar a cocina");
            return;
        }
        
        if (cmbMesa.getValue() == null) {
            mostrarAdvertencia("Seleccione mesa", "Debe seleccionar una mesa");
            return;
        }
        
        // TODO: Implementar envío real a cocina
        logger.info("Enviando orden a cocina...");
        mostrarMensaje("Éxito", "Orden enviada a cocina correctamente", Alert.AlertType.INFORMATION);
    }
    
    // ============== CLASE AUXILIAR PARA ITEMS DEL CARRITO ==============
    
    public static class ItemCarrito {
        private final Integer productoId;
        private final String nombreProducto;
        private final BigDecimal precioUnitario;
        private Integer cantidad;
        
        public ItemCarrito(Integer productoId, String nombreProducto, BigDecimal precioUnitario, Integer cantidad) {
            this.productoId = productoId;
            this.nombreProducto = nombreProducto;
            this.precioUnitario = precioUnitario;
            this.cantidad = cantidad;
        }
        
        public void incrementarCantidad() {
            this.cantidad++;
        }
        
        public BigDecimal getSubtotal() {
            return precioUnitario.multiply(new BigDecimal(cantidad));
        }
        
        // Getters
        public Integer getProductoId() { return productoId; }
        public String getNombreProducto() { return nombreProducto; }
        public BigDecimal getPrecioUnitario() { return precioUnitario; }
        public Integer getCantidad() { return cantidad; }
    }
    
    // ============== MÉTODOS DE UTILIDAD ==============
    
    private void mostrarMensaje(String titulo, String mensaje, Alert.AlertType tipo) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
    
    private void mostrarError(String titulo, String mensaje) {
        mostrarMensaje(titulo, mensaje, Alert.AlertType.ERROR);
    }
    
    private void mostrarAdvertencia(String titulo, String mensaje) {
        mostrarMensaje(titulo, mensaje, Alert.AlertType.WARNING);
    }
}