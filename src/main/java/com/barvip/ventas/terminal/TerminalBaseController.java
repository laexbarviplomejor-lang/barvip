package com.barvip.ventas.terminal;

import com.barvip.ventas.core.TerminalManager;
import com.barvip.ventas.core.TerminalSession;
import com.barvip.ventas.shared.CarritoService;
import com.barvip.ventas.shared.OrdenService;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URL;
import java.util.ResourceBundle;

/**
 * CONTROLADOR BASE PARA TODAS LAS TERMINALES
 * Contiene la funcionalidad común compartida
 */
public abstract class TerminalBaseController implements Initializable {
    protected static final Logger logger = LoggerFactory.getLogger(TerminalBaseController.class);
    
    // Servicios compartidos
    protected CarritoService carritoService;
    protected OrdenService ordenService;
    protected TerminalSession terminalSession;
    
    // Configuración de terminal
    protected String terminalId;
    protected String terminalNombre;
    protected Integer usuarioId;
    
    // ========== COMPONENTES UI COMUNES ==========
    
    // Carrito
    @FXML protected TableView<?> tblCarrito;
    @FXML protected Label lblSubtotal;
    @FXML protected Label lblIVA;
    @FXML protected Label lblTotal;
    
    // Búsqueda de productos
    @FXML protected TextField txtCodigoBarras;
    @FXML protected TextField txtBuscarProducto;
    
    // Información del pedido
    @FXML protected ComboBox<String> cbMesa;
    @FXML protected ComboBox<String> cbMembresia;
    @FXML protected TextField txtCliente;
    @FXML protected TextField txtDUI;
    @FXML protected TextField txtTelefono;
    @FXML protected TextField txtEmail;
    @FXML protected TextArea txtNotas;
    
    // Botones
    @FXML protected Button btnCrearOrden;
    @FXML protected Button btnLimpiarCarrito;
    @FXML protected Button btnAumentarCantidad;
    @FXML protected Button btnDisminuirCantidad;
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        logger.info("Inicializando controlador base para terminal: {}", terminalId);
        
        try {
            // Inicializar servicios
            inicializarServicios();
            
            // Configurar UI
            configurarUI();
            
            // Cargar datos iniciales
            cargarDatosIniciales();
            
            logger.info("✅ Controlador base inicializado correctamente");
            
        } catch (Exception e) {
            logger.error("❌ Error inicializando controlador base: {}", e.getMessage(), e);
            mostrarError("Error de Inicialización", 
                "No se pudo inicializar la terminal: " + e.getMessage());
        }
    }
    
    /**
     * Inicializar servicios compartidos
     */
    protected void inicializarServicios() {
        if (terminalId == null) {
            throw new IllegalStateException("terminalId no configurado");
        }
        
        // Iniciar sesión en el terminal
        terminalSession = TerminalManager.getInstance().iniciarSesion(terminalId, usuarioId);
        
        // Crear servicios
        carritoService = new CarritoService(terminalId);
        ordenService = new OrdenService(terminalId);
        
        logger.info("Servicios inicializados para terminal: {}", terminalId);
    }
    
    /**
     * Configurar componentes UI comunes
     */
    protected void configurarUI() {
        // Configurar evento para código de barras
        if (txtCodigoBarras != null) {
            txtCodigoBarras.setOnAction(event -> buscarPorCodigoBarras());
        }
        
        // Configurar búsqueda en tiempo real
        if (txtBuscarProducto != null) {
            txtBuscarProducto.textProperty().addListener((observable, oldValue, newValue) -> {
                if (newValue != null && newValue.length() >= 2) {
                    buscarProductos(newValue);
                }
            });
        }
        
        // Configurar botones
        if (btnLimpiarCarrito != null) {
            btnLimpiarCarrito.setOnAction(event -> limpiarCarrito());
        }
        
        if (btnCrearOrden != null) {
            btnCrearOrden.setOnAction(event -> crearOrden());
        }
        
        if (btnAumentarCantidad != null) {
            btnAumentarCantidad.setOnAction(event -> aumentarCantidad());
        }
        
        if (btnDisminuirCantidad != null) {
            btnDisminuirCantidad.setOnAction(event -> disminuirCantidad());
        }
        
        logger.debug("UI configurada para terminal: {}", terminalId);
    }
    
    /**
     * Cargar datos iniciales (mesas, membresías, etc.)
     */
    protected abstract void cargarDatosIniciales();
    
    /**
     * Actualizar totales del carrito en la UI
     */
    protected void actualizarTotalesUI() {
        if (lblSubtotal != null) {
            lblSubtotal.setText(String.format("$%.2f", carritoService.getSubtotal()));
        }
        
        if (lblIVA != null) {
            lblIVA.setText(String.format("$%.2f", carritoService.getIva()));
        }
        
        if (lblTotal != null) {
            lblTotal.setText(String.format("$%.2f", carritoService.getTotal()));
        }
        
        // Actualizar estado de botones
        if (btnCrearOrden != null) {
            btnCrearOrden.setDisable(carritoService.estaVacio());
        }
        
        if (btnLimpiarCarrito != null) {
            btnLimpiarCarrito.setDisable(carritoService.estaVacio());
        }
        
        logger.debug("Totales UI actualizados - Total: ${}", carritoService.getTotal());
    }
    
    // ========== MÉTODOS PÚBLICOS (para FXML) ==========
    
    /**
     * Buscar producto por código de barras
     */
    @FXML
    public void buscarPorCodigoBarras() {
        try {
            String codigo = txtCodigoBarras.getText().trim();
            if (codigo.isEmpty()) {
                txtCodigoBarras.requestFocus();
                return;
            }
            
            boolean agregado = carritoService.agregarPorCodigoBarras(codigo, 1, "");
            
            if (agregado) {
                // Limpiar campo y mantener foco
                txtCodigoBarras.clear();
                txtCodigoBarras.requestFocus();
                
                // Actualizar UI
                actualizarTotalesUI();
                
                mostrarExito("Producto agregado", "Producto escaneado y agregado al carrito");
            } else {
                mostrarError("Producto no encontrado", 
                    "No se encontró producto con código: " + codigo);
                txtCodigoBarras.selectAll();
                txtCodigoBarras.requestFocus();
            }
            
        } catch (Exception e) {
            logger.error("Error buscando por código de barras: {}", e.getMessage());
            mostrarError("Error", "No se pudo buscar el producto: " + e.getMessage());
        }
    }
    
    /**
     * Buscar productos por nombre
     */
    @FXML
    public void buscarProductos(String busqueda) {
        // Este método debe ser implementado por cada terminal
        // para mostrar resultados de búsqueda
        logger.info("Búsqueda de productos: {}", busqueda);
    }
    
    /**
     * Aumentar cantidad del item seleccionado
     */
    @FXML
    public void aumentarCantidad() {
        // Implementar en controladores específicos
        logger.info("Aumentar cantidad - Terminal: {}", terminalId);
    }
    
    /**
     * Disminuir cantidad del item seleccionado
     */
    @FXML
    public void disminuirCantidad() {
        // Implementar en controladores específicos
        logger.info("Disminuir cantidad - Terminal: {}", terminalId);
    }
    
    /**
     * Limpiar todo el carrito
     */
    @FXML
    public void limpiarCarrito() {
        carritoService.limpiar();
        actualizarTotalesUI();
        limpiarCamposCliente();
        
        mostrarInfo("Carrito limpiado", "Todos los productos han sido removidos del carrito");
    }
    
    /**
     * Crear nueva orden desde el carrito
     */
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
            
            // Obtener datos del formulario
            Long mesaId = obtenerMesaIdSeleccionada();
            String cliente = txtCliente.getText().trim();
            String dui = txtDUI.getText().trim();
            String telefono = txtTelefono.getText().trim();
            String email = txtEmail.getText().trim();
            String observaciones = txtNotas.getText().trim();
            
            // Crear orden
            var ordenOpt = ordenService.crearOrdenDesdeCarrito(
                carritoService, mesaId, cliente, dui, telefono, 
                email, observaciones, terminalSession.getUsuarioId().longValue()
            );
            
            if (ordenOpt.isPresent()) {
                var orden = ordenOpt.get();
                
                mostrarExito("✅ ORDEN CREADA", 
                    String.format("Orden #%s creada exitosamente\nTotal: $%.2f", 
                        orden.getNumeroOrden(), orden.getTotal()));
                
                // Limpiar formulario
                limpiarFormularioCompleto();
                
                logger.info("Orden creada exitosamente: {}", orden.getNumeroOrden());
            } else {
                mostrarError("Error creando orden", 
                    "No se pudo crear la orden. Verifique los datos e intente nuevamente.");
            }
            
        } catch (Exception e) {
            logger.error("Error creando orden: {}", e.getMessage(), e);
            mostrarError("Error", "No se pudo crear la orden: " + e.getMessage());
        }
    }
    
    /**
     * Obtener ID de mesa seleccionada
     */
    protected Long obtenerMesaIdSeleccionada() {
        // Implementar según tu sistema de mesas
        // Retornar null para "Para llevar"
        return null;
    }
    
    /**
     * Limpiar campos del cliente
     */
    protected void limpiarCamposCliente() {
        if (txtCliente != null) txtCliente.clear();
        if (txtDUI != null) txtDUI.clear();
        if (txtTelefono != null) txtTelefono.clear();
        if (txtEmail != null) txtEmail.clear();
        if (txtNotas != null) txtNotas.clear();
        if (cbMesa != null) cbMesa.getSelectionModel().clearSelection();
        if (cbMembresia != null) cbMembresia.getSelectionModel().select(0);
    }
    
    /**
     * Limpiar formulario completo
     */
    protected void limpiarFormularioCompleto() {
        limpiarCamposCliente();
        carritoService.limpiar();
        actualizarTotalesUI();
    }
    
    /**
     * Actualizar vista (para botón "Actualizar")
     */
    @FXML
    public void actualizarVista() {
        try {
            cargarDatosIniciales();
            actualizarTotalesUI();
            TerminalManager.getInstance().actualizarActividad(terminalId);
            
            mostrarInfo("Vista actualizada", "Datos refrescados correctamente");
            
        } catch (Exception e) {
            logger.error("Error actualizando vista: {}", e.getMessage());
            mostrarError("Error", "No se pudo actualizar la vista: " + e.getMessage());
        }
    }
    
    // ========== MÉTODOS UTILITARIOS ==========
    
    /**
     * Mostrar mensaje de error
     */
    protected void mostrarError(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
    
    /**
     * Mostrar mensaje de éxito
     */
    protected void mostrarExito(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
    
    /**
     * Mostrar mensaje informativo
     */
    protected void mostrarInfo(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
    
    // ========== GETTERS Y SETTERS ==========
    
    public void setTerminalId(String terminalId) {
        this.terminalId = terminalId;
    }
    
    public void setTerminalNombre(String terminalNombre) {
        this.terminalNombre = terminalNombre;
    }
    
    public void setUsuarioId(Integer usuarioId) {
        this.usuarioId = usuarioId;
    }
    
    public String getTerminalId() {
        return terminalId;
    }
    
    public String getTerminalNombre() {
        return terminalNombre;
    }
    
    public CarritoService getCarritoService() {
        return carritoService;
    }
    
    public OrdenService getOrdenService() {
        return ordenService;
    }
    
    public TerminalSession getTerminalSession() {
        return terminalSession;
    }
    
    /**
     * Ver órdenes activas
     */
    @FXML
    public void verOrdenes() {
        mostrarInfo("Ver Órdenes", "Funcionalidad en desarrollo");
        logger.info("Ver órdenes - Terminal: {}", terminalId);
    }
    
    /**
     * Cerrar sesión de terminal
     */
    @FXML
    public void cerrarSesion() {
        try {
            TerminalManager.getInstance().cerrarSesion(terminalId);
            logger.info("Sesión cerrada - Terminal: {}", terminalId);
            
            // Aquí se cerraría la ventana y volvería al login/dashboard
            mostrarInfo("Sesión Cerrada", "Sesión de terminal cerrada correctamente");
            
        } catch (Exception e) {
            logger.error("Error cerrando sesión: {}", e.getMessage());
        }
    }
}