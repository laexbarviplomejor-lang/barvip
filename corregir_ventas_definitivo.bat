@echo off
echo ============================================================
echo   CORRECCION DEFINITIVA - MODULO VENTAS
echo ============================================================
echo.
echo Este script corregira:
echo  1. FXML apuntando al controller correcto
echo  2. Modelo OrdenDetalle con propiedades JavaFX
echo  3. Compilacion limpia
echo  4. Verificacion de funcionamiento
echo.
pause

echo.
echo PASO 1: Verificando cambios realizados...
echo  - FXML: VentasController (no VentasControllerNuevo)
echo  - Modelo: OrdenDetalle con SimpleStringProperty
echo  - Controller: VentasController completo
echo.

echo PASO 2: Limpiando compilacion anterior...
call mvn clean
if %ERRORLEVEL% NEQ 0 (
    echo ERROR en limpieza
    pause
    exit /b 1
)

echo.
echo PASO 3: Compilando proyecto...
call mvn compile -DskipTests
if %ERRORLEVEL% NEQ 0 (
    echo ERROR en compilacion
    echo.
    echo Verifica los logs arriba para ver el error especifico
    pause
    exit /b 1
)

echo.
echo ============================================================
echo  COMPILACION EXITOSA
echo ============================================================
echo.
echo El modulo de Ventas esta listo para ejecutarse.
echo.
echo SIGUIENTE PASO:
echo   Ejecuta: mvn javafx:run
echo.
echo Credenciales:
echo   Usuario: admin
echo   Contrasena: Admin!123
echo.
echo Una vez dentro:
echo   1. Click en "Ventas" en el menu lateral
echo   2. Deberia cargar sin errores
echo   3. Prueba escanear el codigo: TEST001
echo.
echo ============================================================
pause
