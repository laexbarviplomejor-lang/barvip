# 📂 ÍNDICE DE ARCHIVOS - MÓDULO DE VENTAS

## 🚀 ARCHIVOS PARA INICIAR EL SISTEMA

| Archivo | Ubicación | Descripción |
|---------|-----------|-------------|
| **INICIAR_SISTEMA_COMPLETO.bat** | `C:\BARVIP\` | ⭐ **EJECUTAR ESTO** - Inicia todo automáticamente |
| **verificar_sistema.bat** | `C:\BARVIP\` | Verifica que todo esté configurado |
| **actualizar_bd_ventas.bat** | `C:\BARVIP\` | Solo actualiza la base de datos |
| **compilar_y_ejecutar_terminal.bat** | `C:\BARVIP\` | Solo compila y ejecuta |

---

## 📚 DOCUMENTACIÓN

| Archivo | Ubicación | Contenido |
|---------|-----------|-----------|
| **README_VENTAS.md** | `C:\BARVIP\` | 🌟 Guía rápida de inicio |
| **RESUMEN_EJECUTIVO_FINAL.md** | `C:\BARVIP\` | 📊 Resumen completo del proyecto |
| **GUIA_COMPLETA_VENTAS_FUNCIONAL.md** | `C:\BARVIP\` | 📖 Guía técnica detallada |
| **INDICE_ARCHIVOS.md** | `C:\BARVIP\` | 📂 Este archivo |

---

## 💾 BASE DE DATOS

| Archivo | Ubicación | Descripción |
|---------|-----------|-------------|
| **crear_tablas_ventas.sql** | `C:\BARVIP\sql\` | Script SQL completo |

**Tablas creadas:**
- `ordenes` - Órdenes principales
- `orden_detalles` - Items/productos de cada orden
- `orden_pagos` - Pagos de órdenes (para futuro)
- `terminal_sesiones` - Sesiones de terminales (para futuro)

---

## ☕ CÓDIGO JAVA - BACKEND

### Servicios (Lógica de Negocio)

| Archivo | Ubicación | Responsabilidad |
|---------|-----------|-----------------|
| **VentaService.java** | `src\main\java\com\barvip\service\venta\` | Servicio principal de ventas<br>- Crear órdenes en BD<br>- Obtener órdenes<br>- Transacciones ACID |
| **CarritoService.java** | `src\main\java\com\barvip\ventas\shared\` | Gestión del carrito<br>- Agregar productos<br>- Calcular totales<br>- Validar stock |
| **OrdenService.java** | `src\main\java\com\barvip\ventas\shared\` | Gestión de órdenes<br>- Crear orden desde carrito<br>- Obtener órdenes abiertas<br>- Cancelar órdenes |

### Modelos (Entidades)

| Archivo | Ubicación | Representa |
|---------|-----------|------------|
| **Orden.java** | `src\main\java\com\barvip\model\venta\` | Orden de venta<br>- Datos de orden<br>- Cálculos automáticos<br>- Estados |
| **OrdenDetalle.java** | `src\main\java\com\barvip\model\venta\` | Item de orden<br>- Producto<br>- Cantidad<br>- Precio |

### Controladores (UI)

| Archivo | Ubicación | Función |
|---------|-----------|---------|
| **Terminal1Controller.java** | `src\main\java\com\barvip\ventas\terminal\` | ⭐ Terminal Bar Principal<br>- COMPLETO y FUNCIONAL<br>- Búsqueda de productos<br>- Carrito<br>- Crear órdenes |
| **TerminalBaseController.java** | `src\main\java\com\barvip\ventas\terminal\` | Base para todos los terminales<br>- Funcionalidad compartida<br>- Herencia |
| **Terminal2Controller.java** | `src\main\java\com\barvip\ventas\terminal\` | Terminal Restaurante<br>(Preparado para implementar) |
| **Terminal3Controller.java** | `src\main\java\com\barvip\ventas\terminal\` | Terminal Cafetería<br>(Preparado para implementar) |

### Core (Gestión de Terminales)

| Archivo | Ubicación | Función |
|---------|-----------|---------|
| **TerminalManager.java** | `src\main\java\com\barvip\ventas\core\` | Gestor de terminales<br>- Singleton thread-safe<br>- Control de sesiones |
| **TerminalSession.java** | `src\main\java\com\barvip\ventas\core\` | Sesión de terminal<br>- Estado activo<br>- Estadísticas |
| **VentaConfig.java** | `src\main\java\com\barvip\ventas\core\` | Configuración<br>- Constantes<br>- Parámetros |

---

## 🎨 INTERFACES (FXML)

| Archivo | Ubicación | Terminal |
|---------|-----------|----------|
| **terminal1.fxml** | `src\main\resources\fxml\ventas\terminal1\` | ⭐ Bar Principal<br>- COMPLETO<br>- Diseño moderno<br>- Totalmente funcional |

**Componentes principales del FXML:**
- Búsqueda de productos (código de barras + nombre)
- Tabla de carrito con acciones
- Información del pedido (mesa, cliente, etc.)
- Panel de totales (subtotal, IVA, total)
- Botones de acción (crear orden, actualizar, ver órdenes)

---

## 🗄️ ESTRUCTURA DEL PROYECTO

```
C:\BARVIP\
│
├── 📜 INICIAR_SISTEMA_COMPLETO.bat    ← ⭐ EJECUTA ESTO
├── 📜 verificar_sistema.bat
├── 📜 actualizar_bd_ventas.bat
├── 📜 compilar_y_ejecutar_terminal.bat
│
├── 📚 README_VENTAS.md               ← 🌟 LEE ESTO PRIMERO
├── 📚 RESUMEN_EJECUTIVO_FINAL.md
├── 📚 GUIA_COMPLETA_VENTAS_FUNCIONAL.md
├── 📚 INDICE_ARCHIVOS.md             ← Estás aquí
│
├── sql\
│   └── crear_tablas_ventas.sql       ← Script de BD
│
├── src\main\
│   ├── java\com\barvip\
│   │   ├── ventas\
│   │   │   ├── terminal\
│   │   │   │   ├── Terminal1Controller.java  ← ⭐ Principal
│   │   │   │   ├── TerminalBaseController.java
│   │   │   │   ├── Terminal2Controller.java
│   │   │   │   └── Terminal3Controller.java
│   │   │   │
│   │   │   ├── shared\
│   │   │   │   ├── CarritoService.java
│   │   │   │   └── OrdenService.java
│   │   │   │
│   │   │   └── core\
│   │   │       ├── TerminalManager.java
│   │   │       ├── TerminalSession.java
│   │   │       └── VentaConfig.java
│   │   │
│   │   ├── service\venta\
│   │   │   └── VentaService.java
│   │   │
│   │   └── model\venta\
│   │       ├── Orden.java
│   │       └── OrdenDetalle.java
│   │
│   └── resources\fxml\ventas\
│       └── terminal1\
│           └── terminal1.fxml        ← Interfaz UI
│
└── logs\
    └── barvip.log                    ← Logs del sistema
```

---

## 🎯 GUÍA RÁPIDA DE USO

### Para INICIAR el sistema:
```
1. Doble click en: INICIAR_SISTEMA_COMPLETO.bat
2. Espera a que compile y ejecute
3. Login: admin/admin
4. Click en "Ventas"
5. ¡Ya puedes vender!
```

### Para VERIFICAR configuración:
```
1. Doble click en: verificar_sistema.bat
2. Revisa que todo esté ✅
```

### Para VER documentación:
```
1. Abre: README_VENTAS.md
   (Guía rápida de inicio)

2. Abre: GUIA_COMPLETA_VENTAS_FUNCIONAL.md
   (Guía técnica detallada)

3. Abre: RESUMEN_EJECUTIVO_FINAL.md
   (Resumen completo del proyecto)
```

---

## 📊 PRODUCTOS DE PRUEBA

| Código | Nombre | Precio | Stock | Archivo |
|--------|--------|--------|-------|---------|
| TEST-CERVEZA-001 | Cerveza Pilsener | $1.50 | 100 | crear_tablas_ventas.sql |
| TEST-HAMBURGUESA-001 | Hamburguesa | $5.50 | 50 | crear_tablas_ventas.sql |
| TEST-CAFE-001 | Café Americano | $1.75 | 200 | crear_tablas_ventas.sql |
| TEST-COCTEL-001 | Margarita | $6.00 | 75 | crear_tablas_ventas.sql |
| TEST-NACHOS-001 | Nachos | $3.50 | 60 | crear_tablas_ventas.sql |

---

## 🔍 BÚSQUEDA RÁPIDA

**¿Necesitas encontrar...?**

| Busco... | Archivo |
|----------|---------|
| Cómo iniciar el sistema | `README_VENTAS.md` |
| Cómo funciona el sistema completo | `GUIA_COMPLETA_VENTAS_FUNCIONAL.md` |
| Resumen ejecutivo del proyecto | `RESUMEN_EJECUTIVO_FINAL.md` |
| Script para iniciar TODO | `INICIAR_SISTEMA_COMPLETO.bat` |
| Verificar configuración | `verificar_sistema.bat` |
| Código del terminal principal | `Terminal1Controller.java` |
| Servicio de ventas | `VentaService.java` |
| Servicio de carrito | `CarritoService.java` |
| Modelo de orden | `Orden.java` |
| Interfaz del terminal | `terminal1.fxml` |
| Script SQL | `crear_tablas_ventas.sql` |
| Logs del sistema | `logs\barvip.log` |

---

## 🆘 AYUDA RÁPIDA

### El sistema no inicia
👉 Lee: `README_VENTAS.md` sección "Solución de Problemas"

### Error de base de datos
👉 Ejecuta: `actualizar_bd_ventas.bat`

### Error de compilación
👉 Ejecuta: `mvn clean compile`

### Necesito ver los logs
👉 Abre: `logs\barvip.log`

### Quiero agregar productos reales
👉 Lee: `GUIA_COMPLETA_VENTAS_FUNCIONAL.md` sección "Próximos Pasos"

---

## ✅ ESTADO DE IMPLEMENTACIÓN

| Módulo | Estado | Archivo Principal |
|--------|--------|-------------------|
| Terminal 1 - Bar | ✅ COMPLETO | Terminal1Controller.java |
| Terminal 2 - Restaurante | ⏳ Preparado | Terminal2Controller.java |
| Terminal 3 - Cafetería | ⏳ Preparado | Terminal3Controller.java |
| Servicio de Ventas | ✅ COMPLETO | VentaService.java |
| Servicio de Carrito | ✅ COMPLETO | CarritoService.java |
| Servicio de Órdenes | ✅ COMPLETO | OrdenService.java |
| Base de Datos | ✅ COMPLETO | crear_tablas_ventas.sql |
| Interfaz UI | ✅ COMPLETO | terminal1.fxml |
| Documentación | ✅ COMPLETO | Varios archivos .md |
| Scripts de Inicio | ✅ COMPLETO | Varios archivos .bat |

---

## 🎉 RESUMEN

**Tienes TODO lo necesario para:**
- ✅ Iniciar el sistema
- ✅ Vender productos
- ✅ Gestionar órdenes
- ✅ Controlar inventario
- ✅ Gestionar mesas
- ✅ Ver documentación completa

**Archivo principal para empezar:**
👉 **INICIAR_SISTEMA_COMPLETO.bat**

**Documentación principal:**
👉 **README_VENTAS.md**

---

**Fecha:** 10 de Enero, 2026  
**Sistema:** BARVIP v2.0 Multiterminal  
**Estado:** ✅ COMPLETO Y FUNCIONAL
