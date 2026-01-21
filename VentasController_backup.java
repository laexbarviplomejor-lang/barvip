package com.barvip.controller.venta;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;

public class VentasSimpleController {
    
    @FXML private TableView<?> tblCarrito;
    @FXML private Label lblTotal;
    
    @FXML
    public void initialize() {
        System.out.println("✅ VentasSimpleController inicializado");
    }
    
    @FXML
    private void agregarProducto(ActionEvent event) {
        System.out.println("➕ Agregar producto");
    }
    
    @FXML
    private void eliminarProducto(ActionEvent event) {
        System.out.println("➖ Eliminar producto");
    }
    
    @FXML
    private void limpiarCarrito(ActionEvent event) {
        System.out.println("🗑️ Limpiar carrito");
        if (tblCarrito != null) {
            tblCarrito.getItems().clear();
        }
        if (lblTotal != null) {
            lblTotal.setText("$0.00");
        }
    }
    
    @FXML
    private void crearOrden(ActionEvent event) {
        System.out.println("✅ Crear orden");
    }
    
    @FXML
    private void actualizarVista(ActionEvent event) {
        System.out.println("🔄 Actualizar vista");
    }
}