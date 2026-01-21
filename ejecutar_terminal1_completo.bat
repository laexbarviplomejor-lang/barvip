@echo off
echo.
echo ════════════════════════════════════════════════════════
echo   PREPARAR Y EJECUTAR TERMINAL 1
echo   BARVIP 2.0 - Sistema Multiterminal
echo ════════════════════════════════════════════════════════
echo.

cd /d C:\BARVIP

REM ===== PASO 1: Verificar PostgreSQL =====
echo [1/5] Verificando PostgreSQL...
sc query postgresql-x64-15 | find "RUNNING" >nul 2>&1
if errorlevel 1 (
    echo   [!] PostgreSQL no esta corriendo. Intentando iniciar...
    net start postgresql-x64-17 >nul 2>&1
    if errorlevel 1 (
        echo   [X] ERROR: No se pudo iniciar PostgreSQL
        echo.
        echo   Inicie PostgreSQL manualmente o ejecute:
        echo   net start postgresql-x64-15
        pause
        exit /b 1
    )
    echo   [OK] PostgreSQL iniciado
) else (
    echo   [OK] PostgreSQL corriendo
)

REM ===== PASO 2: Verificar base de datos =====
echo [2/5] Verificando base de datos 'barvip'...
psql -U postgres -lqt | find "barvip" >nul 2>&1
if errorlevel 1 (
    echo   [!] Base de datos 'barvip' no encontrada
    echo   Ejecute primero: diagnostico_bd.ps1
    pause
    exit /b 1
)
echo   [OK] Base de datos 'barvip' existe

REM ===== PASO 3: Verificar productos de prueba =====
echo [3/5] Verificando productos de prueba...
echo   (Si no hay productos, se crearan automaticamente)
echo.

REM ===== PASO 4: Compilar proyecto =====
echo [4/5] Compilando proyecto...
mvn clean compile -q
if errorlevel 1 (
    echo   [X] ERROR DE COMPILACION
    echo.
    echo   Ejecute para ver detalles:
    echo   mvn compile
    pause
    exit /b 1
)
echo   [OK] Compilacion exitosa

REM ===== PASO 5: Ejecutar Terminal 1 =====
echo [5/5] Iniciando Terminal 1...
echo.
echo ╔═══════════════════════════════════════════════════════╗
echo ║                                                       ║
echo ║  🖥️  TERMINAL 1 - BAR PRINCIPAL                      ║
echo ║                                                       ║
echo ║  MODO: Desarrollo / Prueba                           ║
echo ║  BD: PostgreSQL (localhost:5432/barvip)             ║
echo ║                                                       ║
echo ║  PRUEBAS DISPONIBLES:                                ║
echo ║  • Escanear productos por código de barras          ║
echo ║  • Buscar productos por nombre                       ║
echo ║  • Seleccionar mesas REALES de la BD                ║
echo ║  • Crear órdenes REALES en PostgreSQL               ║
echo ║                                                       ║
echo ║  CÓDIGOS DE PRUEBA:                                  ║
echo ║  7501055309085 - Coca Cola 2L                       ║
echo ║  7501234567890 - Cerveza Pilsener                   ║
echo ║  7501098765432 - Nachos con Queso                   ║
echo ║                                                       ║
echo ╚═══════════════════════════════════════════════════════╝
echo.
echo Presione Ctrl+C para detener
echo.

REM Ejecutar Terminal 1
mvn javafx:run -Djavafx.mainClass=com.barvip.ventas.TestTerminal1

if errorlevel 1 (
    echo.
    echo ════════════════════════════════════════════════════════
    echo   ERROR AL EJECUTAR TERMINAL 1
    echo ════════════════════════════════════════════════════════
    echo.
    echo POSIBLES CAUSAS:
    echo   1. Error de conexion a PostgreSQL
    echo   2. Falta archivo FXML
    echo   3. Error en codigo Java
    echo.
    echo SOLUCION:
    echo   1. Revise logs en: logs\barvip.log
    echo   2. Ejecute: diagnostico_bd.ps1
    echo   3. Revise GUIA_TERMINAL1.md
    echo.
    pause
    exit /b 1
)

echo.
echo ════════════════════════════════════════════════════════
echo   Terminal 1 cerrado correctamente
echo ════════════════════════════════════════════════════════
echo.
pause
