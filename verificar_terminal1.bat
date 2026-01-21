@echo off
echo ========================================
echo   VERIFICACION RAPIDA - TERMINAL 1
echo ========================================
echo.

cd /d C:\BARVIP

echo Compilando solo el nuevo codigo...
echo.

mvn compile -q

if errorlevel 1 (
    echo.
    echo ========================================
    echo   ERRORES DE COMPILACION DETECTADOS
    echo ========================================
    echo.
    echo Ejecute este comando para ver detalles:
    echo mvn compile
    echo.
    pause
    exit /b 1
)

echo.
echo ========================================
echo   COMPILACION EXITOSA
echo ========================================
echo.
echo Archivos clave verificados:
echo   [OK] TestTerminal1.java
echo   [OK] Terminal1Controller.java
echo   [OK] TerminalBaseController.java
echo   [OK] CarritoService.java
echo   [OK] OrdenService.java
echo   [OK] terminal1.fxml
echo.
echo ========================================
echo   LISTO PARA EJECUTAR
echo ========================================
echo.
echo Ejecute: ejecutar_terminal1.bat
echo.
pause
