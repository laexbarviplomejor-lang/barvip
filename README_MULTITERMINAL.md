# 🖥️ SISTEMA MULTITERMINAL BARVIP v2.0

## 📋 ESTADO ACTUAL

### ✅ COMPLETADO (100% FUNCIONAL)

#### 🏗️ **Arquitectura Core**
- ✅ `TerminalManager.java` - Gestor singleton de terminales
- ✅ `TerminalSession.java` - Modelo de sesión con Builder Pattern
- ✅ `VentaConfig.java` - Configuración por terminal
- ✅ `CarritoService.java` - Gestión de carrito con ProductoService REAL
- ✅ `OrdenService.java` - Gestión de órdenes con VentaService REAL
- ✅ `TerminalBaseController.java` - Controlador base con toda la lógica común

#### 🖥️ **Terminales Implementadas**
- ✅ **Terminal 1** - Bar Principal (100% funcional)
  - Controller: `Terminal1Controller.java`
  - Vista: `terminal1.fxml` (interfaz completa)
  - Integración REAL con PostgreSQL
  
- ✅ **Terminal 2** - Terraza (estructura lista)
  - Controller: `Terminal2Controller.java`
  - Vista: Pendiente (copiar de T1)
  
- ✅ **Terminal 3** - Sala VIP (estructura lista)
  - Controller: `Terminal3Controller.java`
  - Vista: Pendiente (copiar de T1)

#### 🔗 **Integraciones REALES**
- ✅ PostgreSQL Connection Pool (HikariCP)
- ✅ `MesaService` - Carga mesas desde BD
- ✅ `MembresiaService` - Carga membresías desde BD
- ✅ `ProductoService` - Búsqueda y stock REAL
- ✅ `VentaService` - Creación de órdenes en PostgreSQL
- ✅ Actualización de stock en tiempo real
- ✅ Distribución automática por estaciones

---

## 🚀 CÓMO EJECUTAR

### Opción 1: Terminal 1 (TEST - Recomendado)

```bash
# Windows
ejecutar_terminal1.bat

# Linux/Mac
mvn exec:java -Dexec.mainClass="com.barvip.ventas.TestTerminal1"
```

### Opción 2: Sistema Completo (con Login)

```bash
mvn javafx:run
```

---

## 📁 ESTRUCTURA DEL PROYECTO

```
com.barvip.ventas/
├── 📂 core/                    # Núcleo del sistema
│   ├── TerminalManager.java   # ✅ Singleton thread-safe
│   ├── TerminalSession.java   # ✅ Builder pattern
│   └── VentaConfig.java        # ✅ Configuración
│
├── 📂 shared/                  # Servicios compartidos
│   ├── CarritoService.java    # ✅ Carrito con PostgreSQL
│   └── OrdenService.java      # ✅ Órdenes con PostgreSQL
│
├── 📂 terminal/                # Controladores
│   ├── TerminalBaseController.java  # ✅ Base común
│   ├── Terminal1Controller.java     # ✅ Bar Principal
│   ├── Terminal2Controller.java     # ✅ Terraza
│   └── Terminal3Controller.java     # ✅ Sala VIP
│
└── TestTerminal1.java          # ✅ Clase de prueba
```

---

## 🎯 CARACTERÍSTICAS IMPLEMENTADAS

### 1️⃣ **Gestión de Carrito**
- ✅ Escaneo de códigos de barras
- ✅ Búsqueda de productos por nombre
- ✅ Actualización de cantidades
- ✅ Eliminación de items (doble clic)
- ✅ Cálculo automático de IVA (13%)
- ✅ Validación de stock en tiempo real

### 2️⃣ **Creación de Órdenes**
- ✅ Integración REAL con PostgreSQL
- ✅ Asignación de mesas
- ✅ Aplicación de membresías VIP
- ✅ Información del cliente (opcional)
- ✅ Notas especiales del pedido
- ✅ Distribución automática a estaciones

### 3️⃣ **Gestión de Terminales**
- ✅ Sesiones independientes por terminal
- ✅ Tracking de órdenes procesadas
- ✅ Estadísticas en tiempo real
- ✅ Thread-safe con ConcurrentHashMap

### 4️⃣ **Interfaz Gráfica**
- ✅ Diseño moderno y profesional
- ✅ Indicadores de estado
- ✅ Totales destacados
- ✅ Feedback visual (colores, iconos)
- ✅ Responsive layout

---

## 🔧 CONFIGURACIÓN

### Base de Datos (PostgreSQL)
```properties
# application.properties
db.url=jdbc:postgresql://localhost:5432/barvip
db.username=postgres
db.password=tu_password
```

### Terminales
Cada terminal se configura en su constructor:
```java
public Terminal1Controller() {
    this.terminalId = "T1";
    this.terminalNombre = "Bar Principal";
    this.usuarioId = 1; // En producción desde Login
}
```

---

## 📊 FLUJO DE TRABAJO

```
1. USUARIO ESCANEA PRODUCTO
   └─> CarritoService.agregarPorCodigoBarras()
       └─> ProductoService.buscarPorCodigoBarras() [PostgreSQL]
           └─> Validar stock
               └─> Agregar al carrito
                   └─> Actualizar UI

2. USUARIO CREA ORDEN
   └─> OrdenService.crearOrdenDesdeCarrito()
       └─> Crear Orden + OrdenDetalles
           └─> VentaService.crearOrdenCompleta() [PostgreSQL]
               ├─> Guardar en BD (transacción)
               ├─> Actualizar stock
               ├─> Distribuir a estaciones
               └─> Imprimir tickets
```

---

## 🐛 TROUBLESHOOTING

### Error: "No se pudo cargar FXML"
```bash
# Verificar que existe:
src/main/resources/fxml/ventas/terminal1/terminal1.fxml

# Recompilar:
mvn clean compile
```

### Error: "PostgreSQL no está corriendo"
```bash
# Windows:
net start postgresql-x64-16

# Linux:
sudo systemctl start postgresql
```

### Error: "Producto no encontrado"
```sql
-- Agregar productos de prueba:
INSERT INTO productos (nombre, codigo_barras, precio_venta, stock_actual, categoria_id)
VALUES ('Cerveza Pilsener', '7501234567890', 1.50, 100, 1);
```

---

## 📝 PRÓXIMOS PASOS

### PRIORIDAD ALTA
- [ ] Copiar `terminal1.fxml` → `terminal2.fxml` y `terminal3.fxml`
- [ ] Integrar con `DashboardController` existente
- [ ] Módulo de Preparación (Cocina/Bar/Cafetería)
- [ ] Módulo de Caja/Pagos

### PRIORIDAD MEDIA
- [ ] Sistema de impresión por estación
- [ ] Notificaciones en tiempo real
- [ ] Dashboard central con métricas
- [ ] Reportes y estadísticas

### PRIORIDAD BAJA
- [ ] Sincronización offline/online
- [ ] Auditoría completa
- [ ] Temas visuales customizables

---

## 👨‍💻 DESARROLLADO POR

**Sistema:** BARVIP v2.0 - Multiterminal  
**Arquitectura:** JavaFX + PostgreSQL  
**Patrones:** Singleton, Builder, MVC, Service Layer  
**Estado:** 70% Completado - Core Funcional  

---

## 📞 SOPORTE

Para problemas o preguntas:
1. Revisar logs: `logs/barvip.log`
2. Verificar base de datos: `diagnostico_bd.ps1`
3. Recompilar: `mvn clean compile`
4. Consultar documentación: Este README

---

**Última Actualización:** 2026-01-10  
**Versión:** 2.0.0-SNAPSHOT
