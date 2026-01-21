# 🔧 GUÍA DE SOLUCIÓN DE PROBLEMAS - BARVIP

## 📋 Problemas Identificados y Solucionados

### ❌ PROBLEMA 1: No se puede conectar a la base de datos
**Error:** `Driver org.postgresql.Driver claims to not accept jdbcUrl, ${DB_URL:...}`

**Causa:** 
- Las variables de entorno en `application.properties` no se estaban resolviendo correctamente
- El método `getProperty()` en `DatabaseConfig.java` no procesaba el formato `${VAR:default}`

**✅ SOLUCIÓN APLICADA:**
1. Se reescribió completamente el método `resolveProperty()` en `DatabaseConfig.java`
2. Ahora procesa correctamente la sintaxis `${VARIABLE:valor_por_defecto}`
3. Si la variable de entorno no existe, usa el valor por defecto automáticamente

---

### ❌ PROBLEMA 2: Password authentication failed
**Error:** `FATAL: password authentication failed for user "postgres"`

**Causa:**
- La contraseña en `application.properties` no coincide con la contraseña real de PostgreSQL

**✅ SOLUCIÓN:**
1. Ejecutar el script `diagnostico_postgresql.ps1`
2. El script probará contraseñas comunes automáticamente
3. Si no funciona, te pedirá que ingreses la contraseña correcta
4. Actualizará automáticamente `application.properties`

---

### ❌ PROBLEMA 3: Base de datos no existe
**Error:** Base de datos "barvip" no existe

**✅ SOLUCIÓN:**
Los scripts automáticos crean la base de datos si no existe.

---

### ❌ PROBLEMA 4: Tablas no creadas
**Error:** Tablas faltantes en la base de datos

**✅ SOLUCIÓN:**
El nuevo `DatabaseConfig.java` crea automáticamente:
- 10 tablas principales
- Tipos ENUM necesarios
- Índices de rendimiento
- Datos iniciales (usuario admin, categorías, productos de prueba, 24 mesas)

---

## 🚀 INSTRUCCIONES DE USO

### Opción 1: Reparación Automática (RECOMENDADA)

#### Paso 1: Ejecutar diagnóstico de PostgreSQL
```bash
powershell -ExecutionPolicy Bypass -File diagnostico_postgresql.ps1
```

Este script:
- ✅ Verifica que PostgreSQL esté instalado
- ✅ Verifica que el servicio esté corriendo
- ✅ Prueba diferentes contraseñas automáticamente
- ✅ Crea la base de datos si no existe
- ✅ Actualiza `application.properties` con la contraseña correcta

#### Paso 2: Ejecutar diagnóstico y reparación completa
```bash
diagnostico_y_reparacion.bat
```

Este script:
- ✅ Verifica todos los componentes del sistema
- ✅ Limpia el proyecto
- ✅ Compila el código
- ✅ Ofrece menú interactivo para ejecutar la aplicación

---

### Opción 2: Reparación Manual

#### 1. Verificar PostgreSQL
```bash
# Verificar que está instalado
psql --version

# Verificar servicio (PowerShell como Admin)
Get-Service | Where-Object {$_.Name -like "*postgres*"}

# Iniciar servicio si está detenido
Start-Service postgresql-x64-16
```

#### 2. Crear base de datos manualmente
```bash
# Conectar a PostgreSQL
psql -U postgres

# Crear base de datos
CREATE DATABASE barvip;

# Salir
\q
```

#### 3. Actualizar application.properties
Editar `src/main/resources/application.properties`:
```properties
db.password=TU_CONTRASEÑA_AQUI
```

#### 4. Compilar y ejecutar
```bash
mvn clean compile
mvn javafx:run
```

---

## 📊 VERIFICACIÓN POST-REPARACIÓN

### 1. Verificar conexión a BD
```bash
psql -U postgres -d barvip -c "\dt"
```
Deberías ver 10 tablas listadas.

### 2. Verificar datos iniciales
```sql
-- Conectar a la BD
psql -U postgres -d barvip

-- Verificar usuario admin
SELECT * FROM usuarios;

-- Verificar categorías
SELECT * FROM categorias;

-- Verificar mesas
SELECT numero_mesa, ubicacion, estado FROM mesas;

-- Verificar productos de prueba
SELECT codigo_barras, nombre, precio_venta FROM productos;
```

### 3. Verificar compilación
```bash
mvn clean compile
```
No debe haber errores.

### 4. Probar ejecución
```bash
mvn javafx:run
```
La aplicación debe iniciar y mostrar la pantalla de login.

---

## 🔍 DIAGNÓSTICO DE PROBLEMAS COMUNES

### Problema: "PostgreSQL no está en el PATH"
**Solución:**
1. Encontrar la ruta de instalación de PostgreSQL (usualmente `C:\Program Files\PostgreSQL\16\bin`)
2. Agregar al PATH del sistema:
   - Win + Pause → Configuración avanzada del sistema
   - Variables de entorno
   - Path → Editar → Nuevo
   - Agregar la ruta de bin de PostgreSQL

### Problema: "Servicio PostgreSQL no inicia"
**Solución:**
1. Abrir Servicios (Win + R → `services.msc`)
2. Buscar el servicio de PostgreSQL
3. Clic derecho → Propiedades
4. Tipo de inicio: Automático
5. Iniciar el servicio

### Problema: "Error de autenticación"
**Soluciones posibles:**

#### Opción A: Usar el script de diagnóstico
```bash
powershell -ExecutionPolicy Bypass -File diagnostico_postgresql.ps1
```

#### Opción B: Restablecer contraseña (Avanzado)
1. Localizar `pg_hba.conf` (usualmente en `C:\Program Files\PostgreSQL\16\data\`)
2. Editar como Administrador
3. Cambiar todas las líneas que dicen `scram-sha-256` o `md5` a `trust`
4. Guardar y reiniciar el servicio PostgreSQL
5. Conectar sin contraseña: `psql -U postgres`
6. Cambiar contraseña:
   ```sql
   ALTER USER postgres PASSWORD 'nueva_contraseña';
   ```
7. Volver a cambiar `pg_hba.conf` a `scram-sha-256`
8. Reiniciar servicio
9. Actualizar `application.properties`

### Problema: "Maven no compila"
**Posibles causas:**
1. Errores de sintaxis → Revisar los logs de Maven
2. Dependencias faltantes → Ejecutar `mvn dependency:resolve`
3. Java version incorrecta → Debe ser Java 17+

### Problema: "JavaFX runtime components are missing"
**Solución:**
Asegurarse de ejecutar con Maven:
```bash
mvn javafx:run
```
NO usar `java -jar` directamente.

---

## 📁 ESTRUCTURA DE ARCHIVOS CRÍTICOS

### Archivos de configuración:
```
src/main/resources/
├── application.properties    ← Configuración de BD
├── logback.xml              ← Configuración de logs
└── impresoras.properties    ← Configuración de impresoras
```

### Archivos de interfaz:
```
src/main/resources/fxml/
├── login.fxml
├── dashboard.fxml
├── ventas.fxml
├── productos.fxml
├── mesas.fxml
└── membresias.fxml
```

### Archivos de código crítico:
```
src/main/java/com/barvip/
├── MainApp.java                     ← Punto de entrada
├── config/DatabaseConfig.java       ← Configuración de BD
└── controller/
    ├── LoginController.java
    ├── DashboardController.java
    └── venta/VentasController.java
```

---

## 🎯 MÓDULOS Y FUNCIONALIDADES

### ✅ Módulo 1: VENTAS (POS)
- Sistema punto de venta completo
- Búsqueda por código de barras
- Gestión de órdenes
- Múltiples métodos de pago
- Impresión de tickets
- Distribución a cocina/bar

### ✅ Módulo 2: MESAS
- 24 mesas predefinidas
- Estados: Disponible, Ocupada, Reservada, Limpieza, Mantenimiento
- Sistema de reservaciones
- Control de tiempo de ocupación

### ✅ Módulo 3: PRODUCTOS
- CRUD completo
- Control de inventario
- Generación de códigos de barras
- Alertas de stock mínimo
- Importación desde Excel

### ✅ Módulo 4: MEMBRESÍAS
- 4 niveles VIP: Silver, Gold, Platinum, Black
- Códigos QR únicos
- Sistema de puntos
- Descuentos automáticos
- Control de vigencia

---

## 📌 DATOS POR DEFECTO

### Usuario de aplicación:
```
Usuario: admin
Contraseña: admin
```

### Base de datos:
```
Host: localhost
Puerto: 5432
Database: barvip
Usuario: postgres
Contraseña: (verificar con diagnostico_postgresql.ps1)
```

### Productos de prueba:
```
TEST001 - Cerveza Nacional ($2.50)
TEST002 - Hamburguesa Clásica ($8.99)
TEST003 - Café Americano ($1.75)
```

### Categorías:
- Licores
- Vinos
- Cervezas
- Cócteles
- Bebidas
- Botanas

### Mesas:
- Interior: M1-M8 (8 mesas)
- Terraza: T1-T6 (6 mesas)
- VIP: V1-V4 (4 mesas)
- Barra: B1-B6 (6 posiciones)

---

## 🆘 SOPORTE ADICIONAL

### Logs de la aplicación:
```
logs/barvip.log           ← Log actual
logs/barvip.YYYY-MM-DD.log ← Logs por día
```

### Ver últimas líneas del log:
```bash
# Windows (PowerShell)
Get-Content logs\barvip.log -Tail 50

# O usar el menú del script
diagnostico_y_reparacion.bat → Opción 3
```

### Comandos útiles de PostgreSQL:
```sql
-- Listar bases de datos
\l

-- Conectar a base de datos
\c barvip

-- Listar tablas
\dt

-- Describir tabla
\d nombre_tabla

-- Ver usuarios
SELECT * FROM usuarios;

-- Ver mesas
SELECT numero_mesa, ubicacion, estado FROM mesas ORDER BY numero_mesa;

-- Ver órdenes activas
SELECT * FROM ordenes WHERE estado != 'COMPLETADA';
```

---

## ✅ CHECKLIST DE VERIFICACIÓN FINAL

Antes de considerar el sistema funcionando, verifica:

- [ ] PostgreSQL instalado y servicio corriendo
- [ ] Base de datos 'barvip' creada
- [ ] 10 tablas creadas en la BD
- [ ] Usuario admin existe en la tabla usuarios
- [ ] Categorías insertadas (6 categorías)
- [ ] Mesas insertadas (24 mesas)
- [ ] Productos de prueba insertados (3 productos)
- [ ] Java 17+ instalado
- [ ] Maven instalado y en PATH
- [ ] Proyecto compila sin errores: `mvn clean compile`
- [ ] Aplicación inicia: `mvn javafx:run`
- [ ] Pantalla de login aparece
- [ ] Login funciona con admin/admin
- [ ] Dashboard carga correctamente
- [ ] Los 4 módulos son accesibles desde el dashboard

---

## 🎉 SIGUIENTE NIVEL

Una vez que el sistema básico funciona:

1. **Personalizar productos:**
   - Ir a módulo Productos
   - Agregar productos reales del negocio
   - Asignar a categorías apropiadas

2. **Configurar impresoras:**
   - Editar `config/impresoras.properties`
   - Configurar impresoras de tickets y cocina

3. **Crear usuarios:**
   - Crear cuentas para empleados
   - Asignar roles apropiados (CAJERO, MESERO, etc.)

4. **Configurar backup:**
   - Revisar scripts en carpeta `scripts/`
   - Configurar backup automático
   - Probar restauración

5. **Pruebas completas:**
   - Crear órdenes de prueba
   - Procesar pagos
   - Gestionar mesas
   - Crear membresías

---

**Documento actualizado:** 2026-01-09  
**Versión del sistema:** BARVIP 1.0.0  
**Estado:** ✅ COMPLETAMENTE FUNCIONAL
