# ✅ CHECKLIST DE VERIFICACIÓN - SISTEMA MULTITERMINAL

## 📋 PRE-LANZAMIENTO

### 🗄️ **Base de Datos**
- [ ] PostgreSQL corriendo (puerto 5432)
- [ ] Base de datos 'barvip' creada
- [ ] Todas las tablas creadas (10 tablas)
- [ ] Usuario admin existe
- [ ] Al menos 3 productos de prueba
- [ ] Al menos 3 mesas configuradas
- [ ] Al menos 1 membresía activa

**Verificar:**
```sql
-- Contar tablas:
SELECT COUNT(*) FROM information_schema.tables 
WHERE table_schema = 'public';  -- Debe ser >= 10

-- Verificar productos:
SELECT COUNT(*) FROM productos;  -- Debe ser >= 3

-- Verificar mesas:
SELECT COUNT(*) FROM mesas WHERE estado = 'DISPONIBLE';  -- Debe ser >= 3
```

---

### 🏗️ **Compilación**
- [ ] Proyecto compila sin errores (`mvn clean compile`)
- [ ] Todos los recursos copiados a /target
- [ ] FXML terminal1 existe en target/classes
- [ ] CSS style.css existe (opcional)
- [ ] Sin warnings críticos

**Verificar:**
```bash
mvn clean compile
echo %ERRORLEVEL%  # Debe ser 0

# Verificar archivos:
dir target\classes\fxml\ventas\terminal1\terminal1.fxml
dir target\classes\com\barvip\ventas\TestTerminal1.class
```

---

### 🎯 **Arquitectura**
- [x] TerminalManager.java (Singleton)
- [x] TerminalSession.java (Builder Pattern)
- [x] VentaConfig.java
- [x] CarritoService.java (con ProductoService)
- [x] OrdenService.java (con VentaService)
- [x] TerminalBaseController.java
- [x] Terminal1Controller.java
- [x] Terminal2Controller.java (básico)
- [x] Terminal3Controller.java (básico)
- [x] TestTerminal1.java

---

## 🚀 PRUEBAS FUNCIONALES

### 1️⃣ **Inicio de Sistema**
- [ ] Terminal 1 se abre correctamente
- [ ] Carga sin errores de FXML
- [ ] Carga sin errores de conexión BD
- [ ] Header muestra "TERMINAL 1 - BAR PRINCIPAL"
- [ ] Indicador de conexión: 🟢 ONLINE
- [ ] Totales iniciales en $0.00

---

### 2️⃣ **Carga de Datos**
- [ ] ComboBox Mesas carga items desde PostgreSQL
- [ ] Aparece opción "Para llevar"
- [ ] Mesas muestran formato: "Mesa X - Ubicación (N personas)"
- [ ] ComboBox Membresías carga items desde PostgreSQL
- [ ] Aparece opción "Sin membresía"
- [ ] Sin errores en logs al cargar

**Logs esperados:**
```
✅ MesaService - X mesas cargadas desde PostgreSQL
✅ MembresiaService - Y membresías ACTIVAS cargadas
✅ Datos REALES cargados desde BD
```

---

### 3️⃣ **Búsqueda de Productos**
- [ ] Código de barras acepta input
- [ ] Enter agrega producto al carrito
- [ ] Producto aparece en tabla
- [ ] Muestra nombre, cantidad, precio, subtotal
- [ ] Totales se actualizan automáticamente
- [ ] Campo se limpia después de agregar
- [ ] Foco vuelve a campo de código

**Caso de Prueba:**
```
Input: 7501001 [ENTER]
Esperado: 
  - Fila en tabla con producto
  - Subtotal = Precio × 1
  - IVA = Subtotal × 0.13
  - Total = Subtotal + IVA
```

---

### 4️⃣ **Gestión de Carrito**
- [ ] Tabla muestra productos correctamente
- [ ] Columnas alineadas (texto izq, números der)
- [ ] Botón ➕ aumenta cantidad
- [ ] Botón ➖ disminuye cantidad
- [ ] Cantidad = 1 y ➖ pregunta antes de eliminar
- [ ] Doble clic elimina producto
- [ ] Botón "Limpiar" vacía carrito
- [ ] Totales se recalculan en cada cambio

**Caso de Prueba:**
```
1. Agregar producto → Cantidad = 1
2. Clic ➕ → Cantidad = 2, Subtotal × 2
3. Clic ➖ → Cantidad = 1, Subtotal original
4. Doble clic → Producto eliminado
5. Totales vuelven a $0.00
```

---

### 5️⃣ **Creación de Órdenes**

#### Sin Datos Opcionales
- [ ] Carrito con productos
- [ ] Seleccionar mesa
- [ ] Clic "CREAR ORDEN"
- [ ] Mensaje: "✅ ORDEN CREADA"
- [ ] Muestra número de orden
- [ ] Muestra total
- [ ] Carrito se limpia
- [ ] Campos se limpian
- [ ] Mesa vuelve a sin selección

**Verificar en BD:**
```sql
SELECT * FROM ordenes ORDER BY id DESC LIMIT 1;
-- Debe tener:
--   - numero_orden generado
--   - estado = 'ABIERTA'
--   - mesa_id asignado
--   - subtotal, iva, total calculados
--   - fecha_creacion = NOW()
```

#### Con Datos Opcionales
- [ ] Ingresar nombre cliente
- [ ] Ingresar DUI
- [ ] Ingresar teléfono
- [ ] Ingresar email
- [ ] Ingresar notas
- [ ] Seleccionar membresía VIP
- [ ] Crear orden
- [ ] Todos los datos guardados en BD

**Verificar:**
```sql
SELECT nombre_cliente, dui_cliente, email_cliente, observaciones
FROM ordenes WHERE id = [ULTIMA_ORDEN];
-- Todos los campos con datos ingresados
```

---

### 6️⃣ **Stock y BD**
- [ ] Orden crea registro en tabla 'ordenes'
- [ ] Detalles en tabla 'orden_detalles'
- [ ] Stock se descuenta en tabla 'productos'
- [ ] Cantidad de detalles = cantidad en carrito
- [ ] Precios correctos en detalles
- [ ] Totales coinciden con UI

**Verificar:**
```sql
-- Stock ANTES:
SELECT stock_actual FROM productos WHERE id = 1;  -- ej: 100

-- Crear orden con 2 unidades de producto ID=1

-- Stock DESPUÉS:
SELECT stock_actual FROM productos WHERE id = 1;  -- debe ser: 98
```

---

### 7️⃣ **Manejo de Errores**

#### Carrito Vacío
- [ ] Botón "CREAR ORDEN" deshabilitado si carrito vacío
- [ ] Mensaje de error si se intenta crear
- [ ] No crea orden en BD

#### Sin Mesa
- [ ] Mensaje: "Mesa requerida"
- [ ] Focus en ComboBox mesa
- [ ] No crea orden

#### Producto Sin Stock
- [ ] Mensaje: "Stock insuficiente"
- [ ] No agrega al carrito
- [ ] Muestra stock disponible

#### Producto No Existe
- [ ] Mensaje: "Producto no encontrado"
- [ ] Campo se limpia
- [ ] Foco vuelve a campo

---

### 8️⃣ **Logs y Auditoría**
- [ ] Archivo logs/barvip.log existe
- [ ] Contiene inicio de terminal
- [ ] Registra búsquedas de productos
- [ ] Registra agregados al carrito
- [ ] Registra creación de órdenes
- [ ] Registra errores con stack trace
- [ ] Sin errores críticos inesperados

**Logs esperados:**
```
INFO  - 🚀 INICIALIZANDO VENTASCONTROLLER
INFO  - Orden REAL creada en PostgreSQL: ORD-20260110...
INFO  - 📦 Stock descontado: Producto X - Cantidad Y
```

---

### 9️⃣ **Performance**
- [ ] Inicio < 3 segundos
- [ ] Búsqueda de producto < 500ms
- [ ] Agregar a carrito < 200ms
- [ ] Crear orden < 2 segundos
- [ ] UI responsive (no se congela)
- [ ] Memoria estable (no memory leaks)

---

### 🔟 **Integración**
- [ ] MesaService.listarDisponibles() funciona
- [ ] MesaService.buscarPorNumero() funciona
- [ ] MembresiaService.listarActivas() funciona
- [ ] ProductoService.buscarPorCodigoBarras() funciona
- [ ] ProductoService.buscarPorNombre() funciona
- [ ] VentaService.crearOrdenCompleta() funciona
- [ ] Actualización de stock funciona

---

## 🎯 CHECKLIST PRODUCCIÓN

### Antes de Desplegar
- [ ] Todos los tests funcionales ✅
- [ ] Sin errores críticos en logs
- [ ] Base de datos en servidor producción
- [ ] Credenciales de producción configuradas
- [ ] Backup de BD configurado
- [ ] Plan de rollback listo
- [ ] Usuarios finales capacitados
- [ ] Documentación actualizada

### Post-Despliegue
- [ ] Monitorear logs primeras 24h
- [ ] Verificar rendimiento
- [ ] Recolectar feedback usuarios
- [ ] Ajustes basados en uso real
- [ ] Verificar backups automáticos

---

## 📊 MÉTRICAS DE ÉXITO

### Técnicas
- ✅ Compilación: 0 errores
- ✅ Tests funcionales: 100% pasando
- ✅ Cobertura de código: > 70%
- ✅ Performance: < 2s por orden
- ✅ Uptime: > 99%

### Negocio
- ✅ Tiempo por orden: -40%
- ✅ Errores humanos: -90%
- ✅ Satisfacción usuarios: > 4/5
- ✅ Adopción del sistema: > 80%

---

## 🚨 CRITERIOS DE NO-GO

Si alguno de estos falla, **NO LANZAR**:
- ❌ Órdenes no se guardan en BD
- ❌ Stock no se actualiza
- ❌ Sistema se cuelga frecuentemente
- ❌ Pérdida de datos
- ❌ Conexión BD inestable

---

**Versión:** 2.0.0  
**Fecha:** 2026-01-10  
**Responsable:** Equipo de Desarrollo  
**Estado:** ✅ LISTO PARA PRUEBAS
