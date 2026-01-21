# 🚀 INICIO RÁPIDO - BARVIP

## ⚡ 3 PASOS PARA EJECUTAR

### PASO 1: Verifica el Sistema
```cmd
cd C:\BARVIP
verificar_sistema.bat
```
✅ Esto mostrará si todo está en orden

---

### PASO 2: Corrige Errores (si es necesario)
```cmd
corregir_errores.bat
```
✅ Esto arregla la conexión a PostgreSQL y compila el proyecto

---

### PASO 3: Ejecuta la Aplicación
```cmd
mvn javafx:run
```
O simplemente:
```cmd
start-barvip.ps1
```

**Credenciales:**
- Usuario: `admin`
- Contraseña: `admin`

---

## 📱 ACCESO A MÓDULOS

Una vez dentro del sistema:

### 🛒 VENTAS (POS)
1. Click en botón "Ventas"
2. Crear nueva orden
3. Escanear productos o agregar manualmente
4. Asignar mesa
5. Procesar pago

### 🪑 MESAS  
1. Click en botón "Mesas"
2. Ver estado de todas las mesas
3. Cambiar estado (Disponible/Ocupada/etc)
4. Crear reservaciones

### 📦 PRODUCTOS
1. Click en botón "Productos"
2. Ver inventario completo
3. Agregar/Editar productos
4. Control de stock

### 💎 MEMBRESÍAS
1. Click en botón "Membresías"
2. Gestionar clientes VIP
3. Ver/Crear/Editar membresías
4. Aplicar descuentos

---

## ❓ PROBLEMAS COMUNES

### "No se puede conectar a la base de datos"
**Solución:**
```cmd
diagnostico_bd.ps1
```
Este script verifica PostgreSQL y corrige la configuración.

---

### "Error de compilación"
**Solución:**
```cmd
mvn clean install
```

---

### "La aplicación no inicia"
**Solución:**
1. Verifica Java 17+: `java -version`
2. Verifica PostgreSQL corriendo:
   ```cmd
   Get-Service postgresql*
   ```
3. Revisa logs: `logs\barvip.log`

---

## 📚 DOCUMENTACIÓN COMPLETA

Para información detallada, consulta:

- **GUIA_CORRECCION_ERRORES.md** - Solución de todos los errores
- **ESTADO_MODULOS_COMPLETO.md** - Estado completo del sistema
- **CHECKLIST_POST_INSTALACION.md** - Lista de verificación

---

## 💡 TIPS RÁPIDOS

### Atajos de Teclado
- `Ctrl + N` - Nueva orden (en Ventas)
- `F1` - Ayuda
- `Esc` - Cerrar ventana actual

### Datos de Prueba
Ya incluidos en el sistema:
- 3 productos de prueba (TEST001, TEST002, TEST003)
- 24 mesas configuradas
- 6 categorías de productos
- Usuario admin creado

### Impresoras
Editar archivo: `config/impresoras.properties`
- Configurar impresora de tickets
- Configurar impresora de cocina

---

## 🎯 CHECKLIST RÁPIDO

Antes de usar en producción:

- [ ] PostgreSQL corriendo ✓
- [ ] Base de datos creada ✓
- [ ] Aplicación compila ✓
- [ ] Login funciona ✓
- [ ] Agregar productos reales
- [ ] Configurar impresoras
- [ ] Crear usuarios del personal
- [ ] Probar flujo completo de venta
- [ ] Configurar backup automático

---

## 🆘 SOPORTE

Si tienes problemas:
1. Ejecuta `verificar_sistema.bat`
2. Revisa `logs/barvip.log`
3. Consulta la documentación completa

---

**¡Listo para usar!** 🎉

Versión: 1.0.0
Fecha: 2026-01-09
