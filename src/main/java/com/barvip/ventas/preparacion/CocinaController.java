package com.barvip.ventas.preparacion;

import javafx.application.Platform;
import javafx.beans.property.*;
import javafx.collections.*;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URL;
import java.sql.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

import static com.barvip.ventas.config.DatabaseConfig.getConnection;

/**
 * CONTROLADOR DEL MÓDULO DE COCINA/PREPARACIÓN
 * Muestra órdenes pendientes en tiempo real para preparación
 * 
 * @author BARVIP System
 * @version 2.0
 */
public class CocinaController implements Initializable {
    private static final Logger logger = LoggerFactory.getLogger(CocinaController.class);
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");
    
    // ========== COMPONENTES UI ==========
    
    @FXML private Label lblHoraActual;
    @FXML private Label lblOrdenesPendientes;
    @FXML private Label lblOrdenesEnPreparacion;
    @FXML private Label lblOrdenesListas;
    
    // Tabla de Órdenes Pendientes
    @FXML private TableView<OrdenCocina> tblOrdenesPendientes;
    @FXML private TableColumn<OrdenCocina, String> colNumeroOrden;
    @FXML private TableColumn<OrdenCocina, LocalDateTime> colHora;
    @FXML private TableColumn<OrdenCocina, String> colMesa;
    @FXML private TableColumn<OrdenCocina, String> colProductos;
    @FXML private TableColumn<OrdenCocina, String> colEstado;
    @FXML private TableColumn<OrdenCocina, Void> colAcciones;
    
    // ListView de Detalles
    @FXML private ListView<String> lvDetallesOrden;
    
    // Botones
    @FXML private Button btnIniciarPreparacion;
    @FXML private Button btnMarcarLista;
    @FXML private Button btnCancelarOrden;
    @FXML private Button btnActualizar;
    
    // Filtros
    @FXML private ComboBox<String> cbFiltroEstado;
    @FXML private ComboBox<String> cbFiltroTipo;
    
    // ========== VARIABLES DE INSTANCIA ==========
    
    private ObservableList<OrdenCocina> listaOrdenes;
    private Timer actualizadorTimer;
    private OrdenCocina ordenSeleccionada;
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        logger.info("Inicializando Módulo de Cocina/Preparación");
        
        try {
            listaOrdenes = FXCollections.observableArrayList();
            
            configurarUI();
            configurarTabla();
            configurarFiltros();
            cargarOrdenesPendientes();
            iniciarActualizadorAutomatico();
            
            logger.info("✅ Módulo de Cocina inicializado correctamente");
            
        } catch (Exception e) {
            logger.error("❌ Error inicializando Módulo de Cocina: {}", e.getMessage(), e);
            mostrarError("Error de Inicialización", 
                "No se pudo inicializar el módulo: " + e.getMessage());
        }
    }
    
    /**
     * Configurar componentes de UI
     */
    private void configurarUI() {
        if (lblHoraActual != null) {
            actualizarHora();
        }
        
        // Configurar ListView de detalles
        if (lvDetallesOrden != null) {
            lvDetallesOrden.setPlaceholder(new Label("Seleccione una orden para ver detalles"));
        }
        
        // Deshabilitar botones inicialmente
        if (btnIniciarPreparacion != null) btnIniciarPreparacion.setDisable(true);
        if (btnMarcarLista != null) btnMarcarLista.setDisable(true);
        if (btnCancelarOrden != null) btnCancelarOrden.setDisable(true);
        
        logger.debug("UI configurada");
    }
    
    /**
     * Configurar tabla de órdenes
     */
    private void configurarTabla() {
        if (tblOrdenesPendientes == null) return;
        
        // Configurar columnas
        colNumeroOrden.setCellValueFactory(data -> 
            new SimpleStringProperty(data.getValue().getNumeroOrden()));
        
        colHora.setCellValueFactory(data -> 
            new SimpleObjectProperty<>(data.getValue().getFechaOrden()));
        colHora.setCellFactory(col -> new TableCell<OrdenCocina, LocalDateTime>() {
            @Override
            protected void updateItem(LocalDateTime item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item.format(DateTimeFormatter.ofPattern("HH:mm")));
                    
                    // Resaltar órdenes antiguas (más de 30 minutos)
                    long minutos = Duration.between(item, LocalDateTime.now()).toMinutes();
                    if (minutos > 30) {
                        setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
                    } else if (minutos > 15) {
                        setStyle("-fx-background-color: #f39c12; -fx-text-fill: white;");
                    } else {
                        setStyle("");
                    }
                }
            }
        });
        
        colMesa.setCellValueFactory(data -> 
            new SimpleStringProperty(data.getValue().getMesa()));
        
        colProductos.setCellValueFactory(data -> 
            new SimpleStringProperty(data.getValue().getCantidadProductos() + " items"));
        
        colEstado.setCellValueFactory(data -> 
            new SimpleStringProperty(data.getValue().getEstado()));
        colEstado.setCellFactory(col -> new TableCell<OrdenCocina, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    switch (item) {
                        case "PENDIENTE":
                            setStyle("-fx-background-color: #f39c12; -fx-text-fill: white; -fx-font-weight: bold;");
                            break;
                        case "EN_PREPARACION":
                            setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold;");
                            break;
                        case "LISTA":
                            setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold;");
                            break;
                        default:
                            setStyle("");
                    }
                }
            }
        });
        
        // Configurar columna de acciones
        configurarColumnaAcciones();
        
        // Listener de selección
        tblOrdenesPendientes.getSelectionModel().selectedItemProperty().addListener(
            (obs, oldSelection, newSelection) -> {
                if (newSelection != null) {
                    ordenSeleccionada = newSelection;
                    cargarDetallesOrden(newSelection);
                    actualizarBotones(newSelection);
                }
            }
        );
        
        tblOrdenesPendientes.setItems(listaOrdenes);
        
        logger.debug("Tabla configurada");
    }
    
    /**
     * Configurar columna de acciones con botones
     */
    private void configurarColumnaAcciones() {
        if (colAcciones == null) return;
        
        colAcciones.setCellFactory(col -> new TableCell<OrdenCocina, Void>() {
            private final Button btnAccion = new Button();
            
            {
                btnAccion.setMaxWidth(Double.MAX_VALUE);
                btnAccion.setOnAction(event -> {
                    OrdenCocina orden = getTableView().getItems().get(getIndex());
                    realizarAccionRapida(orden);
                });
            }
            
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    OrdenCocina orden = getTableView().getItems().get(getIndex());
                    
                    switch (orden.getEstado()) {
                        case "PENDIENTE":
                            btnAccion.setText("▶️ Iniciar");
                            btnAccion.setStyle("-fx-background-color: #3498db; -fx-text-fill: white;");
                            break;
                        case "EN_PREPARACION":
                            btnAccion.setText("✅ Listo");
                            btnAccion.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white;");
                            break;
                        case "LISTA":
                            btnAccion.setText("🚀 Entregado");
                            btnAccion.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white;");
                            break;
                        default:
                            btnAccion.setText("⚪");
                            btnAccion.setStyle("");
                    }
                    
                    setGraphic(btnAccion);
                }
            }
        });
    }
    
    /**
     * Configurar filtros
     */
    private void configurarFiltros() {
        if (cbFiltroEstado != null) {
            cbFiltroEstado.getItems().addAll(
                "Todos los estados",
                "PENDIENTE",
                "EN_PREPARACION",
                "LISTA"
            );
            cbFiltroEstado.getSelectionModel().selectFirst();
            cbFiltroEstado.setOnAction(e -> aplicarFiltros());
        }
        
        if (cbFiltroTipo != null) {
            cbFiltroTipo.getItems().addAll(
                "Todos los tipos",
                "Mesa",
                "Para llevar",
                "Delivery"
            );
            cbFiltroTipo.getSelectionModel().selectFirst();
            cbFiltroTipo.setOnAction(e -> aplicarFiltros());
        }
    }
    
    /**
     * Cargar órdenes pendientes desde la base de datos
     */
    private void cargarOrdenesPendientes() {
        try (Connection conn = getConnection()) {
            String sql = 
                "SELECT o.id, o.numero_orden, o.fecha_creacion, o.estado, " +
                "       o.estado, m.numero_mesa, " +
                "       COUNT(od.id) as cantidad_productos " +
                "FROM ordenes o " +
                "LEFT JOIN mesas m ON o.mesa_id = m.id " +
                "LEFT JOIN orden_detalles od ON o.id = od.orden_id " +
                "WHERE o.estado IN ('PENDIENTE', 'EN_PREPARACION', 'LISTA') " +
                "AND DATE(o.fecha_creacion) = CURRENT_DATE " +
                "GROUP BY o.id, o.numero_orden, o.fecha_creacion, o.estado, o.estado, m.numero_mesa " +
                "ORDER BY o.fecha_creacion ASC";
            
            listaOrdenes.clear();
            
            try (PreparedStatement stmt = conn.prepareStatement(sql);
                 ResultSet rs = stmt.executeQuery()) {
                
                int pendientes = 0, enPreparacion = 0, listas = 0;
                
                while (rs.next()) {
                    OrdenCocina orden = new OrdenCocina(
                        rs.getLong("id"),
                        rs.getString("numero_orden"),
                        rs.getTimestamp("fecha_creacion").toLocalDateTime(),
                        rs.getString("estado_orden"),
                        rs.getString("numero_mesa"),
                        rs.getInt("cantidad_productos"),
                        rs.getString("estado")
                    );
                    
                    listaOrdenes.add(orden);
                    
                    // Contar por estado
                    switch (orden.getEstado()) {
                        case "PENDIENTE": pendientes++; break;
                        case "EN_PREPARACION": enPreparacion++; break;
                        case "LISTA": listas++; break;
                    }
                }
                
                // Actualizar contadores
                if (lblOrdenesPendientes != null) lblOrdenesPendientes.setText(String.valueOf(pendientes));
                if (lblOrdenesEnPreparacion != null) lblOrdenesEnPreparacion.setText(String.valueOf(enPreparacion));
                if (lblOrdenesListas != null) lblOrdenesListas.setText(String.valueOf(listas));
                
                logger.debug("Cargadas {} órdenes", listaOrdenes.size());
            }
            
        } catch (SQLException e) {
            logger.error("Error cargando órdenes: {}", e.getMessage());
            mostrarError("Error de Base de Datos", 
                "No se pudieron cargar las órdenes: " + e.getMessage());
        }
    }
    
    /**
     * Cargar detalles de una orden
     */
    private void cargarDetallesOrden(OrdenCocina orden) {
        if (lvDetallesOrden == null) return;
        
        try (Connection conn = getConnection()) {
            String sql = 
                "SELECT od.cantidad, p.nombre, od.notas " +
                "FROM orden_detalles od " +
                "JOIN productos p ON od.producto_id = p.id " +
                "WHERE od.orden_id = ? " +
                "ORDER BY p.nombre";
            
            lvDetallesOrden.getItems().clear();
            
            // Encabezado
            lvDetallesOrden.getItems().add("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
            lvDetallesOrden.getItems().add("📋 Orden: " + orden.getNumeroOrden());
            lvDetallesOrden.getItems().add("🕐 Hora: " + orden.getFechaOrden().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
            lvDetallesOrden.getItems().add("📍 Mesa: " + orden.getMesa());
            lvDetallesOrden.getItems().add("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
            lvDetallesOrden.getItems().add("");
            
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setLong(1, orden.getId());
                
                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        int cantidad = rs.getInt("cantidad");
                        String nombre = rs.getString("nombre");
                        String notas = rs.getString("notas");
                        
                        String detalle = String.format("• %dx %s", cantidad, nombre);
                        lvDetallesOrden.getItems().add(detalle);
                        
                        if (notas != null && !notas.trim().isEmpty()) {
                            lvDetallesOrden.getItems().add("   💬 " + notas);
                        }
                    }
                }
            }
            
        } catch (SQLException e) {
            logger.error("Error cargando detalles: {}", e.getMessage());
        }
    }
    
    /**
     * Actualizar botones según estado de la orden
     */
    private void actualizarBotones(OrdenCocina orden) {
        if (orden == null) return;
        
        String estado = orden.getEstado();
        
        if (btnIniciarPreparacion != null) {
            btnIniciarPreparacion.setDisable(!"PENDIENTE".equals(estado));
        }
        
        if (btnMarcarLista != null) {
            btnMarcarLista.setDisable(!"EN_PREPARACION".equals(estado));
        }
        
        if (btnCancelarOrden != null) {
            btnCancelarOrden.setDisable(false);
        }
    }
    
    /**
     * Realizar acción rápida desde botón de la tabla
     */
    private void realizarAccionRapida(OrdenCocina orden) {
        switch (orden.getEstado()) {
            case "PENDIENTE":
                iniciarPreparacionOrden(orden);
                break;
            case "EN_PREPARACION":
                marcarOrdenLista(orden);
                break;
            case "LISTA":
                marcarOrdenEntregada(orden);
                break;
        }
    }
    
    /**
     * Iniciar preparación de orden
     */
    @FXML
    private void iniciarPreparacion() {
        if (ordenSeleccionada != null) {
            iniciarPreparacionOrden(ordenSeleccionada);
        }
    }
    
    private void iniciarPreparacionOrden(OrdenCocina orden) {
        try (Connection conn = getConnection()) {
            String sql = "UPDATE ordenes SET estado = 'EN_PREPARACION' WHERE id = ?";
            
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setLong(1, orden.getId());
                stmt.executeUpdate();
                
                mostrarExito("Orden Iniciada", 
                    "Orden " + orden.getNumeroOrden() + " en preparación");
                
                cargarOrdenesPendientes();
                
                logger.info("Orden {} iniciada", orden.getNumeroOrden());
            }
            
        } catch (SQLException e) {
            logger.error("Error actualizando orden: {}", e.getMessage());
            mostrarError("Error", "No se pudo actualizar la orden: " + e.getMessage());
        }
    }
    
    /**
     * Marcar orden como lista
     */
    @FXML
    private void marcarLista() {
        if (ordenSeleccionada != null) {
            marcarOrdenLista(ordenSeleccionada);
        }
    }
    
    private void marcarOrdenLista(OrdenCocina orden) {
        try (Connection conn = getConnection()) {
            String sql = "UPDATE ordenes SET estado = 'LISTA' WHERE id = ?";
            
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setLong(1, orden.getId());
                stmt.executeUpdate();
                
                mostrarExito("Orden Lista", 
                    "Orden " + orden.getNumeroOrden() + " lista para servir");
                
                cargarOrdenesPendientes();
                
                logger.info("Orden {} lista", orden.getNumeroOrden());
            }
            
        } catch (SQLException e) {
            logger.error("Error actualizando orden: {}", e.getMessage());
            mostrarError("Error", "No se pudo actualizar la orden: " + e.getMessage());
        }
    }
    
    /**
     * Marcar orden como entregada
     */
    private void marcarOrdenEntregada(OrdenCocina orden) {
        try (Connection conn = getConnection()) {
            String sql = "UPDATE ordenes SET estado = 'ENTREGADA' WHERE id = ?";
            
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setLong(1, orden.getId());
                stmt.executeUpdate();
                
                mostrarExito("Orden Entregada", 
                    "Orden " + orden.getNumeroOrden() + " entregada al cliente");
                
                cargarOrdenesPendientes();
                
                logger.info("Orden {} entregada", orden.getNumeroOrden());
            }
            
        } catch (SQLException e) {
            logger.error("Error: {}", e.getMessage());
            mostrarError("Error", "No se pudo actualizar la orden: " + e.getMessage());
        }
    }
    
    /**
     * Cancelar orden
     */
    @FXML
    private void cancelarOrden() {
        if (ordenSeleccionada == null) return;
        
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Cancelar Orden");
        confirmacion.setHeaderText("¿Cancelar orden " + ordenSeleccionada.getNumeroOrden() + "?");
        confirmacion.setContentText("Esta acción no se puede deshacer.");
        
        Optional<ButtonType> resultado = confirmacion.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            
            try (Connection conn = getConnection()) {
                String sql = "UPDATE ordenes SET estado = 'CANCELADA' WHERE id = ?";
                
                try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                    stmt.setLong(1, ordenSeleccionada.getId());
                    stmt.executeUpdate();
                    
                    mostrarExito("Orden Cancelada", "La orden ha sido cancelada");
                    cargarOrdenesPendientes();
                }
                
            } catch (SQLException e) {
                logger.error("Error cancelando orden: {}", e.getMessage());
                mostrarError("Error", "No se pudo cancelar la orden: " + e.getMessage());
            }
        }
    }
    
    /**
     * Aplicar filtros a la tabla
     */
    private void aplicarFiltros() {
        // TODO: Implementar lógica de filtros
        cargarOrdenesPendientes();
    }
    
    /**
     * Actualizar lista manualmente
     */
    @FXML
    private void actualizarLista() {
        cargarOrdenesPendientes();
        mostrarInfo("Actualizado", "Lista de órdenes actualizada");
    }
    
    /**
     * Actualizar hora actual
     */
    private void actualizarHora() {
        if (lblHoraActual != null) {
            lblHoraActual.setText(LocalDateTime.now().format(TIME_FORMATTER));
        }
    }
    
    /**
     * Iniciar actualizador automático
     */
    private void iniciarActualizadorAutomatico() {
        actualizadorTimer = new Timer(true);
        
        actualizadorTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                Platform.runLater(() -> {
                    actualizarHora();
                    // Actualizar órdenes cada 30 segundos
                    if (System.currentTimeMillis() % 30000 < 5000) {
                        cargarOrdenesPendientes();
                    }
                });
            }
        }, 0, 5000); // Actualizar cada 5 segundos
        
        logger.info("Actualizador automático iniciado");
    }
    
    /**
     * Detener actualizador
     */
    public void detenerActualizador() {
        if (actualizadorTimer != null) {
            actualizadorTimer.cancel();
            logger.info("Actualizador detenido");
        }
    }
    
    // ========== MÉTODOS UTILITARIOS ==========
    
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
    
    private void mostrarInfo(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
    
    // ========== CLASE INTERNA ==========
    
    /**
     * Clase para representar órdenes en cocina
     */
    public static class OrdenCocina {
        private Long id;
        private String numeroOrden;
        private LocalDateTime fechaOrden;
        private String EstadoOrden;
        private String mesa;
        private Integer cantidadProductos;
        private String estado;
        
        public OrdenCocina(Long id, String numeroOrden, LocalDateTime fechaOrden,
                          String EstadoOrden, String mesa, Integer cantidadProductos,
                          String estado) {
            this.id = id;
            this.numeroOrden = numeroOrden;
            this.fechaOrden = fechaOrden;
            this.EstadoOrden = EstadoOrden;
            this.mesa = mesa != null ? "Mesa " + mesa : "Para llevar";
            this.cantidadProductos = cantidadProductos;
            this.estado = estado;
        }
        
        // Getters
        public Long getId() { return id; }
        public String getNumeroOrden() { return numeroOrden; }
        public LocalDateTime getFechaOrden() { return fechaOrden; }
        public String getEstadoOrden() { return EstadoOrden; }
        public String getMesa() { return mesa; }
        public Integer getCantidadProductos() { return cantidadProductos; }
        public String getEstado() { return estado; }
    }
}
