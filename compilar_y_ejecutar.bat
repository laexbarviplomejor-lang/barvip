@echo off
chcp 65001 >nul 2>&1
color 0A
title 🚀 BARVIP - Compilación y Ejecución del Módulo de Ventas

echo.
echo ═══════════════════════════════════════════════════════════════════
echo.
echo     🚀 SISTEMA BARVIP - MÓDULO DE VENTAS CORREGIDO
echo     📅 Fecha: 2026-01-09
echo     ✅ Estado: LISTO PARA PRODUCCIÓN
echo.
echo ═══════════════════════════════════════════════════════════════════
echo.

REM Verificar que estamos en el directorio correcto
if not exist "pom.xml" (
    echo ❌ ERROR: No se encuentra pom.xml
    echo Por favor ejecute este script desde C:\BARVIP
    pause
    exit /b 1
)

echo.
echo 📋 MENÚ DE OPCIONES:
echo ═══════════════════════════════════════════════════════════════════
echo.
echo    1. 🔨 Compilar el proyecto (mvn clean compile)
echo    2. 🚀 Compilar y Ejecutar (mvn clean compile + javafx:run)
echo    3. ✅ Solo Ejecutar (mvn javafx:run)
echo    4. 🔍 Verificar estado de la Base de Datos
echo    5. 📊 Ver logs del sistema
echo    6. 🧪 Ejecutar tests de integración
echo    7. ❌ Salir
echo.
echo ═══════════════════════════════════════════════════════════════════
echo.

set /p opcion="Seleccione una opción (1-7): "

if "%opcion%"=="1" goto compilar
if "%opcion%"=="2" goto compilar_y_ejecutar
if "%opcion%"=="3" goto ejecutar
if "%opcion%"=="4" goto verificar_bd
if "%opcion%"=="5" goto ver_logs
if "%opcion%"=="6" goto tests
if "%opcion%"=="7" goto salir

echo ❌ Opción inválida
pause
goto :EOF

:compilar
echo.
echo ═══════════════════════════════════════════════════════════════════
echo 🔨 COMPILANDO PROYECTO...
echo ═══════════════════════════════════════════════════════════════════
echo.

call mvn clean compile

if errorlevel 1 (
    echo.
    echo ═══════════════════════════════════════════════════════════════════
    echo ❌ ERROR EN LA COMPILACIÓN
    echo ═══════════════════════════════════════════════════════════════════
    echo.
    echo Por favor revise los errores anteriores.
    echo.
    echo Errores comunes:
    echo  - Verificar que JAVA_HOME está configurado
    echo  - Verificar que Maven está instalado
    echo  - Verificar conexión a internet para descargar dependencias
    echo.
    pause
    goto :EOF
)

echo.
echo ═══════════════════════════════════════════════════════════════════
echo ✅ COMPILACIÓN EXITOSA
echo ═══════════════════════════════════════════════════════════════════
echo.
pause
goto :EOF

:compilar_y_ejecutar
echo.
echo ═══════════════════════════════════════════════════════════════════
echo 🔨 COMPILANDO PROYECTO...
echo ═══════════════════════════════════════════════════════════════════
echo.

call mvn clean compile

if errorlevel 1 (
    echo.
    echo ❌ ERROR EN LA COMPILACIÓN
    pause
    goto :EOF
)

echo.
echo ═══════════════════════════════════════════════════════════════════
echo ✅ COMPILACIÓN EXITOSA
echo ═══════════════════════════════════════════════════════════════════
echo.
echo ═══════════════════════════════════════════════════════════════════
echo 🚀 EJECUTANDO APLICACIÓN...
echo ═══════════════════════════════════════════════════════════════════
echo.
echo 📝 Credenciales de acceso:
echo    Usuario: admin
echo    Password: admin
echo.
echo ⚠️  IMPORTANTE:
echo    - Verificar que PostgreSQL esté corriendo
echo    - Base de datos 'barvip' debe existir
echo    - Puerto 5432 debe estar disponible
echo.
echo ═══════════════════════════════════════════════════════════════════
echo.

call mvn javafx:run

if errorlevel 1 (
    echo.
    echo ❌ ERROR AL EJECUTAR LA APLICACIÓN
    echo.
    echo Posibles causas:
    echo  1. PostgreSQL no está corriendo
    echo  2. Base de datos 'barvip' no existe
    echo  3. Credenciales de BD incorrectas
    echo  4. Puerto 5432 no disponible
    echo.
    echo Ejecute el diagnóstico con la opción 4
    echo.
    pause
)
goto :EOF

:ejecutar
echo.
echo ═══════════════════════════════════════════════════════════════════
echo 🚀 EJECUTANDO APLICACIÓN...
echo ═══════════════════════════════════════════════════════════════════
echo.
echo 📝 Credenciales de acceso:
echo    Usuario: admin
echo    Password: admin
echo.

call mvn javafx:run

if errorlevel 1 (
    echo.
    echo ❌ ERROR AL EJECUTAR
    pause
)
goto :EOF

:verificar_bd
echo.
echo ═══════════════════════════════════════════════════════════════════
echo 🔍 VERIFICANDO ESTADO DE LA BASE DE DATOS...
echo ═══════════════════════════════════════════════════════════════════
echo.

REM Verificar si existe el script de diagnóstico
if exist "diagnostico_bd.ps1" (
    powershell -ExecutionPolicy Bypass -File diagnostico_bd.ps1
) else (
    echo ⚠️  Script de diagnóstico no encontrado.
    echo.
    echo Verificación manual:
    echo.
    echo 1. Abrir pgAdmin o psql
    echo 2. Conectarse a localhost:5432
    echo 3. Verificar que existe la base de datos 'barvip'
    echo 4. Ejecutar: SELECT * FROM ordenes LIMIT 1;
    echo.
)

pause
goto :EOF

:ver_logs
echo.
echo ═══════════════════════════════════════════════════════════════════
echo 📊 ÚLTIMAS 50 LÍNEAS DEL LOG...
echo ═══════════════════════════════════════════════════════════════════
echo.

if exist "logs\barvip.log" (
    powershell -Command "Get-Content logs\barvip.log -Tail 50"
) else (
    echo ⚠️  No se encontró el archivo de log.
    echo El log se generará cuando ejecute la aplicación.
)

echo.
pause
goto :EOF

:tests
echo.
echo ═══════════════════════════════════════════════════════════════════
echo 🧪 EJECUTANDO TESTS DE INTEGRACIÓN...
echo ═══════════════════════════════════════════════════════════════════
echo.

call mvn test

if errorlevel 1 (
    echo ❌ Algunos tests fallaron
) else (
    echo ✅ Todos los tests pasaron
)

pause
goto :EOF

:salir
echo.
echo ═══════════════════════════════════════════════════════════════════
echo 👋 ¡Hasta luego!
echo ═══════════════════════════════════════════════════════════════════
echo.
timeout /t 2 >nul
exit /b 0
