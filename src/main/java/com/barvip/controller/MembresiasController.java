package com.barvip.controller;

import com.barvip.model.Membresia;
import com.barvip.model.Membresia.TipoMembresia;
import com.barvip.model.Membresia.EstadoMembresia;
import com.barvip.service.MembresiaService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class MembresiasController {
    private static final Logger logger = LoggerFactory.getLogger(MembresiasController.class);
    
    @FXML private TableView<Membresia> tableMembresias;
    @FXML private TableColumn<Membresia, String> colNumero;
    @FXML private TableColumn<Membresia, String> colNombre;
    @FXML private TableColumn<Membresia, String> colDUI;
    @FXML private TableColumn<Membresia, String> colTelefono;
    @FXML private TableColumn<Membresia, String> colTipo;
    @FXML private TableColumn<Membresia, EstadoMembresia> colEstado;
    @FXML private TableColumn<Membresia, LocalDate> colVencimiento;
    
    @FXML private TextField txtBuscar;
    @FXML private Button btnNuevo;
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;
    @FXML private Button btnVerQR;
    @FXML private Button btnRenovar;
    @FXML private Button btnActualizar;
    
    @FXML private TextField txtNumero;
    @FXML private TextField txtNombre;
    @FXML private DatePicker dpFechaNacimiento;
    @FXML private TextArea txtDireccion;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtDUI;
    @FXML private TextField txtEmail;
    @FXML private ComboBox<TipoMembresia> cmbTipo;
    @FXML private Label lblCodigoQR;
    @FXML private Label lblFechaInscripcion;
    @FXML private Label lblFechaVencimiento;
    @FXML private TextArea txtNotas;
    @FXML private Button btnGuardar;
    @FXML private Button btnCancelar;
    @FXML private Label lblEdad;
    
    private final MembresiaService membresiaService;
    private final ObservableList<Membresia> membresias;
    private Membresia membresiaSeleccionada;
    
    public MembresiasController() {
        this.membresiaService = new MembresiaService();
        this.membresias = FXCollections.observableArrayList();
    }
    
    @FXML
    public void initialize() {
        configurarTabla();
        configurarFormulario();
        configurarEventos();
        cargarMembresias();
        deshabilitarBotonesAccion();
    }
    
    private void configurarTabla() {
        colNumero.setCellValueFactory(new PropertyValueFactory<>("numeroMembresia"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombreCompleto"));
        colDUI.setCellValueFactory(new PropertyValueFactory<>("duiPasaporte"));
        colTelefono.setCellValueFactory(new PropertyValueFactory<>("telefono"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipoMembresia"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        colVencimiento.setCellValueFactory(new PropertyValueFactory<>("fechaVencimiento"));
        
        colEstado.setCellFactory(col -> new TableCell<Membresia, EstadoMembresia>() {
    @Override
    protected void updateItem(EstadoMembresia item, boolean empty) {
        super.updateItem(item, empty);
        if (empty || item == null) {
            setText(null);
            setStyle("");
        } else {
            setText(item.name());
            switch (item) {
                case ACTIVA -> setStyle("-fx-background-color: #27AE60; -fx-text-fill: white; -fx-padding: 5px;");
                case VENCIDA -> setStyle("-fx-background-color: #E74C3C; -fx-text-fill: white; -fx-padding: 5px;");
                case SUSPENDIDA -> setStyle("-fx-background-color: #F39C12; -fx-text-fill: white; -fx-padding: 5px;");
                case CANCELADA -> setStyle("-fx-background-color: #95A5A6; -fx-text-fill: white; -fx-padding: 5px;");
            }
        }
    }
});
        
        tableMembresias.setItems(membresias);
    }
    
    private void configurarFormulario() {
        cmbTipo.setItems(FXCollections.observableArrayList(TipoMembresia.values()));
        cmbTipo.setValue(TipoMembresia.SILVER);
        txtNumero.setEditable(false);
        txtNumero.setStyle("-fx-background-color: #ECF0F1;");
    }
    
    private void configurarEventos() {
        tableMembresias.getSelectionModel().selectedItemProperty().addListener(
            (observable, oldValue, newValue) -> {
                membresiaSeleccionada = newValue;
                if (newValue != null) {
                    habilitarBotonesAccion();
                    logger.info("MembresÃ­a seleccionada: {} - {}", 
                        newValue.getNumeroMembresia(), newValue.getNombreCompleto());
                } else {
                    deshabilitarBotonesAccion();
                }
            });
        
        txtBuscar.textProperty().addListener((obs, oldVal, newVal) -> buscarMembresias(newVal));
        
        dpFechaNacimiento.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                int edad = LocalDate.now().getYear() - newVal.getYear();
                lblEdad.setText("Edad: " + edad + " aÃ±os");
            }
        });
    }
    
    private void habilitarBotonesAccion() {
        btnEditar.setDisable(false);
        btnEliminar.setDisable(false);
        btnVerQR.setDisable(false);
        btnRenovar.setDisable(false);
    }
    
    private void deshabilitarBotonesAccion() {
        btnEditar.setDisable(true);
        btnEliminar.setDisable(true);
        btnVerQR.setDisable(true);
        btnRenovar.setDisable(true);
    }
    
    private void cargarMembresias() {
        try {
            List<Membresia> lista = membresiaService.listarTodas();
            membresias.clear();
            membresias.addAll(lista);
            tableMembresias.refresh();
            logger.info("MembresÃ­as cargadas: {}", lista.size());
        } catch (SQLException e) {
            logger.error("Error al cargar membresÃ­as", e);
            mostrarError("Error al cargar las membresÃ­as: " + e.getMessage());
        }
    }
    
    private void buscarMembresias(String criterio) {
        if (criterio == null || criterio.trim().isEmpty()) {
            cargarMembresias();
            return;
        }
        
        try {
            List<Membresia> lista = membresiaService.buscar(criterio);
            membresias.clear();
            membresias.addAll(lista);
            tableMembresias.refresh();
        } catch (SQLException e) {
            logger.error("Error al buscar membresÃ­as", e);
        }
    }
    
    @FXML
    private void handleNuevo() {
        limpiarFormulario();
        membresiaSeleccionada = null;
        tableMembresias.getSelectionModel().clearSelection();
        txtNombre.requestFocus();
    }
    
    @FXML
    private void handleEditar() {
        if (membresiaSeleccionada == null) {
            mostrarAdvertencia("Seleccione una membresÃ­a para editar");
            return;
        }
        
        txtNumero.setText(membresiaSeleccionada.getNumeroMembresia());
        txtNombre.setText(membresiaSeleccionada.getNombreCompleto());
        dpFechaNacimiento.setValue(membresiaSeleccionada.getFechaNacimiento());
        txtDireccion.setText(membresiaSeleccionada.getDireccion());
        txtTelefono.setText(membresiaSeleccionada.getTelefono());
        txtDUI.setText(membresiaSeleccionada.getDuiPasaporte());
        txtEmail.setText(membresiaSeleccionada.getEmail());
        cmbTipo.setValue(membresiaSeleccionada.getTipoMembresia());
        lblCodigoQR.setText(membresiaSeleccionada.getCodigoQR());
        lblFechaInscripcion.setText(membresiaSeleccionada.getFechaInicio().toString());
        lblFechaVencimiento.setText(membresiaSeleccionada.getFechaVencimiento().toString());
        txtNotas.setText(membresiaSeleccionada.getNotas());
        
        txtNombre.requestFocus();
    }
    
    @FXML
    private void handleEliminar() {
        if (membresiaSeleccionada == null) {
            mostrarAdvertencia("Seleccione una membresÃ­a para cancelar");
            return;
        }
        
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmar CancelaciÃ³n");
        alert.setHeaderText("Â¿EstÃ¡ seguro que desea cancelar esta membresÃ­a?");
        alert.setContentText("Miembro: " + membresiaSeleccionada.getNombreCompleto() + 
                           "\nMembresÃ­a NÂ°: " + membresiaSeleccionada.getNumeroMembresia());
        
        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    membresiaService.suspenderMembresia(membresiaSeleccionada.getId());
                    mostrarInformacion("MembresÃ­a cancelada correctamente");
                    limpiarFormulario();
                    cargarMembresias();
                } catch (SQLException e) {
                    logger.error("Error al cancelar membresÃ­a", e);
                    mostrarError("Error al cancelar: " + e.getMessage());
                }
            }
        });
    }
    
    @FXML
    private void handleVerQR() {
        if (membresiaSeleccionada == null) {
            mostrarAdvertencia("Seleccione una membresÃ­a para ver el cÃ³digo QR");
            return;
        }
        
        try {
            byte[] qrBytes = membresiaService.generarTarjetaQR(membresiaSeleccionada.getId());
            
            Image qrImage = new Image(new ByteArrayInputStream(qrBytes));
            ImageView imageView = new ImageView(qrImage);
            imageView.setFitWidth(350);
            imageView.setFitHeight(350);
            imageView.setPreserveRatio(true);
            
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("CÃ³digo QR - MembresÃ­a " + membresiaSeleccionada.getNumeroMembresia());
            alert.setHeaderText(membresiaSeleccionada.getNombreCompleto());
            alert.setContentText("CÃ³digo QR: " + membresiaSeleccionada.getCodigoQR() + 
                               "\nTipo: " + membresiaSeleccionada.getTipoMembresia() +
                               "\nVence: " + membresiaSeleccionada.getFechaVencimiento());
            alert.setGraphic(imageView);
            alert.setResizable(true);
            
            ButtonType btnDescargar = new ButtonType("ðŸ’¾ Descargar");
            ButtonType btnCerrar = new ButtonType("Cerrar", ButtonBar.ButtonData.CANCEL_CLOSE);
            alert.getButtonTypes().setAll(btnDescargar, btnCerrar);
            
            alert.showAndWait().ifPresent(response -> {
                if (response == btnDescargar) {
                    guardarQR(qrBytes);
                }
            });
            
        } catch (Exception e) {
            logger.error("Error al generar cÃ³digo QR", e);
            mostrarError("Error al generar cÃ³digo QR: " + e.getMessage());
        }
    }
    
    @FXML
    private void handleRenovar() {
        if (membresiaSeleccionada == null) {
            mostrarAdvertencia("Seleccione una membresÃ­a para renovar");
            return;
        }
        
        TextInputDialog dialog = new TextInputDialog("90");
        dialog.setTitle("Renovar MembresÃ­a");
        dialog.setHeaderText("Renovar membresÃ­a de: " + membresiaSeleccionada.getNombreCompleto());
        dialog.setContentText("DÃ­as a agregar:");
        
        dialog.showAndWait().ifPresent(dias -> {
            try {
                int diasInt = Integer.parseInt(dias);
                if (diasInt <= 0) {
                    mostrarError("Debe ingresar un nÃºmero positivo de dÃ­as");
                    return;
                }
                membresiaService.renovarMembresia(membresiaSeleccionada.getId(), diasInt);
                mostrarInformacion("MembresÃ­a renovada exitosamente por " + diasInt + " dÃ­as");
                cargarMembresias();
            } catch (NumberFormatException e) {
                mostrarError("Debe ingresar un nÃºmero vÃ¡lido");
            } catch (SQLException e) {
                logger.error("Error al renovar membresÃ­a", e);
                mostrarError("Error al renovar: " + e.getMessage());
            }
        });
    }
    
    @FXML
    private void handleActualizar() {
        cargarMembresias();
        mostrarInformacion("Lista actualizada - Total: " + membresias.size() + " membresÃ­as");
    }
    
    @FXML
    private void handleGuardar() {
        if (!validarFormulario()) {
            return;
        }
        
        try {
            if (membresiaSeleccionada == null) {
                Membresia nueva = membresiaService.crearMembresia(
                    txtNombre.getText().trim(),
                    dpFechaNacimiento.getValue(),
                    txtDireccion.getText().trim(),
                    txtTelefono.getText().trim(),
                    txtDUI.getText().trim(),
                    txtEmail.getText().trim(),
                    cmbTipo.getValue()
                );
                
                Alert successAlert = new Alert(Alert.AlertType.INFORMATION);
                successAlert.setTitle("âœ… MembresÃ­a Creada");
                successAlert.setHeaderText("Â¡MembresÃ­a creada exitosamente!");
                successAlert.setContentText(
                    "NÃºmero de MembresÃ­a: " + nueva.getNumeroMembresia() + "\n" +
                    "CÃ³digo QR: " + nueva.getCodigoQR() + "\n" +
                    "Fecha Vencimiento: " + nueva.getFechaVencimiento() + "\n" +
                    "Descuento: " + nueva.getDescuentoPorcentaje() + "%"
                );
                successAlert.showAndWait();
                
                logger.info("MembresÃ­a creada: {}", nueva.getNumeroMembresia());
                
            } else {
                membresiaSeleccionada.setNombreCompleto(txtNombre.getText().trim());
                membresiaSeleccionada.setFechaNacimiento(dpFechaNacimiento.getValue());
                membresiaSeleccionada.setDireccion(txtDireccion.getText().trim());
                membresiaSeleccionada.setTelefono(txtTelefono.getText().trim());
                membresiaSeleccionada.setDuiPasaporte(txtDUI.getText().trim());
                membresiaSeleccionada.setEmail(txtEmail.getText().trim());
                membresiaSeleccionada.setTipoMembresia(cmbTipo.getValue());
                membresiaSeleccionada.setNotas(txtNotas.getText());
                
                membresiaService.actualizarMembresia(membresiaSeleccionada);
                mostrarInformacion("MembresÃ­a actualizada correctamente");
                
                logger.info("MembresÃ­a actualizada: {}", membresiaSeleccionada.getNumeroMembresia());
            }
            
            limpiarFormulario();
            cargarMembresias();
            
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
        } catch (SQLException e) {
            logger.error("Error al guardar membresÃ­a", e);
            mostrarError("Error al guardar: " + e.getMessage());
        }
    }
    
    @FXML
    private void handleCancelar() {
        limpiarFormulario();
        membresiaSeleccionada = null;
        tableMembresias.getSelectionModel().clearSelection();
    }
    
    private boolean validarFormulario() {
        if (txtNombre.getText().trim().isEmpty()) {
            mostrarAdvertencia("Ingrese el nombre completo");
            txtNombre.requestFocus();
            return false;
        }
        
        if (dpFechaNacimiento.getValue() == null) {
            mostrarAdvertencia("Seleccione la fecha de nacimiento");
            return false;
        }
        
        if (txtDireccion.getText().trim().isEmpty()) {
            mostrarAdvertencia("Ingrese la direcciÃ³n");
            txtDireccion.requestFocus();
            return false;
        }
        
        if (txtTelefono.getText().trim().isEmpty()) {
            mostrarAdvertencia("Ingrese el nÃºmero de telÃ©fono");
            txtTelefono.requestFocus();
            return false;
        }
        
        if (txtDUI.getText().trim().isEmpty()) {
            mostrarAdvertencia("Ingrese el DUI o Pasaporte");
            txtDUI.requestFocus();
            return false;
        }
        
        if (cmbTipo.getValue() == null) {
            mostrarAdvertencia("Seleccione el tipo de membresÃ­a");
            return false;
        }
        
        return true;
    }
    
    private void limpiarFormulario() {
        txtNumero.clear();
        txtNombre.clear();
        dpFechaNacimiento.setValue(null);
        txtDireccion.clear();
        txtTelefono.clear();
        txtDUI.clear();
        txtEmail.clear();
        cmbTipo.setValue(TipoMembresia.SILVER);
        lblCodigoQR.setText("(Se generarÃ¡ automÃ¡ticamente)");
        lblFechaInscripcion.setText(LocalDate.now().toString());
        lblFechaVencimiento.setText("(+90 dÃ­as desde inscripciÃ³n)");
        txtNotas.clear();
        lblEdad.setText("");
    }
    
    private void guardarQR(byte[] qrBytes) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Guardar CÃ³digo QR");
        fileChooser.setInitialFileName("QR_" + membresiaSeleccionada.getNumeroMembresia() + "_" + 
                                      membresiaSeleccionada.getNombreCompleto().replaceAll("\\s+", "_") + ".png");
        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("ImÃ¡genes PNG", "*.png"));
        
        File file = fileChooser.showSaveDialog(new Stage());
        if (file != null) {
            try (FileOutputStream fos = new FileOutputStream(file)) {
                fos.write(qrBytes);
                mostrarInformacion("CÃ³digo QR guardado exitosamente en:\n" + file.getAbsolutePath());
                logger.info("QR guardado: {}", file.getAbsolutePath());
            } catch (Exception e) {
                logger.error("Error al guardar cÃ³digo QR", e);
                mostrarError("Error al guardar cÃ³digo QR: " + e.getMessage());
            }
        }
    }
    
    private void mostrarError(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("âŒ Error");
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
    
    private void mostrarAdvertencia(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("âš ï¸ Advertencia");
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
    
    private void mostrarInformacion(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("â„¹ï¸ InformaciÃ³n");
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}