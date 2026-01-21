# 🚀 SISTEMA BARVIP - INSTRUCCIONES DE INSTALACIÓN PRODUCCIÓN

## ⚠️ IMPORTANTE: SISTEMA 100% REAL - NO HAY SIMULACIONES

Este sistema está diseñado para **PRODUCCIÓN INMEDIATA**. Todo está conectado directamente a PostgreSQL.

---

## 📋 REQUISITOS PREVIOS

✅ PostgreSQL 14+ instalado y corriendo  
✅ Base de datos `barvip` creada  
✅ Usuario `postgres` con password `Malt327`  
✅ Java 17+  
✅ Maven 3.8+  

---

## 🎯 INSTALACIÓN EN 3 PASOS

### **PASO 1: Migrar Base de Datos** (5 minutos)

```bash
cd C:\BARVIP
EJECUTAR_MIGRACION_PRODUCCION.bat
```

**Esto creará:**
- ✅ 3 Terminales (Restaurante, Bar, Cafetería)
- ✅ 3 Destinos de preparación (Cocina, Cocina/Bar, Cafetería)
- ✅ Sistema de límites de alcohol
- ✅ Sistema móvil para tablets
- ✅ Inventario centralizado
- ✅ 7 tablas nuevas

**Verifica que veas:**
```
✅ MIGRACIÓN COMPLETADA EXITOSAMENTE

TERMINALES CONFIGURADOS:
- T1: Restaurante (Nivel Superior) - Límite: 2 bebidas
- T2: Bar (Nivel Bajo) - Límite: ILIMITADO
- T3: Cafetería (Nivel Superior) - Límite: 2 bebidas
```

---

### **PASO 2: Compilar y Probar** (3 minutos)

```bash
COMPILAR_Y_PROBAR.bat
```

**Esto hará:**
- 🔨 Compilar todo el código Java
- 🧪 Ejecutar pruebas REALES con PostgreSQL
- ✅ Verificar que todo funciona

**Debes ver:**
```
✅ TODAS LAS PRUEBAS PASARON EXITOSAMENTE

[TEST 1] ✅ Conexión a PostgreSQL exitosa
[TEST 2] ✅ TerminalConfigDAO funciona
[TEST 3] ✅ Terminales encontrados: 3
[TEST 4] ✅ Terminal T1 encontrado
[TEST 5] ✅ Terminal T2 encontrado
[TEST 6] ✅ Validaciones funcionan
[TEST 7] ✅ Límites correctos
```

---

### **PASO 3: Ejecutar Aplicación** (1 minuto)

```bash
mvn javafx:run
```

O usa:
```bash
ejecutar_barvip.bat
```

---

## 🏢 CONFIGURACIÓN DEL SISTEMA

### **Terminal T1 - RESTAURANTE**
- 📍 Ubicación: Nivel Superior
- 🍺 Permite alcohol: **SÍ** (con límite de 2 bebidas)
- 📱 Acceso móvil: **SÍ** (hasta 10 tablets)
- 🖨️ Envía a: Cocina Principal y Cafetería

**Flujo:**
```
Mesero toma orden → Cliente pide cerveza + comida
→ Cerveza va a CAFETERÍA (con validación de límite)
→ Comida va a COCINA
→ Todo se imprime automáticamente
```

### **Terminal T2 - BAR**
- 📍 Ubicación: Nivel Bajo
- 🍺 Permite alcohol: **SÍ** (ILIMITADO)
- 📱 Acceso móvil: **NO** (solo terminal fija)
- 🖨️ Envía a: Cocina/Bar (impresora EXCLUSIVA)

**Flujo:**
```
Bartender toma orden → Sin límites
→ Bebidas: preparación inmediata
→ Comida: imprime en cocina/bar EXCLUSIVA
```

### **Terminal T3 - CAFETERÍA**
- 📍 Ubicación: Nivel Superior
- 🍺 Permite alcohol: **SÍ** (con límite de 2 bebidas)
- 📱 Acceso móvil: **SÍ** (hasta 5 tablets)
- 🖨️ Envía a: Cafetería

**Flujo:**
```
Barista toma orden → Cafés, postres, bebidas
→ Recibe también bebidas alcohólicas de Restaurante
→ Imprime en cafetería
```

---

## 📊 INVENTARIO CENTRALIZADO

**TODO el inventario es ÚNICO:**
```
Producto: Cerveza Corona - Stock: 100

Venta en Restaurante: -3 → Stock: 97
Venta en Bar: -5 → Stock: 92
Venta en Cafetería: -2 → Stock: 90

✅ Un solo stock para todos los terminales
✅ Descuento automático
✅ Reportes unificados
```

---

## 🔐 LÍMITES DE ALCOHOL

### **Cómo Funciona:**

**Restaurante y Cafetería:**
```
Cliente pide 1ra cerveza → ✅ PERMITIDO (1/2)
Cliente pide 2da cerveza → ✅ PERMITIDO (2/2)
Cliente pide 3ra cerveza → ❌ LÍMITE ALCANZADO

Opciones:
1. Autorización gerencial
2. Cliente va al Bar (sin límite)
```

**Bar:**
```
Cliente pide cualquier cantidad → ✅ PERMITIDO
Sin límites en el bar
```

### **Editar Límites:**

Puedes cambiar los límites desde PostgreSQL:

```sql
-- Cambiar límite de Restaurante a 3 bebidas
UPDATE terminal_config 
SET limite_alcohol_por_cliente = 3 
WHERE codigo = 'T1';

-- Quitar límite (ilimitado)
UPDATE terminal_config 
SET limite_alcohol_por_cliente = NULL 
WHERE codigo = 'T1';
```

---

## 📱 SISTEMA MÓVIL (TABLETS)

### **Para Configurar Tablets:**

1. La tablet debe estar en la misma red que el servidor
2. Mesero hace login con su usuario
3. Sistema genera token de sesión (válido 8 horas)
4. Puede tomar órdenes desde cualquier mesa
5. Sincronización automática en tiempo real

### **Límites por Terminal:**
- **Restaurante**: Hasta 10 tablets simultáneas
- **Bar**: No permite tablets
- **Cafetería**: Hasta 5 tablets simultáneas

---

## 🖨️ IMPRESORAS

### **Configurar Impresoras:**

En PostgreSQL:
```sql
-- Ver impresoras configuradas
SELECT * FROM impresoras_config;

-- Cambiar nombre de impresora
UPDATE impresoras_config 
SET ruta_sistema = 'Tu_Nombre_Impresora' 
WHERE nombre = 'Impresora_Cocina';
```

**Tres impresoras:**
1. **Impresora_Cocina** → Recibe de Restaurante
2. **Impresora_Bar_Cocina** → EXCLUSIVA para Bar
3. **Impresora_Cafeteria** → Recibe de Restaurante y Cafetería

---

## 🔧 SOLUCIÓN DE PROBLEMAS

### **Error: No se puede conectar a PostgreSQL**
```bash
# Verifica que PostgreSQL está corriendo
services.msc → Busca PostgreSQL

# Verifica la base de datos
psql -U postgres -l
```

### **Error: Terminales no encontrados**
```bash
# Ejecuta la migración de nuevo
EJECUTAR_MIGRACION_PRODUCCION.bat
```

### **Error en compilación**
```bash
# Limpia y recompila
mvn clean
mvn compile
```

---

## 📞 SOPORTE

### **Logs del Sistema:**
```
logs/barvip.log          → Log principal
logs/migracion_output.log → Log de migración
```

### **Verificar Estado:**
```sql
-- Ver terminales
SELECT * FROM terminal_config;

-- Ver destinos
SELECT * FROM destinos_preparacion;

-- Ver límites de alcohol activos
SELECT * FROM limite_alcohol_tracking 
WHERE DATE(fecha_hora) = CURRENT_DATE;
```

---

## ✅ CHECKLIST PRE-PRODUCCIÓN

Antes de usar con clientes:

- [ ] ✅ Migración ejecutada correctamente
- [ ] ✅ Todas las pruebas pasaron
- [ ] ✅ Aplicación inicia sin errores
- [ ] ✅ Puedes hacer login (admin/admin)
- [ ] ✅ Impresoras configuradas
- [ ] ✅ Límites de alcohol funcionan
- [ ] ✅ Inventario centralizado activo
- [ ] ✅ Personal capacitado

---

## 🎯 LISTO PARA PRODUCCIÓN

Si completaste los 3 pasos y viste ✅ en todas las pruebas:

**🎉 EL SISTEMA ESTÁ LISTO PARA USARSE CON CLIENTES MAÑANA**

---

**Fecha de instalación:** 2026-01-10  
**Versión:** 1.0.0 - Producción  
**Estado:** ✅ LISTO PARA PRODUCCIÓN
