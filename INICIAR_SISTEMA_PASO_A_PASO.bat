@echo off
chcp 65001 >nul
cls
echo.
echo ═══════════════════════════════════════════════════════════════════
echo    🚀 SISTEMA BARVIP - COMPILACIÓN Y EJECUCIÓN COMPLETA
echo ═══════════════════════════════════════════════════════════════════
echo.
echo    📅 Fecha: %date% %time%
echo    💻 Sistema: BARVIP v2.0 - Módulo de Pagos Integrado
echo.
echo ═══════════════════════════════════════════════════════════════════
echo.

REM ============================================================
REM PASO 1: RESETEAR CONTRASEÑA DE ADMIN
REM ============================================================
echo.
echo [PASO 1/5] 🔐 Verificando contraseña de administrador...
echo.

choice /C SN /M "¿Desea resetear la contraseña del usuario admin?"
if errorlevel 2 goto SKIP_PASSWORD
if errorlevel 1 goto RESET_PASSWORD

:RESET_PASSWORD
echo.
echo Ejecutando reseteo de contraseña...
call FIX_LOGIN_AHORA.bat
echo.
pause
goto VERIFICAR_BD

:SKIP_PASSWORD
echo ✅ Omitiendo reseteo de contraseña
echo.

:VERIFICAR_BD
REM ============================================================
REM PASO 2: VERIFICAR BASE DE DATOS
REM ============================================================
echo.
echo [PASO 2/5] 🗄️  Verificando base de datos PostgreSQL...
echo.

psql -U postgres -c "SELECT version();" >nul 2>&1
if errorlevel 1 (
    echo ❌ ERROR: PostgreSQL no está accesible
    echo.
    echo Verifica:
    echo   1. PostgreSQL está instalado
    echo   2. El servicio está corriendo: net start postgresql-x64-14
    echo   3. La contraseña del usuario postgres es correcta
    echo.
    pause
    exit /b 1
)

echo ✅ PostgreSQL accesible
echo.

REM Verificar que existe la base de datos
psql -U postgres -lqt | findstr /C:"barvip" >nul 2>&1
if errorlevel 1 (
    echo ⚠️  Base de datos 'barvip' no existe
    echo.
    choice /C SN /M "¿Desea crearla ahora?"
    if errorlevel 2 goto ERROR_BD
    if errorlevel 1 (
        echo Creando base de datos...
        psql -U postgres -c "CREATE DATABASE barvip;"
        echo ✅ Base de datos creada
    )
) else (
    echo ✅ Base de datos 'barvip' existe
)

echo.

REM ============================================================
REM PASO 3: ACTUALIZAR ESQUEMA DE BASE DE DATOS
REM ============================================================
echo [PASO 3/5] 📊 Actualizando esquema de base de datos...
echo.

if exist sql\esquema_completo_barvip.sql (
    echo Aplicando esquema completo...
    psql -U postgres -d barvip -f sql\esquema_completo_barvip.sql
    if errorlevel 1 (
        echo ⚠️  Error al aplicar esquema completo, continuando...
    ) else (
        echo ✅ Esquema actualizado
    )
) else (
    echo ⚠️  Archivo sql\esquema_completo_barvip.sql no encontrado
)

echo.

REM ============================================================
REM PASO 4: COMPILAR PROYECTO
REM ============================================================
echo [PASO 4/5] ⚙️  Compilando proyecto Maven...
echo.

where mvn >nul 2>&1
if errorlevel 1 (
    echo ❌ ERROR: Maven no está instalado o no está en el PATH
    echo.
    echo Descarga Maven desde: https://maven.apache.org/download.cgi
    echo.
    pause
    exit /b 1
)

echo Limpiando compilaciones anteriores...
call mvn clean

echo.
echo Compilando proyecto...
call mvn compile

if errorlevel 1 (
    echo.
    echo ❌ ERROR: Error durante la compilación
    echo.
    echo Revisa los errores arriba y corrige el código.
    echo.
    pause
    exit /b 1
)

echo.
echo ✅ Proyecto compilado exitosamente
echo.

REM ============================================================
REM PASO 5: EJECUTAR APLICACIÓN
REM ============================================================
echo [PASO 5/5] 🚀 Iniciando aplicación...
echo.

choice /C SN /M "¿Desea ejecutar la aplicación ahora?"
if errorlevel 2 goto FIN
if errorlevel 1 goto EJECUTAR

:EJECUTAR
echo.
echo ═══════════════════════════════════════════════════════════════════
echo    ▶️  INICIANDO BAR VIP
echo ═══════════════════════════════════════════════════════════════════
echo.
echo Credenciales de acceso:
echo    Usuario:    admin
echo    Contraseña: admin
echo.
echo ═══════════════════════════════════════════════════════════════════
echo.
pause

REM Ejecutar con Maven
call mvn javafx:run

goto FIN

:ERROR_BD
echo.
echo ❌ No se puede continuar sin base de datos
pause
exit /b 1

:FIN
echo.
echo ═══════════════════════════════════════════════════════════════════
echo    ✅ PROCESO COMPLETADO
echo ═══════════════════════════════════════════════════════════════════
echo.
pause
