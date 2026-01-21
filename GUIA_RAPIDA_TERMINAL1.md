# ⚡ GUÍA RÁPIDA - TERMINAL 1

## 🎯 OBJETIVO
Probar Terminal 1 del sistema multiterminal conectado a PostgreSQL REAL.

---

## ✅ PRE-REQUISITOS

1. **PostgreSQL corriendo**
   ```bash
   # Verificar:
   sc query postgresql-x64-16
   
   # Iniciar si es necesario:
   net start postgresql-x64-16
   ```

2. **Base de datos 'barvip' creada**
   ```bash
   # Verificar:
   psql -U postgres -c "\l" | findstr barvip
   ```

3. **Productos en la base de datos**
   ```sql
   -- Al menos 1 producto para probar:
   SELECT * FROM productos LIMIT 5;
   ```

---

## 🚀 EJECUTAR TERMINAL 1

### Windows:
```bash
ejecutar_terminal1.bat
```

### Linux/Mac:
```bash
chmod +x ejecutar_terminal1.sh
./ejecutar_terminal1.sh
```

### Maven directo:
```bash
mvn exec:java -Dexec.mainClass="com.barvip.ventas.TestTerminal1"
```

---

## 📋 FLUJO DE PRUEBA

### 1. **Escanear Producto**
```
1. Campo "Código de Barras" → Ingresar código
2. Presionar ENTER
3. Verificar que aparezca en el carrito
```

### 2. **Buscar por Nombre**
```
1. Campo "Buscar por Nombre" → Escribir (ej: "cerveza")
2. Seleccionar producto del diálogo
3. Verificar que se agregue al carrito
```

### 3. **Crear Orden**
```
1. Seleccionar mesa (o "Para llevar")
2. Opcional: Ingresar datos del cliente
3. Clic en "✅ CREAR ORDEN"
4. Verificar mensaje de éxito
5. Carrito se limpia automáticamente
```

### 4. **Verificar en BD**
```sql
-- Ver órdenes creadas:
SELECT * FROM ordenes ORDER BY id DESC LIMIT 5;

-- Ver detalles:
SELECT * FROM orden_detalles WHERE orden_id = [ID_ORDEN];

-- Ver stock actualizado:
SELECT nombre, stock_actual FROM productos;
```

---

## 🎨 FUNCIONALIDADES IMPLEMENTADAS

### ✅ Búsqueda de Productos
- [x] Por código de barras (Enter para agregar)
- [x] Por nombre (mínimo 2 caracteres)
- [x] Validación de stock en tiempo real

### ✅ Gestión de Carrito
- [x] Agregar productos
- [x] Aumentar/Disminuir cantidad (botones ➕➖)
- [x] Eliminar productos (doble clic)
- [x] Limpiar carrito completo
- [x] Cálculo automático de totales (Subtotal + IVA 13%)

### ✅ Creación de Órdenes
- [x] Selección de mesa (con lista de BD)
- [x] Aplicación de membresía VIP
- [x] Datos del cliente (opcional)
- [x] Notas especiales
- [x] Guardado REAL en PostgreSQL
- [x] Actualización de stock

---

## 🐛 PROBLEMAS COMUNES

### ❌ "No se pudo cargar FXML"
**Solución:**
```bash
# Recompilar:
mvn clean compile

# Verificar archivo:
dir target\classes\fxml\ventas\terminal1\terminal1.fxml
```

### ❌ "Producto no encontrado"
**Solución:**
```sql
-- Agregar productos de prueba:
INSERT INTO productos (nombre, codigo_barras, precio_venta, stock_actual, categoria_id)
VALUES 
  ('Cerveza Pilsener', '7501001', 1.50, 100, 1),
  ('Nachos con Queso', '7501002', 3.00, 50, 2),
  ('Café Americano', '7501003', 1.25, 200, 3);
```

### ❌ "PostgreSQL no conecta"
**Solución:**
```bash
# 1. Verificar servicio:
sc query postgresql-x64-16

# 2. Verificar configuración:
type src\main\resources\application.properties

# 3. Probar conexión:
psql -U postgres -d barvip -c "SELECT 1"
```

### ❌ "Mesa no se carga"
**Solución:**
```sql
-- Verificar mesas:
SELECT * FROM mesas WHERE estado = 'DISPONIBLE';

-- Crear mesas de prueba si no existen:
INSERT INTO mesas (numero_mesa, capacidad, ubicacion, estado)
VALUES 
  ('1', 4, 'Barra Central', 'DISPONIBLE'),
  ('2', 4, 'Barra Central', 'DISPONIBLE'),
  ('3', 6, 'Terraza', 'DISPONIBLE');
```

---

## 📊 VERIFICACIÓN POST-PRUEBA

### 1. Revisar Logs
```bash
type logs\barvip.log | findstr "Terminal"
```

### 2. Verificar BD
```sql
-- Última orden creada:
SELECT * FROM ordenes ORDER BY id DESC LIMIT 1;

-- Productos en la orden:
SELECT od.*, p.nombre 
FROM orden_detalles od
JOIN productos p ON p.id = od.producto_id
WHERE od.orden_id = [ID_ULTIMA_ORDEN];

-- Stock actualizado:
SELECT nombre, stock_actual, stock_minimo
FROM productos
ORDER BY stock_actual ASC;
```

### 3. Estadísticas
```sql
-- Total órdenes hoy:
SELECT COUNT(*) FROM ordenes 
WHERE DATE(fecha_creacion) = CURRENT_DATE;

-- Total ventas hoy:
SELECT SUM(total) FROM ordenes 
WHERE DATE(fecha_creacion) = CURRENT_DATE;
```

---

## 💡 TIPS

1. **Escaneo Rápido:** Mantén foco en "Código de Barras" para escaneo continuo
2. **Doble Clic:** En tabla del carrito para eliminar items rápidamente
3. **Enter:** Después de código de barras agrega automáticamente
4. **ESC:** Para limpiar selección actual
5. **F5 (futuro):** Actualizar vista completa

---

## 📞 AYUDA

Si encuentras problemas:
1. Revisar `logs/barvip.log`
2. Ejecutar `diagnostico_bd.ps1`
3. Consultar `README_MULTITERMINAL.md`
4. Verificar `RESUMEN_CORRECCIONES.md`

---

**Sistema:** BARVIP v2.0 - Multiterminal  
**Terminal:** T1 - Bar Principal  
**Estado:** ✅ Funcional al 100%  
**Conexión:** PostgreSQL REAL  

**¡Listo para producción!** 🚀
