# 🚀 GUÍA DE EJECUCIÓN - TERMINAL 1

## ✅ PRE-REQUISITOS

1. **PostgreSQL corriendo** en localhost:5432
2. **Base de datos 'barvip' creada** con datos de prueba
3. **Java 17** instalado
4. **Maven** instalado

## 📋 PASOS PARA EJECUTAR TERMINAL 1

### OPCIÓN 1: Ejecución Rápida (Recomendado)

```cmd
cd C:\BARVIP
verificar_terminal1.bat
```

Si la compilación es exitosa:

```cmd
ejecutar_terminal1.bat
```

### OPCIÓN 2: Ejecución Manual con Maven

```cmd
cd C:\BARVIP
mvn clean compile
mvn javafx:run -Djavafx.mainClass=com.barvip.ventas.TestTerminal1
```

### OPCIÓN 3: Desde tu IDE (IntelliJ/Eclipse)

1. Abrir proyecto BARVIP
2. Navegar a: `src/main/java/com/barvip/ventas/TestTerminal1.java`
3. Click derecho → Run 'TestTerminal1.main()'

## 🎯 QUÉ ESPERAR

### Al ejecutar correctamente verás:

```
════════════════════════════════════════════════════════
  🖥️  TERMINAL 1 - BAR PRINCIPAL
  📦  BARVIP 2.0 - Sistema Multiterminal
  🔧  MODO DE PRUEBA / DESARROLLO
════════════════════════════════════════════════════════
```

### Pantalla principal debe mostrar:

1. **HEADER azul** con:
   - Título "TERMINAL 1 - BAR PRINCIPAL"
   - Usuario actual
   - Hora del sistema
   - Botón "Cerrar Sesión"
   - Indicadores de estado

2. **PANEL IZQUIERDO** con:
   - Búsqueda por código de barras
   - Búsqueda por nombre
   - Tabla del carrito (vacía inicialmente)
   - Botones: Aumentar, Disminuir, Limpiar

3. **PANEL DERECHO** con:
   - ComboBox de Mesas (cargadas desde PostgreSQL)
   - ComboBox de Membresías (cargadas desde PostgreSQL)
   - Campos de información del cliente
   - Panel de TOTALES (Subtotal, IVA, Total)
   - Botón CREAR ORDEN (verde, grande)

4. **FOOTER gris** con información del sistema

## 🔍 VERIFICAR FUNCIONALIDAD

### Prueba 1: Cargar Mesas REALES
1. Verificar que el ComboBox "Mesa" tenga:
   - "Para llevar"
   - Mesas reales de tu BD (ej: "Mesa 1 - Barra Central (4 personas)")

**Si NO carga mesas:**
- Revisa logs en `logs/barvip.log`
- Verifica conexión a PostgreSQL
- Verifica que existan mesas en la tabla `mesas`

### Prueba 2: Escanear Producto
1. En el campo "Código de Barras" ingresa un código REAL de tu BD
   - Ejemplo: Si tienes producto con código "7501055309085"
2. Presiona ENTER
3. **Debe:**
   - Agregar producto al carrito
   - Mostrar mensaje "Producto agregado"
   - Actualizar totales (Subtotal, IVA, Total)
   - Limpiar el campo automáticamente

**Si NO funciona:**
- Verifica que el producto exista en tu tabla `productos`
- Verifica stock > 0
- Revisa logs para ver error específico

### Prueba 3: Buscar por Nombre
1. En "Buscar por Nombre" escribe: "coca" (o parte del nombre de un producto)
2. Espera 1 segundo
3. **Debe:**
   - Aparecer diálogo con lista de productos encontrados
   - Seleccionar uno y agregar al carrito

### Prueba 4: Manipular Carrito
1. Agregar varios productos
2. Seleccionar uno en la tabla
3. Click en ➕ o ➖
4. **Debe:** Aumentar/disminuir cantidad
5. Doble click en producto
6. **Debe:** Eliminar del carrito

### Prueba 5: Crear Orden REAL
1. Agregar productos al carrito
2. Seleccionar mesa
3. (Opcional) Llenar datos del cliente
4. Click en "CREAR ORDEN"
5. **Debe:**
   - Guardar orden REAL en PostgreSQL tabla `ordenes`
   - Guardar detalles en tabla `orden_detalles`
   - Descontar stock de `productos`
   - Mostrar mensaje de éxito con número de orden
   - Limpiar carrito y formulario

**Verificar en PostgreSQL:**
```sql
SELECT * FROM ordenes ORDER BY fecha_creacion DESC LIMIT 1;
SELECT * FROM orden_detalles WHERE orden_id = <ID_ORDEN_CREADA>;
SELECT * FROM productos WHERE id = <ID_PRODUCTO>; -- Ver stock descontado
```

## ⚠️ PROBLEMAS COMUNES

### Error: "Cannot find class Terminal1Controller"
**Solución:**
```cmd
mvn clean compile
```

### Error: "FXML not found"
**Solución:**
Verificar que existe: `src/main/resources/fxml/ventas/terminal1/terminal1.fxml`

### Error: "Connection refused" o "No se pudo conectar a PostgreSQL"
**Solución:**
1. Verificar PostgreSQL corriendo:
```cmd
net start postgresql-x64-15
```
2. Verificar credenciales en `application.properties`
3. Ejecutar: `diagnostico_bd.ps1`

### Error: "Producto no encontrado"
**Solución:**
1. Insertar productos de prueba:
```sql
INSERT INTO productos (nombre, codigo_barras, precio_venta, stock_actual, categoria_id)
VALUES 
  ('Coca Cola 2L', '7501055309085', 2.50, 100, 1),
  ('Cerveza Pilsener', '7501234567890', 1.50, 200, 1),
  ('Nachos', '7501098765432', 3.00, 50, 2);
```

### Error: "Mesa no encontrada"
**Solución:**
Verificar mesas existen:
```sql
SELECT * FROM mesas;
```

## 📊 LOGS Y DIAGNÓSTICO

### Ver logs en tiempo real:
```cmd
cd C:\BARVIP
tail -f logs\barvip.log
```

### Logs importantes a buscar:
- `✅ Sesión iniciada - Terminal: T1`
- `✅ X mesas REALES cargadas desde PostgreSQL`
- `✅ Producto agregado: [nombre] x[cantidad]`
- `✅ Orden REAL creada en PostgreSQL: [numero]`

### Si hay errores:
- `❌` indica error crítico
- `⚠️` indica warning (puede continuar)
- Buscar stacktrace completo en logs

## 🎉 ÉXITO ESPERADO

### Mensaje de éxito al crear orden:
```
════════════════════════════════════════
✅ ORDEN CREADA EXITOSAMENTE
════════════════════════════════════════

Orden #ORD-20260110123456-123
Total: $12.75
Items: 3 productos
Mesa: Mesa 1 - Barra Central

════════════════════════════════════════
```

### Verificar en PostgreSQL:
```sql
-- Última orden creada
SELECT o.numero_orden, o.total, o.estado, o.fecha_creacion,
       COUNT(od.id) as total_items
FROM ordenes o
LEFT JOIN orden_detalles od ON od.orden_id = o.id
GROUP BY o.id
ORDER BY o.fecha_creacion DESC
LIMIT 1;
```

**Debe mostrar:**
- número_orden: ORD-YYYYMMDDHHMMSS-XXX
- total: Total calculado correcto
- estado: 'ABIERTA'
- total_items: Cantidad de productos agregados

## 📞 SOPORTE

Si encuentras algún error no documentado aquí:

1. Captura el log completo:
```cmd
type logs\barvip.log > error_terminal1.txt
```

2. Verifica estado de BD:
```cmd
powershell -ExecutionPolicy Bypass -File .\diagnostico_bd.ps1
```

3. Comparte:
   - error_terminal1.txt
   - Output de diagnostico_bd.ps1
   - Pantalla del error (screenshot)

## 🚀 PRÓXIMOS PASOS

Una vez que Terminal 1 funcione correctamente:

1. ✅ **Crear Terminal 2 y 3** (copiar estructura de T1)
2. ✅ **Integrar con Dashboard** (botón "Ventas" → Selección de terminal)
3. ✅ **Módulo de Preparación** (Cocina/Bar/Cafetería)
4. ✅ **Módulo de Caja** (Pagos y facturación)
5. ✅ **Testing con usuarios reales**

---

**Versión:** 1.0.0
**Última actualización:** 2026-01-10
**Estado:** ✅ LISTO PARA PRUEBAS
