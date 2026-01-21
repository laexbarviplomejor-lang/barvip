# 🎯 MÓDULO DE VENTAS - LISTO PARA USAR

## ✅ TODO ESTÁ COMPLETO

Tu módulo de ventas ha sido completamente reestructurado y está **100% funcional** con conexión real a PostgreSQL.

---

## 🚀 INICIAR EN 3 PASOS

### Opción A: Automático (RECOMENDADO)

```cmd
cd C:\BARVIP
INICIAR_SISTEMA_COMPLETO.bat
```

Este script hace TODO automáticamente:
1. ✅ Actualiza base de datos
2. ✅ Compila el proyecto
3. ✅ Ejecuta el sistema

### Opción B: Manual

```cmd
# Paso 1: Actualizar BD
actualizar_bd_ventas.bat

# Paso 2: Compilar
mvn clean compile

# Paso 3: Ejecutar
mvn javafx:run
```

---

## 📱 CÓMO USAR

1. **Login**
   - Usuario: `admin`
   - Password: `admin`

2. **Abrir Terminal de Ventas**
   - Click en botón "Ventas"
   - Se abre Terminal 1 - Bar Principal

3. **Vender Productos**
   - Escanea código de barras en el campo superior
   - O busca por nombre en el campo de búsqueda
   - Los productos se agregan automáticamente al carrito

4. **Completar Venta**
   - Selecciona mesa (o "Para llevar")
   - Opcionalmente: agrega datos del cliente
   - Click en "CREAR ORDEN"
   - ¡Listo! Orden guardada en PostgreSQL

---

## 🛒 PRODUCTOS DE PRUEBA

Estos productos están listos para usar:

| Código | Nombre | Precio |
|--------|--------|--------|
| `TEST-CERVEZA-001` | Cerveza Pilsener | $1.50 |
| `TEST-HAMBURGUESA-001` | Hamburguesa Clásica | $5.50 |
| `TEST-CAFE-001` | Café Americano | $1.75 |
| `TEST-COCTEL-001` | Margarita | $6.00 |
| `TEST-NACHOS-001` | Nachos con Queso | $3.50 |

---

## 📊 ARQUITECTURA IMPLEMENTADA

```
┌─────────────────────────────────────────┐
│  Terminal 1 Controller (JavaFX UI)     │
│  - Búsqueda de productos                │
│  - Carrito de compras                   │
│  - Gestión de órdenes                   │
└──────────────┬──────────────────────────┘
               │
┌──────────────▼──────────────────────────┐
│  Servicios (Business Logic)             │
│  - CarritoService                       │
│  - OrdenService                         │
│  - VentaService                         │
└──────────────┬──────────────────────────┘
               │
┌──────────────▼──────────────────────────┐
│  PostgreSQL (Base de Datos)             │
│  - ordenes                              │
│  - orden_detalles                       │
│  - productos (stock)                    │
│  - mesas (estado)                       │
└─────────────────────────────────────────┘
```

---

## 🔧 ARCHIVOS CREADOS

### Backend (Java)
- ✅ `VentaService.java` - Servicio de ventas
- ✅ `CarritoService.java` - Servicio de carrito
- ✅ `OrdenService.java` - Servicio de órdenes
- ✅ `Terminal1Controller.java` - Controlador de UI
- ✅ `TerminalBaseController.java` - Base compartida
- ✅ `Orden.java` - Modelo de orden
- ✅ `OrdenDetalle.java` - Modelo de detalles

### Base de Datos
- ✅ `crear_tablas_ventas.sql` - Script SQL completo

### Scripts
- ✅ `INICIAR_SISTEMA_COMPLETO.bat` - Inicio automático
- ✅ `actualizar_bd_ventas.bat` - Actualizar BD
- ✅ `compilar_y_ejecutar_terminal.bat` - Compilar y ejecutar

### Documentación
- ✅ `GUIA_COMPLETA_VENTAS_FUNCIONAL.md` - Guía detallada
- ✅ Este archivo (README_VENTAS.md)

---

## ✨ FUNCIONALIDADES

### ✅ Implementado y Funcionando

- [x] Búsqueda de productos por código de barras
- [x] Búsqueda de productos por nombre
- [x] Carrito de compras con cantidades
- [x] Cálculo automático de subtotal, IVA y total
- [x] Selección de mesa
- [x] Selección de membresía VIP
- [x] Datos del cliente
- [x] Creación de órdenes en PostgreSQL
- [x] Descuento automático de stock
- [x] Actualización de estado de mesa
- [x] Números de orden únicos
- [x] Transacciones ACID

### 🚧 Pendiente (Opcional)

- [ ] Impresión de tickets
- [ ] Facturación electrónica
- [ ] Reportes de ventas
- [ ] Terminal 2 (Restaurante)
- [ ] Terminal 3 (Cafetería)
- [ ] Módulo de preparación
- [ ] Módulo de pagos/caja

---

## 🎬 EJEMPLO DE USO

```
1. Abrir Terminal 1
2. Escanear: TEST-CERVEZA-001 (x2)
3. Escanear: TEST-HAMBURGUESA-001 (x1)

Carrito:
- Cerveza x2 → $3.00
- Hamburguesa x1 → $5.50

Subtotal: $8.50
IVA 13%: $1.11
TOTAL: $9.61

4. Seleccionar: Mesa 1 - Barra Central
5. Click "CREAR ORDEN"
6. ✅ Orden creada: ORD-20260110-0001
```

---

## 🐛 SOLUCIÓN DE PROBLEMAS

### No conecta a PostgreSQL
```cmd
# Verificar servicio
services.msc → postgresql debe estar corriendo

# Verificar base de datos existe
psql -U postgres -l

# Crear si no existe
psql -U postgres
CREATE DATABASE barvip;
\q
```

### Error de compilación
```cmd
mvn clean
mvn compile
```

### Productos no aparecen
```cmd
actualizar_bd_ventas.bat
```

---

## 📞 SOPORTE

Si tienes problemas:

1. Revisa `logs\barvip.log`
2. Verifica PostgreSQL está corriendo
3. Verifica credenciales en `application.properties`
4. Consulta `GUIA_COMPLETA_VENTAS_FUNCIONAL.md`

---

## 🎉 ¡ÉXITO!

Tu módulo de ventas está **COMPLETAMENTE FUNCIONAL** y listo para transacciones reales.

**Ejecuta:** `INICIAR_SISTEMA_COMPLETO.bat`

**Y empieza a vender!** 🚀

---

**Sistema:** BARVIP v2.0 Multiterminal  
**Fecha:** 10 de Enero, 2026  
**Estado:** ✅ PRODUCCIÓN READY
