package com.barvip.controller;

import com.barvip.model.Producto;
import com.barvip.model.Categoria;
import com.barvip.service.ProductoService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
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

public class ProductosController {
    private static final Logger logger = LoggerFactory.getLogger(ProductosController.class);
    
    @FXML private TableView<Producto> tableProductos;
    @FXML private TableColumn<Producto, String> colCodigo;
    @FXML private TableColumn<Producto, String> colNombre;
    @FXML private TableColumn<Producto, String> colCategoria;
    @FXML private TableColumn<Producto, BigDecimal> colPrecio;
    @FXML private TableColumn<Producto, Integer> colStock;
    @FXML private TableColumn<Producto, Integer> colStockMin;
    @FXML private TableColumn<Producto, String> colEstado;
    
    @FXML private TextField txtBuscar;
    @FXML private Button btnNuevo;
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;
    @FXML private Button btnVerBarcode;
    @FXML private Button btnEtiqueta;
    @FXML private Button btnActualizar;
    @FXML private Button btnBajoStock;
    
    @FXML private TextField txtCodigo;
    @FXML private TextField txtNombre;
    @FXML private TextArea txtDescripcion;
    @FXML private ComboBox<Categoria> cmbCategoria;
    @FXML private TextField txtPrecioVenta;
    @FXML private TextField txtPrecioCosto;
    @FXML private Spinner<Integer> spnStock;
    @FXML private Spinner<Integer> spnStockMin;
    @FXML private ComboBox<String> cmbUnidad;
    @FXML private Button btnGuardar;
    @FXML private Button btnCancelar;
    @FXML private Label lblMargen;
    @FXML private Label lblValorInventario;
    
    private final ProductoService productoService;
    private final ObservableList<Producto> productos;
    private Producto productoSeleccionado;
    
    public ProductosController() {
        this.productoService = new ProductoService();
        this.productos = FXCollections.observableArrayList();
    }
    
    @FXML
    public void initialize() {
        configurarTabla();
        configurarFormulario();
        configurarEventos();
        cargarProductos();
        deshabilitarBotonesAccion();
        cargarCategorias();
    }
    
    private void configurarTabla() {
        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigoBarras"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colCategoria.setCellValueFactory(new PropertyValueFactory<>("categoriaNombre"));
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("precioVenta"));
        colStock.setCellValueFactory(new PropertyValueFactory<>("stockActual"));
        colStockMin.setCellValueFactory(new PropertyValueFactory<>("stockMinimo"));
        
        colEstado.setCellValueFactory(cellData -> {
            Producto p = cellData.getValue();
            String estado = p.necesitaReabastecimiento() ? "BAJO STOCK" : "OK";
            return new javafx.beans.property.SimpleStringProperty(estado);
        });
        
        colEstado.setCellFactory(col -> new TableCell<Producto, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    if ("BAJO STOCK".equals(item)) {
                        setStyle("-fx-background-color: #E74C3C; -fx-text-fill: white; -fx-padding: 5px;");
                    } else {
                        setStyle("-fx-background-color: #27AE60; -fx-text-fill: white; -fx-padding: 5px;");
                    }
                }
            }
        });
        
        tableProductos.setItems(productos);
    }
    
    private void configurarFormulario() {
        cmbUnidad.setItems(FXCollections.observableArrayList(
            "UNIDAD", "CAJA", "BOTELLA", "LATA", "LITRO", "KG", "GRAMO"
        ));
        cmbUnidad.setValue("UNIDAD");
        
        SpinnerValueFactory<Integer> stockFactory = 
            new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 10000, 0);
        spnStock.setValueFactory(stockFactory);
        
        SpinnerValueFactory<Integer> stockMinFactory = 
            new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 1000, 10);
        spnStockMin.setValueFactory(stockMinFactory);
        
        txtCodigo.setEditable(false);
        txtCodigo.setStyle("-fx-background-color: #ECF0F1;");
        txtCodigo.setText("(Se generará automáticamente)");
    }
    
    private void configurarEventos() {
        tableProductos.getSelectionModel().selectedItemProperty().addListener(
            (observable, oldValue, newValue) -> {
                productoSeleccionado = newValue;
                if (newValue != null) {
                    habilitarBotonesAccion();
                    logger.info("Producto seleccionado: {}", newValue.getNombre());
                } else {
                    deshabilitarBotonesAccion();
                }
            });
        
        txtBuscar.textProperty().addListener((obs, oldVal, newVal) -> buscarProductos(newVal));
        
        txtPrecioVenta.textProperty().addListener((obs, oldVal, newVal) -> calcularMargen());
        txtPrecioCosto.textProperty().addListener((obs, oldVal, newVal) -> calcularMargen());
        spnStock.valueProperty().addListener((obs, oldVal, newVal) -> calcularValorInventario());
    }
    
    private void habilitarBotonesAccion() {
        btnEditar.setDisable(false);
        btnEliminar.setDisable(false);
        btnVerBarcode.setDisable(false);
        btnEtiqueta.setDisable(false);
    }
    
    private void deshabilitarBotonesAccion() {
        btnEditar.setDisable(true);
        btnEliminar.setDisable(true);
        btnVerBarcode.setDisable(true);
        btnEtiqueta.setDisable(true);
    }
    
    private void cargarProductos() {
        try {
            List<Producto> lista = productoService.listarTodos();
            productos.clear();
            productos.addAll(lista);
            tableProductos.refresh();
            logger.info("Productos cargados: {}", lista.size());
        } catch (SQLException e) {
            logger.error("Error al cargar productos", e);
            mostrarError("Error al cargar productos: " + e.getMessage());
        }
    }
    
    private void cargarCategorias() {
        try {
            // Por ahora crear categorías de ejemplo
            // TODO: Implementar CategoriaService
            List<Categoria> categorias = new ArrayList<>();
            
            Categoria cat1 = new Categoria(1, "Bebidas");
            cat1.setDescripcion("Bebidas alcohólicas y no alcohólicas");
            categorias.add(cat1);
            
            Categoria cat2 = new Categoria(2, "Snacks");
            cat2.setDescripcion("Botanas y aperitivos");
            categorias.add(cat2);
            
            Categoria cat3 = new Categoria(3, "Cigarros");
            cat3.setDescripcion("Productos de tabaco");
            categorias.add(cat3);
            
            cmbCategoria.setItems(FXCollections.observableArrayList(categorias));
            if (!categorias.isEmpty()) {
                cmbCategoria.setValue(categorias.get(0));
            }
        } catch (Exception e) {
            logger.error("Error al cargar categorías", e);
        }
    }
    
    private void buscarProductos(String criterio) {
        if (criterio == null || criterio.trim().isEmpty()) {
            cargarProductos();
            return;
        }
        
        try {
            List<Producto> lista = productoService.buscar(criterio);
            productos.clear();
            productos.addAll(lista);
            tableProductos.refresh();
        } catch (SQLException e) {
            logger.error("Error al buscar productos", e);
        }
    }
    
    @FXML
    private void handleNuevo() {
        limpiarFormulario();
        productoSeleccionado = null;
        tableProductos.getSelectionModel().clearSelection();
        txtNombre.requestFocus();
    }
    
    @FXML
    private void handleEditar() {
        if (productoSeleccionado == null) {
            mostrarAdvertencia("Seleccione un producto para editar");
            return;
        }
        
        txtCodigo.setText(productoSeleccionado.getCodigoBarras());
        txtNombre.setText(productoSeleccionado.getNombre());
        txtDescripcion.setText(productoSeleccionado.getDescripcion());
        
        for (Categoria cat : cmbCategoria.getItems()) {
            if (cat.getId().equals(productoSeleccionado.getCategoriaId())) {
                cmbCategoria.setValue(cat);
                break;
            }
        }
        
        txtPrecioVenta.setText(productoSeleccionado.getPrecioVenta().toString());
        if (productoSeleccionado.getPrecioCosto() != null) {
            txtPrecioCosto.setText(productoSeleccionado.getPrecioCosto().toString());
        }
        spnStock.getValueFactory().setValue(productoSeleccionado.getStockActual());
        spnStockMin.getValueFactory().setValue(productoSeleccionado.getStockMinimo());
        cmbUnidad.setValue(productoSeleccionado.getUnidadMedida());
        
        txtNombre.requestFocus();
    }
    
    @FXML
    private void handleEliminar() {
        if (productoSeleccionado == null) {
            mostrarAdvertencia("Seleccione un producto para eliminar");
            return;
        }
        
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmar Eliminación");
        alert.setHeaderText("¿Está seguro que desea eliminar este producto?");
        alert.setContentText("Producto: " + productoSeleccionado.getNombre());
        
        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    productoService.eliminarProducto(productoSeleccionado.getId());
                    mostrarInformacion("Producto eliminado correctamente");
                    limpiarFormulario();
                    cargarProductos();
                } catch (SQLException e) {
                    logger.error("Error al eliminar producto", e);
                    mostrarError("Error al eliminar: " + e.getMessage());
                }
            }
        });
    }
    
    @FXML
    private void handleVerBarcode() {
        if (productoSeleccionado == null) {
            mostrarAdvertencia("Seleccione un producto para ver el código de barras");
            return;
        }
        
        // Por ahora mostrar el código como texto
        String codigoBarras = productoSeleccionado.getCodigoBarras();
        mostrarInformacion("Código de Barras: " + codigoBarras);
        // TODO: Implementar generación de imagen de código de barras
    }
    
    @FXML
    private void handleEtiqueta() {
        if (productoSeleccionado == null) {
            mostrarAdvertencia("Seleccione un producto para generar etiqueta");
            return;
        }
        
        // Por ahora mostrar información del producto
        String info = "Producto: " + productoSeleccionado.getNombre() + "\n" +
                     "Código: " + productoSeleccionado.getCodigoBarras() + "\n" +
                     "Precio: $" + productoSeleccionado.getPrecioVenta();
        mostrarInformacion(info);
        // TODO: Implementar generación de etiqueta
    }
    
    @FXML
    private void handleBajoStock() {
        try {
            // Filtrar productos con stock bajo
            List<Producto> todosProductos = productoService.listarTodos();
            List<Producto> bajoStock = new ArrayList<>();
            
            for (Producto p : todosProductos) {
                if (p.necesitaReabastecimiento()) {
                    bajoStock.add(p);
                }
            }
            
            productos.clear();
            productos.addAll(bajoStock);
            tableProductos.refresh();
            mostrarInformacion("Productos bajo stock: " + bajoStock.size());
        } catch (SQLException e) {
            logger.error("Error al listar productos bajo stock", e);
            mostrarError("Error: " + e.getMessage());
        }
    }
    
    @FXML
    private void handleActualizar() {
        cargarProductos();
        mostrarInformacion("Lista actualizada - Total: " + productos.size() + " productos");
    }
    
    @FXML
    private void handleGuardar() {
        if (!validarFormulario()) {
            return;
        }
        
        try {
            Producto producto;
            if (productoSeleccionado == null) {
                producto = new Producto();
            } else {
                producto = productoSeleccionado;
            }
            
            producto.setNombre(txtNombre.getText().trim());
            producto.setDescripcion(txtDescripcion.getText().trim());
            producto.setCategoriaId(cmbCategoria.getValue().getId());
            producto.setPrecioVenta(new BigDecimal(txtPrecioVenta.getText()));
            
            if (!txtPrecioCosto.getText().trim().isEmpty()) {
                producto.setPrecioCosto(new BigDecimal(txtPrecioCosto.getText()));
            }
            
            producto.setStockActual(spnStock.getValue());
            producto.setStockMinimo(spnStockMin.getValue());
            producto.setUnidadMedida(cmbUnidad.getValue());
            
            if (productoSeleccionado == null) {
                Producto nuevoProducto = productoService.crear(producto);
                mostrarInformacion("Producto creado exitosamente\nCódigo: " + nuevoProducto.getCodigoBarras());
            } else {
                boolean actualizado = productoService.actualizar(producto);
                if (actualizado) {
                    mostrarInformacion("Producto actualizado correctamente");
                } else {
                    mostrarError("No se pudo actualizar el producto");
                }
            }
            
            limpiarFormulario();
            cargarProductos();
            
        } catch (NumberFormatException e) {
            mostrarError("Los precios deben ser valores numéricos válidos");
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
        } catch (SQLException e) {
            logger.error("Error al guardar producto", e);
            mostrarError("Error al guardar: " + e.getMessage());
        }
    }
    
    @FXML
    private void handleCancelar() {
        limpiarFormulario();
        productoSeleccionado = null;
        tableProductos.getSelectionModel().clearSelection();
    }
    
    private boolean validarFormulario() {
        if (txtNombre.getText().trim().isEmpty()) {
            mostrarAdvertencia("Ingrese el nombre del producto");
            txtNombre.requestFocus();
            return false;
        }
        
        if (cmbCategoria.getValue() == null) {
            mostrarAdvertencia("Seleccione una categoría");
            return false;
        }
        
        if (txtPrecioVenta.getText().trim().isEmpty()) {
            mostrarAdvertencia("Ingrese el precio de venta");
            txtPrecioVenta.requestFocus();
            return false;
        }
        
        try {
            BigDecimal precio = new BigDecimal(txtPrecioVenta.getText());
            if (precio.compareTo(BigDecimal.ZERO) <= 0) {
                mostrarAdvertencia("El precio debe ser mayor a 0");
                return false;
            }
        } catch (NumberFormatException e) {
            mostrarAdvertencia("El precio debe ser un número válido");
            return false;
        }
        
        return true;
    }
    
    private void limpiarFormulario() {
        txtCodigo.setText("(Se generará automáticamente)");
        txtNombre.clear();
        txtDescripcion.clear();
        txtPrecioVenta.clear();
        txtPrecioCosto.clear();
        spnStock.getValueFactory().setValue(0);
        spnStockMin.getValueFactory().setValue(10);
        cmbUnidad.setValue("UNIDAD");
        lblMargen.setText("");
        lblValorInventario.setText("");
        if (!cmbCategoria.getItems().isEmpty()) {
            cmbCategoria.setValue(cmbCategoria.getItems().get(0));
        }
    }
    
    private void calcularMargen() {
        try {
            if (!txtPrecioVenta.getText().isEmpty() && !txtPrecioCosto.getText().isEmpty()) {
                BigDecimal venta = new BigDecimal(txtPrecioVenta.getText());
                BigDecimal costo = new BigDecimal(txtPrecioCosto.getText());
                
                if (costo.compareTo(BigDecimal.ZERO) > 0) {
                    BigDecimal margen = venta.subtract(costo)
                        .divide(costo, 4, BigDecimal.ROUND_HALF_UP)
                        .multiply(new BigDecimal("100"));
                    lblMargen.setText("Margen: " + margen.setScale(2, BigDecimal.ROUND_HALF_UP) + "%");
                }
            }
        } catch (Exception e) {
            lblMargen.setText("");
        }
    }
    
    private void calcularValorInventario() {
        try {
            if (!txtPrecioCosto.getText().isEmpty()) {
                BigDecimal costo = new BigDecimal(txtPrecioCosto.getText());
                BigDecimal valor = costo.multiply(new BigDecimal(spnStock.getValue()));
                lblValorInventario.setText("Valor Inventario: $" + valor.setScale(2, BigDecimal.ROUND_HALF_UP));
            }
        } catch (Exception e) {
            lblValorInventario.setText("");
        }
    }
    
    private void mostrarError(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
    
    private void mostrarAdvertencia(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Advertencia");
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
    
    private void mostrarInformacion(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Información");
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
