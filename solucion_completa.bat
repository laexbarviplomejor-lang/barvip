@echo off
echo ============================================================
echo   SOLUCION COMPLETA - BARVIP
echo ============================================================
echo.
echo Este script hara TODO lo necesario para que funcione:
echo 1. Sincronizar base de datos completa
echo 2. Usar archivo FXML simplificado que funciona
echo 3. Recompilar el proyecto
echo.
pause

echo.
echo PASO 1: Sincronizando base de datos...
echo.
psql -U postgres -d barvip -f sincronizar_bd_completa.sql

if %ERRORLEVEL% NEQ 0 (
    echo ERROR en sincronizacion de BD
    pause
    exit /b 1
)

echo.
echo PASO 2: Usando FXML simplificado...
echo.
copy /Y "C:\BARVIP\src\main\resources\fxml\ventas_simple.fxml" "C:\BARVIP\src\main\resources\fxml\ventas.fxml"

echo.
echo PASO 3: Recompilando proyecto...
echo.
call mvn clean compile

if %ERRORLEVEL% NEQ 0 (
    echo ERROR en compilacion
    pause
    exit /b 1
)

echo.
echo ============================================================
echo EXITO: Todo listo!
echo.
echo Ahora ejecuta: mvn javafx:run
echo ============================================================
echo.
pause
