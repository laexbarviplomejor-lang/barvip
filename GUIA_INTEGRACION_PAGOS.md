# 🔗 GUÍA DE INTEGRACIÓN - CONECTAR MÓDULO DE PAGOS

## 📋 OBJETIVO
Conectar el nuevo módulo de Pagos con el Dashboard principal para completar el flujo de ventas.

---

## 🎯 PASO 1: AGREGAR BOTÓN EN EL DASHBOARD

### Archivo a modificar: `src/main/resources/fxml/dashboard.fxml`

Buscar la sección de botones del menú lateral y agregar:

```xml
<!-- DESPUÉS DEL BOTÓN DE VENTAS -->
<Button fx:id="btnPagos" 
        text="💳 Pagos" 
        styleClass="menu-button"
        onAction="#abrirPagos"
        prefWidth="200"/>
```

---

## 🎯 PASO 2: AGREGAR REFERENCIA EN CONTROLLER

### Archivo a modificar: `src/main/java/com/barvip/controller/DashboardController.java`

#### 2.1 Agregar campo del botón
```java
@FXML private Button btnPagos;
```

#### 2.2 Agregar método de acción
```java
/**
 * Abrir módulo de pagos
 */
@FXML
private void abrirPagos() {
    try {
        logger.info("Abriendo módulo de Pagos");
        
        FXMLLoader loader = new FXMLLoader(
            getClass().getResource("/fxml/pagos.fxml")
        );
        Parent root = loader.load();
        
        Stage stage = new Stage();
        stage.setTitle("BAR VIP - Módulo de Pagos");
        stage.setScene(new Scene(root, 1400, 800));
        stage.setMaximized(true);
        stage.show();
        
        logger.info("✅ Módulo de Pagos abierto exitosamente");
        
    } catch (IOException e) {
        logger.error("❌ Error abriendo módulo de Pagos", e);
        mostrarError("Error", "No se pudo abrir el módulo de Pagos: " + e.getMessage());
    }
}
```

#### 2.3 Configurar permisos (en método `configurarPermisos()`)
```java
if (btnPagos != null) {
    // Solo usuarios con rol de CAJERO o ADMIN pueden acceder a pagos
    btnPagos.setDisable(!SessionManager.tienePermiso("PAGOS"));
}
```

---

## 🎯 PASO 3: ACTUALIZAR SessionManager (Opcional)

### Archivo: `src/main/java/com/barvip/util/SessionManager.java`

Agregar el permiso de PAGOS:

```java
public static boolean tienePermiso(String permiso) {
    if (usuarioActual == null) return false;
    
    String rol = usuarioActual.getRol();
    
    // ADMIN tiene todos los permisos
    if ("ADMIN".equals(rol)) return true;
    
    switch (permiso) {
        case "VENTAS":
            return "CAJERO".equals(rol) || "MESERO".equals(rol);
        
        case "PAGOS":  // NUEVO
            return "CAJERO".equals(rol) || "GERENTE".equals(rol);
        
        case "PRODUCTOS":
        case "INVENTARIO":
            return "GERENTE".equals(rol) || "INVENTARIO".equals(rol);
        
        case "MESAS":
            return "MESERO".equals(rol) || "CAJERO".equals(rol);
        
        case "MEMBRESIAS":
        case "REPORTES":
            return "GERENTE".equals(rol);
        
        case "USUARIOS":
        case "CONFIGURACION":
            return false; // Solo ADMIN
        
        default:
            return false;
    }
}
```

---

## 🎯 PASO 4: AGREGAR ESTILOS CSS (Opcional)

### Archivo: `src/main/resources/css/style.css`

Agregar estilos específicos para el módulo de pagos:

```css
/* ============================================
   MÓDULO DE PAGOS
   ============================================ */

.info-box {
    -fx-background-color: #f8f9fa;
    -fx-border-color: #dee2e6;
    -fx-border-radius: 5px;
    -fx-background-radius: 5px;
}

.totals-box {
    -fx-background-color: #fff;
    -fx-border-color: #007bff;
    -fx-border-width: 2px;
    -fx-border-radius: 5px;
    -fx-background-radius: 5px;
}

.payment-section {
    -fx-background-color: #f1f3f5;
    -fx-border-color: #ced4da;
    -fx-border-radius: 5px;
    -fx-background-radius: 5px;
}

.label-bold {
    -fx-font-weight: bold;
}

.total-amount {
    -fx-font-size: 14px;
    -fx-text-fill: #495057;
}

.total-label {
    -fx-font-size: 16px;
    -fx-font-weight: bold;
    -fx-text-fill: #212529;
}

.total-final {
    -fx-font-size: 20px;
    -fx-font-weight: bold;
    -fx-text-fill: #28a745;
}

.change-amount {
    -fx-font-size: 16px;
    -fx-font-weight: bold;
    -fx-text-fill: #17a2b8;
}

.money-input {
    -fx-font-size: 14px;
    -fx-font-weight: bold;
}

.placeholder-text {
    -fx-font-size: 14px;
    -fx-text-fill: #6c757d;
    -fx-font-style: italic;
}

/* Botones especiales */
.btn-success-large {
    -fx-background-color: #28a745;
    -fx-text-fill: white;
    -fx-font-weight: bold;
    -fx-cursor: hand;
}

.btn-success-large:hover {
    -fx-background-color: #218838;
}

.btn-info {
    -fx-background-color: #17a2b8;
    -fx-text-fill: white;
}

.btn-info:hover {
    -fx-background-color: #138496;
}

.btn-danger {
    -fx-background-color: #dc3545;
    -fx-text-fill: white;
}

.btn-danger:hover {
    -fx-background-color: #c82333;
}
```

---

## 🎯 PASO 5: COMPILAR Y PROBAR

### 5.1 Compilar el proyecto
```cmd
cd C:\BARVIP
mvn clean compile
```

### 5.2 Ejecutar
```cmd
mvn javafx:run
```

### 5.3 Probar el flujo completo

**A. Crear una orden (Terminal 1):**
1. Login con admin/admin
2. Dashboard → Click "Ventas"
3. Escanear productos
4. Seleccionar mesa
5. Click "CREAR ORDEN"

**B. Procesar el pago:**
1. Dashboard → Click "💳 Pagos" (NUEVO)
2. Ver la orden en la lista de pendientes
3. Click en la orden
4. Ver detalles
5. Seleccionar método de pago
6. Ingresar monto pagado
7. Click "✅ PROCESAR PAGO"
8. ✅ Verificar que la orden se cerró
9. ✅ Verificar que la mesa se liberó

**C. Verificar en base de datos:**
```sql
psql -U postgres -d barvip

-- Ver órdenes
SELECT * FROM ordenes ORDER BY id DESC LIMIT 5;

-- Ver pagos
SELECT * FROM pagos ORDER BY id DESC LIMIT 5;

-- Ver estado de mesas
SELECT numero_mesa, estado FROM mesas;

\q
```

---

## 🎯 PASO 6: VERIFICACIÓN FINAL

### Checklist de integración:
- [ ] Botón "Pagos" visible en dashboard
- [ ] Botón "Pagos" habilitado solo para CAJERO y ADMIN
- [ ] Click en botón abre ventana de pagos
- [ ] Ventana muestra órdenes pendientes
- [ ] Se puede seleccionar una orden
- [ ] Se muestran los detalles correctamente
- [ ] Cálculo de totales es correcto
- [ ] Cálculo de cambio funciona
- [ ] Procesamiento de pago funciona
- [ ] Orden cambia a estado "PAGADA"
- [ ] Mesa cambia a estado "LIMPIEZA"
- [ ] Registro se guarda en tabla `pagos`
- [ ] Sin errores en logs

---

## 🐛 TROUBLESHOOTING

### Problema: Botón no aparece
**Solución:** Verificar que se agregó correctamente en el FXML y que el fx:id coincide con el nombre del campo en el controller.

### Problema: Error al abrir ventana
**Solución:** 
1. Verificar que `pagos.fxml` existe en `src/main/resources/fxml/`
2. Verificar que el path en el loader es correcto: `/fxml/pagos.fxml`
3. Revisar logs para ver error específico

### Problema: No se muestran órdenes
**Solución:**
1. Verificar que hay órdenes pendientes en BD: `SELECT * FROM ordenes WHERE estado='PENDIENTE';`
2. Revisar logs del controller
3. Verificar conexión a BD

### Problema: Error al procesar pago
**Solución:**
1. Revisar logs: `type logs\barvip.log`
2. Verificar que tabla `pagos` existe
3. Verificar que método `PagoDAO.crear()` funciona
4. Probar consulta SQL manualmente

---

## 📝 NOTAS ADICIONALES

### Próximas mejoras sugeridas:
1. Agregar sonido al procesar pago exitosamente
2. Animación de confirmación
3. Impresión automática de ticket después del pago
4. Opción de pago parcial
5. Historial de pagos del día
6. Cierre de caja al final del turno

### Integración con otros módulos:
- **Ventas:** Crear orden → ver en Pagos → procesar
- **Mesas:** Orden cerrada → mesa a LIMPIEZA → disponible de nuevo
- **Reportes:** Pagos del día → estadísticas → análisis

---

## ✅ RESULTADO ESPERADO

Después de seguir estos pasos:

1. ✅ Dashboard tiene botón "💳 Pagos"
2. ✅ Botón abre módulo de pagos
3. ✅ Flujo completo funciona:
   - Terminal 1: Crear orden
   - Módulo Pagos: Procesar pago
   - Sistema: Cierra orden y libera mesa
4. ✅ Todo se guarda correctamente en BD
5. ✅ Sin errores en logs

---

**TIEMPO ESTIMADO:** 15-20 minutos  
**DIFICULTAD:** ⭐⭐ (Fácil)  
**ARCHIVOS A MODIFICAR:** 3  
**RESULTADO:** Flujo de venta completo operativo

---

¡Listo para integrar! 🚀
