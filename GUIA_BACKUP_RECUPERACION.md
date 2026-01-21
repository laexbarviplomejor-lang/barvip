# 💾 BARVIP - GUÍA DE BACKUP Y RECUPERACIÓN

## 🎯 IMPORTANCIA DEL BACKUP

**¿Por qué hacer backups?**
- Proteger datos de ventas, clientes y productos
- Recuperación rápida ante fallos del sistema
- Evitar pérdida de información crítica del negocio
- Cumplir con buenas prácticas empresariales

---

## 📅 FRECUENCIA RECOMENDADA

| Tipo | Frecuencia | Retención |
|------|-----------|-----------|
| Backup Diario | Automático cada noche | 7 días |
| Backup Semanal | Cada domingo | 4 semanas |
| Backup Mensual | Último día del mes | 12 meses |
| Backup Pre-Actualización | Manual antes de cambios | Permanente |

---

## 🔧 MÉTODO 1: BACKUP MANUAL (PostgreSQL)

### Backup Completo de Base de Datos

```batch
@echo off
REM Crear carpeta de backups si no existe
if not exist "C:\BARVIP\backups" mkdir "C:\BARVIP\backups"

REM Generar nombre con fecha y hora
set FECHA=%date:~6,4%%date:~3,2%%date:~0,2%
set HORA=%time:~0,2%%time:~3,2%%time:~6,2%
set HORA=%HORA: =0%

REM Ejecutar backup
"C:\Program Files\PostgreSQL\15\bin\pg_dump.exe" -U postgres -d barvip -F c -b -v -f "C:\BARVIP\backups\barvip_backup_%FECHA%_%HORA%.backup"

echo Backup completado: barvip_backup_%FECHA%_%HORA%.backup
pause
```

**Guardar como:** `C:\BARVIP\hacer_backup.bat`

### Backup en Formato SQL

```batch
@echo off
set FECHA=%date:~6,4%%date:~3,2%%date:~0,2%
if not exist "C:\BARVIP\backups" mkdir "C:\BARVIP\backups"

"C:\Program Files\PostgreSQL\15\bin\pg_dump.exe" -U postgres -d barvip > "C:\BARVIP\backups\barvip_%FECHA%.sql"

echo Backup SQL completado: barvip_%FECHA%.sql
pause
```

**Guardar como:** `C:\BARVIP\hacer_backup_sql.bat`

---

## 🔄 MÉTODO 2: BACKUP AUTOMÁTICO CON TAREAS PROGRAMADAS

### Script de Backup Automático

```batch
@echo off
REM ===================================================
REM BACKUP AUTOMÁTICO DIARIO DE BARVIP
REM ===================================================

REM Configuración
set BACKUP_DIR=C:\BARVIP\backups
set FECHA=%date:~6,4%-%date:~3,2%-%date:~0,2%
set LOG_FILE=%BACKUP_DIR%\backup_log.txt

REM Crear carpeta si no existe
if not exist "%BACKUP_DIR%" mkdir "%BACKUP_DIR%"

REM Log
echo ========================================== >> "%LOG_FILE%"
echo Backup iniciado: %date% %time% >> "%LOG_FILE%"
echo ========================================== >> "%LOG_FILE%"

REM Ejecutar backup
"C:\Program Files\PostgreSQL\15\bin\pg_dump.exe" -U postgres -d barvip -F c -b -v -f "%BACKUP_DIR%\barvip_auto_%FECHA%.backup" >> "%LOG_FILE%" 2>&1

if %errorlevel% equ 0 (
    echo [OK] Backup completado exitosamente >> "%LOG_FILE%"
) else (
    echo [ERROR] Backup falló >> "%LOG_FILE%"
)

REM Eliminar backups antiguos (mantener últimos 7 días)
forfiles /P "%BACKUP_DIR%" /M "barvip_auto_*.backup" /D -7 /C "cmd /c del @file" 2>nul

echo Backup finalizado: %date% %time% >> "%LOG_FILE%"
echo. >> "%LOG_FILE%"
```

**Guardar como:** `C:\BARVIP\backup_automatico.bat`

### Programar Tarea en Windows

```batch
@echo off
REM Programar backup diario a las 11:00 PM

schtasks /create /tn "BARVIP_Backup_Diario" /tr "C:\BARVIP\backup_automatico.bat" /sc daily /st 23:00 /ru SYSTEM

echo Tarea programada creada exitosamente
echo El backup se ejecutará todos los días a las 11:00 PM
pause
```

**Guardar como:** `C:\BARVIP\programar_backup.bat`

### Verificar Tarea Programada

```batch
schtasks /query /tn "BARVIP_Backup_Diario" /fo LIST /v
```

---

## 🔓 RESTAURACIÓN DE BACKUP

### Método 1: Restaurar desde Backup Completo (.backup)

```batch
@echo off
echo ========================================
echo RESTAURACIÓN DE BACKUP - BARVIP
echo ========================================
echo.
echo ADVERTENCIA: Esto sobrescribirá la base de datos actual
echo.
pause

REM Listar backups disponibles
echo Backups disponibles:
dir /B C:\BARVIP\backups\*.backup
echo.

REM Solicitar nombre del archivo
set /p BACKUP_FILE="Ingresa el nombre del backup a restaurar: "

REM Cerrar conexiones activas
psql -U postgres -c "SELECT pg_terminate_backend(pid) FROM pg_stat_activity WHERE datname = 'barvip' AND pid <> pg_backend_pid();"

REM Eliminar base de datos existente
psql -U postgres -c "DROP DATABASE IF EXISTS barvip;"

REM Crear nueva base de datos
psql -U postgres -c "CREATE DATABASE barvip;"

REM Restaurar backup
"C:\Program Files\PostgreSQL\15\bin\pg_restore.exe" -U postgres -d barvip -v "C:\BARVIP\backups\%BACKUP_FILE%"

echo.
echo ========================================
echo Restauración completada
echo ========================================
pause
```

**Guardar como:** `C:\BARVIP\restaurar_backup.bat`

### Método 2: Restaurar desde SQL (.sql)

```batch
@echo off
echo Restaurando desde archivo SQL...

REM Listar backups SQL
dir /B C:\BARVIP\backups\*.sql

set /p SQL_FILE="Ingresa el nombre del archivo SQL: "

REM Restaurar
psql -U postgres -d barvip -f "C:\BARVIP\backups\%SQL_FILE%"

echo Restauración completada
pause
```

**Guardar como:** `C:\BARVIP\restaurar_sql.bat`

---

## 🧪 PROBAR RESTAURACIÓN

Es **CRÍTICO** probar que los backups funcionen correctamente:

### Script de Prueba

```batch
@echo off
echo ========================================
echo PRUEBA DE RESTAURACIÓN - BARVIP
echo ========================================
echo.
echo Este script:
echo 1. Creará una base de datos de prueba
echo 2. Restaurará el último backup
echo 3. Verificará que los datos estén correctos
echo.
pause

REM Crear BD de prueba
psql -U postgres -c "DROP DATABASE IF EXISTS barvip_test;"
psql -U postgres -c "CREATE DATABASE barvip_test;"

REM Obtener el backup más reciente
for /f "delims=" %%i in ('dir /b /o-d "C:\BARVIP\backups\*.backup" 2^>nul') do set ULTIMO_BACKUP=%%i & goto :found
:found

echo Restaurando: %ULTIMO_BACKUP%
"C:\Program Files\PostgreSQL\15\bin\pg_restore.exe" -U postgres -d barvip_test -v "C:\BARVIP\backups\%ULTIMO_BACKUP%"

REM Verificar tablas
echo.
echo Verificando tablas restauradas...
psql -U postgres -d barvip_test -c "\dt"

REM Verificar datos
echo.
echo Contando registros...
psql -U postgres -d barvip_test -c "SELECT 'usuarios' as tabla, COUNT(*) as registros FROM usuarios UNION ALL SELECT 'productos', COUNT(*) FROM productos UNION ALL SELECT 'ordenes', COUNT(*) FROM ordenes;"

echo.
echo ========================================
echo Prueba completada
echo Base de datos de prueba: barvip_test
echo (Puedes eliminarla si todo está OK)
echo ========================================
pause
```

**Guardar como:** `C:\BARVIP\probar_restauracion.bat`

---

## 📁 ESTRUCTURA DE CARPETA DE BACKUPS

```
C:\BARVIP\backups\
├── barvip_2026-01-21_143000.backup    (Backup diario)
├── barvip_2026-01-21.sql              (Backup SQL)
├── barvip_auto_2026-01-21.backup      (Automático)
├── backup_log.txt                      (Log de backups)
└── README_backups.txt                  (Este archivo)
```

---

## 🔐 BACKUP DE ARCHIVOS DEL SISTEMA

Además de la base de datos, es importante respaldar:

### Script para Backup Completo

```batch
@echo off
echo ========================================
echo BACKUP COMPLETO DEL SISTEMA BARVIP
echo ========================================

set FECHA=%date:~6,4%-%date:~3,2%-%date:~0,2%
set BACKUP_COMPLETO=C:\BARVIP_BACKUP_%FECHA%

REM Crear carpeta de backup completo
mkdir "%BACKUP_COMPLETO%"

REM 1. Backup de Base de Datos
echo [1/5] Backup de base de datos...
mkdir "%BACKUP_COMPLETO%\database"
"C:\Program Files\PostgreSQL\15\bin\pg_dump.exe" -U postgres -d barvip -F c > "%BACKUP_COMPLETO%\database\barvip.backup"

REM 2. Configuración
echo [2/5] Backup de configuración...
mkdir "%BACKUP_COMPLETO%\config"
xcopy /E /I /Y "C:\BARVIP\src\main\resources\application.properties" "%BACKUP_COMPLETO%\config\"
xcopy /E /I /Y "C:\BARVIP\config" "%BACKUP_COMPLETO%\config\"

REM 3. Logs
echo [3/5] Backup de logs...
mkdir "%BACKUP_COMPLETO%\logs"
xcopy /E /I /Y "C:\BARVIP\logs" "%BACKUP_COMPLETO%\logs\"

REM 4. Scripts importantes
echo [4/5] Backup de scripts...
mkdir "%BACKUP_COMPLETO%\scripts"
xcopy /Y "C:\BARVIP\*.bat" "%BACKUP_COMPLETO%\scripts\"
xcopy /Y "C:\BARVIP\sql\*.*" "%BACKUP_COMPLETO%\scripts\sql\"

REM 5. Documentación
echo [5/5] Backup de documentación...
mkdir "%BACKUP_COMPLETO%\docs"
xcopy /Y "C:\BARVIP\*.md" "%BACKUP_COMPLETO%\docs\"
xcopy /Y "C:\BARVIP\*.txt" "%BACKUP_COMPLETO%\docs\"

echo.
echo ========================================
echo BACKUP COMPLETO EXITOSO
echo Ubicación: %BACKUP_COMPLETO%
echo ========================================
echo.
echo Archivos respaldados:
dir "%BACKUP_COMPLETO%" /S
pause
```

**Guardar como:** `C:\BARVIP\backup_completo_sistema.bat`

---

## ⚠️ ESCENARIOS DE RECUPERACIÓN

### Escenario 1: Error en Base de Datos

```
Problema: Base de datos corrupta o datos incorrectos
Solución:
1. Ejecutar: restaurar_backup.bat
2. Seleccionar backup del día anterior
3. Verificar que datos estén correctos
4. Reiniciar aplicación
```

### Escenario 2: Pérdida Total del Servidor

```
Problema: Fallo de hardware o Windows
Solución:
1. Instalar PostgreSQL en nuevo servidor
2. Instalar Java y Maven
3. Copiar carpeta C:\BARVIP desde backup
4. Ejecutar: restaurar_backup.bat
5. Compilar y ejecutar sistema
```

### Escenario 3: Actualización Fallida

```
Problema: Sistema no funciona después de actualización
Solución:
1. Identificar último backup funcional
2. Restaurar base de datos
3. Revertir archivos de código
4. Recompilar sistema
```

---

## 📊 VERIFICACIÓN DE BACKUPS

### Checklist Mensual

```
[ ] Verificar que backup automático esté corriendo
[ ] Revisar logs de backup (backup_log.txt)
[ ] Probar restauración en BD de prueba
[ ] Verificar espacio en disco
[ ] Copiar backups a ubicación externa
[ ] Eliminar backups antiguos (>30 días)
```

### Comando de Verificación Rápida

```batch
@echo off
echo Últimos 5 backups:
dir /B /O-D "C:\BARVIP\backups\*.backup" | more
echo.
echo Tamaño total de backups:
dir "C:\BARVIP\backups" /S | findstr "bytes"
```

---

## 💡 MEJORES PRÁCTICAS

1. **Backup Automático Diario**
   - Programar a horas de baja actividad (11 PM)
   - Mantener últimos 7 días

2. **Backup Externo**
   - Copiar backups a disco externo semanalmente
   - Considerar almacenamiento en nube

3. **Verificación Regular**
   - Probar restauración mensualmente
   - Documentar proceso de recuperación

4. **Múltiples Ubicaciones**
   - Backup local (C:\BARVIP\backups)
   - Backup en red (servidor compartido)
   - Backup externo (USB/nube)

5. **Documentación**
   - Mantener este documento actualizado
   - Registrar cambios importantes
   - Documentar problemas y soluciones

---

## 🆘 CONTACTO DE EMERGENCIA

```
Sistema: BARVIP v2.0
Documentación: C:\BARVIP\ESTADO_FINAL_SISTEMA.md
Logs: C:\BARVIP\logs\barvip.log
Backups: C:\BARVIP\backups\
```

---

## ✅ RESUMEN

**Para proteger tu negocio:**

1. ✅ Ejecuta `programar_backup.bat` (una vez)
2. ✅ Prueba `probar_restauracion.bat` (mensual)
3. ✅ Copia backups a disco externo (semanal)
4. ✅ Mantén documentación actualizada

**En caso de emergencia:**
```batch
cd C:\BARVIP
restaurar_backup.bat
```

---

**Fecha de creación:** 21 de Enero, 2026  
**Última actualización:** 21 de Enero, 2026  
**Sistema:** BARVIP v2.0 - Production Ready
