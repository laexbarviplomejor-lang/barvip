package com.barvip.controller;

import com.barvip.dao.*;
import com.barvip.model.*;
import com.barvip.model.venta.*;
import com.barvip.util.SessionManager;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

/**
 * CONTROLADOR DE PAGOS - MÓDULO CRÍTICO (VERSIÓN CORREGIDA)
 * =====================================
 * Compatible con modelos existentes del sistema
 */
public class PagosController {
    
    private static final Logger logger = LoggerFactory.getLogger(PagosController.class);
    
    // ===== DAOs =====
    private OrdenDAO ordenDAO;
    private PagoDAO pagoDAO;
    private MesaDAO mesaDAO;
    
    // ===== TABLA DE ÓRDENES PENDIENTES =====
    @FXML private TableView<Orden> tablaOrdenesPendientes;
    @FXML private TableColumn<Orden, String> colNumeroOrden;
    @FXML private TableColumn<Orden, String> colMesa;
    @FXML private TableColumn<Orden, String> colMesero;
    @FXML private TableColumn<Orden, String> colFecha;
    @FXML private TableColumn<Orden, String> colTotal;
    @FXML private TableColumn<Orden, String> colEstado;
    
    // ===== DETALLES DE ORDEN SELECCIONADA =====
    @FXML private Label lblNumeroOrden;
    @FXML private Label lblMesaNumero;
    @FXML private Label lblMesero;
    @FXML private Label lblFechaCreacion;
    @FXML private TableView<OrdenDetalle> tablaDetalles;
    @FXML private TableColumn<OrdenDetalle, String> colProducto;
    @FXML private TableColumn<OrdenDetalle, Integer> colCantidad;
    @FXML private TableColumn<OrdenDetalle, String> colPrecioUnitario;
    @FXML private TableColumn<OrdenDetalle, String> colSubtotalItem;
    
    // ===== TOTALES =====
    @FXML private Label lblSubtotal;
    @FXML private Label lblIVA;
    @FXML private Label lblDescuento;
    @FXML private Label lblPropina;
    @FXML private Label lblTotalFinal;
    
    // ===== PAGO =====
    @FXML private ComboBox<String> cmbMetodoPago;
    @FXML private TextField txtMontoPagado;
    @FXML private Label lblCambio;
    @FXML private TextField txtPropina;
    @FXML private TextField txtDescuentoPorcentaje;
    @FXML private TextArea txtNotasPago;
    @FXML private TextField txtReferenciaPago;
    
    // ===== BOTONES =====
    @FXML private Button btnProcesarPago;
    @FXML private Button btnCancelarOrden;
    @FXML private Button btnImprimirPrecuenta;
    @FXML private Button btnActualizar;
    
    // ===== CAJA =====
    @FXML private Label lblEstadoCaja;
    @FXML private Label lblMontoInicial;
    @FXML private Label lblVentasCaja;
    @FXML private Label lblEfectivoCaja;
    @FXML private Button btnAbrirCaja;
    @FXML private Button btnCerrarCaja;
    @FXML private Button btnReporteCaja;
    
    // ===== DATOS =====
    private ObservableList<Orden> ordenesPendientes = FXCollections.observableArrayList();
    private Orden ordenSeleccionada;
    private BigDecimal montoInicial = BigDecimal.ZERO;
    private boolean cajaAbierta = false;
    
    @FXML
    public void initialize() {
        logger.info("Inicializando PagosController...");
        
        try {
            inicializarDAOs();
            configurarTablaOrdenes();
            configurarTablaDetalles();
            configurarMetodosPago();
            cargarOrdenesPendientes();
            configurarListeners();
            verificarEstadoCaja();
            
            logger.info("✅ PagosController inicializado correctamente");
            
        } catch (Exception e) {
            logger.error("❌ Error inicializando PagosController", e);
            mostrarError("Error de inicialización", "No se pudo inicializar el módulo de pagos: " + e.getMessage());
        }
    }
    
    private void inicializarDAOs() {
        this.ordenDAO = new OrdenDAO();
        this.pagoDAO = new PagoDAO();
        this.mesaDAO = new MesaDAO();
        logger.info("DAOs inicializados");
    }
    
    private void configurarTablaOrdenes() {
        colNumeroOrden.setCellValueFactory(new PropertyValueFactory<>("numeroOrden"));
        
        colMesa.setCellValueFactory(cellData -> {
            Orden orden = cellData.getValue();
            if (orden.getMesaId() != null) {
                try {
                    Optional<Mesa> mesa = mesaDAO.buscarPorId(orden.getMesaId());
                    return new SimpleStringProperty(mesa.isPresent() ? mesa.get().getNumeroMesa() : "N/A");
                } catch (SQLException e) {
                    return new SimpleStringProperty("Error");
                }
            }
            return new SimpleStringProperty("Sin mesa");
        });
        
        colMesero.setCellValueFactory(cellData -> {
            // Usar observaciones o notas como campo temporal para mesero
            String mesero = cellData.getValue().getObservaciones();
            return new SimpleStringProperty(mesero != null && !mesero.isEmpty() ? mesero : "N/A");
        });
        
        colFecha.setCellValueFactory(cellData -> {
            LocalDateTime fecha = cellData.getValue().getFechaCreacion();
            String fechaStr = fecha != null ? fecha.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")) : "N/A";
            return new SimpleStringProperty(fechaStr);
        });
        
        colTotal.setCellValueFactory(cellData -> {
            BigDecimal total = cellData.getValue().getTotal();
            return new SimpleStringProperty("$" + (total != null ? total.setScale(2, RoundingMode.HALF_UP) : "0.00"));
        });
        
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        
        tablaOrdenesPendientes.setItems(ordenesPendientes);
    }
    
    private void configurarTablaDetalles() {
        colProducto.setCellValueFactory(cellData -> 
            new SimpleStringProperty(cellData.getValue().getNombreProducto())
        );
        
        colCantidad.setCellValueFactory(new PropertyValueFactory<>("cantidad"));
        
        colPrecioUnitario.setCellValueFactory(cellData -> 
            new SimpleStringProperty("$" + cellData.getValue().getPrecioUnitario().setScale(2, RoundingMode.HALF_UP))
        );
        
        colSubtotalItem.setCellValueFactory(cellData -> 
            new SimpleStringProperty("$" + cellData.getValue().getSubtotal().setScale(2, RoundingMode.HALF_UP))
        );
    }
    
    private void configurarMetodosPago() {
        cmbMetodoPago.setItems(FXCollections.observableArrayList(
            "EFECTIVO",
            "TARJETA_DEBITO",
            "TARJETA_CREDITO",
            "TRANSFERENCIA",
            "CHEQUE",
            "MIXTO"
        ));
        cmbMetodoPago.getSelectionModel().selectFirst();
    }
    
    private void configurarListeners() {
        tablaOrdenesPendientes.getSelectionModel().selectedItemProperty().addListener(
            (obs, oldSelection, newSelection) -> {
                if (newSelection != null) {
                    seleccionarOrden(newSelection);
                }
            }
        );
        
        txtMontoPagado.textProperty().addListener((obs, oldVal, newVal) -> {
            calcularCambio();
        });
        
        txtDescuentoPorcentaje.textProperty().addListener((obs, oldVal, newVal) -> {
            aplicarDescuento();
        });
        
        txtPropina.textProperty().addListener((obs, oldVal, newVal) -> {
            aplicarPropina();
        });
    }
    
    @FXML
    private void cargarOrdenesPendientes() {
        try {
            logger.info("Cargando órdenes pendientes...");
            List<Orden> ordenes = ordenDAO.obtenerOrdenesPendientes();
            ordenesPendientes.clear();
            ordenesPendientes.addAll(ordenes);
            logger.info("✅ {} órdenes cargadas", ordenes.size());
        } catch (SQLException e) {
            logger.error("❌ Error cargando órdenes", e);
            mostrarError("Error", "No se pudieron cargar las órdenes: " + e.getMessage());
        }
    }
    
    private void seleccionarOrden(Orden orden) {
        try {
            this.ordenSeleccionada = orden;
            
            // Cargar detalles completos
            Orden ordenCompleta = ordenDAO.obtenerPorId(orden.getId());
            if (ordenCompleta == null) {
                mostrarError("Error", "No se pudo cargar la orden completa");
                return;
            }
            
            // Mostrar información
            lblNumeroOrden.setText(ordenCompleta.getNumeroOrden());
            lblFechaCreacion.setText(ordenCompleta.getFechaCreacion().format(
                DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")
            ));
            
            // Mesa
            if (ordenCompleta.getMesaId() != null) {
                Optional<Mesa> mesa = mesaDAO.buscarPorId(ordenCompleta.getMesaId());
                lblMesaNumero.setText(mesa.isPresent() ? mesa.get().getNumeroMesa() : "N/A");
            } else {
                lblMesaNumero.setText("Para llevar");
            }
            
            // Mesero (usar observaciones temporalmente)
            lblMesero.setText(ordenCompleta.getObservaciones() != null ? 
                ordenCompleta.getObservaciones() : "N/A");
            
            // Detalles
            if (ordenCompleta.getDetalles() != null) {
                tablaDetalles.setItems(FXCollections.observableArrayList(ordenCompleta.getDetalles()));
            }
            
            // Totales
            actualizarTotales(ordenCompleta);
            
            // Limpiar campos de pago
            limpiarCamposPago();
            
            logger.info("✅ Orden seleccionada: {}", orden.getNumeroOrden());
            
        } catch (SQLException e) {
            logger.error("❌ Error cargando detalles de orden", e);
            mostrarError("Error", "No se pudieron cargar los detalles: " + e.getMessage());
        }
    }
    
    private void actualizarTotales(Orden orden) {
        BigDecimal subtotal = orden.getSubtotal() != null ? orden.getSubtotal() : BigDecimal.ZERO;
        BigDecimal iva = orden.getIva() != null ? orden.getIva() : BigDecimal.ZERO;
        BigDecimal descuento = orden.getDescuento() != null ? orden.getDescuento() : BigDecimal.ZERO;
        BigDecimal total = orden.getTotal() != null ? orden.getTotal() : BigDecimal.ZERO;
        
        lblSubtotal.setText("$" + subtotal.setScale(2, RoundingMode.HALF_UP));
        lblIVA.setText("$" + iva.setScale(2, RoundingMode.HALF_UP));
        lblDescuento.setText("$" + descuento.setScale(2, RoundingMode.HALF_UP));
        lblPropina.setText("$" + BigDecimal.ZERO.setScale(2));
        lblTotalFinal.setText("$" + total.setScale(2, RoundingMode.HALF_UP));
    }
    
    @FXML
    private void procesarPago() {
        if (!validarPago()) {
            return;
        }
        
        try {
            Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
            confirmacion.setTitle("Confirmar Pago");
            confirmacion.setHeaderText("¿Procesar pago de la orden " + ordenSeleccionada.getNumeroOrden() + "?");
            confirmacion.setContentText("Total a pagar: $" + ordenSeleccionada.getTotal());
            
            Optional<ButtonType> resultado = confirmacion.showAndWait();
            if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
                
                // Crear registro de pago
                Pago pago = new Pago();
                pago.setOrdenId(ordenSeleccionada.getId().intValue());
                pago.setMetodoPago(cmbMetodoPago.getValue());
                pago.setMonto(new BigDecimal(txtMontoPagado.getText()));
                pago.setReferencia(txtReferenciaPago.getText());
                pago.setFechaPago(LocalDateTime.now());
                pago.setUsuarioRegistro(SessionManager.getUsuarioActual().getNombre());
                
                // Guardar pago
                pagoDAO.crear(pago);
                
                // Actualizar orden a PAGADA
                ordenSeleccionada.setEstado("PAGADA");
                ordenSeleccionada.setFechaCierre(LocalDateTime.now());
                ordenDAO.actualizar(ordenSeleccionada);
                
                // Liberar mesa si tiene
                if (ordenSeleccionada.getMesaId() != null) {
                    Optional<Mesa> mesaOpt = mesaDAO.buscarPorId(ordenSeleccionada.getMesaId());
                    if (mesaOpt.isPresent()) {
                        Mesa mesa = mesaOpt.get();
                        mesa.setEstado(EstadoMesa.LIMPIEZA);
                        mesa.setHoraOcupacion(null);
                        mesaDAO.actualizar(mesa);
                    }
                }
                
                logger.info("✅ Pago procesado: Orden {} - ${}", 
                    ordenSeleccionada.getNumeroOrden(), pago.getMonto());
                
                mostrarExito("Pago Procesado", 
                    "El pago se procesó correctamente.\n\nCambio: $" + lblCambio.getText());
                
                cargarOrdenesPendientes();
                limpiarSeleccion();
            }
            
        } catch (Exception e) {
            logger.error("❌ Error procesando pago", e);
            mostrarError("Error", "No se pudo procesar el pago: " + e.getMessage());
        }
    }
    
    private boolean validarPago() {
        if (ordenSeleccionada == null) {
            mostrarAdvertencia("Seleccionar Orden", "Debe seleccionar una orden para procesar el pago.");
            return false;
        }
        
        if (txtMontoPagado.getText().isEmpty()) {
            mostrarAdvertencia("Monto Requerido", "Debe ingresar el monto pagado.");
            txtMontoPagado.requestFocus();
            return false;
        }
        
        try {
            BigDecimal montoPagado = new BigDecimal(txtMontoPagado.getText());
            if (montoPagado.compareTo(ordenSeleccionada.getTotal()) < 0) {
                mostrarAdvertencia("Monto Insuficiente", 
                    "El monto pagado es menor que el total de la orden.");
                return false;
            }
        } catch (NumberFormatException e) {
            mostrarAdvertencia("Monto Inválido", "El monto ingresado no es válido.");
            return false;
        }
        
        return true;
    }
    
    private void calcularCambio() {
        if (ordenSeleccionada == null || txtMontoPagado.getText().isEmpty()) {
            lblCambio.setText("$0.00");
            return;
        }
        
        try {
            BigDecimal montoPagado = new BigDecimal(txtMontoPagado.getText());
            BigDecimal cambio = montoPagado.subtract(ordenSeleccionada.getTotal());
            lblCambio.setText("$" + cambio.max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP));
        } catch (NumberFormatException e) {
            lblCambio.setText("$0.00");
        }
    }
    
    private void aplicarDescuento() {
        if (ordenSeleccionada == null || txtDescuentoPorcentaje.getText().isEmpty()) {
            return;
        }
        
        try {
            BigDecimal porcentaje = new BigDecimal(txtDescuentoPorcentaje.getText());
            BigDecimal descuento = ordenSeleccionada.getSubtotal()
                .multiply(porcentaje)
                .divide(new BigDecimal(100), 2, RoundingMode.HALF_UP);
            
            ordenSeleccionada.setDescuento(descuento);
            
            // Recalcular total manualmente
            BigDecimal nuevoTotal = ordenSeleccionada.getSubtotal()
                .add(ordenSeleccionada.getIva())
                .subtract(descuento);
            ordenSeleccionada.setTotal(nuevoTotal);
            
            actualizarTotales(ordenSeleccionada);
        } catch (NumberFormatException e) {
            // Ignorar entrada inválida
        }
    }
    
    private void aplicarPropina() {
        if (ordenSeleccionada == null || txtPropina.getText().isEmpty()) {
            lblPropina.setText("$0.00");
            return;
        }
        
        try {
            BigDecimal propina = new BigDecimal(txtPropina.getText());
            lblPropina.setText("$" + propina.setScale(2, RoundingMode.HALF_UP));
            
            BigDecimal totalConPropina = ordenSeleccionada.getTotal().add(propina);
            lblTotalFinal.setText("$" + totalConPropina.setScale(2, RoundingMode.HALF_UP));
        } catch (NumberFormatException e) {
            lblPropina.setText("$0.00");
        }
    }
    
    @FXML
    private void imprimirPrecuenta() {
        if (ordenSeleccionada == null) {
            mostrarAdvertencia("Seleccionar Orden", "Debe seleccionar una orden.");
            return;
        }
        mostrarInfo("Precuenta", "Funcionalidad de impresión en desarrollo.");
    }
    
    @FXML
    private void cancelarOrden() {
        if (ordenSeleccionada == null) {
            mostrarAdvertencia("Seleccionar Orden", "Debe seleccionar una orden para cancelar.");
            return;
        }
        
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Cancelar Orden");
        confirmacion.setHeaderText("¿Cancelar la orden " + ordenSeleccionada.getNumeroOrden() + "?");
        confirmacion.setContentText("Esta acción no se puede deshacer.");
        
        Optional<ButtonType> resultado = confirmacion.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            try {
                ordenSeleccionada.setEstado("CANCELADA");
                ordenDAO.actualizar(ordenSeleccionada);
                
                if (ordenSeleccionada.getMesaId() != null) {
                    Optional<Mesa> mesaOpt = mesaDAO.buscarPorId(ordenSeleccionada.getMesaId());
                    if (mesaOpt.isPresent()) {
                        Mesa mesa = mesaOpt.get();
                        mesa.setEstado(EstadoMesa.DISPONIBLE);
                        mesaDAO.actualizar(mesa);
                    }
                }
                
                logger.info("Orden cancelada: {}", ordenSeleccionada.getNumeroOrden());
                mostrarInfo("Orden Cancelada", "La orden ha sido cancelada.");
                
                cargarOrdenesPendientes();
                limpiarSeleccion();
                
            } catch (SQLException e) {
                logger.error("Error cancelando orden", e);
                mostrarError("Error", "No se pudo cancelar la orden: " + e.getMessage());
            }
        }
    }
    
    private void verificarEstadoCaja() {
        cajaAbierta = true;
        actualizarEstadoCaja();
    }
    
    private void actualizarEstadoCaja() {
        if (cajaAbierta) {
            lblEstadoCaja.setText("ABIERTA");
            lblEstadoCaja.setStyle("-fx-text-fill: green; -fx-font-weight: bold;");
            btnAbrirCaja.setDisable(true);
            btnCerrarCaja.setDisable(false);
            btnProcesarPago.setDisable(false);
        } else {
            lblEstadoCaja.setText("CERRADA");
            lblEstadoCaja.setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
            btnAbrirCaja.setDisable(false);
            btnCerrarCaja.setDisable(true);
            btnProcesarPago.setDisable(true);
        }
    }
    
    @FXML
    private void abrirCaja() {
        TextInputDialog dialog = new TextInputDialog("0.00");
        dialog.setTitle("Abrir Caja");
        dialog.setHeaderText("Apertura de Caja");
        dialog.setContentText("Monto inicial en efectivo:");
        
        Optional<String> result = dialog.showAndWait();
        result.ifPresent(monto -> {
            try {
                montoInicial = new BigDecimal(monto);
                cajaAbierta = true;
                actualizarEstadoCaja();
                lblMontoInicial.setText("$" + montoInicial.setScale(2, RoundingMode.HALF_UP));
                
                logger.info("✅ Caja abierta - Monto inicial: ${}", montoInicial);
                mostrarInfo("Caja Abierta", "La caja ha sido abierta correctamente.");
                
            } catch (NumberFormatException e) {
                mostrarError("Error", "Monto inválido.");
            }
        });
    }
    
    @FXML
    private void cerrarCaja() {
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Cerrar Caja");
        confirmacion.setHeaderText("¿Cerrar la caja?");
        confirmacion.setContentText("Asegúrese de haber procesado todos los pagos.");
        
        Optional<ButtonType> resultado = confirmacion.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            cajaAbierta = false;
            actualizarEstadoCaja();
            
            logger.info("✅ Caja cerrada");
            mostrarInfo("Caja Cerrada", "La caja ha sido cerrada.");
        }
    }
    
    @FXML
    private void generarReporteCaja() {
        mostrarInfo("Reporte de Caja", "Funcionalidad en desarrollo.");
    }
    
    private void limpiarCamposPago() {
        txtMontoPagado.clear();
        txtPropina.clear();
        txtDescuentoPorcentaje.clear();
        txtNotasPago.clear();
        txtReferenciaPago.clear();
        lblCambio.setText("$0.00");
    }
    
    private void limpiarSeleccion() {
        ordenSeleccionada = null;
        tablaDetalles.getItems().clear();
        lblNumeroOrden.setText("-");
        lblMesaNumero.setText("-");
        lblMesero.setText("-");
        lblFechaCreacion.setText("-");
        lblSubtotal.setText("$0.00");
        lblIVA.setText("$0.00");
        lblDescuento.setText("$0.00");
        lblPropina.setText("$0.00");
        lblTotalFinal.setText("$0.00");
        limpiarCamposPago();
    }
    
    private void mostrarError(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
    
    private void mostrarAdvertencia(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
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
    
    private void mostrarInfo(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
