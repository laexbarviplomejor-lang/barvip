@echo off
echo ========================================
echo   EJECUTAR TERMINAL 1 - MODO DE PRUEBA
echo   BARVIP 2.0 - Sistema Multiterminal
echo ========================================
echo.

cd /d C:\BARVIP

echo [1/3] Verificando compilacion...
if not exist "target\classes\com\barvip\ventas\TestTerminal1.class" (
    echo.
    echo COMPILANDO PROYECTO...
    call mvn clean compile -q
    
    if errorlevel 1 (
        echo.
        echo ERROR: No se pudo compilar el proyecto
        pause
        exit /b 1
    )
)

echo [2/3] Proyecto compilado correctamente
echo.
echo [3/3] Iniciando Terminal 1...
echo.
echo ╔═══════════════════════════════════════════╗
echo ║  Terminal 1 - Bar Principal               ║
echo ║  Presione Ctrl+C para detener             ║
echo ╚═══════════════════════════════════════════╝
echo.

REM Ejecutar usando Maven JavaFX plugin
mvn javafx:run -Djavafx.mainClass=com.barvip.ventas.TestTerminal1

if errorlevel 1 (
    echo.
    echo ========================================
    echo   ERROR AL EJECUTAR TERMINAL 1
    echo ========================================
    echo.
    echo Revise el log arriba para ver detalles del error
    echo.
    pause
    exit /b 1
)

echo.
echo Terminal 1 cerrado correctamente
pause
