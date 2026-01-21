package com.barvip.controller;

import com.barvip.util.SessionManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

public class DashboardController implements Initializable {
    private static final Logger logger = LoggerFactory.getLogger(DashboardController.class);

    @FXML private Label lblUsuario;
    @FXML private Label lblRol;
    @FXML private Label welcomeLabel;
    @FXML private Label roleLabel;
    @FXML private Button btnVentas;
    @FXML private Button btnPagos;  // NUEVO
    @FXML private Button btnProductos;
    @FXML private Button btnMesas;
    @FXML private Button btnMembresias;
    @FXML private Button btnUsuarios;
    @FXML private Button btnReportes;
    @FXML private Button btnConfiguracion;
    @FXML private Button btnInventario;

    // Área de contenido para módulos simples
    @FXML private StackPane contentArea;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        logger.info("Inicializando Dashboard");

        SessionManager.Usuario usuario = SessionManager.getUsuarioActual();
        if (usuario != null) {
            // Actualizar labels del header
            if (welcomeLabel != null) {
                welcomeLabel.setText("Bienvenido, " + usuario.getNombre());
            }
            if (roleLabel != null) {
                roleLabel.setText(usuario.getRol());
            }

            // Labels antiguos (por compatibilidad)
            if (lblUsuario != null) {
                lblUsuario.setText("Usuario: " + usuario.getNombre());
            }
            if (lblRol != null) {
                lblRol.setText("Rol: " + usuario.getRol());
            }
        }

        configurarPermisos();

        // Cargar vista inicial (por ejemplo, un dashboard de bienvenida)
        cargarVistaInicial();
    }

    private void configurarPermisos() {
        if (btnVentas != null) btnVentas.setDisable(false);
        if (btnPagos != null) btnPagos.setDisable(!SessionManager.tienePermiso("PAGOS"));  // NUEVO
        if (btnProductos != null) btnProductos.setDisable(!SessionManager.tienePermiso("PRODUCTOS"));
        if (btnMesas != null) btnMesas.setDisable(!SessionManager.tienePermiso("MESAS"));
        if (btnMembresias != null) btnMembresias.setDisable(!SessionManager.tienePermiso("MEMBRESIAS"));
        if (btnUsuarios != null) btnUsuarios.setDisable(!SessionManager.tienePermiso("USUARIOS"));
        if (btnReportes != null) btnReportes.setDisable(!SessionManager.tienePermiso("REPORTES"));
        if (btnConfiguracion != null) btnConfiguracion.setDisable(!SessionManager.tienePermiso("CONFIGURACION"));
        if (btnInventario != null) btnInventario.setDisable(!SessionManager.tienePermiso("INVENTARIO"));
    }

    /**
     * Carga una vista inicial de bienvenida o dashboard
     */
    private void cargarVistaInicial() {
        try {
            // Crear una vista simple de bienvenida
            Label welcome = new Label("🏪 BAR VIP - Sistema de Gestión\n\n" +
                                     "👤 Usuario: " + SessionManager.getUsuarioActual().getNombre() + "\n" +
                                     "🎯 Rol: " + SessionManager.getUsuarioActual().getRol() + "\n\n" +
                                     "Selecciona un módulo del menú lateral para comenzar");
            welcome.setStyle("-fx-font-size: 18px; -fx-text-fill: #2C3E50; -fx-text-alignment: center; " +
                           "-fx-padding: 40px; -fx-alignment: center;");
            contentArea.getChildren().clear();
            contentArea.getChildren().add(welcome);
        } catch (Exception e) {
            logger.error("Error al cargar vista inicial", e);
        }
    }

    /**
     * Método genérico para cargar vistas FXML en el contentArea (para módulos simples)
     */
    private void cargarVista(String fxmlPath, String nombreModulo) {
        try {
            logger.info("Cargando módulo simple: {}", nombreModulo);

            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent vista = loader.load();

            // Limpiar el área de contenido y agregar la nueva vista
            contentArea.getChildren().clear();
            contentArea.getChildren().add(vista);

            logger.info("✅ Módulo {} cargado exitosamente en dashboard", nombreModulo);

        } catch (IOException e) {
            logger.error("❌ Error al cargar módulo: {}", nombreModulo, e);
            mostrarError("No se pudo cargar el módulo: " + nombreModulo + "\nError: " + e.getMessage());
        }
    }

    /**
     * Método para abrir módulos como ventanas modales (para módulos complejos como Ventas)
     */
    private void abrirVentanaModal(String fxmlPath, String titulo, boolean maximizada) {
        try {
            logger.info("Abriendo ventana modal: {}", titulo);

            URL url = getClass().getResource(fxmlPath);
            if (url == null) {
                logger.error("❌ No se encontró el archivo: {}", fxmlPath);
                mostrarError("No se encontró el archivo: " + fxmlPath);
                return;
            }

            logger.info("✅ Archivo encontrado: {}", url);

            FXMLLoader loader = new FXMLLoader(url);
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle(titulo);
            stage.setScene(new Scene(root));

            if (maximizada) {
                stage.setMaximized(true);
            }

            stage.show();

            logger.info("✅ Ventana {} abierta exitosamente", titulo);

        } catch (Exception e) {
            logger.error("❌ Error al abrir ventana: {}", titulo, e);
            mostrarError("No se pudo abrir: " + titulo + "\nError: " + e.getMessage() +
                        "\n\nArchivo: " + fxmlPath);
        }
    }

    /**
     * Método DEPURACIÓN para probar diferentes rutas
     */
    private void abrirVentanaModalDepuracion(String[] rutas, String titulo) {
        for (String ruta : rutas) {
            try {
                logger.info("🔍 Probando ruta: {}", ruta);
                URL url = getClass().getResource(ruta);

                if (url == null) {
                    logger.warn("  ❌ URL NULL para: {}", ruta);
                    continue;
                }

                logger.info("  ✅ URL encontrada: {}", url);

                FXMLLoader loader = new FXMLLoader(url);
                Parent root = loader.load();

                Stage stage = new Stage();
                stage.setTitle(titulo + " - " + ruta);
                stage.setScene(new Scene(root, 800, 600));
                stage.show();

                logger.info("  🎉 ÉXITO con ruta: {}", ruta);
                return;

            } catch (Exception e) {
                logger.error("  ❌ ERROR con ruta {}: {}", ruta, e.getMessage());
            }
        }

        mostrarError("No se pudo abrir con ninguna ruta");
    }

    /**
     * Muestra un mensaje de error en el contentArea
     */
    private void mostrarError(String mensaje) {
        Label errorLabel = new Label("⚠️ " + mensaje);
        errorLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #E74C3C; -fx-padding: 20px;");
        contentArea.getChildren().clear();
        contentArea.getChildren().add(errorLabel);
    }

    // ============================================
    // MÉTODOS PARA MÓDULOS QUE SE ABREN EN VENTANAS MODALES
    // ============================================

    @FXML
    private void abrirVentas() {
        logger.info("Abriendo Dashboard de Ventas");
        abrirVentanaModal("/fxml/ventas/dashboard/ventas_dashboard.fxml",
                         "BARVIP - Dashboard de Ventas",
                         true);
    }

    // NUEVO: MÓDULO DE PAGOS
    @FXML
    private void abrirPagos() {
        logger.info("Abriendo Módulo de Pagos");
        abrirVentanaModal("/fxml/pagos.fxml",
                         "BARVIP - Módulo de Pagos",
                         true);
    }

    @FXML
    private void abrirCaja() {
        logger.info("Abriendo módulo de Caja");
        abrirVentanaModal("/fxml/ventas/caja/caja.fxml", "BARVIP - Caja y Arqueo", true);
    }

    @FXML
    private void abrirPOS() {
        logger.info("Abriendo POS de Ventas");
        mostrarError("El módulo POS está en desarrollo.\nUsa 'Dashboard Ventas' por ahora.");
    }

    // ============================================
    // MÉTODOS PARA MÓDULOS QUE SE CARGAN EN EL CONTENTAREA
    // ============================================

    @FXML
    private void abrirProductos() {
        logger.info("Abriendo módulo de Productos");
        cargarVista("/fxml/productos.fxml", "Productos");
    }

    @FXML
    private void abrirMesas() {
        logger.info("Abriendo módulo de Mesas");
        cargarVista("/fxml/mesas.fxml", "Mesas");
    }

    @FXML
    private void abrirMembresias() {
        logger.info("Abriendo módulo de Membresías");
        cargarVista("/fxml/membresias.fxml", "Membresías");
    }

    @FXML
    private void abrirUsuarios() {
        logger.info("Abriendo módulo de Usuarios");
        cargarVista("/fxml/usuarios.fxml", "Usuarios");
    }

    @FXML
    private void abrirReportes() {
        logger.info("Abriendo módulo de Reportes");
        cargarVista("/fxml/reportes.fxml", "Reportes");
    }

    @FXML
    private void abrirConfiguracion() {
        logger.info("Abriendo Configuración");
        cargarVista("/fxml/configuracion.fxml", "Configuración");
    }

    @FXML
    private void abrirInventario() {
        logger.info("Abriendo módulo de Inventario");
        cargarVista("/fxml/inventario.fxml", "Inventario");
    }

    @FXML
    private void cerrarSesion() {
        logger.info("Cerrando sesión");
        SessionManager.cerrarSesion();
        com.barvip.MainApp.mostrarLogin();
    }

    // ============================================
    // MÉTODOS ALTERNATIVOS (para compatibilidad con FXML)
    // ============================================

    @FXML
    private void handleVentas() {
        abrirVentas();
    }

    // NUEVO
    @FXML
    private void handlePagos() {
        abrirPagos();
    }

    @FXML
    private void handleProductos() {
        abrirProductos();
    }

    @FXML
    private void handleMesas() {
        abrirMesas();
    }

    @FXML
    private void handleMembresias() {
        abrirMembresias();
    }

    @FXML
    private void handleUsuarios() {
        abrirUsuarios();
    }

    @FXML
    private void handleReportes() {
        abrirReportes();
    }

    @FXML
    private void handleConfiguracion() {
        abrirConfiguracion();
    }

    @FXML
    private void handleInventario() {
        abrirInventario();
    }

    @FXML
    private void handleCerrarSesion() {
        cerrarSesion();
    }

    // ============================================
    // MÉTODOS DE DEPURACIÓN (solo para desarrollo)
    // ============================================

    @FXML
    private void abrirVentasDepuracion() {
        logger.info("=== DEPURACIÓN: Intentando abrir ventas ===");

        String[] rutas = {
            "/fxml/ventas/dashboard/ventas_dashboard.fxml",
            "/fxml/ventas/dashboard/ventas-dashboard.fxml",
            "fxml/ventas/dashboard/ventas_dashboard.fxml",
            "fxml/ventas/dashboard/ventas-dashboard.fxml",
            "/ventas/dashboard/ventas_dashboard.fxml",
            "/ventas/dashboard/ventas-dashboard.fxml"
        };

        for (String ruta : rutas) {
            try {
                logger.info("Probando ruta: {}", ruta);
                URL url = getClass().getResource(ruta);

                if (url == null) {
                    logger.warn("❌ URL NULL para ruta: {}", ruta);
                    continue;
                }

                logger.info("✅ URL encontrada: {}", url);

                FXMLLoader loader = new FXMLLoader(url);
                Parent root = loader.load();

                Stage stage = new Stage();
                stage.setTitle("VENTAS - " + ruta);
                stage.setScene(new Scene(root, 800, 600));
                stage.show();

                logger.info("✅ ÉXITO con ruta: {}", ruta);
                return;

            } catch (Exception e) {
                logger.error("❌ ERROR con ruta {}: {}", ruta, e.getMessage());
            }
        }

        mostrarError("No se pudo abrir ventas con ninguna ruta");
    }
}
