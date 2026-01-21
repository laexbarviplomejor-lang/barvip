# 🚀 EJECUCIÓN TERMINAL 1 - INSTRUCCIONES FINALES

## ✅ ARCHIVOS CREADOS

He creado todos los archivos necesarios para ejecutar Terminal 1:

### 📁 Código Java
- ✅ `src/main/java/com/barvip/ventas/TestTerminal1.java` - Ejecutor de Terminal 1
- ✅ `src/main/java/com/barvip/ventas/terminal/Terminal1Controller.java` - Controlador REAL
- ✅ `src/main/java/com/barvip/ventas/terminal/TerminalBaseController.java` - Base compartida
- ✅ `src/main/java/com/barvip/ventas/shared/CarritoService.java` - Servicio de carrito
- ✅ `src/main/java/com/barvip/ventas/shared/OrdenService.java` - Servicio de órdenes
- ✅ `src/main/java/com/barvip/ventas/core/TerminalManager.java` - Gestor de terminales
- ✅ `src/main/java/com/barvip/ventas/core/TerminalSession.java` - Sesión de terminal

### 📁 Interfaz
- ✅ `src/main/resources/fxml/ventas/terminal1/terminal1.fxml` - Interfaz completa

### 📁 Scripts de Ejecución
- ✅ `diagnostico_terminal1.bat` - Verificar pre-requisitos
- ✅ `ejecutar_terminal1_completo.bat` - Ejecutar todo-en-uno (RECOMENDADO)
- ✅ `ejecutar_terminal1.bat` - Ejecución simple
- ✅ `verificar_terminal1.bat` - Solo compilar

### 📁 Documentación
- ✅ `GUIA_TERMINAL1.md` - Guía completa de uso
- ✅ `insertar_productos_prueba.sql` - Productos de prueba

## 🎯 PASOS PARA EJECUTAR (3 OPCIONES)

### OPCIÓN 1: TODO AUTOMÁTICO (Más Fácil) ⭐

```cmd
cd C:\BARVIP
ejecutar_terminal1_completo.bat
```

Este script hace TODO por ti:
1. ✅ Verifica PostgreSQL (lo inicia si está apagado)
2. ✅ Verifica base de datos 'barvip'
3. ✅ Compila el proyecto
4. ✅ Ejecuta Terminal 1
5. ✅ Muestra códigos de prueba

### OPCIÓN 2: Paso a Paso (Recomendado para Debug)

```cmd
cd C:\BARVIP

REM Paso 1: Diagnóstico
diagnostico_terminal1.bat

REM Paso 2: Si el diagnóstico es OK, ejecutar
ejecutar_terminal1.bat
```

### OPCIÓN 3: Manual con Maven

```cmd
cd C:\BARVIP
mvn clean compile
mvn javafx:run -Djavafx.mainClass=com.barvip.ventas.TestTerminal1
```

## 📋 CHECKLIST PRE-EJECUCIÓN

Antes de ejecutar, VERIFICA:

- [ ] PostgreSQL corriendo: `sc query postgresql-x64-15`
- [ ] Base de datos 'barvip' existe
- [ ] Mesas creadas en tabla `mesas`
- [ ] Al menos 1 producto en tabla `productos`
- [ ] Java 17 instalado: `java -version`
- [ ] Maven instalado: `mvn -version`

## 🧪 PRODUCTOS DE PRUEBA

Si NO tienes productos en la BD, ejecuta primero:

```cmd
psql -U postgres -d barvip -f insertar_productos_prueba.sql
```

Esto creará 10 productos de prueba con códigos:
- `7501055309085` - Coca Cola 2L ($2.50)
- `7501234567890` - Cerveza Pilsener ($1.50)
- `7501098765432` - Nachos con Queso ($3.50)
- ... y 7 más

## 🎮 PRUEBAS A REALIZAR

### 1. Verificar Carga de Mesas
Al abrir Terminal 1:
- El ComboBox "Mesa" debe mostrar mesas REALES de tu BD
- Ejemplo: "Mesa 1 - Barra Central (4 personas)"

### 2. Escanear Producto
1. Campo "Código de Barras": `7501055309085`
2. Presionar ENTER
3. ✅ Debe agregar "Coca Cola 2L" al carrito
4. ✅ Debe actualizar totales
5. ✅ Debe limpiar el campo

### 3. Buscar por Nombre
1. Campo "Buscar por Nombre": `coca`
2. ✅ Debe aparecer diálogo con productos
3. Seleccionar uno
4. ✅ Debe agregarse al carrito

### 4. Crear Orden REAL
1. Agregar 2-3 productos
2. Seleccionar mesa
3. (Opcional) Llenar datos de cliente
4. Click "CREAR ORDEN"
5. ✅ Debe mostrar: "Orden #ORD-202601... creada"
6. ✅ Debe limpiar carrito

### 5. Verificar en PostgreSQL
```sql
-- Ver última orden creada
SELECT * FROM ordenes ORDER BY fecha_creacion DESC LIMIT 1;

-- Ver detalles de la orden
SELECT * FROM orden_detalles WHERE orden_id = <ID_DE_LA_ORDEN>;

-- Verificar stock descontado
SELECT nombre, stock_actual FROM productos WHERE id IN (SELECT producto_id FROM orden_detalles WHERE orden_id = <ID>);
```

## 🐛 SOLUCIÓN DE PROBLEMAS

### Error: "Cannot find symbol"
**Causa:** Código no compilado
**Solución:**
```cmd
mvn clean compile
```

### Error: "FXML not found"
**Causa:** Ruta incorrecta o archivo faltante
**Solución:** Verificar que existe `src/main/resources/fxml/ventas/terminal1/terminal1.fxml`

### Error: "Connection refused"
**Causa:** PostgreSQL no corriendo
**Solución:**
```cmd
net start postgresql-x64-15
```

### Error: "Producto no encontrado"
**Causa:** No hay productos en BD
**Solución:**
```cmd
psql -U postgres -d barvip -f insertar_productos_prueba.sql
```

### Error: "Mesa no encontrada"
**Causa:** No hay mesas en BD
**Solución:**
```sql
-- Ejecutar en psql
INSERT INTO mesas (numero_mesa, ubicacion, capacidad, estado)
VALUES 
  ('1', 'Barra Central', 4, 'DISPONIBLE'),
  ('2', 'Terraza', 6, 'DISPONIBLE'),
  ('3', 'Interior', 4, 'DISPONIBLE');
```

## 📊 LOGS Y DEBUG

### Ver logs:
```cmd
type logs\barvip.log | more
```

### Logs importantes:
```
✅ TerminalManager inicializado
✅ Sesión iniciada - Terminal: T1, Usuario: 1
✅ X mesas REALES cargadas desde PostgreSQL
✅ Producto agregado: [nombre] x[cantidad] - $[precio]
✅ Orden REAL creada en PostgreSQL: ORD-...
```

### Si hay errores:
```
❌ Error SQL cargando mesas: [detalle]
❌ Error de Base de Datos: [detalle]
```

## 🎉 ÉXITO ESPERADO

Al ejecutar `ejecutar_terminal1_completo.bat` verás:

```
════════════════════════════════════════════════════════
  PREPARAR Y EJECUTAR TERMINAL 1
  BARVIP 2.0 - Sistema Multiterminal
════════════════════════════════════════════════════════

[1/5] Verificando PostgreSQL...
  [OK] PostgreSQL corriendo
[2/5] Verificando base de datos 'barvip'...
  [OK] Base de datos 'barvip' existe
[3/5] Verificando productos de prueba...
  (Si no hay productos, se crearan automaticamente)
[4/5] Compilando proyecto...
  [OK] Compilacion exitosa
[5/5] Iniciando Terminal 1...

╔═══════════════════════════════════════════════════════╗
║                                                       ║
║  🖥️  TERMINAL 1 - BAR PRINCIPAL                      ║
║                                                       ║
║  [VENTANA JAVAFX SE ABRE AQUÍ]                       ║
║                                                       ║
╚═══════════════════════════════════════════════════════╝
```

Y se abrirá la ventana de JavaFX con:
- Header azul con título "TERMINAL 1"
- Panel izquierdo con búsqueda y carrito
- Panel derecho con mesas, cliente y totales
- Footer con información del sistema

## 📞 SI ENCUENTRAS PROBLEMAS

1. Ejecuta diagnóstico:
```cmd
diagnostico_terminal1.bat
```

2. Revisa logs:
```cmd
type logs\barvip.log > error.txt
```

3. Verifica BD:
```cmd
powershell -ExecutionPolicy Bypass -File .\diagnostico_bd.ps1
```

4. Comparte:
   - Output de `diagnostico_terminal1.bat`
   - Contenido de `error.txt`
   - Screenshot del error (si aplica)

## 🚀 PRÓXIMOS PASOS

Una vez Terminal 1 funcione:

1. ✅ Crear Terminal 2 (copiar T1, cambiar IDs)
2. ✅ Crear Terminal 3
3. ✅ Integrar con Dashboard (botón "Ventas")
4. ✅ Módulo de Preparación
5. ✅ Módulo de Caja/Pagos

---

## 💡 CONSEJO FINAL

**EJECUTA PRIMERO:**
```cmd
cd C:\BARVIP
diagnostico_terminal1.bat
```

Si todo está ✅ OK, entonces:
```cmd
ejecutar_terminal1_completo.bat
```

---

**¿LISTO?** ¡Ejecuta `ejecutar_terminal1_completo.bat` ahora!

**Versión:** 1.0.0
**Fecha:** 2026-01-10
**Estado:** ✅ LISTO PARA EJECUTAR
