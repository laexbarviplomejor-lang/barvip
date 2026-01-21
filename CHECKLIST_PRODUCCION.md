# ✅ CHECKLIST FINAL - MÓDULO DE VENTAS

## 🎯 PASOS PARA PONER EN PRODUCCIÓN

Sigue esta lista en orden para asegurar que todo funcione perfectamente:

---

## FASE 1: VERIFICACIÓN INICIAL (5 minutos)

### ☑️ 1.1 Verificar PostgreSQL
```cmd
- [ ] Abrir services.msc
- [ ] Buscar "postgresql"
- [ ] Verificar que esté "En ejecución"
- [ ] Si no está, hacer click derecho → Iniciar
```

### ☑️ 1.2 Verificar Java y Maven
```cmd
cd C:\BARVIP
verificar_sistema.bat

- [ ] PostgreSQL ✅
- [ ] Java ✅
- [ ] Maven ✅
- [ ] Archivos críticos ✅
- [ ] Conexión a BD ✅
```

**Si algo marca ❌:**
- PostgreSQL: Instalar PostgreSQL 15
- Java: Instalar JDK 17+
- Maven: Instalar Apache Maven
- BD: Ejecutar `actualizar_bd_ventas.bat`

---

## FASE 2: ACTUALIZAR BASE DE DATOS (3 minutos)

### ☑️ 2.1 Ejecutar Script SQL
```cmd
cd C:\BARVIP
actualizar_bd_ventas.bat

Verifica que se muestre:
- [ ] "Base de datos actualizada exitosamente"
- [ ] Tablas creadas: ordenes, orden_detalles, orden_pagos, terminal_sesiones
- [ ] Productos de prueba insertados (5 productos)
```

### ☑️ 2.2 Verificar en PostgreSQL (Opcional)
```cmd
psql -U postgres -d barvip

# Dentro de psql:
\dt                     # Ver tablas
SELECT * FROM productos WHERE codigo_barras LIKE 'TEST%';
\q                      # Salir

Debes ver:
- [ ] 5 productos de prueba
- [ ] Tablas: ordenes, orden_detalles
```

---

## FASE 3: COMPILACIÓN (2 minutos)

### ☑️ 3.1 Compilar Proyecto
```cmd
cd C:\BARVIP
compilar_rapido.bat

Verifica:
- [ ] "COMPILACIÓN EXITOSA" ✅
- [ ] Sin errores de Java
```

**Si hay errores:**
```cmd
mvn clean
mvn compile

# Revisar logs y corregir errores
```

---

## FASE 4: PRIMERA EJECUCIÓN (5 minutos)

### ☑️ 4.1 Iniciar Sistema
```cmd
cd C:\BARVIP
mvn javafx:run

Espera a que aparezca:
- [ ] Ventana de login
- [ ] Sin errores en consola
```

### ☑️ 4.2 Probar Login
```
Usuario: admin
Password: admin

- [ ] Login exitoso
- [ ] Dashboard aparece
- [ ] Sin errores
```

### ☑️ 4.3 Abrir Terminal de Ventas
```
Click en botón "Ventas"

Verifica:
- [ ] Terminal 1 se abre
- [ ] Interfaz completa visible
- [ ] Sin errores en logs
- [ ] Mesas se cargan en ComboBox
```

**Si el Terminal no abre:**
```cmd
# Ver logs
type logs\barvip.log | more

# Buscar errores y corregir
```

---

## FASE 5: PRUEBA DE VENTA (10 minutos)

### ☑️ 5.1 Buscar Producto por Código
```
En campo "Código de Barras":
Escribir: TEST-CERVEZA-001
Presionar ENTER

Verifica:
- [ ] Producto se agrega al carrito
- [ ] Aparece en tabla: "Cerveza Pilsener x1 $1.50"
- [ ] Subtotal se actualiza: $1.50
- [ ] IVA se calcula: $0.20
- [ ] Total se muestra: $1.70
```

### ☑️ 5.2 Aumentar Cantidad
```
- [ ] Seleccionar producto en tabla
- [ ] Click en botón "➕"
- [ ] Cantidad aumenta a 2
- [ ] Subtotal: $3.00
- [ ] Total: $3.39
```

### ☑️ 5.3 Agregar Más Productos
```
Escanear: TEST-HAMBURGUESA-001

Verifica carrito:
- [ ] Cerveza x2 → $3.00
- [ ] Hamburguesa x1 → $5.50
- [ ] Subtotal: $8.50
- [ ] IVA 13%: $1.11
- [ ] TOTAL: $9.61
```

### ☑️ 5.4 Seleccionar Mesa
```
En ComboBox "Mesa":
- [ ] Se muestran mesas disponibles
- [ ] Seleccionar "Mesa 1 - Barra Central"
- [ ] Mesa seleccionada correctamente
```

### ☑️ 5.5 Crear Orden
```
Click en botón "✅ CREAR ORDEN"

Verifica:
- [ ] Aparece mensaje: "Orden creada exitosamente"
- [ ] Número de orden: ORD-YYYYMMDD-####
- [ ] Total mostrado: $9.61
- [ ] Carrito se limpia automáticamente
- [ ] Campos de cliente se limpian
```

### ☑️ 5.6 Verificar en Base de Datos
```cmd
psql -U postgres -d barvip

SELECT * FROM ordenes ORDER BY id DESC LIMIT 1;
Verifica:
- [ ] Orden insertada
- [ ] numero_orden correcto
- [ ] total = 9.61
- [ ] estado = 'PENDIENTE'

SELECT * FROM orden_detalles 
WHERE orden_id = (SELECT id FROM ordenes ORDER BY id DESC LIMIT 1);
Verifica:
- [ ] 2 detalles insertados
- [ ] Cerveza x2
- [ ] Hamburguesa x1
- [ ] Precios correctos

SELECT stock_actual FROM productos 
WHERE codigo_barras IN ('TEST-CERVEZA-001', 'TEST-HAMBURGUESA-001');
Verifica:
- [ ] Cerveza: 98 (era 100, vendió 2)
- [ ] Hamburguesa: 49 (era 50, vendió 1)

\q
```

---

## FASE 6: PRUEBAS ADICIONALES (10 minutos)

### ☑️ 6.1 Buscar por Nombre
```
En campo "Buscar por Nombre":
Escribir: cafe

Verifica:
- [ ] Aparece diálogo con resultados
- [ ] Muestra "Café Americano"
- [ ] Al seleccionar, se agrega al carrito
```

### ☑️ 6.2 Limpiar Carrito
```
- [ ] Agregar varios productos
- [ ] Click en "🗑️ Limpiar"
- [ ] Carrito se vacía
- [ ] Totales en $0.00
```

### ☑️ 6.3 Crear Orden "Para Llevar"
```
- [ ] Agregar productos al carrito
- [ ] Seleccionar "Para llevar" en mesa
- [ ] Crear orden exitosamente
- [ ] Verificar que mesa_id sea NULL en BD
```

### ☑️ 6.4 Datos Opcionales del Cliente
```
Llenar campos:
- Cliente: "Juan Pérez"
- DUI: "12345678-9"
- Teléfono: "7777-8888"
- Email: "juan@email.com"
- Notas: "Sin cebolla"

- [ ] Crear orden
- [ ] Verificar orden creada
```

### ☑️ 6.5 Eliminar Item del Carrito
```
- [ ] Agregar 3 productos diferentes
- [ ] Doble click en uno de ellos
- [ ] Confirmar eliminación
- [ ] Producto removido
- [ ] Totales recalculados
```

---

## FASE 7: PRUEBAS DE ESTRÉS (15 minutos)

### ☑️ 7.1 Crear Múltiples Órdenes
```
Crear 10 órdenes seguidas:
- [ ] Orden 1: 2 cervezas
- [ ] Orden 2: 1 hamburguesa + 1 café
- [ ] Orden 3: 3 nachos
- [ ] ... (continuar hasta 10)

Verificar:
- [ ] Todas las órdenes se crean
- [ ] Stock se descuenta correctamente
- [ ] No hay errores en logs
```

### ☑️ 7.2 Verificar Stock Después de Ventas
```
En módulo de Productos o en BD:
- [ ] Stock actualizado correctamente
- [ ] No hay valores negativos
- [ ] Cálculos correctos
```

### ☑️ 7.3 Reiniciar Sistema
```
- [ ] Cerrar aplicación
- [ ] Ejecutar nuevamente
- [ ] Login
- [ ] Abrir Terminal 1
- [ ] Todo funciona igual
- [ ] Órdenes anteriores en BD
```

---

## FASE 8: PREPARACIÓN PARA PRODUCCIÓN

### ☑️ 8.1 Agregar Productos Reales
```
Usar módulo de Productos para:
- [ ] Agregar categorías reales
- [ ] Agregar todos los productos
- [ ] Configurar precios correctos
- [ ] Configurar stock inicial
- [ ] Generar códigos de barras
```

### ☑️ 8.2 Configurar Mesas
```
Usar módulo de Mesas para:
- [ ] Verificar mesas correctas
- [ ] Ajustar capacidades
- [ ] Configurar ubicaciones
```

### ☑️ 8.3 Configurar Usuarios
```
- [ ] Crear usuario para cajero
- [ ] Crear usuario para mesero
- [ ] Probar login con cada rol
```

### ☑️ 8.4 Backup Inicial
```cmd
# Crear backup antes de producción
pg_dump -U postgres barvip > backup_antes_produccion.sql

- [ ] Backup creado exitosamente
- [ ] Guardado en lugar seguro
```

### ☑️ 8.5 Documentar Procedimientos
```
- [ ] Capacitar personal en uso
- [ ] Documentar horarios de backup
- [ ] Establecer procedimientos de cierre
```

---

## FASE 9: MONITOREO POST-LANZAMIENTO

### ☑️ Primera Semana

#### Día 1:
- [ ] Revisar logs cada hora
- [ ] Verificar todas las ventas en BD
- [ ] Confirmar stock correcto
- [ ] Backup al final del día

#### Día 2-3:
- [ ] Revisar logs 2 veces al día
- [ ] Verificar ventas del día
- [ ] Backup diario

#### Día 4-7:
- [ ] Revisar logs diariamente
- [ ] Verificar totales de ventas
- [ ] Comparar con caja física
- [ ] Backup diario

---

## CHECKLIST DE EMERGENCIA

### Si el sistema falla:

1. **Verificar Logs**
```cmd
type logs\barvip.log | more
# Buscar errores recientes
```

2. **Verificar PostgreSQL**
```cmd
services.msc
# Verificar que esté corriendo
```

3. **Reiniciar Sistema**
```cmd
# Cerrar aplicación
# Ejecutar nuevamente
INICIAR_SISTEMA_COMPLETO.bat
```

4. **Restaurar Backup** (último recurso)
```cmd
psql -U postgres -d barvip < backup_antes_produccion.sql
```

---

## 📊 MÉTRICAS DE ÉXITO

Al final de cada día, verifica:

- [ ] Todas las ventas están en BD
- [ ] Stock coincide con inventario físico
- [ ] Total de ventas coincide con caja
- [ ] No hay errores críticos en logs
- [ ] Backup completado

---

## ✅ LISTA DE VERIFICACIÓN FINAL

Antes de declarar el sistema en producción:

### Técnico
- [ ] PostgreSQL corriendo
- [ ] Base de datos actualizada
- [ ] Proyecto compila sin errores
- [ ] Terminal 1 abre correctamente
- [ ] Productos se pueden buscar
- [ ] Órdenes se crean en BD
- [ ] Stock se descuenta
- [ ] No hay errores en logs

### Funcional
- [ ] 10+ órdenes de prueba creadas
- [ ] Stock verificado
- [ ] Totales correctos
- [ ] Datos del cliente se guardan
- [ ] Mesas funcionan

### Operacional
- [ ] Personal capacitado
- [ ] Productos reales cargados
- [ ] Mesas configuradas
- [ ] Usuarios creados
- [ ] Backup configurado
- [ ] Procedimientos documentados

---

## 🎉 ¡SISTEMA LISTO!

Si todos los checkboxes están marcados ✅, tu sistema está:

✅ **COMPLETAMENTE FUNCIONAL**  
✅ **PROBADO Y VERIFICADO**  
✅ **LISTO PARA PRODUCCIÓN**  
✅ **PREPARADO PARA VENTAS REALES**

---

**¡A vender!** 🚀

---

**Fecha de verificación:** _________________  
**Verificado por:** _________________  
**Firma:** _________________
