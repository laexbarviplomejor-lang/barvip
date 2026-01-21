package com.barvip.controller;

import com.barvip.model.EstadoMesa;
import com.barvip.model.Mesa;
import com.barvip.service.MesaService;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

/**
 * Controller para la gestiÃ³n visual de mesas del bar.
 * Muestra un plano interactivo con el estado de cada mesa.
 * 
 * @author Bar VIP System
 * @version 1.0
 */
public class MesasController {
    
    private static final Logger logger = LoggerFactory.getLogger(MesasController.class);
    
    @FXML private BorderPane mainPane;
    @FXML private GridPane mesasGrid;
    @FXML private ComboBox<String> filtroUbicacion;
    @FXML private Label lblTotal;
    @FXML private Label lblDisponibles;
    @FXML private Label lblOcupadas;
    @FXML private Label lblReservadas;
    @FXML private Button btnRefrescar;
    @FXML private Button btnNuevaMesa;
    
    private final MesaService mesaService;
    private List<Mesa> mesasActuales;
    
    public MesasController() {
        this.mesaService = new MesaService();
    }
    
    @FXML
    public void initialize() {
        configurarFiltros();
        cargarMesas();
        actualizarEstadisticas();
        
        // Auto-refresh cada 30 segundos
        iniciarAutoRefresh();
    }
    
    /**
     * Configura los filtros de ubicaciÃ³n
     */
    private void configurarFiltros() {
        filtroUbicacion.getItems().addAll("Todas", "Interior", "Terraza", "VIP", "Barra");
        filtroUbicacion.setValue("Todas");
        filtroUbicacion.setOnAction(e -> cargarMesas());
    }
    
    /**
     * Carga y muestra todas las mesas
     */
    private void cargarMesas() {
        try {
            String ubicacionFiltro = filtroUbicacion.getValue();
            
            if ("Todas".equals(ubicacionFiltro)) {
                mesasActuales = mesaService.listarTodas();
            } else {
                mesasActuales = mesaService.listarPorUbicacion(ubicacionFiltro);
            }
            
            mostrarMesasEnGrid();
            actualizarEstadisticas();
            
        } catch (SQLException e) {
            logger.error("Error al cargar mesas", e);
            mostrarError("Error al cargar mesas: " + e.getMessage());
        }
    }
    
    /**
     * Muestra las mesas en el GridPane
     */
    private void mostrarMesasEnGrid() {
        mesasGrid.getChildren().clear();
        mesasGrid.setHgap(15);
        mesasGrid.setVgap(15);
        mesasGrid.setPadding(new Insets(20));
        
        int columnas = 6; // 6 mesas por fila
        int fila = 0;
        int columna = 0;
        
        for (Mesa mesa : mesasActuales) {
            VBox mesaCard = crearTarjetaMesa(mesa);
            mesasGrid.add(mesaCard, columna, fila);
            
            columna++;
            if (columna >= columnas) {
                columna = 0;
                fila++;
            }
        }
    }
    
    /**
     * Crea una tarjeta visual para una mesa
     */
    private VBox crearTarjetaMesa(Mesa mesa) {
        VBox card = new VBox(8);
        card.setPrefSize(150, 120);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(10));
        card.setStyle(obtenerEstiloMesa(mesa));
        
        // NÃºmero de mesa
        Label lblNumero = new Label(mesa.getNumeroMesa());
        lblNumero.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        lblNumero.setTextFill(Color.WHITE);
        
        // Capacidad
        Label lblCapacidad = new Label(mesa.getCapacidad() + " personas");
        lblCapacidad.setFont(Font.font("Arial", 12));
        lblCapacidad.setTextFill(Color.WHITE);
        
        // Estado
        Label lblEstado = new Label(mesa.getEstado().getDescripcion());
        lblEstado.setFont(Font.font("Arial", FontWeight.BOLD, 11));
        lblEstado.setTextFill(Color.WHITE);
        
        // InformaciÃ³n adicional segÃºn estado
        Label lblInfo = new Label();
        lblInfo.setFont(Font.font("Arial", 10));
        lblInfo.setTextFill(Color.WHITE);
        lblInfo.setWrapText(true);
        lblInfo.setMaxWidth(130);
        lblInfo.setAlignment(Pos.CENTER);
        
        if (mesa.estaOcupada() && mesa.getHoraOcupacion() != null) {
            long minutos = mesa.tiempoOcupacionMinutos();
            lblInfo.setText("Ocupada " + minutos + " min");
        } else if (mesa.estaReservada() && mesa.getNombreReserva() != null) {
            lblInfo.setText("Reserva: " + mesa.getNombreReserva());
        }
        
        card.getChildren().addAll(lblNumero, lblCapacidad, lblEstado, lblInfo);
        
        // Hacer clickeable
        card.setOnMouseClicked(e -> mostrarMenuMesa(mesa, card));
        card.setOnMouseEntered(e -> card.setStyle(obtenerEstiloMesaHover(mesa)));
        card.setOnMouseExited(e -> card.setStyle(obtenerEstiloMesa(mesa)));
        
        return card;
    }
    
    /**
     * Obtiene el estilo CSS segÃºn el estado de la mesa
     */
    private String obtenerEstiloMesa(Mesa mesa) {
        String colorBase = mesa.getEstado().getColorHex();
        return String.format(
            "-fx-background-color: %s; " +
            "-fx-background-radius: 10; " +
            "-fx-border-radius: 10; " +
            "-fx-border-color: white; " +
            "-fx-border-width: 2; " +
            "-fx-cursor: hand;",
            colorBase
        );
    }
    
    /**
     * Estilo al pasar el mouse
     */
    private String obtenerEstiloMesaHover(Mesa mesa) {
        String colorBase = mesa.getEstado().getColorHex();
        return String.format(
            "-fx-background-color: derive(%s, -20%%); " +
            "-fx-background-radius: 10; " +
            "-fx-border-radius: 10; " +
            "-fx-border-color: yellow; " +
            "-fx-border-width: 3; " +
            "-fx-cursor: hand;",
            colorBase
        );
    }
    
    /**
     * Muestra el menÃº contextual al hacer clic en una mesa
     */
    private void mostrarMenuMesa(Mesa mesa, VBox card) {
        ContextMenu menu = new ContextMenu();
        
        // Ver detalles
        MenuItem itemDetalles = new MenuItem("Ver Detalles");
        itemDetalles.setOnAction(e -> mostrarDetallesMesa(mesa));
        menu.getItems().add(itemDetalles);
        
        menu.getItems().add(new SeparatorMenuItem());
        
        // Opciones segÃºn estado
        if (mesa.estaDisponible()) {
            MenuItem itemOcupar = new MenuItem("Ocupar Mesa");
            itemOcupar.setOnAction(e -> handleOcuparMesa(mesa));
            menu.getItems().add(itemOcupar);
            
            MenuItem itemReservar = new MenuItem("Reservar Mesa");
            itemReservar.setOnAction(e -> handleReservarMesa(mesa));
            menu.getItems().add(itemReservar);
        }
        
        if (mesa.estaOcupada()) {
            MenuItem itemLiberar = new MenuItem("Liberar Mesa");
            itemLiberar.setOnAction(e -> handleLiberarMesa(mesa));
            menu.getItems().add(itemLiberar);
            
            MenuItem itemTransferir = new MenuItem("Transferir Orden");
            itemTransferir.setOnAction(e -> handleTransferirOrden(mesa));
            menu.getItems().add(itemTransferir);
        }
        
        if (mesa.estaReservada()) {
            MenuItem itemCancelar = new MenuItem("Cancelar Reserva");
            itemCancelar.setOnAction(e -> handleCancelarReserva(mesa));
            menu.getItems().add(itemCancelar);
            
            MenuItem itemOcupar = new MenuItem("Ocupar Mesa");
            itemOcupar.setOnAction(e -> handleOcuparMesa(mesa));
            menu.getItems().add(itemOcupar);
        }
        
        menu.getItems().add(new SeparatorMenuItem());
        
        // Cambiar estado
        Menu menuEstado = new Menu("Cambiar Estado");
        for (EstadoMesa estado : EstadoMesa.values()) {
            if (estado != mesa.getEstado()) {
                MenuItem itemEstado = new MenuItem(estado.getDescripcion());
                itemEstado.setOnAction(e -> handleCambiarEstado(mesa, estado));
                menuEstado.getItems().add(itemEstado);
            }
        }
        menu.getItems().add(menuEstado);
        
        menu.getItems().add(new SeparatorMenuItem());
        
        // Editar
        MenuItem itemEditar = new MenuItem("Editar Mesa");
        itemEditar.setOnAction(e -> handleEditarMesa(mesa));
        menu.getItems().add(itemEditar);
        
        // Eliminar
        MenuItem itemEliminar = new MenuItem("Eliminar Mesa");
        itemEliminar.setOnAction(e -> handleEliminarMesa(mesa));
        menu.getItems().add(itemEliminar);
        
        menu.show(card, javafx.geometry.Side.BOTTOM, 0, 0);
    }
    
    /**
     * Muestra los detalles de una mesa
     */
    private void mostrarDetallesMesa(Mesa mesa) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Detalles de Mesa");
        alert.setHeaderText("Mesa " + mesa.getNumeroMesa());
        
        StringBuilder detalles = new StringBuilder();
        detalles.append("UbicaciÃ³n: ").append(mesa.getUbicacion()).append("\n");
        detalles.append("Capacidad: ").append(mesa.getCapacidad()).append(" personas\n");
        detalles.append("Estado: ").append(mesa.getEstado().getDescripcion()).append("\n\n");
        
        if (mesa.estaOcupada()) {
            detalles.append("INFORMACIÃ“N DE OCUPACIÃ“N:\n");
            if (mesa.getHoraOcupacion() != null) {
                detalles.append("Hora de ocupaciÃ³n: ")
                       .append(mesa.getHoraOcupacion().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")))
                       .append("\n");
                detalles.append("Tiempo ocupada: ").append(mesa.tiempoOcupacionMinutos()).append(" minutos\n");
            }
            if (mesa.getOrdenActualId() != null) {
                detalles.append("Orden #: ").append(mesa.getOrdenActualId()).append("\n");
            }
        }
        
        if (mesa.estaReservada()) {
            detalles.append("INFORMACIÃ“N DE RESERVA:\n");
            detalles.append("Cliente: ").append(mesa.getNombreReserva()).append("\n");
            if (mesa.getHoraReserva() != null) {
                detalles.append("Hora reservada: ")
                       .append(mesa.getHoraReserva().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")))
                       .append("\n");
            }
            if (mesa.getNotasReserva() != null && !mesa.getNotasReserva().isEmpty()) {
                detalles.append("Notas: ").append(mesa.getNotasReserva()).append("\n");
            }
        }
        
        alert.setContentText(detalles.toString());
        alert.showAndWait();
    }
    
    /**
     * Handler para ocupar una mesa
     */
    private void handleOcuparMesa(Mesa mesa) {
        // TODO: AquÃ­ se conectarÃ¡ con el mÃ³dulo de Ventas para crear una nueva orden
        mostrarInfo("Funcionalidad pendiente", 
                   "Esta funciÃ³n se habilitarÃ¡ cuando se complete el mÃ³dulo de Ventas (POS).\n\n" +
                   "Por ahora, la mesa se marcarÃ¡ como ocupada sin orden.");
        
        try {
            // SimulaciÃ³n: ocupar con orden ID temporal
            mesaService.ocuparMesa(mesa.getId(), 999L);
            cargarMesas();
            mostrarExito("Mesa " + mesa.getNumeroMesa() + " ocupada correctamente");
        } catch (Exception e) {
            logger.error("Error al ocupar mesa", e);
            mostrarError("Error al ocupar mesa: " + e.getMessage());
        }
    }
    
    /**
     * Handler para liberar una mesa
     */
    private void handleLiberarMesa(Mesa mesa) {
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar liberaciÃ³n");
        confirmacion.setHeaderText("Â¿Liberar mesa " + mesa.getNumeroMesa() + "?");
        confirmacion.setContentText("La mesa quedarÃ¡ disponible para nuevos clientes.");
        
        confirmacion.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    mesaService.liberarMesa(mesa.getId());
                    cargarMesas();
                    mostrarExito("Mesa " + mesa.getNumeroMesa() + " liberada correctamente");
                } catch (Exception e) {
                    logger.error("Error al liberar mesa", e);
                    mostrarError("Error al liberar mesa: " + e.getMessage());
                }
            }
        });
    }
    
    /**
     * Handler para reservar una mesa
     */
    private void handleReservarMesa(Mesa mesa) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Reservar Mesa");
        dialog.setHeaderText("Reservar mesa " + mesa.getNumeroMesa());
        
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));
        
        TextField txtNombre = new TextField();
        txtNombre.setPromptText("Nombre del cliente");
        
        DatePicker datePicker = new DatePicker(LocalDateTime.now().toLocalDate());
        
        Spinner<Integer> spinnerHora = new Spinner<>(0, 23, LocalDateTime.now().getHour());
        Spinner<Integer> spinnerMinuto = new Spinner<>(0, 59, LocalDateTime.now().getMinute());
        
        TextArea txtNotas = new TextArea();
        txtNotas.setPromptText("Notas adicionales (opcional)");
        txtNotas.setPrefRowCount(3);
        
        grid.add(new Label("Nombre:"), 0, 0);
        grid.add(txtNombre, 1, 0);
        grid.add(new Label("Fecha:"), 0, 1);
        grid.add(datePicker, 1, 1);
        grid.add(new Label("Hora:"), 0, 2);
        HBox horaBox = new HBox(5, spinnerHora, new Label(":"), spinnerMinuto);
        grid.add(horaBox, 1, 2);
        grid.add(new Label("Notas:"), 0, 3);
        grid.add(txtNotas, 1, 3);
        
        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        
        dialog.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                String nombre = txtNombre.getText().trim();
                if (nombre.isEmpty()) {
                    mostrarError("El nombre del cliente es obligatorio");
                    return;
                }
                
                LocalDateTime horaReserva = datePicker.getValue().atTime(
                    spinnerHora.getValue(),
                    spinnerMinuto.getValue()
                );
                
                try {
                    mesaService.reservarMesa(mesa.getId(), nombre, horaReserva, txtNotas.getText());
                    cargarMesas();
                    mostrarExito("Mesa " + mesa.getNumeroMesa() + " reservada para " + nombre);
                } catch (Exception e) {
                    logger.error("Error al reservar mesa", e);
                    mostrarError("Error al reservar mesa: " + e.getMessage());
                }
            }
        });
    }
    
    /**
     * Handler para cancelar reserva
     */
    private void handleCancelarReserva(Mesa mesa) {
        try {
            mesaService.cambiarEstado(mesa.getId(), EstadoMesa.DISPONIBLE);
            cargarMesas();
            mostrarExito("Reserva cancelada. Mesa " + mesa.getNumeroMesa() + " ahora disponible");
        } catch (Exception e) {
            logger.error("Error al cancelar reserva", e);
            mostrarError("Error al cancelar reserva: " + e.getMessage());
        }
    }
    
    /**
     * Handler para transferir orden
     */
    private void handleTransferirOrden(Mesa mesaOrigen) {
        try {
            List<Mesa> mesasDisponibles = mesaService.listarDisponibles();
            
            if (mesasDisponibles.isEmpty()) {
                mostrarError("No hay mesas disponibles para transferir");
                return;
            }
            
            ChoiceDialog<Mesa> dialog = new ChoiceDialog<>(mesasDisponibles.get(0), mesasDisponibles);
            dialog.setTitle("Transferir Orden");
            dialog.setHeaderText("Transferir orden desde mesa " + mesaOrigen.getNumeroMesa());
            dialog.setContentText("Seleccione mesa destino:");
            
            dialog.showAndWait().ifPresent(mesaDestino -> {
                try {
                    mesaService.transferirOrden(mesaOrigen.getId(), mesaDestino.getId());
                    cargarMesas();
                    mostrarExito("Orden transferida de " + mesaOrigen.getNumeroMesa() + 
                               " a " + mesaDestino.getNumeroMesa());
                } catch (Exception e) {
                    logger.error("Error al transferir orden", e);
                    mostrarError("Error al transferir orden: " + e.getMessage());
                }
            });
            
        } catch (SQLException e) {
            logger.error("Error al listar mesas disponibles", e);
            mostrarError("Error: " + e.getMessage());
        }
    }
    
    /**
     * Handler para cambiar estado
     */
    private void handleCambiarEstado(Mesa mesa, EstadoMesa nuevoEstado) {
        try {
            mesaService.cambiarEstado(mesa.getId(), nuevoEstado);
            cargarMesas();
            mostrarExito("Estado de mesa " + mesa.getNumeroMesa() + " cambiado a " + nuevoEstado.getDescripcion());
        } catch (Exception e) {
            logger.error("Error al cambiar estado", e);
            mostrarError("Error al cambiar estado: " + e.getMessage());
        }
    }
    
    /**
     * Handler para editar mesa
     */
    private void handleEditarMesa(Mesa mesa) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Editar Mesa");
        dialog.setHeaderText("Editar mesa " + mesa.getNumeroMesa());
        
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));
        
        TextField txtNumero = new TextField(mesa.getNumeroMesa());
        ComboBox<String> cboUbicacion = new ComboBox<>();
        cboUbicacion.getItems().addAll("Interior", "Terraza", "VIP", "Barra");
        cboUbicacion.setValue(mesa.getUbicacion());
        Spinner<Integer> spinnerCapacidad = new Spinner<>(1, 20, mesa.getCapacidad());
        
        grid.add(new Label("NÃºmero:"), 0, 0);
        grid.add(txtNumero, 1, 0);
        grid.add(new Label("UbicaciÃ³n:"), 0, 1);
        grid.add(cboUbicacion, 1, 1);
        grid.add(new Label("Capacidad:"), 0, 2);
        grid.add(spinnerCapacidad, 1, 2);
        
        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        
        dialog.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    mesaService.actualizarMesa(
                        mesa.getId(),
                        txtNumero.getText(),
                        cboUbicacion.getValue(),
                        spinnerCapacidad.getValue()
                    );
                    cargarMesas();
                    mostrarExito("Mesa actualizada correctamente");
                } catch (Exception e) {
                    logger.error("Error al actualizar mesa", e);
                    mostrarError("Error al actualizar mesa: " + e.getMessage());
                }
            }
        });
    }
    
    /**
     * Handler para eliminar mesa
     */
    private void handleEliminarMesa(Mesa mesa) {
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminaciÃ³n");
        confirmacion.setHeaderText("Â¿Eliminar mesa " + mesa.getNumeroMesa() + "?");
        confirmacion.setContentText("Esta acciÃ³n no se puede deshacer.");
        
        confirmacion.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    mesaService.eliminarMesa(mesa.getId());
                    cargarMesas();
                    mostrarExito("Mesa eliminada correctamente");
                } catch (Exception e) {
                    logger.error("Error al eliminar mesa", e);
                    mostrarError("Error al eliminar mesa: " + e.getMessage());
                }
            }
        });
    }
    
    /**
     * Handler para crear nueva mesa
     */
    @FXML
    private void handleNuevaMesa() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Nueva Mesa");
        dialog.setHeaderText("Crear nueva mesa");
        
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));
        
        TextField txtNumero = new TextField();
        txtNumero.setPromptText("Ej: M9, T7, V5, B7");
        
        ComboBox<String> cboUbicacion = new ComboBox<>();
        cboUbicacion.getItems().addAll("Interior", "Terraza", "VIP", "Barra");
        cboUbicacion.setPromptText("Seleccione ubicaciÃ³n");
        
        Spinner<Integer> spinnerCapacidad = new Spinner<>(1, 20, 4);
        
        grid.add(new Label("NÃºmero:"), 0, 0);
        grid.add(txtNumero, 1, 0);
        grid.add(new Label("UbicaciÃ³n:"), 0, 1);
        grid.add(cboUbicacion, 1, 1);
        grid.add(new Label("Capacidad:"), 0, 2);
        grid.add(spinnerCapacidad, 1, 2);
        
        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        
        dialog.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    mesaService.crearMesa(
                        txtNumero.getText(),
                        cboUbicacion.getValue(),
                        spinnerCapacidad.getValue()
                    );
                    cargarMesas();
                    mostrarExito("Mesa creada correctamente");
                } catch (Exception e) {
                    logger.error("Error al crear mesa", e);
                    mostrarError("Error al crear mesa: " + e.getMessage());
                }
            }
        });
    }
    
    /**
     * Actualiza las estadÃ­sticas
     */
    private void actualizarEstadisticas() {
        try {
            MesaService.EstadisticasMesas stats = mesaService.obtenerEstadisticas();
            
            lblTotal.setText("Total: " + stats.getTotal());
            lblDisponibles.setText("Disponibles: " + stats.getDisponibles());
            lblOcupadas.setText("Ocupadas: " + stats.getOcupadas() + 
                              String.format(" (%.0f%%)", stats.getPorcentajeOcupacion()));
            lblReservadas.setText("Reservadas: " + stats.getReservadas());
            
        } catch (SQLException e) {
            logger.error("Error al obtener estadÃ­sticas", e);
        }
    }
    
    /**
     * Handler para refrescar
     */
    @FXML
    private void handleRefrescar() {
        cargarMesas();
        mostrarExito("Datos actualizados");
    }
    
    /**
     * Inicia el auto-refresh cada 30 segundos
     */
    private void iniciarAutoRefresh() {
        Thread refreshThread = new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(30000); // 30 segundos
                    Platform.runLater(this::cargarMesas);
                } catch (InterruptedException e) {
                    break;
                }
            }
        });
        refreshThread.setDaemon(true);
        refreshThread.start();
    }
    
    // MÃ©todos de utilidad para mensajes
    
    private void mostrarExito(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Ã‰xito");
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
    
    private void mostrarError(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText("OcurriÃ³ un error");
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