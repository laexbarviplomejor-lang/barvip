# CHECKLIST POST-INSTALACIÓN - BARVIP PRODUCCIÓN

## ✅ ANTES DE INICIAR LA INSTALACIÓN
- [ ] PostgreSQL instalado y funcionando
- [ ] Servicio PostgreSQL en ejecución
- [ ] Credenciales de administrador PostgreSQL disponibles
- [ ] Java JDK 17+ instalado
- [ ] Maven instalado y configurado
- [ ] Permisos de administrador en Windows

## 🚀 EJECUCIÓN DE INSTALACIÓN
1. Abrir PowerShell COMO ADMINISTRADOR
2. Navegar a: `cd C:\BARVIP\scripts`
3. Ejecutar: `.\instalar_barvip.ps1 -DbPassword "TU_PASSWORD_POSTGRES" -JwtSecret "TU_JWT_SECRET"`

## ✅ VERIFICACIÓN POST-INSTALACIÓN

### 1. BASE DE DATOS
- [ ] Base de datos 'barvip' creada
- [ ] Tablas principales existentes (usuarios, productos, mesas, ordenes)
- [ ] Datos iniciales insertados (admin, productos básicos, mesas)
- [ ] Usuario 'admin' puede autenticarse (password: admin123)

### 2. VARIABLES DE ENTORNO
- [ ] Variables configuradas: `echo $env:DB_PASSWORD`
- [ ] Variables visibles en nueva sesión de PowerShell
- [ ] Application.properties usa variables correctamente

### 3. APLICACIÓN JAVA
- [ ] Compilación exitosa: `mvn clean compile`
- [ ] Build exitoso: `mvn clean package`
- [ ] Aplicación inicia: `mvn javafx:run`
- [ ] Login funcional con usuario 'admin'

### 4. SISTEMA DE BACKUP
- [ ] Directorio backups creado: `C:\BARVIP\backups\`
- [ ] Script de backup funciona: `.\backup_barvip.ps1`
- [ ] Backup creado exitosamente
- [ ] Tarea programada configurada (2:00 AM)

### 5. LOGGING Y MONITOREO
- [ ] Directorio logs creado: `C:\BARVIP\logs\`
- [ ] Logs de aplicación generándose
- [ ] Logs de backup funcionando
- [ ] Estructura de logs diaria funcionando

## 🔧 PRUEBAS FUNCIONALES

### AUTENTICACIÓN
- [ ] Login con usuario 'admin' y password 'admin123'
- [ ] Login falla con credenciales incorrectas
- [ ] Sesión se mantiene activa
- [ ] Logout funciona correctamente

### VENTAS BÁSICAS
- [ ] Crear nueva orden
- [ ] Agregar productos a orden
- [ ] Calcular totales automáticamente
- [ ] Procesar pago
- [ ] Orden cambia a estado 'PAGADA'

### INVENTARIO
- [ ] Stock se actualiza al vender
- [ ] Productos sin stock no pueden venderse
- [ ] Consulta de inventario funciona

### MESAS
- [ ] Mesas listadas correctamente
- [ ] Cambiar estado de mesa (DISPONIBLE → OCUPADA)
- [ ] Asignar orden a mesa

## 🚨 PRUEBAS DE ERROR

### BASE DE DATOS
- [ ] Reconexión automática si BD cae
- [ ] Mensajes de error apropiados
- [ ] No corrupción de datos en fallos

### CONCURRENCIA
- [ ] Múltiples usuarios pueden operar simultáneamente
- [ ] No duplicación de órdenes
- [ ] Stock se actualiza atómicamente

## 📊 DATOS INICIALES VERIFICADOS

### USUARIOS (6 creados)
- admin (ADMIN) - admin@barvip.com
- gerente (GERENTE) - gerente@barvip.com
- cajero1 (CAJERO) - cajero1@barvip.com
- mesero1 (MESERO) - mesero1@barvip.com
- cocinero1 (COCINERO) - cocinero1@barvip.com
- bartender1 (BARTENDER) - bartender1@barvip.com

### PRODUCTOS (12 creados)
- 4 BEBIDAS (Coca-Cola, Cerveza Corona, Margarita, Agua Mineral)
- 4 COMIDAS (Hamburguesa, Ensalada, Alitas, Pizza)
- 2 POSTRES (Pastel, Flan)
- 2 EXTRAS (Papas, Salsa)

### MESAS (10 creadas)
- 3 SALÓN (M01, M02, M03)
- 2 VIP (M04, M05)
- 2 TERRAZA (T01, T02)
- 3 BARRA (B01, B02, B03)

## 📞 SOPORTE Y RESOLUCIÓN DE PROBLEMAS

### PROBLEMAS COMUNES

#### "No se puede conectar a PostgreSQL"
1. Verificar servicio ejecutándose
2. Verificar credenciales
3. Verificar firewall/puerto 5432

#### "Variables de entorno no cargadas"
1. Cerrar y reabrir PowerShell
2. Ejecutar: `refreshenv`
3. Verificar en Panel de Control → Variables de entorno

#### "Error de compilación Java"
1. Verificar JDK 17+ instalado
2. Verificar Maven configurado
3. Ejecutar: `mvn clean compile -DskipTests`

#### "Login falla"
1. Verificar base de datos contiene usuario 'admin'
2. Verificar password hash correcto
3. Verificar conexión a BD activa

### LOGS A REVISAR
- `C:\BARVIP\logs\` - Logs de aplicación
- `C:\BARVIP\backups\` - Logs de backup
- `C:\BARVIP\scripts\` - Logs de instalación

## 🎯 ENTREGA A PRODUCCIÓN

### DOCUMENTACIÓN ENTREGADA
- [ ] Script de instalación: `instalar_barvip.ps1`
- [ ] Esquema SQL completo: `esquema_completo_barvip.sql`
- [ ] Scripts de backup/restore
- [ ] Checklist de verificación (este documento)
- [ ] Manual de operaciones básicas

### CAPACITACIÓN REQUERIDA
- [ ] Administrador: Instalación y backup
- [ ] Usuarios: Operación básica del sistema
- [ ] Soporte: Resolución de problemas comunes

### PLAN DE CONTINGENCIA
- [ ] Backup automático configurado (2:00 AM diario)
- [ ] Script de recuperación probado
- [ ] Documentación de recuperación disponible
- [ ] Contactos de soporte definidos

---
**Fecha de instalación:** $(Get-Date -Format 'yyyy-MM-dd')
**Versión instalada:** BARVIP 1.0.0
**Responsable instalación:** ______________________
**Verificador:** ______________________
**Estado:** □ PRE-PRODUCCIÓN □ PRODUCCIÓN

